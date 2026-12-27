import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * FullDeobf7 — Finishes the last ZKM bytecode/string leftovers in Client.deobf6.jar:
 *  1. Fold the remaining 10 `LDC key; LSTORE k; LDC val; ICONST_M1; GOTO L_xor; L_put: LSTORE v; ...;
 *     L_xor: DUP_X2; POP; LLOAD k; LXOR; DUP2_X1; POP2; POP; GOTO L_put` trampolines!
 *  2. Emulate & inline UF.<clinit>'s single remaining ZKM XOR-tableSwitch string (`UF.a`),
 *     then remove UF.<clinit> (and dead UF.a if only read? Wait: keep UF.a constant field initialized cleanly!).
 *  3. Check & fold any `DUP_X2; POP; ...` left that is pure stack shuffling? No, those op18/op186/op93 are
 *     javac/StringConcatFactory/ZKM makeConcatWithConstants (`StringConcatFactory` puts args cleanly!).
 *  4. Also inline `o2.a(Map, String)`? Already done! Clean any dead `LABEL`? No, safe.
 *  5. Run CFG cleanup + write Client.deobf7.jar with verifyFallback=0.
 */
public class FullDeobf7 {
    static Map<String, ClassNode> classes = new LinkedHashMap<>();
    static ClassLoader frameLoader;
    static int lstoreXorFolded = 0, ufStringsFolded = 0, deadGoto = 0, redundantJump = 0, deadBlocks = 0, verifyFallback = 0;

    static class SafeClassWriter extends ClassWriter {
        SafeClassWriter(int flags) { super(flags); }
        @Override protected String getCommonSuperClass(String t1, String t2) {
            if (t1.equals(t2)) return t1;
            if (t1.equals("java/lang/Object") || t2.equals("java/lang/Object")) return "java/lang/Object";
            try {
                Class<?> c1 = Class.forName(t1.replace('/', '.'), false, frameLoader);
                Class<?> c2 = Class.forName(t2.replace('/', '.'), false, frameLoader);
                if (c1.isAssignableFrom(c2)) return t1;
                if (c2.isAssignableFrom(c1)) return t2;
                if (c1.isInterface() || c2.isInterface()) return "java/lang/Object";
                do { c1 = c1.getSuperclass(); } while (c1 != null && !c1.isAssignableFrom(c2));
                return c1 == null ? "java/lang/Object" : c1.getName().replace('.', '/');
            } catch (Throwable t) {
                return "java/lang/Object";
            }
        }
    }

    public static void main(String[] args) throws Exception {
        File inJar = new File(args[0]);
        File outJar = new File(args[1]);
        File reportFile = args.length > 2 ? new File(args[2]) : null;
        frameLoader = new java.net.URLClassLoader(new java.net.URL[]{inJar.toURI().toURL()}, ClassLoader.getPlatformClassLoader());

        Map<String, byte[]> origBytes = new LinkedHashMap<>();
        List<ZipEntry> order = new ArrayList<>();
        Map<String, byte[]> res = new LinkedHashMap<>();
        try (ZipFile zf = new ZipFile(inJar)) {
            var en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                order.add(e);
                byte[] b = zf.getInputStream(e).readAllBytes();
                if (e.getName().endsWith(".class") && !e.getName().startsWith("META-INF/")) {
                    ClassNode cn = new ClassNode();
                    new ClassReader(b).accept(cn, 0);
                    classes.put(cn.name, cn);
                    origBytes.put(e.getName(), b);
                } else {
                    res.put(e.getName(), b);
                }
            }
        }

        // Pass 1: Fold remaining LSTORE-form long-XOR trampolines
        for (ClassNode cn : classes.values()) {
            MethodNode cl = getMethod(cn, "<clinit>", "()V");
            if (cl == null) continue;
            foldLstoreXorTrampolines(cn, cl);
        }

        // Pass 2: Emulate UF.<clinit> XOR string
        foldUfClinit();

