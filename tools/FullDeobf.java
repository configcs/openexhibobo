import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

public class FullDeobf {
    static Map<String, ClassNode> classes = new LinkedHashMap<>();
    static ClassLoader frameLoader;

    // Stats
    static int strDecClasses = 0, strDecPure = 0, strDecSliced = 0, strDecFailed = 0, strDecSkippedPrefix = 0;
    static int strDecodedArrays = 0, strInlinedDirect = 0, strInlinedAlias = 0, strArraysCleared = 0;
    static int numDecClasses = 0, numParsed = 0, numFolded = 0, numFailed = 0, numClinitFolded = 0;
    static int numArraysCleared = 0, numDecodedViaEmu = 0;
    static int sneakyTcbRemoved = 0, sneakyTcbKeptOverlap = 0, sneakyTcbKeptMulti = 0, sneakyHelpersRemoved = 0;
    static int deadHandlersRemoved = 0, deadBlocksRemoved = 0;
    static int opaqueSentinelFields = 0, opaqueBranchesFolded = 0, opaqueSetterRemoved = 0, opaqueGetterCallsRemoved = 0;
    static int deadGotoRemoved = 0, redundantJumpFolded = 0, constIfFolded = 0;
    static int verifyFallback = 0;

    static final Object SENTINEL_STR_ARRAY = new Object();
    static final Object SENTINEL_NULL = new Object();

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
        File libsJar = args.length > 2 ? new File(args[2]) : null;
        File reportFile = args.length > 3 ? new File(args[3]) : null;

        java.net.URL[] urls = libsJar != null
            ? new java.net.URL[]{inJar.toURI().toURL(), libsJar.toURI().toURL()}
            : new java.net.URL[]{inJar.toURI().toURL()};
        frameLoader = new java.net.URLClassLoader(urls, ClassLoader.getPlatformClassLoader());

