import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;

public class SemiDeobf {
    static final Set<String> SUPPORTED = new HashSet<>(Arrays.asList(
        "Z","B","C","S","I","J","F","D","Ljava/lang/String;",
        "[Ljava/lang/String;","[Z","[B","[C","[S","[I","[J","[F","[D",
        "[Ljava/lang/Integer;","[Ljava/lang/Long;","[Ljava/lang/Boolean;"));

    static class ClassInfo {
        boolean ok=false;
        boolean nonNullOther=false;
        Map<String,Object> vals = new HashMap<>();
        Set<String> known = new HashSet<>();
    }

    static Map<String,ClassInfo> infos = new HashMap<>();
    static Set<String> sliceBlacklist = new HashSet<>();
    static int totalClasses=0, decClasses=0, rewritten=0, sliceRewritten=0, skipNotPure=0, skipNoValues=0, skipOther=0, skipMissing=0, skipTooLarge=0, skipPurity=0, skipSlice=0;
    static int inlinedClasses=0, inlinedStringGets=0, inlinedDirectArr=0, inlinedAliasArr=0;
    static ClassLoader frameLoader = null;
    static class SafeClassWriter extends ClassWriter {
        SafeClassWriter(int flags) { super(flags); }
        @Override protected String getCommonSuperClass(String t1, String t2) {
            try {
                Class<?> c1 = Class.forName(t1.replace('/', '.'), false, frameLoader);
                Class<?> c2 = Class.forName(t2.replace('/', '.'), false, frameLoader);
                if (c1.isAssignableFrom(c2)) return t1;
                if (c2.isAssignableFrom(c1)) return t2;
                if (c1.isInterface() || c2.isInterface()) return "java/lang/Object";
                do { c1 = c1.getSuperclass(); } while (c1 != null && !c1.isAssignableFrom(c2));
                return c1 == null ? "java/lang/Object" : c1.getName().replace('.', '/');
            } catch (Throwable t) { return "java/lang/Object"; }
        }
    }