        // Pass 3: CFG cleanup
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) cleanupCFG(m);
        }

        int modified = 0;
        try (ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(outJar)))) {
            for (ZipEntry e : order) {
                String name = e.getName();
                byte[] data;
                if (name.endsWith(".class") && !name.startsWith("META-INF/")) {
                    String internal = name.substring(0, name.length() - 6);
                    data = writeSafe(classes.get(internal), origBytes.get(name));
                    if (!Arrays.equals(data, origBytes.get(name))) modified++;
                } else {
                    data = res.get(name);
                }
                ZipEntry ne = new ZipEntry(name);
                if (e.getTime() != -1) ne.setTime(e.getTime());
                zos.putNextEntry(ne);
                zos.write(data);
                zos.closeEntry();
            }
        }

        String rep = String.format(
            "FullDeobf7 report%ninput=%s%noutput=%s%nclasses=%d modified=%d%n" +
            "lstoreXorFolded=%d ufStringsFolded=%d%n" +
            "redundantJump=%d deadGoto=%d deadBlocks=%d%nverifyFallback=%d%n",
            inJar.getName(), outJar.getName(), classes.size(), modified,
            lstoreXorFolded, ufStringsFolded, redundantJump, deadGoto, deadBlocks, verifyFallback
        );
        System.out.print(rep);
        if (reportFile != null) Files.writeString(reportFile.toPath(), rep, StandardCharsets.UTF_8);
    }

    static void foldLstoreXorTrampolines(ClassNode cn, MethodNode cl) {
        AbstractInsnNode[] arr = cl.instructions.toArray();
        int[] rm = realIndices(arr);
        for (int r = 0; r + 14 < rm.length; r++) {
            if (!(arr[rm[r]] instanceof LdcInsnNode lk) || !(lk.cst instanceof Long key)) continue;
            if (!(arr[rm[r+1]] instanceof VarInsnNode vk) || vk.getOpcode() != Opcodes.LSTORE) continue;
            if (!(arr[rm[r+2]] instanceof LdcInsnNode lv) || !(lv.cst instanceof Long val)) continue;
            if (arr[rm[r+3]].getOpcode() != Opcodes.ICONST_M1) continue;
            if (!(arr[rm[r+4]] instanceof JumpInsnNode jToXor) || jToXor.getOpcode() != Opcodes.GOTO) continue;

            // Find trampoline: jToXor.label -> DUP_X2, POP, LLOAD vk.var, LXOR, DUP2_X1, POP2, POP, GOTO jToPut
            int tx = indexOf(arr, nextReal(jToXor.label));
            if (tx < 0) continue;
            int[] tSeq = new int[8];
            int cur = tx;
            boolean ok = true;
            for (int k = 0; k < 8; k++) {
                if (cur < 0) { ok = false; break; }
                tSeq[k] = cur;
                cur = nextRealIdx(arr, cur + 1);
            }
            if (!ok) continue;
            if (arr[tSeq[0]].getOpcode() != Opcodes.DUP_X2
                || arr[tSeq[1]].getOpcode() != Opcodes.POP
                || !(arr[tSeq[2]] instanceof VarInsnNode vl) || vl.getOpcode() != Opcodes.LLOAD || vl.var != vk.var
                || arr[tSeq[3]].getOpcode() != Opcodes.LXOR
                || arr[tSeq[4]].getOpcode() != Opcodes.DUP2_X1
                || arr[tSeq[5]].getOpcode() != Opcodes.POP2
                || arr[tSeq[6]].getOpcode() != Opcodes.POP
                || !(arr[tSeq[7]] instanceof JumpInsnNode jToPut) || jToPut.getOpcode() != Opcodes.GOTO) continue;

            // Verify jToPut.label starts at rm[r+5] (immediately after GOTO jToXor)
            int pStart = rm[r+5];
            if (indexOf(arr, nextReal(jToPut.label)) != pStart) continue;

            // Verify no external jump enters [tSeq[0]..tSeq[7]] and vk.var is never read outside
            Set<Integer> removeSet = new HashSet<>();
            for (int k = rm[r]; k <= rm[r+4]; k++) if (!(arr[k] instanceof LabelNode)) removeSet.add(k);
            for (int k = tSeq[0]; k <= tSeq[7]; k++) if (!(arr[k] instanceof LabelNode)) removeSet.add(k);
            Set<LabelNode> trampLabels = new HashSet<>();
            for (int k = tSeq[0]; k <= tSeq[7]; k++) if (arr[k] instanceof LabelNode lb) trampLabels.add(lb);
            // Also include label right before tSeq[0] if it's jToXor.label
            trampLabels.add(jToXor.label);

            boolean bad = false;
            for (int k = 0; k < arr.length; k++) {
                if (removeSet.contains(k)) continue;
                if (arr[k] instanceof VarInsnNode vx && vx.var == vk.var && vx.getOpcode() == Opcodes.LLOAD) {
                    bad = true; break;
                }
                for (LabelNode lb : jumpTargetsOf(arr[k])) {
                    if (trampLabels.contains(lb)) { bad = true; break; }
                }
                if (bad) break;
            }
            if (bad) { System.out.println("  [LSTORE SKIP] " + cn.name); continue; }

            long folded = val ^ key;
            // Replace rm[r]..rm[r+4] with LDC folded; wait: also check `rm[r+5]` is `LSTORE v`.
            // Simply insert `LDC folded` right before `arr[pStart]`, remove rm[r..r+4] and tSeq[0..7]!
            // Wait: if code between pStart and tSeq[0] ends with `GOTO L_afterTramp`, that GOTO stays valid
            // and cleanupCFG removes dead goto if it falls through!
            cl.instructions.insertBefore(arr[pStart], new LdcInsnNode(folded));
            for (int k : removeSet) cl.instructions.remove(arr[k]);
            lstoreXorFolded++;
            System.out.println("  [LSTORE FOLD] " + cn.name + " -> " + folded + " (0x" + Long.toHexString(folded) + ")");
            break; // one per clinit (all 10 have 1)
        }
    }

    static void foldUfClinit() {
        ClassNode uf = classes.get("UF");
        if (uf == null) return;
        MethodNode cl = getMethod(uf, "<clinit>", "()V");
        if (cl == null) return;
        try {
            ClassNode stub = new ClassNode();
            stub.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC, "UFStub", null, "java/lang/Object", null);
            stub.fields.add(new FieldNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "a", "Ljava/lang/String;", null, null));
            MethodNode m = new MethodNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "init", "()V", null, null);
            cl.accept(m);
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                if (n instanceof FieldInsnNode fi && fi.owner.equals("UF")) fi.owner = "UFStub";
            }
            stub.methods.add(m);
            ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
            stub.accept(cw);
            Class<?> cls = new ClassLoader(FullDeobf7.class.getClassLoader()) {
                Class<?> def(byte[] b) { return defineClass("UFStub", b, 0, b.length); }
            }.def(cw.toByteArray());
            cls.getMethod("init").invoke(null);
            String val = (String) cls.getField("a").get(null);
            System.out.println("  [UF FOLD] UF.a = \"" + val + "\"");

            // Replace UF.<clinit> with clean `LDC val; PUTSTATIC UF.a; RETURN`
            cl.instructions.clear();
            cl.tryCatchBlocks.clear();
            cl.localVariables = null;
            cl.instructions.add(new LdcInsnNode(val));
            cl.instructions.add(new FieldInsnNode(Opcodes.PUTSTATIC, "UF", "a", "Ljava/lang/String;"));
            cl.instructions.add(new InsnNode(Opcodes.RETURN));
            ufStringsFolded++;
        } catch (Throwable t) {
            System.out.println("  [UF ERR] " + t);
        }
    }

    static void cleanupCFG(MethodNode m) {
        if (m.instructions.size() == 0) return;
        boolean changed = true;
        int iter = 0;
        while (changed && iter++ < 6) {
            changed = false;
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                AbstractInsnNode next = n.getNext();
                if (n.getOpcode() == Opcodes.GOTO) {
                    LabelNode tgt = ((JumpInsnNode) n).label;
                    AbstractInsnNode cur = n.getNext();
                    boolean falls = false;
                    while (cur != null && cur.getOpcode() < 0) {
                        if (cur == tgt) { falls = true; break; }
                        cur = cur.getNext();
                    }
                    if (falls) { m.instructions.remove(n); deadGoto++; changed = true; }
                }
                n = next;
            }
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                if (n instanceof JumpInsnNode j) {
                    LabelNode cur = j.label;
                    Set<LabelNode> seen = new HashSet<>();
                    while (seen.add(cur)) {
                        AbstractInsnNode nr = nextReal(cur);
                        if (nr != null && nr.getOpcode() == Opcodes.GOTO) cur = ((JumpInsnNode) nr).label;
                        else break;
                    }
                    if (cur != j.label) { j.label = cur; redundantJump++; changed = true; }
                }
            }
            Set<AbstractInsnNode> reach = new HashSet<>();
            Deque<AbstractInsnNode> q = new ArrayDeque<>();
            AbstractInsnNode first = m.instructions.getFirst();
            if (first != null) { reach.add(first); q.add(first); }
            for (TryCatchBlockNode tcb : m.tryCatchBlocks) if (reach.add(tcb.handler)) q.add(tcb.handler);
            while (!q.isEmpty()) {
                AbstractInsnNode x = q.poll();
                for (AbstractInsnNode s : successors(x)) if (s != null && reach.add(s)) q.add(s);
            }
            Set<LabelNode> tcbLabels = new HashSet<>();
            for (TryCatchBlockNode tcb : m.tryCatchBlocks) { tcbLabels.add(tcb.start); tcbLabels.add(tcb.end); tcbLabels.add(tcb.handler); }
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                AbstractInsnNode next = n.getNext();
                if (!reach.contains(n) && !(n instanceof LabelNode && tcbLabels.contains(n))) {
                    if (n.getOpcode() >= 0) deadBlocks++;
                    m.instructions.remove(n);
                    changed = true;
                }
                n = next;
            }
        }
    }

    static List<AbstractInsnNode> successors(AbstractInsnNode n) {
        List<AbstractInsnNode> out = new ArrayList<>();
        int op = n.getOpcode();
        if (op < 0) { if (n.getNext() != null) out.add(n.getNext()); return out; }
        if (n instanceof JumpInsnNode j) {
            out.add(j.label);
            if (op != Opcodes.GOTO && n.getNext() != null) out.add(n.getNext());
        } else if (n instanceof TableSwitchInsnNode ts) {
            out.add(ts.dflt); out.addAll(ts.labels);
        } else if (n instanceof LookupSwitchInsnNode ls) {
            out.add(ls.dflt); out.addAll(ls.labels);
        } else if (!isEnd(op) && n.getNext() != null) out.add(n.getNext());
        return out;
    }
    static boolean isEnd(int op) {
        return op >= Opcodes.IRETURN && op <= Opcodes.RETURN || op == Opcodes.ATHROW || op == Opcodes.RET;
    }
    static List<LabelNode> jumpTargetsOf(AbstractInsnNode n) {
        if (n instanceof JumpInsnNode j) return List.of(j.label);
        if (n instanceof TableSwitchInsnNode ts) { List<LabelNode> l = new ArrayList<>(ts.labels); l.add(ts.dflt); return l; }
        if (n instanceof LookupSwitchInsnNode ls) { List<LabelNode> l = new ArrayList<>(ls.labels); l.add(ls.dflt); return l; }
        return List.of();
    }
    static byte[] writeSafe(ClassNode cn, byte[] orig) {
        try {
            ClassWriter cw = new SafeClassWriter(ClassWriter.COMPUTE_FRAMES);
            cn.accept(cw);
            return cw.toByteArray();
        } catch (Throwable t) {
            try {
                ClassWriter cw = new SafeClassWriter(ClassWriter.COMPUTE_MAXS);
                cn.accept(cw);
                return cw.toByteArray();
            } catch (Throwable t2) {
                verifyFallback++;
                return orig;
            }
        }
    }
    static MethodNode getMethod(ClassNode cn, String n, String d) {
        for (MethodNode m : cn.methods) if (m.name.equals(n) && m.desc.equals(d)) return m;
        return null;
    }
    static int[] realIndices(AbstractInsnNode[] arr) {
        int c = 0; for (AbstractInsnNode n : arr) if (n.getOpcode() >= 0) c++;
        int[] out = new int[c]; int p = 0;
        for (int i = 0; i < arr.length; i++) if (arr[i].getOpcode() >= 0) out[p++] = i;
        return out;
    }
    static int nextRealIdx(AbstractInsnNode[] arr, int from) {
        for (int i = from; i < arr.length; i++) if (arr[i].getOpcode() >= 0) return i;
        return -1;
    }
    static AbstractInsnNode nextReal(AbstractInsnNode n) {
        while (n != null && n.getOpcode() < 0) n = n.getNext();
        return n;
    }
    static int indexOf(AbstractInsnNode[] arr, AbstractInsnNode target) {
        if (target == null) return -1;
        for (int i = 0; i < arr.length; i++) if (arr[i] == target) return i;
        return -1;
    }
}