        Map<String, byte[]> origClassBytes = new LinkedHashMap<>();
        List<ZipEntry> entryOrder = new ArrayList<>();
        Map<String, byte[]> resources = new LinkedHashMap<>();
        try (ZipFile zf = new ZipFile(inJar)) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                entryOrder.add(e);
                byte[] data = readAll(zf.getInputStream(e));
                if (e.getName().endsWith(".class") && !e.getName().startsWith("META-INF/")) {
                    ClassNode cn = new ClassNode();
                    new ClassReader(data).accept(cn, 0);
                    classes.put(cn.name, cn);
                    origClassBytes.put(e.getName(), data);
                } else {
                    resources.put(e.getName(), data);
                }
            }
        }
        System.out.println("Loaded " + classes.size() + " classes from " + inJar.getName());

        // Pass 1: Pure static string decryption for ALL remaining dec1+dec2 classes (528 classes)
        //   - Locate the exact ZKM string-array block even when preceded by `if (sentinel == null) set(dummy);`
        //   - Emulate the string-array block (including its shared switch subroutine!) symbolically
        //   - Replace ONLY the string-array instructions in-place with clean `new String[]{...}; putstatic a;`
        //     (or drop the array completely if all uses are inlined!)
        //   - Inline all constant reads across all methods
        passStringDecrypt();
        System.out.printf("[Pass 1: StringDecrypt] decClasses=%d decodedArrays=%d pure=%d replaced=%d skippedPrefix=%d failed=%d | inlined direct=%d alias=%d arraysCleared=%d%n",
            strDecClasses, strDecodedArrays, strDecPure, strDecSliced, strDecSkippedPrefix, strDecFailed,
            strInlinedDirect, strInlinedAlias, strArraysCleared);

        // Pass 2: Pure static numeric decryption for ALL (IJ)I and (IJ)J ZKM decoders (406 classes)
        //   - Parse both (IJ)I (with LSTORE/LCONST/LDCS/XOR/MASK variants) and (IJ)J
        //   - Extract long[] key arrays from both plain LASTORE AND ZKM's encrypted ISO-8859-1 byte-loop blocks!
        //   - Fold all constant (int, long) calls across all methods AND replace encrypted long[] init block
        passNumberDecrypt();
        System.out.printf("[Pass 2: NumberDecrypt] numClasses=%d parsed=%d folded=%d viaEmu=%d failed=%d clinitCleaned=%d numArraysCleared=%d%n",
            numDecClasses, numParsed, numFolded, numDecodedViaEmu, numFailed, numClinitFolded, numArraysCleared);

        // Pass 3: Safe sneakyThrow try-catch unwrapping
        passSneakyThrow();
        System.out.printf("[Pass 3: SneakyThrow] removedTcb=%d keptOverlap=%d keptMulti=%d deadHandlers=%d helpersRemoved=%d%n",
            sneakyTcbRemoved, sneakyTcbKeptOverlap, sneakyTcbKeptMulti, deadHandlersRemoved, sneakyHelpersRemoved);

        // Pass 4: ZKM opaque-predicate sentinel field elimination (run AFTER string/num decrypt so guards in clinit are clear!)
        passOpaquePredicates();
        System.out.printf("[Pass 4: OpaquePredicates] sentinelFields=%d branchesFolded=%d getterCallsRemoved=%d setterCallsRemoved=%d%n",
            opaqueSentinelFields, opaqueBranchesFolded, opaqueGetterCallsRemoved, opaqueSetterRemoved);

        // Pass 5: Dead block, redundant jump, constant branch, and unused GOTO cleanup
        passCleanupCFG();
        System.out.printf("[Pass 5: CFG Cleanup] constIfFolded=%d redundantJump=%d deadGoto=%d deadBlocks=%d%n",
            constIfFolded, redundantJumpFolded, deadGotoRemoved, deadBlocksRemoved);

        // Write output jar with per-class verification fallback
        Set<String> modified = new HashSet<>();
        int wrote = 0;
        try (ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(outJar)))) {
            for (ZipEntry e : entryOrder) {
                String name = e.getName();
                byte[] data;
                if (name.endsWith(".class") && !name.startsWith("META-INF/")) {
                    String internal = name.substring(0, name.length() - 6);
                    ClassNode cn = classes.get(internal);
                    data = writeClassSafe(cn, origClassBytes.get(name));
                    if (!Arrays.equals(data, origClassBytes.get(name))) modified.add(internal);
                    wrote++;
                } else {
                    data = resources.get(name);
                }
                ZipEntry ne = new ZipEntry(name);
                if (e.getTime() != -1) ne.setTime(e.getTime());
                ne.setMethod(e.getMethod() == ZipEntry.STORED ? ZipEntry.STORED : ZipEntry.DEFLATED);
                if (ne.getMethod() == ZipEntry.STORED) {
                    ne.setSize(data.length);
                    ne.setCompressedSize(data.length);
                    ne.setCrc(crc(data));
                }
                zos.putNextEntry(ne);
                zos.write(data);
                zos.closeEntry();
            }
        }
        System.out.printf("Wrote %d classes (%d modified, %d verifyFallback) to %s%n",
            wrote, modified.size(), verifyFallback, outJar.getPath());

        if (reportFile != null) {
            StringBuilder sb = new StringBuilder();
            sb.append("FullDeobf report\n");
            sb.append("input=").append(inJar.getPath()).append("\n");
            sb.append("output=").append(outJar.getPath()).append("\n");
            sb.append("classes=").append(wrote).append(" modified=").append(modified.size()).append("\n");
            sb.append("strDecClasses=").append(strDecClasses).append(" decodedArrays=").append(strDecodedArrays)
              .append(" pure=").append(strDecPure).append(" replaced=").append(strDecSliced)
              .append(" skippedPrefix=").append(strDecSkippedPrefix).append(" failed=").append(strDecFailed)
              .append(" inlinedDirect=").append(strInlinedDirect).append(" inlinedAlias=").append(strInlinedAlias)
              .append(" arraysCleared=").append(strArraysCleared).append("\n");
            sb.append("numDecClasses=").append(numDecClasses).append(" parsed=").append(numParsed)
              .append(" folded=").append(numFolded).append(" viaEmu=").append(numDecodedViaEmu)
              .append(" failed=").append(numFailed).append(" clinitCleaned=").append(numClinitFolded)
              .append(" numArraysCleared=").append(numArraysCleared).append("\n");
            sb.append("sneakyTcbRemoved=").append(sneakyTcbRemoved).append(" keptOverlap=").append(sneakyTcbKeptOverlap)
              .append(" keptMulti=").append(sneakyTcbKeptMulti).append(" deadHandlers=").append(deadHandlersRemoved)
              .append(" helpersRemoved=").append(sneakyHelpersRemoved).append("\n");
            sb.append("opaqueSentinelFields=").append(opaqueSentinelFields).append(" branchesFolded=").append(opaqueBranchesFolded)
              .append(" getterCallsRemoved=").append(opaqueGetterCallsRemoved).append(" setterCallsRemoved=").append(opaqueSetterRemoved).append("\n");
            sb.append("constIfFolded=").append(constIfFolded).append(" redundantJump=").append(redundantJumpFolded)
              .append(" deadGoto=").append(deadGotoRemoved).append(" deadBlocks=").append(deadBlocksRemoved).append("\n");
            sb.append("verifyFallback=").append(verifyFallback).append("\n");
            Files.writeString(reportFile.toPath(), sb.toString(), StandardCharsets.UTF_8);
        }
    }

    // ==================== PASS 1: PURE STATIC STRING DECRYPTION ====================
    static void passStringDecrypt() {
        for (ClassNode cn : classes.values()) {
            MethodNode dec1 = null, dec2 = null, clinit = null;
            for (MethodNode m : cn.methods) {
                if ((m.access & Opcodes.ACC_STATIC) != 0 && m.desc.equals("(I[C)Ljava/lang/String;")) dec1 = m;
                if ((m.access & Opcodes.ACC_STATIC) != 0 && m.desc.equals("(Ljava/lang/String;)[C")) dec2 = m;
                if (m.name.equals("<clinit>")) clinit = m;
            }
            if (dec1 == null || dec2 == null || clinit == null) continue;
            strDecClasses++;

            Integer d2Xor = extractD2Xor(dec2);
            int[] d1Table = extractD1Table(dec1);
            if (d2Xor == null || d1Table == null) {
                strDecFailed++;
                continue;
            }

            // Locate start of the ZKM string-array block: `pushInt N; ANEWARRAY java/lang/String; ASTORE vArr;`
            // (Skip any preceding code like `if (get() == null) set(dummy);` or plain static field inits!)
            AbstractInsnNode blockStart = findStringBlockStart(clinit);
            if (blockStart == null) {
                strDecSkippedPrefix++;
                continue;
            }

            StringDecResult res = emulateStringBlock(cn, clinit, blockStart, dec1, dec2, d2Xor, d1Table);
            if (res == null || res.arrField == null || res.strings == null) {
                strDecFailed++;
                continue;
            }
            strDecodedArrays++;

            // Now find the TRUE end of the string-array block (including its switch subroutine right after PUTSTATIC!)
            // Pattern:
            //   blockStart: pushInt N; ANEWARRAY String; ASTORE vArr; ...
            //   PUTSTATIC cn.arr:[Ljava/lang/String;
            //   GOTO L_after_sub
            //   L_sub: DUP_X2; POP; INVOKESTATIC dec2; INVOKESTATIC dec1; SWAP; TABLESWITCH ...
            //   L_after_sub: <next init code or RETURN>
            AbstractInsnNode blockEndExclusive = findStringSubroutineEnd(res.putStaticInsn, cn, dec1, dec2);
            if (blockEndExclusive == null) {
                strDecFailed++;
                continue;
            }

            // Verify clean replacement boundaries:
            //  - Every jump/switch/TCB strictly inside [blockStart, blockEndExclusive) stays inside
            //  - Nothing outside [blockStart, blockEndExclusive) jumps INTO (blockStart, blockEndExclusive)
            //    (Jumping TO blockStart itself is fine — we put our new init at blockStart!)
            if (!rangeReplaceSafe(clinit, blockStart, blockEndExclusive)) {
                strDecFailed++;
                continue;
            }

            // Check if any local variable read after blockEndExclusive (before write) was written inside [blockStart, blockEndExclusive)
            Set<Integer> tailRead = findLocalsReadBeforeWrite(blockEndExclusive, clinit.tryCatchBlocks);
            InsnList replacement = new InsnList();
            emitStringArrayInit(replacement, cn.name, res.arrField, res.strings);
            boolean allRestorable = true;
            for (int v : tailRead) {
                if (!res.writtenLocals.contains(v)) continue;
                if (!res.finalLocals.containsKey(v)) { allRestorable = false; break; }
                Object val = res.finalLocals.get(v);
                if (val == SENTINEL_STR_ARRAY) {
                    replacement.add(new FieldInsnNode(Opcodes.GETSTATIC, cn.name, res.arrField, "[Ljava/lang/String;"));
                    replacement.add(new VarInsnNode(Opcodes.ASTORE, v));
                } else if (val instanceof Integer) {
                    pushInt(replacement, (Integer) val);
                    replacement.add(new VarInsnNode(Opcodes.ISTORE, v));
                } else if (val instanceof Long) {
                    replacement.add(new LdcInsnNode(val));
                    replacement.add(new VarInsnNode(Opcodes.LSTORE, v));
                } else if (val instanceof String) {
                    replacement.add(new LdcInsnNode(val));
                    replacement.add(new VarInsnNode(Opcodes.ASTORE, v));
                } else if (val == SENTINEL_NULL) {
                    replacement.add(new InsnNode(Opcodes.ACONST_NULL));
                    replacement.add(new VarInsnNode(Opcodes.ASTORE, v));
                } else {
                    allRestorable = false;
                    break;
                }
            }
            if (!allRestorable) {
                strDecFailed++;
                continue;
            }

            // Replace [blockStart, blockEndExclusive) with replacement!
            replaceRange(clinit, blockStart, blockEndExclusive, replacement);
            if (isOnlyReturn(clinit.instructions.getFirst()) || isOnlyArrayInitAndReturn(clinit, cn.name, res.arrField)) strDecPure++;
            else strDecSliced++;

            // Inline all constant reads of res.arrField across ALL methods (excluding <clinit>)
            inlineStringArrayReads(cn, res.arrField, res.strings);

            // If arrField is no longer referenced outside <clinit>, remove its init and field!
            if (!isFieldReferencedOutsideClinit(cn, res.arrField, "[Ljava/lang/String;")) {
                removeArrayInitFromClinit(clinit, cn.name, res.arrField);
                cn.fields.removeIf(f -> f.name.equals(res.arrField) && f.desc.equals("[Ljava/lang/String;"));
                strArraysCleared++;
            }
            if (!isMethodReferenced(cn, dec1.name, dec1.desc)) cn.methods.remove(dec1);
            if (!isMethodReferenced(cn, dec2.name, dec2.desc)) cn.methods.remove(dec2);
        }
    }

    static AbstractInsnNode findStringBlockStart(MethodNode clinit) {
        // Scan for `pushInt N; ANEWARRAY java/lang/String; ASTORE v` followed within 15 insns by `LDC String; DUP; ASTORE; INVOKEVIRTUAL length()I`
        for (AbstractInsnNode n = clinit.instructions.getFirst(); n != null; n = n.getNext()) {
            Integer len = intConst(n);
            if (len == null || len <= 0 || len > 10000) continue;
            AbstractInsnNode p1 = nextReal(n.getNext());
            if (!(p1 instanceof TypeInsnNode && p1.getOpcode() == Opcodes.ANEWARRAY && ((TypeInsnNode) p1).desc.equals("java/lang/String"))) continue;
            AbstractInsnNode p2 = nextReal(p1.getNext());
            if (!(p2 instanceof VarInsnNode && p2.getOpcode() == Opcodes.ASTORE)) continue;
            // Confirm within next 15 real insns there's an LDC String + length()I (Wait: can also be just after `if (sentinel == null) set()`? No, ZKM puts string blob right after `anewarray`)
            boolean hasStrLen = false;
            AbstractInsnNode cur = nextReal(p2.getNext());
            for (int k = 0; k < 20 && cur != null; k++, cur = nextReal(cur.getNext())) {
                if (cur instanceof MethodInsnNode && ((MethodInsnNode) cur).owner.equals("java/lang/String") && ((MethodInsnNode) cur).name.equals("length")) {
                    hasStrLen = true; break;
                }
            }
            if (hasStrLen) return n;
        }
        return null;
    }

    static AbstractInsnNode findStringSubroutineEnd(AbstractInsnNode putStaticInsn, ClassNode cn, MethodNode dec1, MethodNode dec2) {
        AbstractInsnNode afterPut = nextReal(putStaticInsn.getNext());
        if (afterPut == null) return null;
        if (afterPut.getOpcode() != Opcodes.GOTO) {
            // Maybe subroutine was placed earlier or isn't right after PUTSTATIC
            return afterPut;
        }
        LabelNode afterSub = ((JumpInsnNode) afterPut).label;
        AbstractInsnNode subStart = nextReal(afterPut.getNext());
        // Verify the block between subStart and afterSub really is the ZKM dec2/dec1/TABLESWITCH stub!
        // Pattern: DUP_X2, POP, INVOKESTATIC dec2, INVOKESTATIC dec1, SWAP, TABLESWITCH
        boolean sawD1 = false, sawD2 = false, sawSw = false;
        AbstractInsnNode cur = subStart;
        int count = 0;
        while (cur != null && cur != afterSub && count++ < 30) {
            if (cur instanceof MethodInsnNode) {
                MethodInsnNode mi = (MethodInsnNode) cur;
                if (mi.owner.equals(cn.name) && mi.name.equals(dec1.name) && mi.desc.equals(dec1.desc)) sawD1 = true;
                if (mi.owner.equals(cn.name) && mi.name.equals(dec2.name) && mi.desc.equals(dec2.desc)) sawD2 = true;
            } else if (cur instanceof TableSwitchInsnNode || cur instanceof LookupSwitchInsnNode) {
                sawSw = true;
            }
            cur = cur.getNext();
        }
        if (cur == afterSub && sawD1 && sawD2 && sawSw) {
            return afterSub;
        }
        // Fallback: if GOTO goes backwards or somewhere else, just return afterPut?
        // No — check if rangeReplaceSafe rejects it!
        return afterPut;
    }

    static boolean rangeReplaceSafe(MethodNode m, AbstractInsnNode start, AbstractInsnNode endExcl) {
        Set<AbstractInsnNode> inside = new HashSet<>();
        for (AbstractInsnNode n = start; n != null && n != endExcl; n = n.getNext()) inside.add(n);
        if (inside.isEmpty()) return false;
        // 1. Nothing inside (excluding start itself) may be jumped to from outside
        // 2. Nothing inside may jump outside (except maybe to endExcl!)
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
            boolean in = inside.contains(n);
            List<LabelNode> tgts = jumpTargetsOf(n);
            for (LabelNode l : tgts) {
                boolean lIn = inside.contains(l);
                if (!in && lIn && l != start) {
                    // Wait: what if `l` is a LabelNode sitting right inside? Only reject if l != start
                    // (Wait: if `start` is an insn, a label immediately before start is NOT inside!)
                    return false;
                }
                if (in && !lIn && nextReal(l) != nextReal(endExcl)) return false;
            }
        }
        for (TryCatchBlockNode t : m.tryCatchBlocks) {
            boolean s = inside.contains(t.start), e = inside.contains(t.end), h = inside.contains(t.handler);
            if (s || h) return false; // don't cut through TCBs
            // Allow t.end == label right after endExcl (not inside)
            if (e && t.end != start) return false;
        }
        return true;
    }

    static void replaceRange(MethodNode m, AbstractInsnNode start, AbstractInsnNode endExcl, InsnList replacement) {
        m.instructions.insertBefore(start, replacement);
        AbstractInsnNode cur = start;
        while (cur != null && cur != endExcl) {
            AbstractInsnNode nxt = cur.getNext();
            m.instructions.remove(cur);
            cur = nxt;
        }
    }

    static class StringDecResult {
        String arrField;
        String[] strings;
        AbstractInsnNode putStaticInsn;
        Set<Integer> writtenLocals = new HashSet<>();
        Map<Integer, Object> finalLocals = new HashMap<>();
    }

    static StringDecResult emulateStringBlock(ClassNode cn, MethodNode clinit, AbstractInsnNode start, MethodNode dec1, MethodNode dec2, int d2Xor, int[] d1Table) {
        Deque<Object> stack = new ArrayDeque<>();
        Map<Integer, Object> locals = new HashMap<>();
        Set<Integer> written = new HashSet<>();
        AbstractInsnNode pc = start;
        String[] resultArr = null;
        int steps = 0;
        final int MAX_STEPS = 400000;
        while (pc != null && steps++ < MAX_STEPS) {
            if (pc instanceof LabelNode || pc instanceof LineNumberNode || pc instanceof FrameNode) {
                pc = pc.getNext(); continue;
            }
            int op = pc.getOpcode();
            switch (op) {
                case Opcodes.NOP: pc = pc.getNext(); continue;
                case Opcodes.ACONST_NULL: stack.push(SENTINEL_NULL); pc = pc.getNext(); continue;
                case Opcodes.ICONST_M1: case Opcodes.ICONST_0: case Opcodes.ICONST_1:
                case Opcodes.ICONST_2: case Opcodes.ICONST_3: case Opcodes.ICONST_4: case Opcodes.ICONST_5:
                    stack.push(op - Opcodes.ICONST_0); pc = pc.getNext(); continue;
                case Opcodes.BIPUSH: case Opcodes.SIPUSH:
                    stack.push(((IntInsnNode) pc).operand); pc = pc.getNext(); continue;
                case Opcodes.LDC: {
                    Object cst = ((LdcInsnNode) pc).cst;
                    if (cst instanceof String || cst instanceof Integer || cst instanceof Long) {
                        stack.push(cst); pc = pc.getNext(); continue;
                    }
                    return null;
                }
                case Opcodes.ILOAD: case Opcodes.ALOAD: {
                    int v = ((VarInsnNode) pc).var;
                    if (!locals.containsKey(v)) return null;
                    stack.push(locals.get(v)); pc = pc.getNext(); continue;
                }
                case Opcodes.ISTORE: case Opcodes.ASTORE: {
                    int v = ((VarInsnNode) pc).var;
                    locals.put(v, stack.pop()); written.add(v); pc = pc.getNext(); continue;
                }
                case Opcodes.IINC: {
                    IincInsnNode ii = (IincInsnNode) pc;
                    Integer cur = (Integer) locals.get(ii.var);
                    if (cur == null) return null;
                    locals.put(ii.var, cur + ii.incr); written.add(ii.var); pc = pc.getNext(); continue;
                }
                case Opcodes.IADD: { int b=(Integer)stack.pop(), a=(Integer)stack.pop(); stack.push(a+b); pc=pc.getNext(); continue; }
                case Opcodes.ISUB: { int b=(Integer)stack.pop(), a=(Integer)stack.pop(); stack.push(a-b); pc=pc.getNext(); continue; }
                case Opcodes.DUP: stack.push(stack.peek()); pc = pc.getNext(); continue;
                case Opcodes.DUP_X1: { Object v1=stack.pop(),v2=stack.pop(); stack.push(v1); stack.push(v2); stack.push(v1); pc=pc.getNext(); continue; }
                case Opcodes.DUP_X2: { Object v1=stack.pop(),v2=stack.pop(),v3=stack.pop(); stack.push(v1); stack.push(v3); stack.push(v2); stack.push(v1); pc=pc.getNext(); continue; }
                case Opcodes.DUP2: { Object v1=stack.pop(),v2=stack.pop(); stack.push(v2); stack.push(v1); stack.push(v2); stack.push(v1); pc=pc.getNext(); continue; }
                case Opcodes.DUP2_X1: { Object v1=stack.pop(),v2=stack.pop(),v3=stack.pop(); stack.push(v2); stack.push(v1); stack.push(v3); stack.push(v2); stack.push(v1); pc=pc.getNext(); continue; }
                case Opcodes.POP: stack.pop(); pc = pc.getNext(); continue;
                case Opcodes.POP2: stack.pop(); stack.pop(); pc = pc.getNext(); continue;
                case Opcodes.SWAP: { Object v1=stack.pop(),v2=stack.pop(); stack.push(v1); stack.push(v2); pc=pc.getNext(); continue; }
                case Opcodes.ANEWARRAY: {
                    TypeInsnNode ti = (TypeInsnNode) pc;
                    if (!ti.desc.equals("java/lang/String")) return null;
                    resultArr = new String[(Integer) stack.pop()];
                    stack.push(resultArr); pc = pc.getNext(); continue;
                }
                case Opcodes.AASTORE: {
                    String val = (String) stack.pop(); int idx = (Integer) stack.pop(); String[] arr = (String[]) stack.pop();
                    if (idx < 0 || idx >= arr.length) return null;
                    arr[idx] = val; pc = pc.getNext(); continue;
                }
                case Opcodes.INVOKEVIRTUAL: {
                    MethodInsnNode mi = (MethodInsnNode) pc;
                    if (mi.owner.equals("java/lang/String") && mi.name.equals("length") && mi.desc.equals("()I")) {
                        stack.push(((String)stack.pop()).length()); pc=pc.getNext(); continue;
                    } else if (mi.owner.equals("java/lang/String") && mi.name.equals("substring") && mi.desc.equals("(II)Ljava/lang/String;")) {
                        int end=(Integer)stack.pop(), s=(Integer)stack.pop();
                        stack.push(((String)stack.pop()).substring(s, end)); pc=pc.getNext(); continue;
                    } else if (mi.owner.equals("java/lang/String") && mi.name.equals("charAt") && mi.desc.equals("(I)C")) {
                        int i=(Integer)stack.pop();
                        stack.push((int)((String)stack.pop()).charAt(i)); pc=pc.getNext(); continue;
                    }
                    return null;
                }
                case Opcodes.INVOKESTATIC: {
                    MethodInsnNode mi = (MethodInsnNode) pc;
                    if (mi.owner.equals(cn.name) && mi.name.equals(dec2.name) && mi.desc.equals(dec2.desc)) {
                        stack.push(runD2((String)stack.pop(), d2Xor)); pc=pc.getNext(); continue;
                    } else if (mi.owner.equals(cn.name) && mi.name.equals(dec1.name) && mi.desc.equals(dec1.desc)) {
                        char[] c=(char[])stack.pop(); int k=(Integer)stack.pop();
                        stack.push(runD1(k, c, d1Table)); pc=pc.getNext(); continue;
                    }
                    return null;
                }
                case Opcodes.IF_ICMPLT: { int b=(Integer)stack.pop(),a=(Integer)stack.pop(); pc=(a<b)?((JumpInsnNode)pc).label:pc.getNext(); continue; }
                case Opcodes.IF_ICMPGE: { int b=(Integer)stack.pop(),a=(Integer)stack.pop(); pc=(a>=b)?((JumpInsnNode)pc).label:pc.getNext(); continue; }
                case Opcodes.IF_ICMPEQ: { int b=(Integer)stack.pop(),a=(Integer)stack.pop(); pc=(a==b)?((JumpInsnNode)pc).label:pc.getNext(); continue; }
                case Opcodes.IF_ICMPNE: { int b=(Integer)stack.pop(),a=(Integer)stack.pop(); pc=(a!=b)?((JumpInsnNode)pc).label:pc.getNext(); continue; }
                case Opcodes.GOTO: pc = ((JumpInsnNode) pc).label; continue;
                case Opcodes.TABLESWITCH: {
                    TableSwitchInsnNode ts = (TableSwitchInsnNode) pc;
                    int idx = (Integer) stack.pop();
                    pc = (idx >= ts.min && idx <= ts.max) ? ts.labels.get(idx - ts.min) : ts.dflt;
                    continue;
                }
                case Opcodes.LOOKUPSWITCH: {
                    LookupSwitchInsnNode ls = (LookupSwitchInsnNode) pc;
                    int key = (Integer) stack.pop(); int pos = ls.keys.indexOf(key);
                    pc = pos >= 0 ? ls.labels.get(pos) : ls.dflt; continue;
                }
                case Opcodes.PUTSTATIC: {
                    FieldInsnNode fi = (FieldInsnNode) pc;
                    Object val = stack.pop();
                    if (fi.owner.equals(cn.name) && fi.desc.equals("[Ljava/lang/String;") && val == resultArr && stack.isEmpty()) {
                        for (String s : resultArr) if (s == null) return null;
                        StringDecResult r = new StringDecResult();
                        r.arrField = fi.name;
                        r.strings = resultArr;
                        r.putStaticInsn = pc;
                        r.writtenLocals.addAll(written);
                        for (Map.Entry<Integer, Object> e : locals.entrySet()) {
                            Object v = e.getValue();
                            if (v == resultArr) r.finalLocals.put(e.getKey(), SENTINEL_STR_ARRAY);
                            else if (v == SENTINEL_NULL || v instanceof Integer || v instanceof Long || v instanceof String)
                                r.finalLocals.put(e.getKey(), v);
                        }
                        return r;
                    }
                    return null;
                }
                default:
                    return null;
            }
        }
        return null;
    }

    static Integer extractD2Xor(MethodNode dec2) {
        List<AbstractInsnNode> r = real(dec2);
        for (int i = 0; i < r.size() - 2; i++) {
            if (r.get(i).getOpcode() == Opcodes.CALOAD) {
                Integer k = intConst(r.get(i + 1));
                if (k != null && r.get(i + 2).getOpcode() == Opcodes.IXOR) return k;
            }
        }
        return null;
    }

    static int[] extractD1Table(MethodNode dec1) {
        List<AbstractInsnNode> r = real(dec1);
        TableSwitchInsnNode tsw = null;
        for (AbstractInsnNode n : r) if (n instanceof TableSwitchInsnNode) { tsw = (TableSwitchInsnNode) n; break; }
        if (tsw == null || tsw.min != 0 || tsw.labels.size() < 2) return null;
        int n = tsw.labels.size() + 1;
        int[] keys = new int[n];
        for (int i = 0; i < tsw.labels.size(); i++) {
            Integer v = followConstInt(tsw.labels.get(i));
            if (v == null) return null;
            keys[i] = v;
        }
        Integer dv = followConstInt(tsw.dflt);
        if (dv == null) return null;
        keys[n - 1] = dv;
        return keys;
    }

    static Integer followConstInt(LabelNode lbl) {
        AbstractInsnNode n = nextReal(lbl);
        if (n == null) return null;
        if (n.getOpcode() == Opcodes.GOTO) n = nextReal(((JumpInsnNode) n).label);
        return intConst(n);
    }

    static char[] runD2(String s, int xorKey) {
        char[] c = s.toCharArray();
        if (c.length < 2) c[0] = (char) (c[0] ^ xorKey);
        return c;
    }

    static String runD1(int key, char[] c, int[] tbl) {
        int mod = tbl.length;
        for (int i = 0; i < c.length; i++) {
            int rem = i % mod;
            int k = rem < mod - 1 ? tbl[rem] : tbl[mod - 1];
            c[i] = (char) (c[i] ^ key ^ k);
        }
        return new String(c).intern();
    }

    static void emitStringArrayInit(InsnList il, String owner, String field, String[] vals) {
        pushInt(il, vals.length);
        il.add(new TypeInsnNode(Opcodes.ANEWARRAY, "java/lang/String"));
        for (int i = 0; i < vals.length; i++) {
            il.add(new InsnNode(Opcodes.DUP));
            pushInt(il, i);
            il.add(new LdcInsnNode(vals[i]));
            il.add(new InsnNode(Opcodes.AASTORE));
        }
        il.add(new FieldInsnNode(Opcodes.PUTSTATIC, owner, field, "[Ljava/lang/String;"));
    }

    static boolean isOnlyReturn(AbstractInsnNode start) {
        AbstractInsnNode n = nextReal(start);
        return n != null && n.getOpcode() == Opcodes.RETURN && nextReal(n.getNext()) == null;
    }

    static boolean isOnlyArrayInitAndReturn(MethodNode clinit, String owner, String arrField) {
        List<AbstractInsnNode> r = real(clinit);
        if (r.isEmpty()) return true;
        AbstractInsnNode last = r.get(r.size() - 1);
        if (last.getOpcode() != Opcodes.RETURN) return false;
        for (int i = 0; i < r.size() - 1; i++) {
            AbstractInsnNode n = r.get(i);
            if (n instanceof FieldInsnNode) {
                FieldInsnNode fi = (FieldInsnNode) n;
                if (!(fi.getOpcode() == Opcodes.PUTSTATIC && fi.owner.equals(owner) && fi.name.equals(arrField))) return false;
            } else if (n instanceof MethodInsnNode) return false;
        }
        return true;
    }

    static Set<Integer> findLocalsReadBeforeWrite(AbstractInsnNode tailStart, List<TryCatchBlockNode> tcbs) {
        Set<Integer> result = new HashSet<>();
        Set<AbstractInsnNode> tailNodes = new HashSet<>();
        List<AbstractInsnNode> list = new ArrayList<>();
        for (AbstractInsnNode n = tailStart; n != null; n = n.getNext()) {
            tailNodes.add(n); list.add(n);
        }
        if (list.isEmpty()) return result;
        Set<Integer> allRead = new HashSet<>();
        for (AbstractInsnNode n : list) {
            if (isLoad(n.getOpcode())) allRead.add(((VarInsnNode) n).var);
            else if (n instanceof IincInsnNode) allRead.add(((IincInsnNode) n).var);
        }
        if (allRead.isEmpty()) return result;
        Map<AbstractInsnNode, Set<Integer>> maybeUninit = new IdentityHashMap<>();
        for (AbstractInsnNode n : list) maybeUninit.put(n, new HashSet<>());
        maybeUninit.get(list.get(0)).addAll(allRead);
        Deque<AbstractInsnNode> wl = new ArrayDeque<>();
        wl.add(list.get(0));
        while (!wl.isEmpty()) {
            AbstractInsnNode cur = wl.poll();
            Set<Integer> in = new HashSet<>(maybeUninit.get(cur));
            if (isLoad(cur.getOpcode())) {
                int v = ((VarInsnNode) cur).var;
                if (in.contains(v)) result.add(v);
            } else if (cur instanceof IincInsnNode) {
                int v = ((IincInsnNode) cur).var;
                if (in.contains(v)) result.add(v);
            } else if (isStore(cur.getOpcode())) {
                in.remove(((VarInsnNode) cur).var);
            }
            for (AbstractInsnNode succ : successors(cur)) {
                if (succ == null || !tailNodes.contains(succ)) continue;
                if (maybeUninit.get(succ).addAll(in)) wl.add(succ);
            }
            // Conservative: also seed TCB handlers inside tail with `in` if cur is inside range
            for (TryCatchBlockNode t : tcbs) {
                if (tailNodes.contains(t.handler) && maybeUninit.get(t.handler).addAll(in)) {
                    // Only if cur isn't the handler itself
                    wl.add(t.handler);
                }
            }
        }
        return result;
    }

    static void inlineStringArrayReads(ClassNode cn, String arrField, String[] strings) {
        for (MethodNode m : cn.methods) {
            if (m.name.equals("<clinit>")) continue;
            Set<LabelNode> targets = collectTargets(m);
            // 1. Direct GETSTATIC + pushInt + AALOAD
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                AbstractInsnNode nxt = n.getNext();
                if (n.getOpcode() == Opcodes.GETSTATIC) {
                    FieldInsnNode fi = (FieldInsnNode) n;
                    if (fi.owner.equals(cn.name) && fi.name.equals(arrField) && fi.desc.equals("[Ljava/lang/String;")) {
                        AbstractInsnNode p1 = nextReal(n.getNext());
                        AbstractInsnNode p2 = p1 != null ? nextReal(p1.getNext()) : null;
                        Integer idx = intConst(p1);
                        if (idx != null && idx >= 0 && idx < strings.length && p2 != null && p2.getOpcode() == Opcodes.AALOAD
                                && !hasLabelBetween(n, p2, targets)) {
                            nxt = p2.getNext();
                            m.instructions.set(n, new LdcInsnNode(strings[idx]));
                            m.instructions.remove(p1);
                            m.instructions.remove(p2);
                            strInlinedDirect++;
                            n = nxt; continue;
                        }
                    }
                }
                n = nxt;
            }
            // 2. Local alias GETSTATIC arrField; ASTORE v ... ALOAD v; pushInt; AALOAD
            Map<Integer, Boolean> aliasSafe = new HashMap<>();
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                if (n.getOpcode() == Opcodes.GETSTATIC) {
                    FieldInsnNode fi = (FieldInsnNode) n;
                    if (fi.owner.equals(cn.name) && fi.name.equals(arrField) && fi.desc.equals("[Ljava/lang/String;")) {
                        AbstractInsnNode nxt = nextReal(n.getNext());
                        if (nxt != null && nxt.getOpcode() == Opcodes.ASTORE) {
                            aliasSafe.putIfAbsent(((VarInsnNode) nxt).var, true);
                        }
                    }
                }
            }
            if (!aliasSafe.isEmpty()) {
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n instanceof VarInsnNode) {
                        VarInsnNode vi = (VarInsnNode) n;
                        if (!aliasSafe.containsKey(vi.var)) continue;
                        if (vi.getOpcode() == Opcodes.ASTORE) {
                            AbstractInsnNode pr = prevReal(vi.getPrevious());
                            if (!(pr instanceof FieldInsnNode && pr.getOpcode() == Opcodes.GETSTATIC
                                    && ((FieldInsnNode) pr).owner.equals(cn.name)
                                    && ((FieldInsnNode) pr).name.equals(arrField)
                                    && ((FieldInsnNode) pr).desc.equals("[Ljava/lang/String;"))) {
                                aliasSafe.put(vi.var, false);
                            }
                        } else if (vi.getOpcode() == Opcodes.ALOAD) {
                            AbstractInsnNode p1 = nextReal(vi.getNext());
                            AbstractInsnNode p2 = p1 != null ? nextReal(p1.getNext()) : null;
                            Integer idx = intConst(p1);
                            if (!(idx != null && idx >= 0 && idx < strings.length && p2 != null && p2.getOpcode() == Opcodes.AALOAD)) {
                                aliasSafe.put(vi.var, false);
                            }
                        } else {
                            aliasSafe.put(vi.var, false);
                        }
                    }
                }
                Set<Integer> good = new HashSet<>();
                for (Map.Entry<Integer, Boolean> e : aliasSafe.entrySet()) if (e.getValue()) good.add(e.getKey());
                if (!good.isEmpty()) {
                    for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                        AbstractInsnNode nxt = n.getNext();
                        if (n.getOpcode() == Opcodes.ALOAD && good.contains(((VarInsnNode) n).var)) {
                            AbstractInsnNode p1 = nextReal(n.getNext());
                            AbstractInsnNode p2 = p1 != null ? nextReal(p1.getNext()) : null;
                            Integer idx = intConst(p1);
                            if (idx != null && idx >= 0 && idx < strings.length && p2 != null && p2.getOpcode() == Opcodes.AALOAD
                                    && !hasLabelBetween(n, p2, targets)) {
                                nxt = p2.getNext();
                                m.instructions.set(n, new LdcInsnNode(strings[idx]));
                                m.instructions.remove(p1);
                                m.instructions.remove(p2);
                                strInlinedAlias++;
                                n = nxt; continue;
                            }
                        }
                        n = nxt;
                    }
                    Set<Integer> stillLoaded = new HashSet<>();
                    for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                        if (n.getOpcode() == Opcodes.ALOAD && good.contains(((VarInsnNode) n).var)) stillLoaded.add(((VarInsnNode) n).var);
                    }
                    for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                        AbstractInsnNode nxt = n.getNext();
                        if (n.getOpcode() == Opcodes.GETSTATIC) {
                            FieldInsnNode fi = (FieldInsnNode) n;
                            if (fi.owner.equals(cn.name) && fi.name.equals(arrField) && fi.desc.equals("[Ljava/lang/String;")) {
                                AbstractInsnNode p1 = nextReal(n.getNext());
                                if (p1 != null && p1.getOpcode() == Opcodes.ASTORE && good.contains(((VarInsnNode) p1).var)
                                        && !stillLoaded.contains(((VarInsnNode) p1).var)
                                        && !hasLabelBetween(n, p1, targets)) {
                                    nxt = p1.getNext();
                                    m.instructions.remove(n);
                                    m.instructions.remove(p1);
                                    n = nxt; continue;
                                }
                            }
                        }
                        n = nxt;
                    }
                }
            }
        }
    }

    static void removeArrayInitFromClinit(MethodNode clinit, String owner, String arrField) {
        List<AbstractInsnNode> r = real(clinit);
        Set<LabelNode> targets = collectTargets(clinit);
        for (int i = 0; i < r.size(); i++) {
            AbstractInsnNode n = r.get(i);
            if (n instanceof FieldInsnNode && n.getOpcode() == Opcodes.PUTSTATIC) {
                FieldInsnNode fi = (FieldInsnNode) n;
                if (fi.owner.equals(owner) && fi.name.equals(arrField) && fi.desc.equals("[Ljava/lang/String;")) {
                    int j = i - 1;
                    while (j >= 0 && !(r.get(j) instanceof TypeInsnNode && r.get(j).getOpcode() == Opcodes.ANEWARRAY)) j--;
                    if (j >= 1 && intConst(r.get(j - 1)) != null && !hasLabelBetween(r.get(j - 1), n, targets)) {
                        AbstractInsnNode cur = r.get(j - 1);
                        while (cur != null) {
                            AbstractInsnNode nxt = cur.getNext();
                            clinit.instructions.remove(cur);
                            if (cur == n) break;
                            cur = nxt;
                        }
                        return;
                    }
                }
            }
        }
    }

    // ==================== PASS 2: PURE STATIC NUMBER DECRYPTION ====================
    static class NumDecoder {
        MethodNode m;
        boolean isLong;
        String keyField;
        String cacheField;
        int xorKey;
        int mask;
        boolean intMaskOnLong; // true when (i ^ (int)(l & mask) ^ xorKey), false when (i ^ (int)l ^ xorKey) & mask
        long[] keys;
    }

    static void passNumberDecrypt() {
        for (ClassNode cn : classes.values()) {
            List<NumDecoder> decs = new ArrayList<>();
            for (MethodNode m : cn.methods) {
                if ((m.access & Opcodes.ACC_STATIC) == 0) continue;
                if (m.desc.equals("(IJ)I") || m.desc.equals("(IJ)J")) {
                    NumDecoder nd = parseNumDecoder(cn, m);
                    if (nd != null) decs.add(nd);
                }
            }
            if (decs.isEmpty()) continue;
            numDecClasses++;
            numParsed += decs.size();

            MethodNode clinit = cn.methods.stream().filter(m -> m.name.equals("<clinit>")).findFirst().orElse(null);
            if (clinit == null) { numFailed += decs.size(); continue; }

            // 1. Plain `LASTORE` long[] arrays
            Map<String, long[]> longArrays = extractPlainLongArrays(cn, clinit);
            // 2. ZKM encrypted ISO-8859-1 byte-loop long[] arrays!
            Map<String, EmuLongResult> emuLongs = extractEncryptedLongArrays(cn, clinit);
            for (Map.Entry<String, EmuLongResult> e : emuLongs.entrySet()) {
                longArrays.putIfAbsent(e.getKey(), e.getValue().vals);
                numDecodedViaEmu++;
            }

            List<NumDecoder> ready = new ArrayList<>();
            for (NumDecoder nd : decs) {
                nd.keys = longArrays.get(nd.keyField);
                if (nd.keys != null) ready.add(nd);
                else numFailed++;
            }
            if (ready.isEmpty()) continue;

            // Replace constant calls across ALL methods
            for (MethodNode m : cn.methods) {
                Set<LabelNode> targets = collectTargets(m);
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                    AbstractInsnNode nxt = n.getNext();
                    if (n.getOpcode() == Opcodes.INVOKESTATIC) {
                        MethodInsnNode mi = (MethodInsnNode) n;
                        if (mi.owner.equals(cn.name)) {
                            NumDecoder match = null;
                            for (NumDecoder nd : ready) {
                                if (nd.m.name.equals(mi.name) && nd.m.desc.equals(mi.desc)) { match = nd; break; }
                            }
                            if (match != null) {
                                AbstractInsnNode p1 = prevReal(n.getPrevious());
                                AbstractInsnNode p2 = p1 != null ? prevReal(p1.getPrevious()) : null;
                                Integer iArg = intConst(p2);
                                Long lArg = longConst(p1);
                                if (iArg != null && lArg != null && !hasLabelBetween(p2, n, targets)) {
                                    int slot = match.intMaskOnLong
                                        ? (iArg ^ (int) (lArg & match.mask) ^ match.xorKey)
                                        : ((iArg ^ (int) lArg.longValue() ^ match.xorKey) & match.mask);
                                    if (slot >= 0 && slot < match.keys.length) {
                                        if (match.isLong) {
                                            long val = match.keys[slot] ^ lArg;
                                            m.instructions.set(n, new LdcInsnNode(val));
                                        } else {
                                            int val = (int) (match.keys[slot] ^ lArg);
                                            m.instructions.set(n, makeIntInsn(val));
                                        }
                                        m.instructions.remove(p2);
                                        m.instructions.remove(p1);
                                        numFolded++;
                                        if (m == clinit) numClinitFolded++;
                                    }
                                }
                            }
                        }
                    }
                    n = nxt;
                }
            }

            // Clean up unused decoders, key arrays, and cache arrays!
            for (NumDecoder nd : ready) {
                if (!isMethodReferenced(cn, nd.m.name, nd.m.desc)) {
                    cn.methods.remove(nd.m);
                    String cDesc = nd.isLong ? "[Ljava/lang/Long;" : "[Ljava/lang/Integer;";
                    if (isOnlyWrittenInClinit(cn, nd.keyField, "[J") && isOnlyWrittenInClinit(cn, nd.cacheField, cDesc)) {
                        EmuLongResult elr = emuLongs.get(nd.keyField);
                        boolean removedKey = false;
                        if (elr != null && elr.endExcl != null && rangeReplaceSafe(clinit, elr.start, elr.endExcl)) {
                            Set<Integer> tr = findLocalsReadBeforeWrite(elr.endExcl, clinit.tryCatchBlocks);
                            boolean ok = true;
                            for (int v : tr) if (elr.writtenLocals.contains(v)) { ok = false; break; }
                            if (ok) {
                                replaceRange(clinit, elr.start, elr.endExcl, new InsnList());
                                cn.fields.removeIf(f -> f.name.equals(nd.keyField) && f.desc.equals("[J"));
                                numArraysCleared++;
                                removedKey = true;
                            }
                        }
                        if (!removedKey && removeStaticArrayInitInClinit(clinit, cn.name, nd.keyField, "[J")) {
                            cn.fields.removeIf(f -> f.name.equals(nd.keyField) && f.desc.equals("[J"));
                            numArraysCleared++;
                        }
                        if (removeStaticArrayInitInClinit(clinit, cn.name, nd.cacheField, cDesc)) {
                            cn.fields.removeIf(f -> f.name.equals(nd.cacheField) && f.desc.equals(cDesc));
                            numArraysCleared++;
                        }
                    }
                }
            }
        }
    }

    static NumDecoder parseNumDecoder(ClassNode cn, MethodNode m) {
        List<AbstractInsnNode> r = real(m);
        NumDecoder nd = new NumDecoder();
        nd.m = m;
        nd.isLong = m.desc.equals("(IJ)J");
        // Both (IJ)I (len 28) and (IJ)J (len 27) use mask=32767 (either LDC 32767L or SIPUSH 32767)
        if (!nd.isLong && r.size() == 28
                && r.get(0).getOpcode() == Opcodes.ILOAD && ((VarInsnNode) r.get(0)).var == 0
                && r.get(1).getOpcode() == Opcodes.LLOAD && ((VarInsnNode) r.get(1)).var == 1
                && r.get(2) instanceof LdcInsnNode && ((LdcInsnNode) r.get(2)).cst instanceof Long
                && r.get(3).getOpcode() == Opcodes.LAND && r.get(4).getOpcode() == Opcodes.L2I
                && r.get(5).getOpcode() == Opcodes.IXOR && intConst(r.get(6)) != null
                && r.get(7).getOpcode() == Opcodes.IXOR && r.get(8).getOpcode() == Opcodes.ISTORE
                && r.get(9).getOpcode() == Opcodes.GETSTATIC && r.get(15).getOpcode() == Opcodes.GETSTATIC
                && r.get(18).getOpcode() == Opcodes.LXOR && r.get(19).getOpcode() == Opcodes.L2I
                && r.get(27).getOpcode() == Opcodes.IRETURN) {
            nd.mask = (int) ((Long) ((LdcInsnNode) r.get(2)).cst).longValue();
            nd.xorKey = intConst(r.get(6));
            nd.intMaskOnLong = true;
            nd.cacheField = ((FieldInsnNode) r.get(9)).name;
            nd.keyField = ((FieldInsnNode) r.get(15)).name;
            return nd;
        }
        // Variant seen in GT.a(IJ)I: LLOAD 1; LDC 32767L (or int); ... wait: in QuickDump:
        //   0: op=21 v0 (ILOAD 0)
        //   1: op=22 v1 (LLOAD 1)
        //   2: op=18 32767 (LDC Integer! NOT Long! Wait no — QuickDump prints cst as "32767" for Long too, wait why did parseNumDecoder reject it?!)
        //   OH! op=18 LDC 32767L is Long, op=127 LAND, op=136 L2I, op=130 IXOR, op=17 8169 (SIPUSH), op=130 IXOR, op=54 v3 (ISTORE),
        //   op=178 GETSTATIC GT.c, op=21 ILOAD 3, op=50 AALOAD, op=199 IFNONNULL,
        //   op=178 GETSTATIC GT.c, op=21 ILOAD 3, op=178 GETSTATIC GT.b, op=21 ILOAD 3, op=47 LALOAD,
        //   op=22 LLOAD 1, op=131 LXOR, op=136 L2I, op=184 Integer.valueOf, op=83 AASTORE,
        //   -> r.get(15) is ILOAD 3, r.get(14) is GETSTATIC GT.b, r.get(18) is LLOAD 1, r.get(19) is LXOR, r.get(20) is L2I!
        if (!nd.isLong && r.size() == 28
                && r.get(0).getOpcode() == Opcodes.ILOAD && r.get(1).getOpcode() == Opcodes.LLOAD
                && longConst(r.get(2)) != null && r.get(3).getOpcode() == Opcodes.LAND && r.get(4).getOpcode() == Opcodes.L2I
                && r.get(5).getOpcode() == Opcodes.IXOR && intConst(r.get(6)) != null
                && r.get(7).getOpcode() == Opcodes.IXOR && r.get(8).getOpcode() == Opcodes.ISTORE
                && r.get(9).getOpcode() == Opcodes.GETSTATIC && r.get(14).getOpcode() == Opcodes.GETSTATIC
                && r.get(19).getOpcode() == Opcodes.LXOR && r.get(20).getOpcode() == Opcodes.L2I
                && r.get(27).getOpcode() == Opcodes.IRETURN) {
            nd.mask = (int) longConst(r.get(2)).longValue();
            nd.xorKey = intConst(r.get(6));
            nd.intMaskOnLong = true;
            nd.cacheField = ((FieldInsnNode) r.get(9)).name;
            nd.keyField = ((FieldInsnNode) r.get(14)).name;
            return nd;
        }
        if (nd.isLong && r.size() == 27
                && r.get(0).getOpcode() == Opcodes.ILOAD && r.get(1).getOpcode() == Opcodes.LLOAD
                && r.get(2).getOpcode() == Opcodes.L2I && r.get(3).getOpcode() == Opcodes.IXOR
                && intConst(r.get(4)) != null && r.get(5).getOpcode() == Opcodes.IXOR
                && intConst(r.get(6)) != null && r.get(7).getOpcode() == Opcodes.IAND
                && r.get(8).getOpcode() == Opcodes.ISTORE
                && r.get(9).getOpcode() == Opcodes.GETSTATIC && r.get(15).getOpcode() == Opcodes.GETSTATIC
                && r.get(19).getOpcode() == Opcodes.LXOR && r.get(26).getOpcode() == Opcodes.LRETURN) {
            nd.xorKey = intConst(r.get(4));
            nd.mask = intConst(r.get(6));
            nd.intMaskOnLong = false;
            nd.cacheField = ((FieldInsnNode) r.get(9)).name;
            nd.keyField = ((FieldInsnNode) r.get(15)).name;
            return nd;
        }
        return null;
    }

    static Map<String, long[]> extractPlainLongArrays(ClassNode cn, MethodNode clinit) {
        Map<String, long[]> out = new HashMap<>();
        List<AbstractInsnNode> r = real(clinit);
        for (int i = 0; i < r.size(); i++) {
            Integer len = intConst(r.get(i));
            if (len == null || i + 1 >= r.size() || len < 0 || len > 10000) continue;
            if (r.get(i + 1).getOpcode() != Opcodes.NEWARRAY || ((IntInsnNode) r.get(i + 1)).operand != Opcodes.T_LONG) continue;
            long[] arr = new long[len];
            boolean[] set = new boolean[len];
            int j = i + 2;
            boolean ok = true;
            while (j < r.size() && r.get(j).getOpcode() == Opcodes.DUP) {
                if (j + 3 >= r.size()) { ok = false; break; }
                Integer idx = intConst(r.get(j + 1));
                Long val = longConst(r.get(j + 2));
                if (idx == null || val == null || r.get(j + 3).getOpcode() != Opcodes.LASTORE || idx < 0 || idx >= len) {
                    ok = false; break;
                }
                arr[idx] = val; set[idx] = true; j += 4;
            }
            if (!ok) continue;
            if (j < r.size() && r.get(j).getOpcode() == Opcodes.PUTSTATIC) {
                FieldInsnNode fi = (FieldInsnNode) r.get(j);
                if (fi.owner.equals(cn.name) && fi.desc.equals("[J")) {
                    boolean allSet = true;
                    for (boolean b : set) if (!b) { allSet = false; break; }
                    if (allSet) out.put(fi.name, arr);
                }
            }
        }
        return out;
    }

    static class EmuLongResult {
        long[] vals;
        AbstractInsnNode start, endExcl;
        Set<Integer> writtenLocals = new HashSet<>();
    }

    static Map<String, EmuLongResult> extractEncryptedLongArrays(ClassNode cn, MethodNode clinit) {
        Map<String, EmuLongResult> out = new HashMap<>();
        // Pattern in GC.<clinit>:
        //   LDC longKey; LSTORE vKey;
        //   pushInt len; NEWARRAY T_LONG; ASTORE vArr;
        //   ICONST_0; ISTORE vIdx;
        //   LDC "ISO-8859-1 encoded bytes"; DUP; ASTORE vStr; INVOKEVIRTUAL String.length(); ISTORE vLen;
        //   ICONST_0; ISTORE vPos;
        //   ... loop calling substring(II), getBytes("ISO-8859-1"), shifting 8 bytes into long, GOTO sub ...
        //   PUTSTATIC cn.field:[J;
        //   pushInt len; ANEWARRAY Integer/Long; PUTSTATIC cn.cache;
        //   GOTO afterSub;
        //   sub: ... LXOR ... TABLESWITCH ...
        //   afterSub:
        for (AbstractInsnNode n = clinit.instructions.getFirst(); n != null; n = n.getNext()) {
            Long key = longConst(n);
            if (key == null) continue;
            AbstractInsnNode p1 = nextReal(n.getNext());
            if (!(p1 instanceof VarInsnNode && p1.getOpcode() == Opcodes.LSTORE)) continue;
            AbstractInsnNode p2 = nextReal(p1.getNext());
            Integer len = intConst(p2);
            if (len == null || len <= 0 || len > 10000) continue;
            AbstractInsnNode p3 = nextReal(p2.getNext());
            if (!(p3 instanceof IntInsnNode && p3.getOpcode() == Opcodes.NEWARRAY && ((IntInsnNode) p3).operand == Opcodes.T_LONG)) continue;
            // Emulate from n!
            EmuLongResult r = emulateLongBlock(cn, clinit, n);
            if (r != null && r.vals != null) {
                // Find the key field name
                AbstractInsnNode cur = r.start;
                // Wait: r.start is n, we stored keyField in a local? Let's pass it via map!
                out.put(lastEmuLongField, r);
            }
        }
        return out;
    }

    static String lastEmuLongField = null;
    static EmuLongResult emulateLongBlock(ClassNode cn, MethodNode clinit, AbstractInsnNode start) {
        Deque<Object> stack = new ArrayDeque<>();
        Map<Integer, Object> locals = new HashMap<>();
        Set<Integer> written = new HashSet<>();
        AbstractInsnNode pc = start;
        long[] resArr = null;
        lastEmuLongField = null;
        int steps = 0;
        while (pc != null && steps++ < 400000) {
            if (pc instanceof LabelNode || pc instanceof LineNumberNode || pc instanceof FrameNode) { pc = pc.getNext(); continue; }
            int op = pc.getOpcode();
            switch (op) {
                case Opcodes.NOP: pc = pc.getNext(); continue;
                case Opcodes.ICONST_M1: case Opcodes.ICONST_0: case Opcodes.ICONST_1:
                case Opcodes.ICONST_2: case Opcodes.ICONST_3: case Opcodes.ICONST_4: case Opcodes.ICONST_5:
                    stack.push(op - Opcodes.ICONST_0); pc = pc.getNext(); continue;
                case Opcodes.LCONST_0: stack.push(0L); pc = pc.getNext(); continue;
                case Opcodes.LCONST_1: stack.push(1L); pc = pc.getNext(); continue;
                case Opcodes.BIPUSH: case Opcodes.SIPUSH:
                    stack.push(((IntInsnNode) pc).operand); pc = pc.getNext(); continue;
                case Opcodes.LDC: {
                    Object cst = ((LdcInsnNode) pc).cst;
                    if (cst instanceof String || cst instanceof Integer || cst instanceof Long) { stack.push(cst); pc = pc.getNext(); continue; }
                    return null;
                }
                case Opcodes.ILOAD: case Opcodes.LLOAD: case Opcodes.ALOAD: {
                    int v = ((VarInsnNode) pc).var;
                    if (!locals.containsKey(v)) return null;
                    stack.push(locals.get(v)); pc = pc.getNext(); continue;
                }
                case Opcodes.ISTORE: case Opcodes.LSTORE: case Opcodes.ASTORE: {
                    int v = ((VarInsnNode) pc).var;
                    locals.put(v, stack.pop()); written.add(v); pc = pc.getNext(); continue;
                }
                case Opcodes.IINC: {
                    IincInsnNode ii = (IincInsnNode) pc;
                    locals.put(ii.var, (Integer) locals.get(ii.var) + ii.incr); written.add(ii.var); pc = pc.getNext(); continue;
                }
                case Opcodes.DUP: stack.push(stack.peek()); pc = pc.getNext(); continue;
                case Opcodes.DUP_X2: { Object v1=stack.pop(),v2=stack.pop(),v3=stack.pop(); stack.push(v1); stack.push(v3); stack.push(v2); stack.push(v1); pc=pc.getNext(); continue; }
                case Opcodes.DUP2: { Object v1=stack.pop(),v2=stack.pop(); stack.push(v2); stack.push(v1); stack.push(v2); stack.push(v1); pc=pc.getNext(); continue; }
                case Opcodes.DUP2_X1: { Object v1=stack.pop(),v2=stack.pop(),v3=stack.pop(); stack.push(v2); stack.push(v1); stack.push(v3); stack.push(v2); stack.push(v1); pc=pc.getNext(); continue; }
                case Opcodes.POP: stack.pop(); pc = pc.getNext(); continue;
                case Opcodes.POP2: stack.pop(); stack.pop(); pc = pc.getNext(); continue;
                case Opcodes.SWAP: { Object v1=stack.pop(),v2=stack.pop(); stack.push(v1); stack.push(v2); pc=pc.getNext(); continue; }
                case Opcodes.I2L: stack.push(((Integer) stack.pop()).longValue()); pc = pc.getNext(); continue;
                case Opcodes.L2I: stack.push((int) ((Long) stack.pop()).longValue()); pc = pc.getNext(); continue;
                case Opcodes.LAND: { long b=(Long)stack.pop(), a=(Long)stack.pop(); stack.push(a & b); pc=pc.getNext(); continue; }
                case Opcodes.LOR: { long b=(Long)stack.pop(), a=(Long)stack.pop(); stack.push(a | b); pc=pc.getNext(); continue; }
                case Opcodes.LXOR: { long b=(Long)stack.pop(), a=(Long)stack.pop(); stack.push(a ^ b); pc=pc.getNext(); continue; }
                case Opcodes.LSHL: { int b=(Integer)stack.pop(); long a=(Long)stack.pop(); stack.push(a << b); pc=pc.getNext(); continue; }
                case Opcodes.LSHR: { int b=(Integer)stack.pop(); long a=(Long)stack.pop(); stack.push(a >> b); pc=pc.getNext(); continue; }
                case Opcodes.LUSHR: { int b=(Integer)stack.pop(); long a=(Long)stack.pop(); stack.push(a >>> b); pc=pc.getNext(); continue; }
                case Opcodes.NEWARRAY: {
                    if (((IntInsnNode) pc).operand != Opcodes.T_LONG) return null;
                    resArr = new long[(Integer) stack.pop()];
                    stack.push(resArr); pc = pc.getNext(); continue;
                }
                case Opcodes.BALOAD: {
                    int idx = (Integer) stack.pop(); byte[] arr = (byte[]) stack.pop();
                    stack.push((int) arr[idx]); pc = pc.getNext(); continue;
                }
                case Opcodes.LASTORE: {
                    long val = (Long) stack.pop(); int idx = (Integer) stack.pop(); long[] arr = (long[]) stack.pop();
                    if (idx < 0 || idx >= arr.length) return null;
                    arr[idx] = val; pc = pc.getNext(); continue;
                }
                case Opcodes.INVOKEVIRTUAL: {
                    MethodInsnNode mi = (MethodInsnNode) pc;
                    if (mi.owner.equals("java/lang/String") && mi.name.equals("length")) {
                        stack.push(((String) stack.pop()).length()); pc = pc.getNext(); continue;
                    } else if (mi.owner.equals("java/lang/String") && mi.name.equals("substring") && mi.desc.equals("(II)Ljava/lang/String;")) {
                        int e = (Integer) stack.pop(), s = (Integer) stack.pop();
                        stack.push(((String) stack.pop()).substring(s, e)); pc = pc.getNext(); continue;
                    } else if (mi.owner.equals("java/lang/String") && mi.name.equals("getBytes") && mi.desc.equals("(Ljava/lang/String;)[B")) {
                        String cs = (String) stack.pop(), s = (String) stack.pop();
                        try { stack.push(s.getBytes(cs)); } catch (Exception ex) { return null; }
                        pc = pc.getNext(); continue;
                    }
                    return null;
                }
                case Opcodes.IF_ICMPLT: { int b=(Integer)stack.pop(),a=(Integer)stack.pop(); pc=(a<b)?((JumpInsnNode)pc).label:pc.getNext(); continue; }
                case Opcodes.IF_ICMPGE: { int b=(Integer)stack.pop(),a=(Integer)stack.pop(); pc=(a>=b)?((JumpInsnNode)pc).label:pc.getNext(); continue; }
                case Opcodes.GOTO: pc = ((JumpInsnNode) pc).label; continue;
                case Opcodes.TABLESWITCH: {
                    TableSwitchInsnNode ts = (TableSwitchInsnNode) pc;
                    int idx = (Integer) stack.pop();
                    pc = (idx >= ts.min && idx <= ts.max) ? ts.labels.get(idx - ts.min) : ts.dflt;
                    continue;
                }
                case Opcodes.PUTSTATIC: {
                    FieldInsnNode fi = (FieldInsnNode) pc;
                    Object val = stack.pop();
                    if (fi.owner.equals(cn.name) && fi.desc.equals("[J") && val == resArr && stack.isEmpty()) {
                        lastEmuLongField = fi.name;
                        EmuLongResult r = new EmuLongResult();
                        r.vals = resArr;
                        r.start = start;
                        r.writtenLocals.addAll(written);
                        // Also check if `pushInt len; ANEWARRAY Integer/Long; PUTSTATIC cache; GOTO afterSub` follows!
                        AbstractInsnNode nxt = nextReal(pc.getNext());
                        if (intConst(nxt) != null) {
                            AbstractInsnNode n2 = nextReal(nxt.getNext());
                            AbstractInsnNode n3 = n2 != null ? nextReal(n2.getNext()) : null;
                            AbstractInsnNode n4 = n3 != null ? nextReal(n3.getNext()) : null;
                            if (n2 instanceof TypeInsnNode && n3 instanceof FieldInsnNode && n3.getOpcode() == Opcodes.PUTSTATIC
                                    && n4 != null && n4.getOpcode() == Opcodes.GOTO) {
                                r.endExcl = ((JumpInsnNode) n4).label;
                            }
                        }
                        return r;
                    }
                    return null;
                }
                default:
                    return null;
            }
        }
        return null;
    }

    static boolean isOnlyWrittenInClinit(ClassNode cn, String name, String desc) {
        for (MethodNode m : cn.methods) {
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                if (n instanceof FieldInsnNode) {
                    FieldInsnNode fi = (FieldInsnNode) n;
                    if (fi.owner.equals(cn.name) && fi.name.equals(name) && fi.desc.equals(desc)) {
                        if (!(m.name.equals("<clinit>") && fi.getOpcode() == Opcodes.PUTSTATIC)) return false;
                    }
                }
            }
        }
        return true;
    }

    static boolean removeStaticArrayInitInClinit(MethodNode clinit, String owner, String field, String desc) {
        List<AbstractInsnNode> r = real(clinit);
        Set<LabelNode> targets = collectTargets(clinit);
        for (int i = 0; i < r.size(); i++) {
            Integer len = intConst(r.get(i));
            if (len == null || i + 1 >= r.size()) continue;
            boolean isArr = (desc.equals("[J") && r.get(i + 1).getOpcode() == Opcodes.NEWARRAY && ((IntInsnNode) r.get(i + 1)).operand == Opcodes.T_LONG)
                || (desc.equals("[Ljava/lang/Integer;") && r.get(i + 1).getOpcode() == Opcodes.ANEWARRAY && ((TypeInsnNode) r.get(i + 1)).desc.equals("java/lang/Integer"))
                || (desc.equals("[Ljava/lang/Long;") && r.get(i + 1).getOpcode() == Opcodes.ANEWARRAY && ((TypeInsnNode) r.get(i + 1)).desc.equals("java/lang/Long"));
            if (!isArr) continue;
            int j = i + 2;
            while (j + 3 < r.size() && r.get(j).getOpcode() == Opcodes.DUP && intConst(r.get(j + 1)) != null
                    && (r.get(j + 3).getOpcode() == Opcodes.LASTORE || r.get(j + 3).getOpcode() == Opcodes.AASTORE)) {
                j += 4;
            }
            if (j < r.size() && r.get(j).getOpcode() == Opcodes.PUTSTATIC) {
                FieldInsnNode fi = (FieldInsnNode) r.get(j);
                if (fi.owner.equals(owner) && fi.name.equals(field) && fi.desc.equals(desc) && !hasLabelBetween(r.get(i), r.get(j), targets)) {
                    AbstractInsnNode cur = r.get(i);
                    while (cur != null) {
                        AbstractInsnNode nxt = cur.getNext();
                        clinit.instructions.remove(cur);
                        if (cur == r.get(j)) break;
                        cur = nxt;
                    }
                    return true;
                }
            }
        }
        return false;
    }

    // ==================== PASS 3: SNEAKY THROW UNWRAPPING ====================
    static void passSneakyThrow() {
        Map<String, MethodNode> sneakyMap = new HashMap<>();
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                if ((m.access & Opcodes.ACC_STATIC) == 0) continue;
                List<AbstractInsnNode> r = real(m);
                if (r.size() == 2 && r.get(0).getOpcode() == Opcodes.ALOAD && ((VarInsnNode) r.get(0)).var == 0
                        && r.get(1).getOpcode() == Opcodes.ARETURN && m.desc.startsWith("(Ljava/lang/")) {
                    int close = m.desc.indexOf(')');
                    if (m.desc.substring(1, close).equals(m.desc.substring(close + 1))) {
                        sneakyMap.put(cn.name + "." + m.name + m.desc, m);
                    }
                }
            }
        }
        Set<String> sneakyKeys = sneakyMap.keySet();
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                if (m.tryCatchBlocks.isEmpty()) continue;
                Set<LabelNode> nonHandlerTargets = collectJumpTargets(m);
                Map<AbstractInsnNode, Integer> idx = new IdentityHashMap<>();
                int k = 0;
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) idx.put(n, k++);
                boolean changed = true;
                Set<LabelNode> removedHandlers = new HashSet<>();
                while (changed) {
                    changed = false;
                    for (int i = 0; i < m.tryCatchBlocks.size(); i++) {
                        TryCatchBlockNode tcb = m.tryCatchBlocks.get(i);
                        if (!isSneakyHandler(tcb.handler, sneakyKeys)) continue;
                        if (nonHandlerTargets.contains(tcb.handler)) { sneakyTcbKeptMulti++; continue; }
                        int s = idx.get(tcb.start), e = idx.get(tcb.end);
                        boolean shadowed = false;
                        for (int j = i + 1; j < m.tryCatchBlocks.size(); j++) {
                            TryCatchBlockNode o = m.tryCatchBlocks.get(j);
                            if (isSneakyHandler(o.handler, sneakyKeys)) continue;
                            int os = idx.get(o.start), oe = idx.get(o.end);
                            if (os < e && oe > s) { shadowed = true; break; }
                        }
                        if (shadowed) { sneakyTcbKeptOverlap++; continue; }
                        removedHandlers.add(tcb.handler);
                        m.tryCatchBlocks.remove(i);
                        sneakyTcbRemoved++;
                        changed = true;
                        i--;
                    }
                }
                if (!removedHandlers.isEmpty()) {
                    Set<LabelNode> stillHandlers = new HashSet<>();
                    for (TryCatchBlockNode t : m.tryCatchBlocks) stillHandlers.add(t.handler);
                    for (LabelNode h : removedHandlers) {
                        if (stillHandlers.contains(h) || nonHandlerTargets.contains(h)) continue;
                        AbstractInsnNode prev = prevReal(h.getPrevious());
                        if (prev != null && !isUnconditionalEnd(prev.getOpcode())) continue;
                        AbstractInsnNode h1 = nextReal(h);
                        AbstractInsnNode h2 = h1 != null ? nextReal(h1.getNext()) : null;
                        if (h1 instanceof MethodInsnNode && h2 != null && h2.getOpcode() == Opcodes.ATHROW) {
                            m.instructions.remove(h1);
                            m.instructions.remove(h2);
                            deadHandlersRemoved++;
                        }
                    }
                }
            }
        }
        Set<String> stillCalled = new HashSet<>();
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n instanceof MethodInsnNode) {
                        MethodInsnNode mi = (MethodInsnNode) n;
                        String k = mi.owner + "." + mi.name + mi.desc;
                        if (sneakyKeys.contains(k)) stillCalled.add(k);
                    }
                }
            }
        }
        for (String k : sneakyKeys) {
            if (stillCalled.contains(k)) continue;
            MethodNode m = sneakyMap.get(k);
            ClassNode cn = classes.get(k.substring(0, k.indexOf('.')));
            if (cn != null && cn.methods.remove(m)) sneakyHelpersRemoved++;
        }
    }

    // ==================== PASS 4: ZKM OPAQUE-PREDICATE SENTINEL ELIMINATION ====================
    static void passOpaquePredicates() {
        Map<String, String> g2f = new HashMap<>(), f2g = new HashMap<>(), f2s = new HashMap<>(), s2f = new HashMap<>();
        Map<String, String> neg2pos = new HashMap<>();
        Set<String> privFields = new HashSet<>();
        for (ClassNode cn : classes.values()) {
            for (FieldNode f : cn.fields) {
                if ((f.access & Opcodes.ACC_STATIC) != 0 && (f.access & Opcodes.ACC_PRIVATE) != 0
                        && (f.desc.equals("Z") || f.desc.equals("Ljava/lang/String;") || f.desc.equals("[I"))) {
                    privFields.add(cn.name + "." + f.name + ":" + f.desc);
                }
            }
        }
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                if ((m.access & Opcodes.ACC_STATIC) == 0) continue;
                List<AbstractInsnNode> r = real(m);
                String mk = cn.name + "." + m.name + m.desc;
                if (r.size() == 2 && r.get(0).getOpcode() == Opcodes.GETSTATIC) {
                    FieldInsnNode fi = (FieldInsnNode) r.get(0);
                    String fk = fi.owner + "." + fi.name + ":" + fi.desc;
                    if (fi.owner.equals(cn.name) && privFields.contains(fk) &&
                            ((m.desc.equals("()Z") && fi.desc.equals("Z") && r.get(1).getOpcode() == Opcodes.IRETURN) ||
                             (m.desc.equals("()Ljava/lang/String;") && fi.desc.equals("Ljava/lang/String;") && r.get(1).getOpcode() == Opcodes.ARETURN) ||
                             (m.desc.equals("()[I") && fi.desc.equals("[I") && r.get(1).getOpcode() == Opcodes.ARETURN))) {
                        g2f.put(mk, fk); f2g.put(fk, mk);
                    }
                }
                if (r.size() == 3 && (r.get(0).getOpcode() == Opcodes.ALOAD || r.get(0).getOpcode() == Opcodes.ILOAD)
                        && r.get(1).getOpcode() == Opcodes.PUTSTATIC && r.get(2).getOpcode() == Opcodes.RETURN) {
                    FieldInsnNode fi = (FieldInsnNode) r.get(1);
                    String fk = fi.owner + "." + fi.name + ":" + fi.desc;
                    if (fi.owner.equals(cn.name) && privFields.contains(fk)) {
                        f2s.put(fk, mk); s2f.put(mk, fk);
                    }
                }
                if (r.size() == 8 && m.desc.equals("()Z") && r.get(0).getOpcode() == Opcodes.INVOKESTATIC
                        && r.get(3).getOpcode() == Opcodes.IFNE && r.get(4).getOpcode() == Opcodes.ICONST_1
                        && r.get(5).getOpcode() == Opcodes.IRETURN && r.get(6).getOpcode() == Opcodes.ICONST_0
                        && r.get(7).getOpcode() == Opcodes.IRETURN) {
                    MethodInsnNode mi = (MethodInsnNode) r.get(0);
                    neg2pos.put(mk, mi.owner + "." + mi.name + mi.desc);
                }
            }
        }
        Set<String> allFields = new HashSet<>();
        for (String fk : f2g.keySet()) if (f2s.containsKey(fk)) allFields.add(fk);

        Map<String, Integer> extReads = new HashMap<>(), extWrites = new HashMap<>();
        Map<String, Set<String>> setterValKinds = new HashMap<>();
        Map<String, Boolean> setterAllDummy = new HashMap<>();
        for (String fk : allFields) setterAllDummy.put(fk, true);

        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                String mk = cn.name + "." + m.name + m.desc;
                List<AbstractInsnNode> r = real(m);
                for (int i = 0; i < r.size(); i++) {
                    AbstractInsnNode n = r.get(i);
                    if (n instanceof FieldInsnNode) {
                        FieldInsnNode fi = (FieldInsnNode) n;
                        String fk = fi.owner + "." + fi.name + ":" + fi.desc;
                        if (!allFields.contains(fk)) continue;
                        if (fi.getOpcode() == Opcodes.GETSTATIC && !mk.equals(f2g.get(fk))) extReads.merge(fk, 1, Integer::sum);
                        if (fi.getOpcode() == Opcodes.PUTSTATIC && !mk.equals(f2s.get(fk))) extWrites.merge(fk, 1, Integer::sum);
                    } else if (n instanceof MethodInsnNode && n.getOpcode() == Opcodes.INVOKESTATIC) {
                        MethodInsnNode mi = (MethodInsnNode) n;
                        String ck = mi.owner + "." + mi.name + mi.desc;
                        if (!s2f.containsKey(ck)) continue;
                        String fk = s2f.get(ck);
                        if (!allFields.contains(fk)) continue;
                        String kind = classifySetterArg(r, i, mi.desc);
                        if (kind == null) setterAllDummy.put(fk, false);
                        else setterValKinds.computeIfAbsent(fk, x -> new HashSet<>()).add(kind);
                    }
                }
            }
        }

        Map<String, String> getterConst = new HashMap<>();
        Set<String> verifiedSetters = new HashSet<>();
        for (String fk : allFields) {
            if (extReads.getOrDefault(fk, 0) > 0 || extWrites.getOrDefault(fk, 0) > 0) continue;
            if (!Boolean.TRUE.equals(setterAllDummy.get(fk))) continue;
            String owner = fk.substring(0, fk.indexOf('.'));
            String desc = fk.substring(fk.indexOf(':') + 1);
            String gk = f2g.get(fk);
            String sk = f2s.get(fk);
            Set<String> vals = setterValKinds.getOrDefault(fk, Collections.emptySet());
            ClassNode ocn = classes.get(owner);
            MethodNode ocl = ocn == null ? null : ocn.methods.stream().filter(x -> x.name.equals("<clinit>")).findFirst().orElse(null);

            String postClinit = determineSentinelState(desc, gk, sk, ocl, vals);
            if (postClinit == null) continue;
            opaqueSentinelFields++;
            verifiedSetters.add(sk);
            getterConst.put(gk, postClinit);
            for (Map.Entry<String, String> e : neg2pos.entrySet()) {
                if (e.getValue().equals(gk)) {
                    if ("TRUE".equals(postClinit)) getterConst.put(e.getKey(), "FALSE");
                    else if ("FALSE".equals(postClinit)) getterConst.put(e.getKey(), "TRUE");
                }
            }
        }

        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                if (m.name.equals("<clinit>")) continue;
                Set<LabelNode> targets = collectTargets(m);
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                    AbstractInsnNode nxt = n.getNext();
                    if (n.getOpcode() == Opcodes.INVOKESTATIC) {
                        MethodInsnNode mi = (MethodInsnNode) n;
                        String ck = mi.owner + "." + mi.name + mi.desc;
                        String state = getterConst.get(ck);
                        if (state != null) {
                            AbstractInsnNode br = nextReal(n.getNext());
                            if (br instanceof JumpInsnNode && !hasLabelBetween(n, br, targets)) {
                                Boolean taken = evalBranch(state, br.getOpcode());
                                if (taken != null) {
                                    LabelNode lbl = ((JumpInsnNode) br).label;
                                    nxt = br.getNext();
                                    if (taken) m.instructions.set(br, new JumpInsnNode(Opcodes.GOTO, lbl));
                                    else m.instructions.remove(br);
                                    m.instructions.remove(n);
                                    opaqueBranchesFolded++;
                                    opaqueGetterCallsRemoved++;
                                    n = nxt; continue;
                                }
                            }
                            if ("TRUE".equals(state)) { m.instructions.set(n, new InsnNode(Opcodes.ICONST_1)); opaqueGetterCallsRemoved++; }
                            else if ("FALSE".equals(state)) { m.instructions.set(n, new InsnNode(Opcodes.ICONST_0)); opaqueGetterCallsRemoved++; }
                            else if ("NONNULL".equals(state)) {
                                // Check if stored into a local variable that is only used for IFNULL/IFNONNULL!
                                // Wait: don't replace object getter with ACONST_NULL — leave for local prop!
                            }
                        }
                    }
                    n = nxt;
                }
                propagateConstIntLocals(m, targets);
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                    AbstractInsnNode nxt = n.getNext();
                    if (n.getOpcode() == Opcodes.INVOKESTATIC) {
                        MethodInsnNode mi = (MethodInsnNode) n;
                        String ck = mi.owner + "." + mi.name + mi.desc;
                        if (verifiedSetters.contains(ck)) {
                            AbstractInsnNode p1 = prevReal(n.getPrevious());
                            AbstractInsnNode p2 = p1 != null ? prevReal(p1.getPrevious()) : null;
                            if (mi.desc.equals("(Ljava/lang/String;)V") && p1 instanceof LdcInsnNode && ((LdcInsnNode) p1).cst instanceof String && !hasLabelBetween(p1, n, targets)) {
                                nxt = n.getNext(); m.instructions.remove(p1); m.instructions.remove(n); opaqueSetterRemoved++; n = nxt; continue;
                            } else if (mi.desc.equals("([I)V") && p1 != null && p1.getOpcode() == Opcodes.NEWARRAY && intConst(p2) != null && !hasLabelBetween(p2, n, targets)) {
                                nxt = n.getNext(); m.instructions.remove(p2); m.instructions.remove(p1); m.instructions.remove(n); opaqueSetterRemoved++; n = nxt; continue;
                            } else if (mi.desc.equals("(Z)V") && p1 != null && (p1.getOpcode() == Opcodes.ICONST_0 || p1.getOpcode() == Opcodes.ICONST_1) && !hasLabelBetween(p1, n, targets)) {
                                nxt = n.getNext(); m.instructions.remove(p1); m.instructions.remove(n); opaqueSetterRemoved++; n = nxt; continue;
                            }
                        }
                    }
                    n = nxt;
                }
            }
        }
    }

    static void propagateConstIntLocals(MethodNode m, Set<LabelNode> targets) {
        Map<Integer, Integer> storeCount = new HashMap<>(), iincCount = new HashMap<>(), storeVal = new HashMap<>();
        Map<Integer, AbstractInsnNode> storeInsn = new HashMap<>();
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n instanceof VarInsnNode && isStore(n.getOpcode())) {
                int v = ((VarInsnNode) n).var;
                storeCount.merge(v, 1, Integer::sum);
                storeInsn.put(v, n);
                if (n.getOpcode() == Opcodes.ISTORE) {
                    AbstractInsnNode p = prevReal(n.getPrevious());
                    Integer c = intConst(p);
                    if (c != null && (c == 0 || c == 1) && !hasLabelBetween(p, n, targets)) storeVal.put(v, c);
                }
            } else if (n instanceof IincInsnNode) {
                iincCount.merge(((IincInsnNode) n).var, 1, Integer::sum);
            }
        }
        int paramSlots = (m.access & Opcodes.ACC_STATIC) == 0 ? 1 : 0;
        for (Type t : Type.getArgumentTypes(m.desc)) paramSlots += t.getSize();
        for (Map.Entry<Integer, Integer> e : storeVal.entrySet()) {
            int v = e.getKey();
            if (v < paramSlots || storeCount.getOrDefault(v, 0) != 1 || iincCount.getOrDefault(v, 0) > 0) continue;
            AbstractInsnNode st = storeInsn.get(v);
            boolean straight = true;
            for (AbstractInsnNode cur = m.instructions.getFirst(); cur != null && cur != st; cur = cur.getNext()) {
                if (cur instanceof JumpInsnNode || cur instanceof TableSwitchInsnNode || cur instanceof LookupSwitchInsnNode
                        || (cur instanceof LabelNode && targets.contains(cur))) { straight = false; break; }
            }
            if (!straight) continue;
            int val = e.getValue();
            boolean any = false;
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                if (n instanceof VarInsnNode && n.getOpcode() == Opcodes.ILOAD && ((VarInsnNode) n).var == v) {
                    AbstractInsnNode br = nextReal(n.getNext());
                    if (br instanceof JumpInsnNode && (br.getOpcode() == Opcodes.IFEQ || br.getOpcode() == Opcodes.IFNE)) {
                        m.instructions.set(n, new InsnNode(val == 0 ? Opcodes.ICONST_0 : Opcodes.ICONST_1));
                        any = true;
                    }
                }
            }
            if (any) {
                boolean stillRead = false;
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n instanceof VarInsnNode && n.getOpcode() == Opcodes.ILOAD && ((VarInsnNode) n).var == v) { stillRead = true; break; }
                }
                if (!stillRead) {
                    AbstractInsnNode p = prevReal(st.getPrevious());
                    if (p != null && intConst(p) != null) { m.instructions.remove(p); m.instructions.remove(st); }
                }
            }
        }
    }

    static String classifySetterArg(List<AbstractInsnNode> r, int callIdx, String desc) {
        if (callIdx <= 0) return null;
        AbstractInsnNode p1 = r.get(callIdx - 1);
        if (desc.equals("(Ljava/lang/String;)V")) {
            if (p1 instanceof LdcInsnNode && ((LdcInsnNode) p1).cst instanceof String) return "STR";
            if (p1.getOpcode() == Opcodes.ASTORE && callIdx >= 2 && r.get(callIdx - 2) instanceof LdcInsnNode && ((LdcInsnNode) r.get(callIdx - 2)).cst instanceof String) return "STR";
            return null;
        }
        if (desc.equals("([I)V")) {
            if (p1.getOpcode() == Opcodes.NEWARRAY && callIdx >= 2 && intConst(r.get(callIdx - 2)) != null) return "INTARR";
            if (p1.getOpcode() == Opcodes.ISTORE && callIdx >= 2 && intConst(r.get(callIdx - 2)) != null) {
                for (int k = callIdx - 2; k >= Math.max(0, callIdx - 10); k--) {
                    if (r.get(k).getOpcode() == Opcodes.NEWARRAY && ((IntInsnNode) r.get(k)).operand == Opcodes.T_INT) return "INTARR";
                }
            }
            return null;
        }
        if (desc.equals("(Z)V")) {
            if (p1.getOpcode() == Opcodes.ICONST_0) return "BOOL:false";
            if (p1.getOpcode() == Opcodes.ICONST_1) return "BOOL:true";
            return null;
        }
        return null;
    }

    static String determineSentinelState(String desc, String gk, String sk, MethodNode clinit, Set<String> vals) {
        if (clinit == null) return null;
        List<AbstractInsnNode> r = real(clinit);
        boolean calledSetter = false;
        String setVal = null;
        for (int i = 0; i < r.size(); i++) {
            AbstractInsnNode n = r.get(i);
            if (n.getOpcode() == Opcodes.INVOKESTATIC) {
                MethodInsnNode mi = (MethodInsnNode) n;
                if ((mi.owner + "." + mi.name + mi.desc).equals(sk)) {
                    calledSetter = true;
                    String kind = classifySetterArg(r, i, mi.desc);
                    if (kind != null) setVal = kind;
                }
            }
        }
        if (desc.equals("Z")) {
            if (vals.equals(Collections.singleton("BOOL:true"))) {
                for (int i = 0; i < r.size() - 1; i++) {
                    if (r.get(i).getOpcode() == Opcodes.INVOKESTATIC) {
                        MethodInsnNode mi = (MethodInsnNode) r.get(i);
                        if ((mi.owner + "." + mi.name + mi.desc).equals(gk)) {
                            int bop = r.get(i + 1).getOpcode();
                            if (bop == Opcodes.IFNE && calledSetter) return "FALSE";
                            if (bop == Opcodes.IFEQ && calledSetter) return "TRUE";
                        }
                    }
                }
                if (calledSetter && "BOOL:true".equals(setVal)) return "TRUE";
            } else if (vals.equals(Collections.singleton("BOOL:false"))) {
                return "FALSE";
            }
            return null;
        }
        if (calledSetter && ("STR".equals(setVal) || "INTARR".equals(setVal))) return "NONNULL";
        return null;
    }

    static Boolean evalBranch(String state, int bop) {
        switch (state) {
            case "TRUE": if (bop == Opcodes.IFNE) return true; if (bop == Opcodes.IFEQ) return false; break;
            case "FALSE": if (bop == Opcodes.IFEQ) return true; if (bop == Opcodes.IFNE) return false; break;
            case "NONNULL": if (bop == Opcodes.IFNONNULL) return true; if (bop == Opcodes.IFNULL) return false; break;
            case "NULL": if (bop == Opcodes.IFNULL) return true; if (bop == Opcodes.IFNONNULL) return false; break;
        }
        return null;
    }

    // ==================== PASS 5: CFG CLEANUP ====================
    static void passCleanupCFG() {
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                if (m.instructions.size() == 0) continue;
                boolean changed = true;
                int iter = 0;
                while (changed && iter++ < 8) {
                    changed = false;
                    Set<LabelNode> targets = collectTargets(m);
                    for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                        AbstractInsnNode nxt = n.getNext();
                        Integer c = intConst(n);
                        if (c != null) {
                            AbstractInsnNode br = nextReal(n.getNext());
                            if (br instanceof JumpInsnNode && (br.getOpcode() == Opcodes.IFEQ || br.getOpcode() == Opcodes.IFNE)
                                    && !hasLabelBetween(n, br, targets)) {
                                boolean taken = (br.getOpcode() == Opcodes.IFEQ && c == 0) || (br.getOpcode() == Opcodes.IFNE && c != 0);
                                LabelNode lbl = ((JumpInsnNode) br).label;
                                nxt = br.getNext();
                                if (taken) m.instructions.set(br, new JumpInsnNode(Opcodes.GOTO, lbl));
                                else m.instructions.remove(br);
                                m.instructions.remove(n);
                                constIfFolded++; changed = true; n = nxt; continue;
                            }
                        }
                        n = nxt;
                    }
                    for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                        AbstractInsnNode nxt = n.getNext();
                        if (n.getOpcode() == Opcodes.GOTO) {
                            JumpInsnNode j = (JumpInsnNode) n;
                            LabelNode finalLbl = j.label;
                            Set<LabelNode> seen = new HashSet<>();
                            seen.add(finalLbl);
                            while (true) {
                                AbstractInsnNode t = nextReal(finalLbl);
                                if (t != null && t.getOpcode() == Opcodes.GOTO) {
                                    LabelNode nl = ((JumpInsnNode) t).label;
                                    if (!seen.add(nl)) break;
                                    finalLbl = nl;
                                } else break;
                            }
                            if (finalLbl != j.label) { j.label = finalLbl; redundantJumpFolded++; changed = true; }
                            if (nextReal(n.getNext()) == nextReal(j.label)) { m.instructions.remove(n); deadGotoRemoved++; changed = true; }
                        }
                        n = nxt;
                    }
                    int removed = removeUnreachable(m);
                    if (removed > 0) { deadBlocksRemoved += removed; changed = true; }
                    m.tryCatchBlocks.removeIf(t -> nextReal(t.start) == nextReal(t.end));
                }
            }
        }
    }

    static int removeUnreachable(MethodNode m) {
        if (m.instructions.size() == 0) return 0;
        Set<AbstractInsnNode> reach = new HashSet<>();
        Deque<AbstractInsnNode> wl = new ArrayDeque<>();
        AbstractInsnNode first = m.instructions.getFirst();
        reach.add(first); wl.add(first);
        while (!wl.isEmpty()) {
            AbstractInsnNode cur = wl.poll();
            for (AbstractInsnNode s : successors(cur)) if (s != null && reach.add(s)) wl.add(s);
        }
        boolean added = true;
        while (added) {
            added = false;
            Map<AbstractInsnNode, Integer> idx = new IdentityHashMap<>();
            int k = 0;
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) idx.put(n, k++);
            for (TryCatchBlockNode t : m.tryCatchBlocks) {
                if (reach.contains(t.handler)) continue;
                int e = idx.get(t.end);
                boolean anyReach = false;
                for (AbstractInsnNode n = t.start; n != null && idx.get(n) < e; n = n.getNext()) {
                    if (reach.contains(n) && !(n instanceof LabelNode || n instanceof LineNumberNode || n instanceof FrameNode)) {
                        anyReach = true; break;
                    }
                }
                if (anyReach) {
                    reach.add(t.handler); wl.add(t.handler);
                    while (!wl.isEmpty()) {
                        AbstractInsnNode cur = wl.poll();
                        for (AbstractInsnNode succ : successors(cur)) if (succ != null && reach.add(succ)) wl.add(succ);
                    }
                    added = true;
                }
            }
        }
        int removed = 0;
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
            AbstractInsnNode nxt = n.getNext();
            if (!reach.contains(n) && !(n instanceof LabelNode) && !(n instanceof LineNumberNode) && !(n instanceof FrameNode)) {
                m.instructions.remove(n); removed++;
            }
            n = nxt;
        }
        return removed;
    }

    // ==================== HELPERS ====================
    static byte[] writeClassSafe(ClassNode cn, byte[] origBytes) {
        try {
            for (MethodNode m : cn.methods) {
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                    AbstractInsnNode nxt = n.getNext();
                    if (n instanceof FrameNode) m.instructions.remove(n);
                    n = nxt;
                }
            }
            SafeClassWriter cw = new SafeClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
            cn.accept(cw);
            return cw.toByteArray();
        } catch (Throwable t) {
            verifyFallback++;
            System.err.println("Write fallback for " + cn.name + ": " + t);
            return origBytes;
        }
    }

    static List<AbstractInsnNode> successors(AbstractInsnNode n) {
        List<AbstractInsnNode> out = new ArrayList<>(4);
        int op = n.getOpcode();
        if (n instanceof JumpInsnNode) {
            out.add(((JumpInsnNode) n).label);
            if (op != Opcodes.GOTO) out.add(n.getNext());
        } else if (n instanceof TableSwitchInsnNode) {
            TableSwitchInsnNode ts = (TableSwitchInsnNode) n;
            out.add(ts.dflt); out.addAll(ts.labels);
        } else if (n instanceof LookupSwitchInsnNode) {
            LookupSwitchInsnNode ls = (LookupSwitchInsnNode) n;
            out.add(ls.dflt); out.addAll(ls.labels);
        } else if (!isUnconditionalEnd(op)) {
            out.add(n.getNext());
        }
        return out;
    }

    static List<LabelNode> jumpTargetsOf(AbstractInsnNode n) {
        List<LabelNode> out = new ArrayList<>(4);
        if (n instanceof JumpInsnNode) out.add(((JumpInsnNode) n).label);
        else if (n instanceof TableSwitchInsnNode) { out.add(((TableSwitchInsnNode) n).dflt); out.addAll(((TableSwitchInsnNode) n).labels); }
        else if (n instanceof LookupSwitchInsnNode) { out.add(((LookupSwitchInsnNode) n).dflt); out.addAll(((LookupSwitchInsnNode) n).labels); }
        return out;
    }

    static boolean isUnconditionalEnd(int op) {
        return op == Opcodes.GOTO || op == Opcodes.ATHROW || op == Opcodes.RETURN
            || op == Opcodes.IRETURN || op == Opcodes.LRETURN || op == Opcodes.FRETURN
            || op == Opcodes.DRETURN || op == Opcodes.ARETURN || op == Opcodes.RET;
    }
    static boolean isLoad(int op) { return op >= Opcodes.ILOAD && op <= Opcodes.ALOAD; }
    static boolean isStore(int op) { return op >= Opcodes.ISTORE && op <= Opcodes.ASTORE; }
    static boolean isSneakyHandler(LabelNode h, Set<String> sneaky) {
        AbstractInsnNode h1 = nextReal(h);
        if (!(h1 instanceof MethodInsnNode)) return false;
        MethodInsnNode mi = (MethodInsnNode) h1;
        if (!sneaky.contains(mi.owner + "." + mi.name + mi.desc)) return false;
        AbstractInsnNode h2 = nextReal(h1.getNext());
        return h2 != null && h2.getOpcode() == Opcodes.ATHROW;
    }
    static boolean isFieldReferencedOutsideClinit(ClassNode cn, String name, String desc) {
        for (MethodNode m : cn.methods) {
            if (m.name.equals("<clinit>")) continue;
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                if (n instanceof FieldInsnNode) {
                    FieldInsnNode fi = (FieldInsnNode) n;
                    if (fi.owner.equals(cn.name) && fi.name.equals(name) && fi.desc.equals(desc)) return true;
                }
            }
        }
        return false;
    }
    static boolean isMethodReferenced(ClassNode cn, String name, String desc) {
        for (MethodNode m : cn.methods) {
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                if (n instanceof MethodInsnNode) {
                    MethodInsnNode mi = (MethodInsnNode) n;
                    if (mi.owner.equals(cn.name) && mi.name.equals(name) && mi.desc.equals(desc)) return true;
                }
            }
        }
        return false;
    }
    static Set<LabelNode> collectTargets(MethodNode m) {
        Set<LabelNode> s = collectJumpTargets(m);
        for (TryCatchBlockNode t : m.tryCatchBlocks) { s.add(t.start); s.add(t.end); s.add(t.handler); }
        return s;
    }
    static Set<LabelNode> collectJumpTargets(MethodNode m) {
        Set<LabelNode> s = new HashSet<>();
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) s.addAll(jumpTargetsOf(n));
        return s;
    }
    static boolean hasLabelBetween(AbstractInsnNode a, AbstractInsnNode b, Set<LabelNode> targets) {
        for (AbstractInsnNode n = a.getNext(); n != null && n != b; n = n.getNext()) {
            if (n instanceof LabelNode && targets.contains(n)) return true;
        }
        return false;
    }
    static Integer intConst(AbstractInsnNode n) {
        if (n == null) return null;
        int op = n.getOpcode();
        if (op >= Opcodes.ICONST_M1 && op <= Opcodes.ICONST_5) return op - Opcodes.ICONST_0;
        if (op == Opcodes.BIPUSH || op == Opcodes.SIPUSH) return ((IntInsnNode) n).operand;
        if (n instanceof LdcInsnNode && ((LdcInsnNode) n).cst instanceof Integer) return (Integer) ((LdcInsnNode) n).cst;
        return null;
    }
    static Long longConst(AbstractInsnNode n) {
        if (n == null) return null;
        if (n.getOpcode() == Opcodes.LCONST_0) return 0L;
        if (n.getOpcode() == Opcodes.LCONST_1) return 1L;
        if (n instanceof LdcInsnNode && ((LdcInsnNode) n).cst instanceof Long) return (Long) ((LdcInsnNode) n).cst;
        return null;
    }
    static AbstractInsnNode makeIntInsn(int v) {
        if (v >= -1 && v <= 5) return new InsnNode(Opcodes.ICONST_0 + v);
        if (v >= Byte.MIN_VALUE && v <= Byte.MAX_VALUE) return new IntInsnNode(Opcodes.BIPUSH, v);
        if (v >= Short.MIN_VALUE && v <= Short.MAX_VALUE) return new IntInsnNode(Opcodes.SIPUSH, v);
        return new LdcInsnNode(v);
    }
    static void pushInt(InsnList il, int v) { il.add(makeIntInsn(v)); }
    static List<AbstractInsnNode> real(MethodNode m) {
        List<AbstractInsnNode> r = new ArrayList<>();
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext())
            if (!(n instanceof LabelNode || n instanceof LineNumberNode || n instanceof FrameNode)) r.add(n);
        return r;
    }
    static AbstractInsnNode nextReal(AbstractInsnNode n) {
        while (n != null && (n instanceof LabelNode || n instanceof LineNumberNode || n instanceof FrameNode)) n = n.getNext();
        return n;
    }
    static AbstractInsnNode prevReal(AbstractInsnNode n) {
        while (n != null && (n instanceof LabelNode || n instanceof LineNumberNode || n instanceof FrameNode)) n = n.getPrevious();
        return n;
    }
    static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        byte[] buf = new byte[65536]; int n;
        while ((n = in.read(buf)) != -1) b.write(buf, 0, n);
        in.close(); return b.toByteArray();
    }
    static long crc(byte[] data) { CRC32 c = new CRC32(); c.update(data); return c.getValue(); }
}