    public static void main(String[] args) throws Exception {
        File inJar = new File(args[0]);
        File valsFile = new File(args[1]);
        File outJar = new File(args[2]);
        File libsJar = args.length > 3 ? new File(args[3]) : null;
        java.net.URL[] furls = libsJar != null ? new java.net.URL[]{inJar.toURI().toURL(), libsJar.toURI().toURL()} : new java.net.URL[]{inJar.toURI().toURL()};
        frameLoader = new java.net.URLClassLoader(furls, ClassLoader.getPlatformClassLoader());
        if (args.length > 4 && new File(args[4]).exists()) {
            for (String ln : java.nio.file.Files.readAllLines(new File(args[4]).toPath())) {
                ln=ln.trim(); if (!ln.isEmpty()) sliceBlacklist.add(ln.replace('.','/'));
            }
        }
        loadValues(valsFile);
        System.out.println("loaded value classes: " + infos.size());

        ZipFile zf = new ZipFile(inJar);
        ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(outJar)));
        Enumeration<? extends ZipEntry> en = zf.entries();
        while (en.hasMoreElements()) {
            ZipEntry e = en.nextElement();
            byte[] data;
            boolean replace = false;
            if (e.getName().endsWith(".class") && !e.getName().startsWith("META-INF/")) {
                totalClasses++;
                byte[] orig = readAll(zf.getInputStream(e));
                data = orig;
                try {
                    byte[] transformed = transform(orig);
                    if (transformed != null) { data = transformed; replace = true; }
                } catch (Throwable t) {
                    // keep original on any failure
                    skipTooLarge++;
                    System.err.println("transform fail "+e.getName()+": "+t);
                }
            } else {
                data = readAll(zf.getInputStream(e));
            }
            ZipEntry ne = new ZipEntry(e.getName());
            if (e.getTime() != -1) ne.setTime(e.getTime());
            ne.setMethod(e.getMethod() == ZipEntry.STORED ? ZipEntry.STORED : ZipEntry.DEFLATED);
            if (ne.getMethod() == ZipEntry.STORED) { ne.setSize(data.length); ne.setCompressedSize(data.length); ne.setCrc(crc(data)); }
            zos.putNextEntry(ne);
            zos.write(data);
            zos.closeEntry();
        }
        zos.close();
        System.out.println("totalClasses="+totalClasses+" decClasses="+decClasses+" rewritten="+rewritten+" (sliced="+sliceRewritten+")");
        System.out.println("skips: notPureOrNoClinit="+skipNotPure+" noValues="+skipNoValues+" nonNullOther="+skipOther+" missingFields="+skipMissing+" slice="+skipSlice+" tooLarge="+skipTooLarge);
        System.out.println("inlinedClasses="+inlinedClasses+" getstaticString="+inlinedStringGets+" directArray="+inlinedDirectArr+" aliasArray="+inlinedAliasArr);
    }

    static byte[] transform(byte[] orig) {
        ClassNode cn = new ClassNode();
        new ClassReader(orig).accept(cn, 0);
        MethodNode clinit = null;
        MethodNode dec1 = null, dec2 = null;
        for (MethodNode m : cn.methods) {
            if (m.name.equals("<clinit>")) clinit = m;
            if (m.desc.equals("(I[C)Ljava/lang/String;")) dec1 = m;
            if (m.desc.equals("(Ljava/lang/String;)[C")) dec2 = m;
        }
        boolean hasDec = dec1 != null && dec2 != null;
        if (!hasDec) return null;
        decClasses++;

        String internal = cn.name;
        ClassInfo ci = infos.get(internal);
        boolean didRewrite = false;
        boolean mutated = false;
        boolean useFrames = false;
        if (clinit == null) { skipNotPure++; }
        else if (ci == null || !ci.ok) { skipNoValues++; }
        else {
            boolean pure = isPureMethod(cn, clinit, new HashSet<String>());
            if (pure) {
                if (ci.nonNullOther) { skipOther++; }
                else {
                    boolean missing=false;
                    for (FieldNode f : cn.fields) {
                        if ((f.access & Opcodes.ACC_STATIC)==0) continue;
                        if (SUPPORTED.contains(f.desc) && !ci.known.contains(f.name)) missing=true;
                    }
                    if (missing) skipMissing++;
                    else {
                        MethodNode newClinit = buildClinit(cn, ci);
                        if (newClinit == null) skipTooLarge++;
                        else {
                            cn.methods.remove(clinit);
                            cn.methods.add(newClinit);
                            Set<String> refs = collectOwnMethodRefs(cn, Arrays.asList(dec1.name+dec1.desc, dec2.name+dec2.desc));
                            if (!refs.contains(dec1.name+dec1.desc)) cn.methods.remove(dec1);
                            if (!refs.contains(dec2.name+dec2.desc)) cn.methods.remove(dec2);
                            rewritten++; didRewrite = true; mutated = true;
                        }
                    }
                }
            } else {
                MethodNode sliced = sliceBlacklist.contains(internal) ? null : trySliceClinit(cn, clinit, ci);
                if (sliced == null) { skipSlice++; }
                else {
                    cn.methods.remove(clinit);
                    cn.methods.add(sliced);
                    Set<String> refs = collectOwnMethodRefs(cn, Arrays.asList(dec1.name+dec1.desc, dec2.name+dec2.desc));
                    if (!refs.contains(dec1.name+dec1.desc)) cn.methods.remove(dec1);
                    if (!refs.contains(dec2.name+dec2.desc)) cn.methods.remove(dec2);
                    rewritten++; sliceRewritten++; didRewrite = true; mutated = true; useFrames = true;
                }
            }
        }
        // Inline static final String / String[] fields from dumped values into non-clinit methods,
        // for any class with valid dumped values (rewritten or not).
        if (ci != null && ci.ok) {
            int n = inlineFields(cn, ci);
            if (n > 0) { mutated = true; inlinedClasses++; }
        }
        if (!mutated) return null;
        try {
            ClassWriter cw = new SafeClassWriter(ClassWriter.COMPUTE_MAXS | (useFrames ? ClassWriter.COMPUTE_FRAMES : 0));
            cn.accept(cw);
            return cw.toByteArray();
        } catch (MethodTooLargeException ex) {
            System.err.println("too large after transform: "+cn.name);
            return null;
        }
    }


    static boolean isSliceExternal(AbstractInsnNode insn, ClassNode cn) {
        if (insn instanceof MethodInsnNode) {
            MethodInsnNode mi=(MethodInsnNode)insn;
            if (mi.owner.equals(cn.name) && (mi.desc.equals("(I[C)Ljava/lang/String;") || mi.desc.equals("(Ljava/lang/String;)[C"))) return false;
            if (mi.owner.equals("java/lang/String") || mi.owner.equals("java/lang/StringBuilder")) return false;
            return true;
        }
        if (insn instanceof FieldInsnNode) return !((FieldInsnNode)insn).owner.equals(cn.name);
        if (insn instanceof TypeInsnNode) {
            String d=((TypeInsnNode)insn).desc;
            if (d.equals("java/lang/String") || d.equals("[Ljava/lang/String;") || (d.startsWith("[") && d.length()==2)) return false;
            return true;
        }
        if (insn instanceof InvokeDynamicInsnNode) {
            InvokeDynamicInsnNode indy=(InvokeDynamicInsnNode)insn;
            return !indy.bsm.getOwner().equals("java/lang/invoke/StringConcatFactory");
        }
        if (insn instanceof LdcInsnNode) {
            Object c=((LdcInsnNode)insn).cst;
            return !(c instanceof String || c instanceof Number);
        }
        if (insn instanceof MultiANewArrayInsnNode) return true;
        return false;
    }

    static MethodNode trySliceClinit(ClassNode cn, MethodNode cl, ClassInfo ci) {
        if (ci == null || !ci.ok) return null;
        if (!cl.tryCatchBlocks.isEmpty()) return null;
        for (FieldNode f : cn.fields) {
            if ((f.access & Opcodes.ACC_STATIC)==0) continue;
            if (SUPPORTED.contains(f.desc) && !ci.known.contains(f.name)) return null;
        }
        List<AbstractInsnNode> real = new ArrayList<>();
        for (AbstractInsnNode n=cl.instructions.getFirst(); n!=null; n=n.getNext()) {
            if (n instanceof LabelNode || n instanceof LineNumberNode || n instanceof FrameNode) continue;
            real.add(n);
        }
        int extPos=-1;
        for (int i=0;i<real.size();i++) if (isSliceExternal(real.get(i), cn)) { extPos=i; break; }
        if (extPos<=0) return null;
        AbstractInsnNode extInsn=real.get(extPos);
        LabelNode boundaryLabel=null; LabelNode lastLabel=null; int ri=0;
        for (AbstractInsnNode n=cl.instructions.getFirst(); n!=null; n=n.getNext()) {
            if (n instanceof LabelNode) lastLabel=(LabelNode)n;
            if (n instanceof LabelNode || n instanceof LineNumberNode || n instanceof FrameNode) continue;
            if (ri==extPos) { boundaryLabel=lastLabel; break; }
            ri++;
        }
        if (boundaryLabel==null) return null;
        int boundaryStart=0;
        for (AbstractInsnNode n=cl.instructions.getFirst(); n!=null && n!=boundaryLabel; n=n.getNext())
            if (!(n instanceof LabelNode || n instanceof LineNumberNode || n instanceof FrameNode)) boundaryStart++;
        if (boundaryStart<=0) return null;
        // no decryptor calls may remain in suffix
        for (int i=boundaryStart;i<real.size();i++) {
            AbstractInsnNode n=real.get(i);
            if (n instanceof MethodInsnNode && ((MethodInsnNode)n).owner.equals(cn.name)) {
                String d=((MethodInsnNode)n).desc;
                if (d.equals("(I[C)Ljava/lang/String;") || d.equals("(Ljava/lang/String;)[C")) return null;
            }
        }
        Set<LabelNode> preLabels=new HashSet<>();
        for (AbstractInsnNode n=cl.instructions.getFirst(); n!=null && n!=boundaryLabel; n=n.getNext())
            if (n instanceof LabelNode) preLabels.add((LabelNode)n);
        for (int i=boundaryStart;i<real.size();i++) {
            AbstractInsnNode n=real.get(i);
            if (n instanceof JumpInsnNode) { if (preLabels.contains(((JumpInsnNode)n).label)) return null; }
            else if (n instanceof TableSwitchInsnNode) {
                TableSwitchInsnNode sw=(TableSwitchInsnNode)n;
                if (preLabels.contains(sw.dflt)) return null;
                for (LabelNode l: sw.labels) if (preLabels.contains(l)) return null;
            } else if (n instanceof LookupSwitchInsnNode) {
                LookupSwitchInsnNode sw=(LookupSwitchInsnNode)n;
                if (preLabels.contains(sw.dflt)) return null;
                for (LabelNode l: sw.labels) if (preLabels.contains(l)) return null;
            }
        }
        // check locals written in prologue (excluding array temp?) - conservative skip if boundary suffix reads a local
        // Build new clinit: plaintext assignments for all supported static fields + original suffix.
        MethodNode nc = new MethodNode(Opcodes.ACC_STATIC, "<clinit>", "()V", null, null);
        int approx=0;
        for (FieldNode f : cn.fields) {
            if ((f.access & Opcodes.ACC_STATIC)==0) continue;
            if (!SUPPORTED.contains(f.desc)) continue;
            if (!ci.known.contains(f.name)) return null;
            approx += emitFieldAssign(nc.instructions, cn.name, f, ci.vals.get(f.name));
            if (approx>60000) return null;
        }
        List<AbstractInsnNode> suffix=new ArrayList<>();
        boolean started=false;
        for (AbstractInsnNode n=cl.instructions.getFirst(); n!=null; n=n.getNext()) {
            if (n==boundaryLabel) started=true;
            if (!started) continue;
            if (n instanceof FrameNode) continue;
            suffix.add(n);
        }
        cl.instructions.clear();
        for (AbstractInsnNode n:suffix) nc.instructions.add(n);
        nc.maxStack=8;
        nc.maxLocals=Math.max(1, cl.maxLocals);
        return nc;
    }

    static boolean isPureMethod(ClassNode cn, MethodNode m, Set<String> seen) {
        if ((m.access & (Opcodes.ACC_NATIVE|Opcodes.ACC_ABSTRACT)) != 0) return false;
        String id = m.name + m.desc;
        if (!seen.add(id)) return true;
        for (AbstractInsnNode insn = m.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn instanceof MethodInsnNode) {
                MethodInsnNode mi = (MethodInsnNode)insn;
                if (mi.owner.equals(cn.name)) {
                    MethodNode target = findMethod(cn, mi.name, mi.desc);
                    if (target == null) return false;
                    if (!isPureMethod(cn, target, seen)) return false;
                } else if (!isAllowedExternal(mi.owner, mi.name, mi.desc)) {
                    return false;
                }
            } else if (insn instanceof FieldInsnNode) {
                if (!((FieldInsnNode)insn).owner.equals(cn.name)) return false;
            } else if (insn instanceof InvokeDynamicInsnNode) {
                InvokeDynamicInsnNode indy = (InvokeDynamicInsnNode)insn;
                if (!indy.bsm.getOwner().equals("java/lang/invoke/StringConcatFactory")) return false;
            }
        }
        return true;
    }

    static boolean isAllowedExternal(String owner, String name, String desc) {
        if (owner.equals("java/lang/String") || owner.equals("java/lang/StringBuilder")) return true;
        if (owner.equals("java/lang/Integer") || owner.equals("java/lang/Long") || owner.equals("java/lang/Boolean")
            || owner.equals("java/lang/Byte") || owner.equals("java/lang/Short") || owner.equals("java/lang/Character")
            || owner.equals("java/lang/Float") || owner.equals("java/lang/Double")) {
            return name.equals("valueOf") || name.equals("intValue") || name.equals("longValue") || name.equals("booleanValue")
                || name.equals("byteValue") || name.equals("shortValue") || name.equals("charValue") || name.equals("floatValue")
                || name.equals("doubleValue") || name.equals("parseInt") || name.equals("parseLong") || name.equals("parseBoolean")
                || name.equals("parseDouble") || name.equals("parseFloat") || name.equals("toString") || name.equals("hashCode")
                || name.equals("equals") || name.equals("compare") || name.equals("compareTo") || name.equals("toUnsignedString");
        }
        if (owner.equals("java/lang/Math") || owner.equals("java/lang/StrictMath")) return !name.equals("random");
        if (owner.equals("java/lang/Object") && name.equals("<init>")) return true;
        if (owner.equals("java/lang/Enum") && (name.equals("ordinal") || name.equals("name") || name.equals("toString") || name.equals("compareTo"))) return true;
        return false;
    }

    static MethodNode findMethod(ClassNode cn, String name, String desc) {
        for (MethodNode m : cn.methods) if (m.name.equals(name) && m.desc.equals(desc)) return m;
        return null;
    }

    static MethodNode buildClinit(ClassNode cn, ClassInfo ci) {
        MethodNode cl = new MethodNode(Opcodes.ACC_STATIC, "<clinit>", "()V", null, null);
        InsnList il = cl.instructions;
        LabelNode l0 = new LabelNode(); LabelNode l1 = new LabelNode();
        il.add(l0);
        int approxBytes = 0;
        for (FieldNode f : cn.fields) {
            if ((f.access & Opcodes.ACC_STATIC) == 0) continue;
            if (!SUPPORTED.contains(f.desc)) continue;
            if (!ci.known.contains(f.name)) continue;
            Object v = ci.vals.get(f.name);
            approxBytes += emitFieldAssign(il, cn.name, f, v);
            if (approxBytes > 60000) return null;
        }
        il.add(l1);
        il.add(new InsnNode(Opcodes.RETURN));
        cl.maxStack = 8;
        cl.maxLocals = 0;
        return cl;
    }

    static void pushInt(InsnList il, int v) {
        if (v >= -1 && v <= 5) il.add(new InsnNode(Opcodes.ICONST_0 + v));
        else if (v >= Byte.MIN_VALUE && v <= Byte.MAX_VALUE) il.add(new IntInsnNode(Opcodes.BIPUSH, v));
        else if (v >= Short.MIN_VALUE && v <= Short.MAX_VALUE) il.add(new IntInsnNode(Opcodes.SIPUSH, v));
        else il.add(new LdcInsnNode(Integer.valueOf(v)));
    }
    static void pushLong(InsnList il, long v) {
        if (v == 0L) il.add(new InsnNode(Opcodes.LCONST_0));
        else if (v == 1L) il.add(new InsnNode(Opcodes.LCONST_1));
        else il.add(new LdcInsnNode(Long.valueOf(v)));
    }
    static void pushFloatBits(InsnList il, int bits) {
        float f = Float.intBitsToFloat(bits);
        if (bits == Float.floatToRawIntBits(0.0f)) il.add(new InsnNode(Opcodes.FCONST_0));
        else if (bits == Float.floatToRawIntBits(1.0f)) il.add(new InsnNode(Opcodes.FCONST_1));
        else if (bits == Float.floatToRawIntBits(2.0f)) il.add(new InsnNode(Opcodes.FCONST_2));
        else il.add(new LdcInsnNode(Float.valueOf(f)));
    }
    static void pushDoubleBits(InsnList il, long bits) {
        double d = Double.longBitsToDouble(bits);
        if (bits == Double.doubleToRawLongBits(0.0d)) il.add(new InsnNode(Opcodes.DCONST_0));
        else if (bits == Double.doubleToRawLongBits(1.0d)) il.add(new InsnNode(Opcodes.DCONST_1));
        else il.add(new LdcInsnNode(Double.valueOf(d)));
    }
    static void pushString(InsnList il, String s) {
        if (s == null) il.add(new InsnNode(Opcodes.ACONST_NULL)); else il.add(new LdcInsnNode(s));
    }

    static int emitFieldAssign(InsnList il, String owner, FieldNode f, Object v) {
        int before = il.size();
        String d = f.desc;
        if (v == null) {
            il.add(new InsnNode(Opcodes.ACONST_NULL));
        } else if (d.equals("Ljava/lang/String;")) {
            il.add(new LdcInsnNode((String)v));
        } else if (d.equals("Z")) {
            il.add(new InsnNode(((Boolean)v).booleanValue() ? Opcodes.ICONST_1 : Opcodes.ICONST_0));
        } else if (d.equals("B") || d.equals("S") || d.equals("I")) {
            pushInt(il, ((Number)v).intValue());
        } else if (d.equals("C")) {
            pushInt(il, ((Character)v).charValue());
        } else if (d.equals("J")) {
            pushLong(il, ((Long)v).longValue());
        } else if (d.equals("F")) {
            pushFloatBits(il, ((Integer)v).intValue());
        } else if (d.equals("D")) {
            pushDoubleBits(il, ((Long)v).longValue());
        } else if (d.equals("[Ljava/lang/String;")) {
            String[] a = (String[])v; pushInt(il, a.length); il.add(new TypeInsnNode(Opcodes.ANEWARRAY, "java/lang/String"));
            for (int i=0;i<a.length;i++){ il.add(new InsnNode(Opcodes.DUP)); pushInt(il,i); pushString(il,a[i]); il.add(new InsnNode(Opcodes.AASTORE)); }
        } else if (d.equals("[Ljava/lang/Integer;")) {
            Integer[] a=(Integer[])v; pushInt(il,a.length); il.add(new TypeInsnNode(Opcodes.ANEWARRAY,"java/lang/Integer"));
            for(int i=0;i<a.length;i++){ il.add(new InsnNode(Opcodes.DUP)); pushInt(il,i); if(a[i]==null) il.add(new InsnNode(Opcodes.ACONST_NULL)); else { pushInt(il,a[i].intValue()); il.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"java/lang/Integer","valueOf","(I)Ljava/lang/Integer;",false)); } il.add(new InsnNode(Opcodes.AASTORE)); }
        } else if (d.equals("[Ljava/lang/Long;")) {
            Long[] a=(Long[])v; pushInt(il,a.length); il.add(new TypeInsnNode(Opcodes.ANEWARRAY,"java/lang/Long"));
            for(int i=0;i<a.length;i++){ il.add(new InsnNode(Opcodes.DUP)); pushInt(il,i); if(a[i]==null) il.add(new InsnNode(Opcodes.ACONST_NULL)); else { pushLong(il,a[i].longValue()); il.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"java/lang/Long","valueOf","(J)Ljava/lang/Long;",false)); } il.add(new InsnNode(Opcodes.AASTORE)); }
        } else if (d.equals("[Ljava/lang/Boolean;")) {
            Boolean[] a=(Boolean[])v; pushInt(il,a.length); il.add(new TypeInsnNode(Opcodes.ANEWARRAY,"java/lang/Boolean"));
            for(int i=0;i<a.length;i++){ il.add(new InsnNode(Opcodes.DUP)); pushInt(il,i); if(a[i]==null) il.add(new InsnNode(Opcodes.ACONST_NULL)); else { il.add(new InsnNode(a[i].booleanValue()?Opcodes.ICONST_1:Opcodes.ICONST_0)); il.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"java/lang/Boolean","valueOf","(Z)Ljava/lang/Boolean;",false)); } il.add(new InsnNode(Opcodes.AASTORE)); }
        } else if (d.length()==2 && d.charAt(0)=='[') {
            char t=d.charAt(1);
            int atype, loadOp;
            switch(t){
                case 'Z': atype=4; break; case 'C': atype=5; break; case 'F': atype=6; break; case 'D': atype=7; break;
                case 'B': atype=8; break; case 'S': atype=9; break; case 'I': atype=10; break; case 'J': atype=11; break; default: throw new RuntimeException("bad arr "+d);
            }
            if (t=='Z') { boolean[] a=(boolean[])v; pushInt(il,a.length); il.add(new IntInsnNode(Opcodes.NEWARRAY,atype)); for(int i=0;i<a.length;i++){ il.add(new InsnNode(Opcodes.DUP)); pushInt(il,i); il.add(new InsnNode(a[i]?Opcodes.ICONST_1:Opcodes.ICONST_0)); il.add(new InsnNode(Opcodes.BASTORE)); } }
            else if (t=='B') { byte[] a=(byte[])v; pushInt(il,a.length); il.add(new IntInsnNode(Opcodes.NEWARRAY,atype)); for(int i=0;i<a.length;i++){ il.add(new InsnNode(Opcodes.DUP)); pushInt(il,i); pushInt(il,a[i]); il.add(new InsnNode(Opcodes.BASTORE)); } }
            else if (t=='C') { char[] a=(char[])v; pushInt(il,a.length); il.add(new IntInsnNode(Opcodes.NEWARRAY,atype)); for(int i=0;i<a.length;i++){ il.add(new InsnNode(Opcodes.DUP)); pushInt(il,i); pushInt(il,a[i]); il.add(new InsnNode(Opcodes.CASTORE)); } }
            else if (t=='S') { short[] a=(short[])v; pushInt(il,a.length); il.add(new IntInsnNode(Opcodes.NEWARRAY,atype)); for(int i=0;i<a.length;i++){ il.add(new InsnNode(Opcodes.DUP)); pushInt(il,i); pushInt(il,a[i]); il.add(new InsnNode(Opcodes.SASTORE)); } }
            else if (t=='I') { int[] a=(int[])v; pushInt(il,a.length); il.add(new IntInsnNode(Opcodes.NEWARRAY,atype)); for(int i=0;i<a.length;i++){ il.add(new InsnNode(Opcodes.DUP)); pushInt(il,i); pushInt(il,a[i]); il.add(new InsnNode(Opcodes.IASTORE)); } }
            else if (t=='J') { long[] a=(long[])v; pushInt(il,a.length); il.add(new IntInsnNode(Opcodes.NEWARRAY,atype)); for(int i=0;i<a.length;i++){ il.add(new InsnNode(Opcodes.DUP)); pushInt(il,i); pushLong(il,a[i]); il.add(new InsnNode(Opcodes.LASTORE)); } }
            else if (t=='F') { float[] a=(float[])v; pushInt(il,a.length); il.add(new IntInsnNode(Opcodes.NEWARRAY,atype)); for(int i=0;i<a.length;i++){ il.add(new InsnNode(Opcodes.DUP)); pushInt(il,i); pushFloatBits(il,Float.floatToRawIntBits(a[i])); il.add(new InsnNode(Opcodes.FASTORE)); } }
            else if (t=='D') { double[] a=(double[])v; pushInt(il,a.length); il.add(new IntInsnNode(Opcodes.NEWARRAY,atype)); for(int i=0;i<a.length;i++){ il.add(new InsnNode(Opcodes.DUP)); pushInt(il,i); pushDoubleBits(il,Double.doubleToRawLongBits(a[i])); il.add(new InsnNode(Opcodes.DASTORE)); } }
        } else {
            il.add(new InsnNode(Opcodes.ACONST_NULL));
        }
        il.add(new FieldInsnNode(Opcodes.PUTSTATIC, owner, f.name, f.desc));
        // fix owner: f.owner may be null on FieldNode; caller passes cn.name
        int n = il.size() - before;
        return n*5; // rough
    }

    static Set<String> collectOwnMethodRefs(ClassNode cn, Collection<String> targets) {
        Set<String> found = new HashSet<>();
        for (MethodNode m : cn.methods) {
            for (AbstractInsnNode insn = m.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                if (insn instanceof MethodInsnNode) {
                    MethodInsnNode mi=(MethodInsnNode)insn;
                    if (mi.owner.equals(cn.name)) {
                        String id=mi.name+mi.desc;
                        if (targets.contains(id)) found.add(id);
                    }
                }
            }
        }
        return found;
    }

    // ---------- inlining ----------
    static class Subs { String name; String desc; }
    static int inlineFields(ClassNode cn, ClassInfo ci) {
        Map<String,String> strVals = new HashMap<>();
        Map<String,String[]> arrVals = new HashMap<>();
        for (FieldNode f : cn.fields) {
            if ((f.access & Opcodes.ACC_STATIC)==0 || (f.access & Opcodes.ACC_FINAL)==0) continue;
            if (!ci.known.contains(f.name)) continue;
            Object v = ci.vals.get(f.name);
            if (f.desc.equals("Ljava/lang/String;") && (v == null || v instanceof String)) strVals.put(f.name, (String)v);
            else if (f.desc.equals("[Ljava/lang/String;") && (v == null || v instanceof String[])) arrVals.put(f.name, (String[])v);
        }
        if (strVals.isEmpty() && arrVals.isEmpty()) return 0;
        int changes=0;
        for (MethodNode m : cn.methods) {
            if (m.name.equals("<clinit>")) continue;
            for (AbstractInsnNode insn = m.instructions.getFirst(); insn != null; ) {
                AbstractInsnNode next = insn.getNext();
                if (insn instanceof FieldInsnNode) {
                    FieldInsnNode fi=(FieldInsnNode)insn;
                    if (fi.getOpcode()==Opcodes.GETSTATIC && fi.owner.equals(cn.name)) {
                        if (strVals.containsKey(fi.name) && fi.desc.equals("Ljava/lang/String;")) {
                            String v=strVals.get(fi.name);
                            m.instructions.set(fi, v==null ? new InsnNode(Opcodes.ACONST_NULL) : new LdcInsnNode(v));
                            inlinedStringGets++; changes++; insn=next; continue;
                        }
                        if (arrVals.containsKey(fi.name) && fi.desc.equals("[Ljava/lang/String;")) {
                            String[] arr=arrVals.get(fi.name);
                            if (foldDirectArray(m, fi, arr)) { inlinedDirectArr++; changes++; }
                        }
                    }
                }
                insn = next;
            }
            int ch = foldAliases(m, cn.name, arrVals);
            if (ch>0) { inlinedAliasArr += ch; changes += ch; }
        }
        return changes;
    }

    static AbstractInsnNode nextAfterLine(AbstractInsnNode n) {
        n = n.getNext();
        while (n != null && n instanceof LineNumberNode) n = n.getNext();
        return n;
    }
    static Integer intConst(AbstractInsnNode n) {
        if (n == null) return null;
        int op=n.getOpcode();
        if (op>=Opcodes.ICONST_M1 && op<=Opcodes.ICONST_5) return op - Opcodes.ICONST_0;
        if (op==Opcodes.BIPUSH || op==Opcodes.SIPUSH) return ((IntInsnNode)n).operand;
        if (n instanceof LdcInsnNode && ((LdcInsnNode)n).cst instanceof Integer) return (Integer)((LdcInsnNode)n).cst;
        return null;
    }
    static boolean foldDirectArray(MethodNode m, FieldInsnNode get, String[] arr) {
        if (arr == null) return false;
        AbstractInsnNode n1 = nextAfterLine(get);
        if (n1 == null || n1 instanceof LabelNode || n1 instanceof FrameNode) return false;
        Integer idx = intConst(n1);
        if (idx == null) return false;
        AbstractInsnNode n2 = nextAfterLine(n1);
        if (n2 == null || n2 instanceof LabelNode || n2 instanceof FrameNode || n2.getOpcode()!=Opcodes.AALOAD) return false;
        if (idx < 0 || idx >= arr.length) return false;
        String v=arr[idx];
        m.instructions.set(get, v==null ? new InsnNode(Opcodes.ACONST_NULL) : new LdcInsnNode(v));
        m.instructions.remove(n1);
        m.instructions.remove(n2);
        return true;
    }

    static int foldAliases(MethodNode m, String owner, Map<String,String[]> arrVals) {
        int changes=0;
        // find alias assignments: GETSTATIC owner.arrFIELD followed by ASTORE var
        for (AbstractInsnNode insn = m.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (!(insn instanceof FieldInsnNode)) continue;
            FieldInsnNode fi=(FieldInsnNode)insn;
            if (fi.getOpcode()!=Opcodes.GETSTATIC || !fi.owner.equals(owner) || !fi.desc.equals("[Ljava/lang/String;")) continue;
            String[] arr = arrVals.get(fi.name);
            if (arr == null) continue;
            AbstractInsnNode n1 = nextAfterLine(fi);
            if (!(n1 instanceof VarInsnNode) || n1.getOpcode()!=Opcodes.ASTORE) continue;
            // ensure no label between fi and n1
            boolean bad=false; for (AbstractInsnNode p=fi.getNext(); p!=n1; p=p.getNext()) if (!(p instanceof LineNumberNode)) { bad=true; break; }
            if (bad) continue;
            int var=((VarInsnNode)n1).var;
            // count all stores to this var; must be exactly 1, and no loads before the store
            int stores=0; boolean loadBefore=false; int pos=0, storeIdx=-1, cur=0;
            for (AbstractInsnNode p=m.instructions.getFirst(); p!=null; p=p.getNext()) {
                if (p instanceof VarInsnNode) {
                    VarInsnNode v=(VarInsnNode)p; int op=v.getOpcode();
                    if (v.var==var) {
                        if (op>=Opcodes.ISTORE && op<=Opcodes.ASTORE) { stores++; storeIdx=cur; }
                        else if (op>=Opcodes.ILOAD && op<=Opcodes.ALOAD) {
                            if (storeIdx<0) loadBefore=true;
                        }
                    }
                } else if (p instanceof IincInsnNode && ((IincInsnNode)p).var==var) stores++;
                cur++;
            }
            if (stores!=1 || loadBefore) continue;
            // find ALOAD var after the store and fold ALOAD + int + AALOAD
            boolean pastStore=false;
            for (AbstractInsnNode p=m.instructions.getFirst(); p!=null; ) {
                AbstractInsnNode next=p.getNext();
                if (p==n1) { pastStore=true; p=next; continue; }
                if (!pastStore) { p=next; continue; }
                if (p instanceof VarInsnNode && p.getOpcode()==Opcodes.ALOAD && ((VarInsnNode)p).var==var) {
                    AbstractInsnNode q1=nextAfterLine(p);
                    if (q1!=null && !(q1 instanceof LabelNode) && !(q1 instanceof FrameNode)) {
                        Integer idx=intConst(q1);
                        if (idx!=null) {
                            AbstractInsnNode q2=nextAfterLine(q1);
                            if (q2!=null && !(q2 instanceof LabelNode) && !(q2 instanceof FrameNode) && q2.getOpcode()==Opcodes.AALOAD) {
                                if (idx>=0 && idx<arr.length) {
                                    String v=arr[idx];
                                    m.instructions.set(p, v==null ? new InsnNode(Opcodes.ACONST_NULL) : new LdcInsnNode(v));
                                    m.instructions.remove(q1);
                                    m.instructions.remove(q2);
                                    changes++; p=next; continue;
                                }
                            }
                        }
                    }
                }
                p=next;
            }
        }
        return changes;
    }

    static void loadValues(File f) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8));
        String line;
        while ((line = br.readLine()) != null) {
            if (line.isEmpty()) continue;
            String[] p = line.split("\t", -1);
            if (p[0].equals("CLASS")) {
                String name=p[1].replace('.','/');
                ClassInfo ci=infos.computeIfAbsent(name, k->new ClassInfo());
                if (p.length>2 && p[2].equals("OK")) ci.ok=true;
            } else if (p[0].equals("OTHER")) {
                String name=p[1].replace('.','/');
                ClassInfo ci=infos.computeIfAbsent(name, k->new ClassInfo());
                if (p.length>4 && p[4].equals("NONNULL")) ci.nonNullOther=true;
            } else if (p[0].equals("FIELD")) {
                String name=p[1].replace('.','/');
                ClassInfo ci=infos.computeIfAbsent(name, k->new ClassInfo());
                String fname=p[2], desc=p[3], enc=p[4];
                ci.known.add(fname);
                ci.vals.put(fname, decode(desc, enc));
            }
        }
        br.close();
    }

    static Object decode(String d, String enc) {
        if (enc.equals("N")) return null;
        char kind = enc.charAt(0);
        String body = enc.length()>2 ? enc.substring(2) : "";
        if (d.equals("Ljava/lang/String;")) return new String(Base64.getDecoder().decode(body), StandardCharsets.UTF_8);
        if (d.equals("Z")) return Boolean.valueOf(body.equals("true") || body.equals("1"));
        if (d.equals("B")) return Byte.valueOf((byte)Integer.parseInt(body));
        if (d.equals("C")) return Character.valueOf((char)Integer.parseInt(body));
        if (d.equals("S")) return Short.valueOf(Short.parseShort(body));
        if (d.equals("I")) return Integer.valueOf(Integer.parseInt(body));
        if (d.equals("J")) return Long.valueOf(Long.parseLong(body));
        if (d.equals("F")) return Integer.valueOf(Integer.parseInt(body)); // raw bits stored in Integer
        if (d.equals("D")) return Long.valueOf(Long.parseLong(body)); // raw bits stored in Long
        if (d.startsWith("[")) {
            String[] toks = body.isEmpty() ? new String[0] : body.split(",", -1);
            char t=d.charAt(1);
            if (d.equals("[Ljava/lang/String;")) {
                String[] a=new String[toks.length];
                for(int i=0;i<toks.length;i++) a[i]=toks[i].equals("~")?null:new String(Base64.getDecoder().decode(toks[i]), StandardCharsets.UTF_8);
                return a;
            }
            if (d.equals("[Ljava/lang/Integer;")) { Integer[] a=new Integer[toks.length]; for(int i=0;i<toks.length;i++) a[i]=toks[i].equals("~")?null:Integer.valueOf(Integer.parseInt(toks[i])); return a; }
            if (d.equals("[Ljava/lang/Long;")) { Long[] a=new Long[toks.length]; for(int i=0;i<toks.length;i++) a[i]=toks[i].equals("~")?null:Long.valueOf(Long.parseLong(toks[i])); return a; }
            if (d.equals("[Ljava/lang/Boolean;")) { Boolean[] a=new Boolean[toks.length]; for(int i=0;i<toks.length;i++) a[i]=toks[i].equals("~")?null:Boolean.valueOf(toks[i].equals("1")); return a; }
            if (t=='Z') { boolean[] a=new boolean[toks.length]; for(int i=0;i<toks.length;i++) a[i]=toks[i].equals("1"); return a; }
            if (t=='B') { byte[] a=new byte[toks.length]; for(int i=0;i<toks.length;i++) a[i]=Byte.parseByte(toks[i]); return a; }
            if (t=='C') { char[] a=new char[toks.length]; for(int i=0;i<toks.length;i++) a[i]=(char)Integer.parseInt(toks[i]); return a; }
            if (t=='S') { short[] a=new short[toks.length]; for(int i=0;i<toks.length;i++) a[i]=Short.parseShort(toks[i]); return a; }
            if (t=='I') { int[] a=new int[toks.length]; for(int i=0;i<toks.length;i++) a[i]=Integer.parseInt(toks[i]); return a; }
            if (t=='J') { long[] a=new long[toks.length]; for(int i=0;i<toks.length;i++) a[i]=Long.parseLong(toks[i]); return a; }
            if (t=='F') { float[] a=new float[toks.length]; for(int i=0;i<toks.length;i++) a[i]=Float.intBitsToFloat(Integer.parseInt(toks[i])); return a; }
            if (t=='D') { double[] a=new double[toks.length]; for(int i=0;i<toks.length;i++) a[i]=Double.longBitsToDouble(Long.parseLong(toks[i])); return a; }
        }
        return null;
    }

    static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream baos=new ByteArrayOutputStream();
        byte[] buf=new byte[65536]; int n;
        while((n=in.read(buf))!=-1) baos.write(buf,0,n);
        in.close();
        return baos.toByteArray();
    }
    static long crc(byte[] b) { CRC32 c=new CRC32(); c.update(b); return c.getValue(); }
}