import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * FullDeobf6 — Final bytecode polish on Client.deobf5.jar -> Client.deobf6.jar:
 *  1. Fold ALL 37 ISO-8859-1 ZKM long[] loops in <clinit> (both TS[0..0] and straight-loop):
 *     - Keeps any non-ISO PUTSTATICs inside the TS[0..0] exit block (e.g., eM.O/I/P/o, net/Va.j0..).
 *     - Strips dead [J fields with 0 GETSTATIC across all classes.
 *     - Replaces any post-loop constant `arrVar[k]` reads with exact `LDC val[k]`, or emits clean
 *       `long[] arr = { ... }` if indexed dynamically.
 *     - Handles the 20 straight-loop classes where the loop's own `JMP -> L_xor; L_xor: ... JMP -> L_store`
 *       caused the naive `extJump` check to skip (only checks jumps from OUTSIDE [start..trampolineEnd]).
 *  2. Fold ALL 134 ZKM long-XOR trampoline blocks in <clinit> (including L_put before L_xor!).
 *     Replaces with `LDC (val ^ key); PUTSTATIC f:J` (or removes dead private/package 0-read field).
 *  3. Statically emulate o2.<clinit> string table (up to PUTSTATIC o2.i, bypassing trailing JMP)
 *     and inline ALL 237 constant-pair calls to o2.a(II)Ljava/lang/String;.
 *     Slices o2.<clinit> cleanly to start at `LDC 49451; PUTSTATIC o2.k:I` and removes o2.a(II), o2.i, o2.l.
 *  4. Remove unreferenced dead private/package `[J` and `J` fields only written in removed blocks,
 *     and run CFG cleanup (redundant gotos, dead gotos, unreachable blocks, empty TCBs).
 */
public class FullDeobf6 {
    static Map<String, ClassNode> classes = new LinkedHashMap<>();
    static ClassLoader frameLoader;

    static int isoStripped = 0, isoFolded = 0, isoLongFieldsRemoved = 0;
    static int longXorFolded = 0, longXorDeadRemoved = 0;
    static int o2Inlined = 0, o2TableCleaned = 0;
    static int deadGotoRemoved = 0, deadBlocksRemoved = 0, redundantJumpFolded = 0;
    static int verifyFallback = 0;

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
            var en = zf.entries();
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

        Map<String, Integer> fieldReads = countFieldReads();
        passFoldIsoClinits(fieldReads);
        System.out.printf("[Pass 1: IsoClinits] stripped=%d folded=%d deadLongArrFieldsRemoved=%d%n",
            isoStripped, isoFolded, isoLongFieldsRemoved);

        fieldReads = countFieldReads();
        passFoldLongXorClinits(fieldReads);
        System.out.printf("[Pass 2: LongXorClinits] folded=%d deadFieldsRemoved=%d%n",
            longXorFolded, longXorDeadRemoved);

        passInlineO2();
        System.out.printf("[Pass 3: O2] inlined=%d tablesCleaned=%d%n", o2Inlined, o2TableCleaned);

        passCleanupCFG();
        System.out.printf("[Pass 4: CleanupCFG] redundantJump=%d deadGoto=%d deadBlocks=%d%n",
            redundantJumpFolded, deadGotoRemoved, deadBlocksRemoved);

        Set<String> modified = new HashSet<>();
        try (ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(outJar)))) {
            for (ZipEntry e : entryOrder) {
                String name = e.getName();
                byte[] data;
                if (name.endsWith(".class") && !name.startsWith("META-INF/")) {
                    String internal = name.substring(0, name.length() - 6);
                    ClassNode cn = classes.get(internal);
                    data = writeClassSafe(cn, origClassBytes.get(name));
                    if (!Arrays.equals(data, origClassBytes.get(name))) modified.add(internal);
                } else {
                    data = resources.get(name);
                }
                ZipEntry ne = new ZipEntry(name);
                if (e.getTime() != -1) ne.setTime(e.getTime());
                zos.putNextEntry(ne);
                zos.write(data);
                zos.closeEntry();
            }
        }
        String report = String.format(
            "FullDeobf6 report%ninput=%s%noutput=%s%nclasses=%d modified=%d%n" +
            "isoStripped=%d isoFolded=%d isoLongFieldsRemoved=%d%n" +
            "longXorFolded=%d longXorDeadRemoved=%d%n" +
            "o2Inlined=%d o2TableCleaned=%d%n" +
            "redundantJump=%d deadGoto=%d deadBlocks=%d%nverifyFallback=%d%n",
            inJar.getName(), outJar.getName(), classes.size(), modified.size(),
            isoStripped, isoFolded, isoLongFieldsRemoved,
            longXorFolded, longXorDeadRemoved,
            o2Inlined, o2TableCleaned,
            redundantJumpFolded, deadGotoRemoved, deadBlocksRemoved, verifyFallback
        );
        System.out.print(report);
        if (reportFile != null) Files.writeString(reportFile.toPath(), report, StandardCharsets.UTF_8);
    }

    // ---- Pass 1: Emulate & remove ALL 37 ISO-8859-1 ZKM long[] loops in <clinit> ----
    static void passFoldIsoClinits(Map<String, Integer> fieldReads) {
        for (ClassNode cn : classes.values()) {
            MethodNode cl = getMethod(cn, "<clinit>", "()V");
            if (cl == null || cn.name.equals("o2")) continue;
            if (!hasLdc(cl, "ISO-8859-1")) continue;

            AbstractInsnNode[] arr = cl.instructions.toArray();
            int start = -1, arrVar = -1, keyVar = -1;
            long key = 0L;
            for (int i = 0; i + 5 < arr.length; i++) {
                if (arr[i] instanceof LdcInsnNode l && l.cst instanceof Long lv) {
                    int i1 = nextRealIdx(arr, i + 1);
                    int i2 = nextRealIdx(arr, i1 + 1);
                    int i3 = nextRealIdx(arr, i2 + 1);
                    int i4 = nextRealIdx(arr, i3 + 1);
                    if (i1 >= 0 && arr[i1] instanceof VarInsnNode vs && vs.getOpcode() == Opcodes.LSTORE
                        && i2 >= 0 && intConst(arr[i2]) != null
                        && i3 >= 0 && arr[i3] instanceof IntInsnNode ii && ii.getOpcode() == Opcodes.NEWARRAY && ii.operand == Opcodes.T_LONG
                        && i4 >= 0 && arr[i4] instanceof VarInsnNode va && va.getOpcode() == Opcodes.ASTORE) {
                        start = i;
                        key = lv;
                        keyVar = vs.var;
                        arrVar = va.var;
                        break;
                    }
                }
            }
            if (start < 0) { System.out.println("  [ISO SKIP - pattern] " + cn.name); continue; }

            // Find the end of the loop body (`loopEnd`) and the XOR trampoline block (`trampStart..trampEnd`)!
            int lastIso = -1;
            for (int i = start; i < arr.length; i++) {
                if (arr[i] instanceof LdcInsnNode l && "ISO-8859-1".equals(l.cst)) lastIso = i;
            }
            int loopEnd = -1;
            for (int i = lastIso; i < arr.length; i++) {
                if (arr[i].getOpcode() == Opcodes.IF_ICMPLT) { loopEnd = i; break; }
            }
            if (loopEnd < 0) { System.out.println("  [ISO SKIP - loopEnd] " + cn.name); continue; }

            // Find the XOR trampoline target jumped to from inside the loop (`JMP -> L_xor`).
            // It contains `DUP_X1; POP; LLOAD keyVar; LXOR; DUP2_X1; POP2; (TS[0..0] | POP; GOTO)`!
            int trampStart = -1, trampEnd = -1;
            int idxXor = -1;
            for (int i = loopEnd + 1; i < arr.length; i++) {
                if (arr[i].getOpcode() == Opcodes.LXOR) {
                    int p1 = prevRealIdx(arr, i - 1);
                    if (p1 >= 0 && arr[p1] instanceof VarInsnNode v && v.getOpcode() == Opcodes.LLOAD && v.var == keyVar) {
                        idxXor = i; break;
                    }
                }
            }
            if (idxXor < 0) { System.out.println("  [ISO SKIP - noXor] " + cn.name); continue; }
            // Walk back from idxXor to DUP_X2 (start of trampoline)
            int d1 = prevRealIdx(arr, prevRealIdx(arr, idxXor - 1) - 1); // POP
            int d2 = prevRealIdx(arr, d1 - 1); // DUP_X2
            if (d2 < 0 || arr[d2].getOpcode() != Opcodes.DUP_X2) {
                System.out.println("  [ISO SKIP - trampHead] " + cn.name); continue;
            }
            trampStart = d2;
            // Walk forward from idxXor to TS[0..0] or GOTO
            int f1 = nextRealIdx(arr, idxXor + 1); // DUP2_X1
            int f2 = nextRealIdx(arr, f1 + 1);     // POP2
            int f3 = nextRealIdx(arr, f2 + 1);     // TS[0..0] or POP
            if (f3 >= 0 && arr[f3] instanceof TableSwitchInsnNode) {
                trampEnd = f3;
            } else if (f3 >= 0 && arr[f3].getOpcode() == Opcodes.POP) {
                int f4 = nextRealIdx(arr, f3 + 1); // GOTO
                if (f4 >= 0 && arr[f4].getOpcode() == Opcodes.GOTO) trampEnd = f4;
            }
            if (trampEnd < 0) { System.out.println("  [ISO SKIP - trampEnd] " + cn.name); continue; }

            // Check optional `ALOAD arrVar; PUTSTATIC f:[J` right after loopEnd
            int postIdx = nextRealIdx(arr, loopEnd + 1);
            String arrFieldName = null;
            int putEnd = loopEnd;
            if (postIdx >= 0 && arr[postIdx] instanceof VarInsnNode v && v.getOpcode() == Opcodes.ALOAD && v.var == arrVar) {
                int p2 = nextRealIdx(arr, postIdx + 1);
                if (p2 >= 0 && arr[p2] instanceof FieldInsnNode fi && fi.getOpcode() == Opcodes.PUTSTATIC && fi.owner.equals(cn.name) && fi.desc.equals("[J")) {
                    arrFieldName = fi.name;
                    putEnd = p2;
                }
            }
            // Note: in TS[0..0] classes, the code between (putEnd..trampStart) is real clinit suffix (e.g., eM.O/I/P/o)!
            // And there is a `GOTO L_afterTramp` right before trampStart!
            // In straight-loop classes, `putEnd` is followed directly by `GOTO L_afterTramp` then `trampStart..trampEnd`!
            long[] values = emulateIsoLongArray(arr, start, loopEnd, key);
            if (values == null) { System.out.println("  [ISO SKIP - emu] " + cn.name); continue; }

            // Ensure arrFieldName is never read anywhere
            if (arrFieldName != null && fieldReads.getOrDefault(cn.name + "." + arrFieldName + ":[J", 0) > 0) {
                System.out.println("  [ISO SKIP - liveField] " + cn.name); continue;
            }

            // Verify NO instruction outside [start..putEnd] U [trampStart..trampEnd] jumps into either range
            Set<LabelNode> deadLabels = new HashSet<>();
            for (int i = start; i <= putEnd; i++) if (arr[i] instanceof LabelNode l) deadLabels.add(l);
            for (int i = trampStart; i <= trampEnd; i++) if (arr[i] instanceof LabelNode l) deadLabels.add(l);
            // Also include any label immediately before trampStart if trampoline jumps to it? Check:
            int labelBeforeTramp = trampStart - 1;
            while (labelBeforeTramp >= 0 && arr[labelBeforeTramp].getOpcode() < 0) {
                if (arr[labelBeforeTramp] instanceof LabelNode l) deadLabels.add(l);
                labelBeforeTramp--;
            }
            boolean extJump = false;
            for (int i = 0; i < arr.length; i++) {
                if ((i >= start && i <= putEnd) || (i >= trampStart && i <= trampEnd)) continue;
                for (LabelNode l : jumpTargetsOf(arr[i])) {
                    if (deadLabels.contains(l)) { extJump = true; break; }
                }
                if (extJump) break;
            }
            if (extJump) { System.out.println("  [ISO SKIP - extJump] " + cn.name); continue; }

            // Check if arrVar / keyVar are read outside [start..putEnd] U [trampStart..trampEnd]
            List<Integer> arrReads = new ArrayList<>();
            boolean keyRead = false;
            for (int i = 0; i < arr.length; i++) {
                if ((i >= start && i <= putEnd) || (i >= trampStart && i <= trampEnd)) continue;
                if (arr[i] instanceof VarInsnNode v) {
                    if (v.getOpcode() == Opcodes.ALOAD && v.var == arrVar) arrReads.add(i);
                    if (v.getOpcode() == Opcodes.LLOAD && v.var == keyVar) keyRead = true;
                }
            }
            // Fold constant `ALOAD arrVar; intConst idx; LALOAD` reads anywhere outside the removed ranges
            boolean allConst = true;
            List<int[]> constSites = new ArrayList<>();
            for (int rIdx : arrReads) {
                int cIdx = nextRealIdx(arr, rIdx + 1);
                int lIdx = cIdx >= 0 ? nextRealIdx(arr, cIdx + 1) : -1;
                Integer elem = cIdx >= 0 ? intConst(arr[cIdx]) : null;
                if (elem != null && elem >= 0 && elem < values.length && lIdx >= 0 && arr[lIdx].getOpcode() == Opcodes.LALOAD) {
                    constSites.add(new int[]{rIdx, cIdx, lIdx, elem});
                } else {
                    allConst = false;
                }
            }
            if (allConst && !constSites.isEmpty()) {
                for (int[] s : constSites) {
                    cl.instructions.set(arr[s[0]], new LdcInsnNode(values[s[3]]));
                    cl.instructions.remove(arr[s[1]]);
                    cl.instructions.remove(arr[s[2]]);
                }
                arrReads.clear();
            }

            // Build clean replacement before `arr[start]`
            InsnList repl = new InsnList();
            if (keyRead) {
                repl.add(new LdcInsnNode(key));
                repl.add(new VarInsnNode(Opcodes.LSTORE, keyVar));
            }
            if (!arrReads.isEmpty()) {
                repl.add(pushInt(values.length));
                repl.add(new IntInsnNode(Opcodes.NEWARRAY, Opcodes.T_LONG));
                for (int k = 0; k < values.length; k++) {
                    repl.add(new InsnNode(Opcodes.DUP));
                    repl.add(pushInt(k));
                    repl.add(new LdcInsnNode(values[k]));
                    repl.add(new InsnNode(Opcodes.LASTORE));
                }
                repl.add(new VarInsnNode(Opcodes.ASTORE, arrVar));
                isoFolded++;
            } else {
                isoStripped++;
            }
            cl.instructions.insertBefore(arr[start], repl);

            // Remove [start..putEnd] and [trampStart..trampEnd] (note: keep GOTO right before trampStart, which
            // jumps to after trampEnd, and CFG cleanup will drop it cleanly!)
            for (int i = start; i <= putEnd; i++) {
                if (arr[i] instanceof LabelNode) continue;
                cl.instructions.remove(arr[i]);
            }
            for (int i = trampStart; i <= trampEnd; i++) {
                if (arr[i] instanceof LabelNode) continue;
                cl.instructions.remove(arr[i]);
            }
            // Wait: if the GOTO right before trampStart is dead-jumping to after trampEnd, CFG cleanup removes it.
            // Wait: verify `arr[trampStart]` had no fallthrough from before (it always has a preceding GOTO!).
            if (arrFieldName != null) {
                final String fn = arrFieldName;
                cn.fields.removeIf(f -> f.name.equals(fn) && f.desc.equals("[J"));
                isoLongFieldsRemoved++;
            }
        }
    }

    static long[] emulateIsoLongArray(AbstractInsnNode[] arr, int start, int end, long key) {
        int arrLen = -1;
        for (int i = start; i <= end; i++) {
            if (arr[i] instanceof IntInsnNode ii && ii.getOpcode() == Opcodes.NEWARRAY && ii.operand == Opcodes.T_LONG) {
                int p = prevRealIdx(arr, i - 1);
                Integer n = p >= 0 ? intConst(arr[p]) : null;
                if (n != null) arrLen = n;
                break;
            }
        }
        if (arrLen <= 0 || arrLen > 1024) return null;
        long[] out = new long[arrLen];
        int pos = 0;
        for (int i = start; i <= end; i++) {
            if (arr[i] instanceof LdcInsnNode l && l.cst instanceof String s && !"ISO-8859-1".equals(s)) {
                byte[] b = s.getBytes(StandardCharsets.ISO_8859_1);
                if (b.length % 8 != 0) return null;
                for (int off = 0; off < b.length; off += 8) {
                    if (pos >= arrLen) return null;
                    long v = ((long)(b[off] & 0xFF) << 56)
                           | ((long)(b[off+1] & 0xFF) << 48)
                           | ((long)(b[off+2] & 0xFF) << 40)
                           | ((long)(b[off+3] & 0xFF) << 32)
                           | ((long)(b[off+4] & 0xFF) << 24)
                           | ((long)(b[off+5] & 0xFF) << 16)
                           | ((long)(b[off+6] & 0xFF) << 8)
                           | ((long)(b[off+7] & 0xFF));
                    out[pos++] = v ^ key;
                }
            }
        }
        return pos == arrLen ? out : null;
    }

    // ---- Pass 2: Fold ZKM long-XOR trampoline blocks in <clinit> ----
    static void passFoldLongXorClinits(Map<String, Integer> fieldReads) {
        for (ClassNode cn : classes.values()) {
            MethodNode cl = getMethod(cn, "<clinit>", "()V");
            if (cl == null) continue;
            AbstractInsnNode[] arr = cl.instructions.toArray();
            int[] rm = realIndices(arr);
            List<int[]> matches = new ArrayList<>();
            List<Long> foldedVals = new ArrayList<>();
            List<FieldInsnNode> targets = new ArrayList<>();
            for (int r = 0; r + 14 < rm.length; r++) {
                if (!(arr[rm[r]] instanceof LdcInsnNode lk) || !(lk.cst instanceof Long key)) continue;
                if (!(arr[rm[r+1]] instanceof VarInsnNode vs) || vs.getOpcode() != Opcodes.LSTORE) continue;
                if (!(arr[rm[r+2]] instanceof LdcInsnNode lv) || !(lv.cst instanceof Long val)) continue;
                if (arr[rm[r+3]].getOpcode() != Opcodes.ICONST_M1) continue;
                if (arr[rm[r+4]].getOpcode() != Opcodes.GOTO) continue;
                if (!(arr[rm[r+5]] instanceof FieldInsnNode fi) || fi.getOpcode() != Opcodes.PUTSTATIC || !fi.desc.equals("J")) continue;
                if (arr[rm[r+6]].getOpcode() != Opcodes.GOTO) continue;
                if (arr[rm[r+7]].getOpcode() != Opcodes.DUP_X2) continue;
                if (arr[rm[r+8]].getOpcode() != Opcodes.POP) continue;
                if (!(arr[rm[r+9]] instanceof VarInsnNode vl) || vl.getOpcode() != Opcodes.LLOAD || vl.var != vs.var) continue;
                if (arr[rm[r+10]].getOpcode() != Opcodes.LXOR) continue;
                // NOTE: bytecode opcode 93 = DUP2_X1, 88 = POP2, 87 = POP!
                if (arr[rm[r+11]].getOpcode() != Opcodes.DUP2_X1) continue;
                if (arr[rm[r+12]].getOpcode() != Opcodes.POP2) continue;
                if (arr[rm[r+13]].getOpcode() != Opcodes.POP) continue;
                if (arr[rm[r+14]].getOpcode() != Opcodes.GOTO) continue;

                int s = rm[r], e = rm[r+14];
                boolean vUsedElsewhere = false;
                for (int k = 0; k < arr.length; k++) {
                    if (k >= s && k <= e) continue;
                    if (arr[k] instanceof VarInsnNode vx && vx.var == vs.var
                        && (vx.getOpcode() == Opcodes.LLOAD || vx.getOpcode() == Opcodes.ILOAD || vx.getOpcode() == Opcodes.ALOAD)) {
                        vUsedElsewhere = true; break;
                    }
                }
                if (vUsedElsewhere) continue;
                matches.add(new int[]{s, e});
                foldedVals.add(val ^ key);
                targets.add(fi);
                r += 14;
            }
            if (matches.isEmpty()) continue;
            for (int m = 0; m < matches.size(); m++) {
                int s = matches.get(m)[0], e = matches.get(m)[1];
                FieldInsnNode fi = targets.get(m);
                long val = foldedVals.get(m);
                int reads = fieldReads.getOrDefault(fi.owner + "." + fi.name + ":J", 0);
                FieldNode fn = (fi.owner.equals(cn.name) && reads == 0) ? getField(cn, fi.name, "J") : null;
                boolean canRemove = fn != null && (fn.access & Opcodes.ACC_PUBLIC) == 0
                    && countFieldWrites(fi.owner, fi.name, "J") == 1;
                if (canRemove) {
                    cn.fields.remove(fn);
                    longXorDeadRemoved++;
                } else {
                    InsnList rep = new InsnList();
                    rep.add(new LdcInsnNode(val));
                    rep.add(new FieldInsnNode(Opcodes.PUTSTATIC, fi.owner, fi.name, fi.desc));
                    cl.instructions.insertBefore(arr[s], rep);
                }
                for (int k = s; k <= e; k++) {
                    if (arr[k] instanceof LabelNode) continue;
                    cl.instructions.remove(arr[k]);
                }
                longXorFolded++;
            }
        }
    }

    // ---- Pass 3: Statically emulate o2.<clinit> table + o2.a(II) & inline all 237 calls ----
    static void passInlineO2() {
        ClassNode o2 = classes.get("o2");
        if (o2 == null) return;
        MethodNode cl = getMethod(o2, "<clinit>", "()V");
        MethodNode ma = getMethod(o2, "a", "(II)Ljava/lang/String;");
        if (cl == null || ma == null) return;

        AbstractInsnNode[] clArr = cl.instructions.toArray();
        int putL = -1, putK = -1;
        for (int k = 0; k < clArr.length; k++) {
            if (clArr[k] instanceof FieldInsnNode fi && fi.getOpcode() == Opcodes.PUTSTATIC && fi.owner.equals("o2") && fi.name.equals("l")) putL = k;
            if (clArr[k] instanceof FieldInsnNode fi && fi.getOpcode() == Opcodes.PUTSTATIC && fi.owner.equals("o2") && fi.name.equals("k")) putK = k;
        }
        if (putL < 0 || putK <= putL) { System.out.println("  [O2 SKIP] missing putL/putK"); return; }

        try {
            // Run o2.<clinit> prefix [0..putK-1] in an isolated stub class — note we copy ALL labels
            // (including those after putK) into lmap so jumps inside the loop never get null!
            // Actually even better: clone the ENTIRE clinit prefix up to putK, redirect the exit
            // target of TS[0..235] / L_afterTable to `PUTSTATIC k; RETURN`!
            LabelNode exitLabel = (clArr[putK - 2] instanceof LabelNode lb) ? lb : null;
            // Find the exact label right before `LDC 49451; PUTSTATIC o2.k`
            int kPushIdx = prevRealIdx(clArr, putK - 1);
            int kLblIdx = kPushIdx - 1;
            while (kLblIdx >= 0 && !(clArr[kLblIdx] instanceof LabelNode)) kLblIdx--;
            LabelNode kStartLbl = (kLblIdx >= 0) ? (LabelNode) clArr[kLblIdx] : null;
            if (kStartLbl == null) { System.out.println("  [O2 SKIP] no kStartLbl"); return; }

            ClassNode stub = new ClassNode();
            stub.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC, "O2DecStub", null, "java/lang/Object", null);
            stub.fields.add(new FieldNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "i", "[Ljava/lang/String;", null, null));
            stub.fields.add(new FieldNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "l", "[Ljava/lang/String;", null, null));

            // Method init() initializes i[] and l[] by running [0..kLblIdx] and returning at kStartLbl!
            MethodNode initM = new MethodNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "init", "()V", null, null);
            Map<LabelNode, LabelNode> lmap = new IdentityHashMap<>();
            for (AbstractInsnNode n : clArr) if (n instanceof LabelNode lb) lmap.put(lb, new LabelNode());
            for (int k = 0; k < kLblIdx; k++) {
                AbstractInsnNode n = clArr[k];
                if (n instanceof FrameNode || n instanceof LineNumberNode) continue;
                AbstractInsnNode c = n.clone(lmap);
                if (c instanceof FieldInsnNode fi && fi.owner.equals("o2")) fi.owner = "O2DecStub";
                if (c instanceof MethodInsnNode mi && mi.owner.equals("o2")) mi.owner = "O2DecStub";
                initM.instructions.add(c);
            }
            initM.instructions.add(lmap.get(kStartLbl));
            initM.instructions.add(new InsnNode(Opcodes.RETURN));
            stub.methods.add(initM);

            // Method a(II) copied from o2.a(II)
            MethodNode decM = new MethodNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "a", "(II)Ljava/lang/String;", null, null);
            ma.accept(decM);
            for (AbstractInsnNode n = decM.instructions.getFirst(); n != null; n = n.getNext()) {
                if (n instanceof FieldInsnNode fi && fi.owner.equals("o2")) fi.owner = "O2DecStub";
                if (n instanceof MethodInsnNode mi && mi.owner.equals("o2")) mi.owner = "O2DecStub";
            }
            stub.methods.add(decM);

            ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
            stub.accept(cw);
            Class<?> cls = new ClassLoader(FullDeobf6.class.getClassLoader()) {
                Class<?> def(byte[] b) { return defineClass("O2DecStub", b, 0, b.length); }
            }.def(cw.toByteArray());
            cls.getMethod("init").invoke(null);
            java.lang.reflect.Method dec = cls.getMethod("a", int.class, int.class);

            // Sanity-check one call first
            String sample = (String) dec.invoke(null, -19519, 27708);
            System.out.println("  [O2 SAMPLE] a(-19519, 27708) = \"" + sample + "\"");

            for (ClassNode cn : classes.values()) {
                for (MethodNode m : cn.methods) {
                    AbstractInsnNode[] arr = m.instructions.toArray();
                    int[] rm = realIndices(arr);
                    for (int r = 2; r < rm.length; r++) {
                        if (arr[rm[r]] instanceof MethodInsnNode mi
                            && mi.owner.equals("o2") && mi.name.equals("a") && mi.desc.equals("(II)Ljava/lang/String;")) {
                            Integer p1 = intConst(arr[rm[r-2]]);
                            Integer p2 = intConst(arr[rm[r-1]]);
                            if (p1 == null || p2 == null) continue;
                            String s = (String) dec.invoke(null, p1, p2);
                            m.instructions.insertBefore(arr[rm[r-2]], new LdcInsnNode(s));
                            m.instructions.remove(arr[rm[r-2]]);
                            m.instructions.remove(arr[rm[r-1]]);
                            m.instructions.remove(arr[rm[r]]);
                            o2Inlined++;
                        }
                    }
                }
            }
            // Verify 0 remaining refs to o2.a(II), o2.i, o2.l
            int remRefs = 0;
            for (ClassNode cn : classes.values()) {
                for (MethodNode m : cn.methods) {
                    if (cn == o2 && (m == cl || m == ma)) continue;
                    for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                        if (n instanceof MethodInsnNode mi && mi.owner.equals("o2") && mi.name.equals("a") && mi.desc.equals("(II)Ljava/lang/String;")) remRefs++;
                        if (n instanceof FieldInsnNode fi && fi.owner.equals("o2") && (fi.name.equals("i") || fi.name.equals("l"))) remRefs++;
                    }
                }
            }
            // Also verify no jump from [kLblIdx..end] enters [0..kLblIdx-1] and no TCB covers [0..kLblIdx-1]
            Set<LabelNode> preLabels = new HashSet<>();
            for (int k = 0; k < kLblIdx; k++) if (clArr[k] instanceof LabelNode lb) preLabels.add(lb);
            boolean jumpBack = false;
            for (int k = kLblIdx; k < clArr.length; k++) {
                for (LabelNode lb : jumpTargetsOf(clArr[k])) if (preLabels.contains(lb)) jumpBack = true;
            }
            boolean tcbHit = false;
            for (TryCatchBlockNode tcb : cl.tryCatchBlocks) {
                if (preLabels.contains(tcb.start) || preLabels.contains(tcb.end) || preLabels.contains(tcb.handler)) tcbHit = true;
            }
            if (remRefs == 0 && !jumpBack && !tcbHit) {
                for (int k = 0; k < kLblIdx; k++) {
                    cl.instructions.remove(clArr[k]);
                }
                o2.methods.remove(ma);
                o2.fields.removeIf(f -> f.name.equals("i") || f.name.equals("l"));
                o2TableCleaned = 1;
            } else {
                System.out.println("  [O2 CLEAN SKIP] remRefs=" + remRefs + " jumpBack=" + jumpBack + " tcbHit=" + tcbHit);
            }
        } catch (Throwable t) {
            System.out.println("  [O2 ERR] " + t);
            t.printStackTrace();
        }
    }

    // ---- Pass 4: CFG cleanup ----
    static void passCleanupCFG() {
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                if (m.instructions.size() == 0) continue;
                boolean changed = true;
                int iter = 0;
                while (changed && iter++ < 8) {
                    changed = false;
                    // Remove dead goto to immediately following label
                    for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                        AbstractInsnNode next = n.getNext();
                        if (n.getOpcode() == Opcodes.GOTO) {
                            LabelNode tgt = ((JumpInsnNode) n).label;
                            AbstractInsnNode cur = n.getNext();
                            boolean fallsThrough = false;
                            while (cur != null && cur.getOpcode() < 0) {
                                if (cur == tgt) { fallsThrough = true; break; }
                                cur = cur.getNext();
                            }
                            if (fallsThrough) {
                                m.instructions.remove(n);
                                deadGotoRemoved++;
                                changed = true;
                            }
                        }
                        n = next;
                    }
                    // Thread jumps to jumps
                    for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                        if (n instanceof JumpInsnNode j) {
                            LabelNode cur = j.label;
                            Set<LabelNode> seen = new HashSet<>();
                            while (seen.add(cur)) {
                                AbstractInsnNode nr = nextReal(cur);
                                if (nr != null && nr.getOpcode() == Opcodes.GOTO) cur = ((JumpInsnNode) nr).label;
                                else break;
                            }
                            if (cur != j.label) {
                                j.label = cur;
                                redundantJumpFolded++;
                                changed = true;
                            }
                        }
                    }
                    int rem = removeUnreachable(m);
                    if (rem > 0) { deadBlocksRemoved += rem; changed = true; }
                    m.tryCatchBlocks.removeIf(tcb -> {
                        AbstractInsnNode cur = tcb.start;
                        while (cur != null && cur != tcb.end) {
                            if (cur.getOpcode() >= 0) return false;
                            cur = cur.getNext();
                        }
                        return true;
                    });
                }
            }
        }
    }

    static int removeUnreachable(MethodNode m) {
        Set<AbstractInsnNode> reach = new HashSet<>();
        Deque<AbstractInsnNode> q = new ArrayDeque<>();
        AbstractInsnNode first = m.instructions.getFirst();
        if (first != null) { reach.add(first); q.add(first); }
        for (TryCatchBlockNode tcb : m.tryCatchBlocks) {
            if (reach.add(tcb.handler)) q.add(tcb.handler);
        }
        while (!q.isEmpty()) {
            AbstractInsnNode n = q.poll();
            for (AbstractInsnNode s : successors(n)) {
                if (s != null && reach.add(s)) q.add(s);
            }
        }
        int removed = 0;
        Set<LabelNode> tcbLabels = new HashSet<>();
        for (TryCatchBlockNode tcb : m.tryCatchBlocks) { tcbLabels.add(tcb.start); tcbLabels.add(tcb.end); tcbLabels.add(tcb.handler); }
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
            AbstractInsnNode next = n.getNext();
            if (!reach.contains(n)) {
                if (n instanceof LabelNode && tcbLabels.contains(n)) { n = next; continue; }
                if (n.getOpcode() >= 0) removed++;
                m.instructions.remove(n);
            }
            n = next;
        }
        return removed;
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
        } else if (!isEnd(op) && n.getNext() != null) {
            out.add(n.getNext());
        }
        return out;
    }
    static boolean isEnd(int op) {
        return op == Opcodes.IRETURN || op == Opcodes.LRETURN || op == Opcodes.FRETURN || op == Opcodes.DRETURN
            || op == Opcodes.ARETURN || op == Opcodes.RETURN || op == Opcodes.ATHROW || op == Opcodes.RET;
    }
    static List<LabelNode> jumpTargetsOf(AbstractInsnNode n) {
        if (n instanceof JumpInsnNode j) return List.of(j.label);
        if (n instanceof TableSwitchInsnNode ts) { List<LabelNode> l = new ArrayList<>(ts.labels); l.add(ts.dflt); return l; }
        if (n instanceof LookupSwitchInsnNode ls) { List<LabelNode> l = new ArrayList<>(ls.labels); l.add(ls.dflt); return l; }
        return List.of();
    }

    static byte[] writeClassSafe(ClassNode cn, byte[] origBytes) {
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
                return origBytes;
            }
        }
    }

    static Map<String, Integer> countFieldReads() {
        Map<String, Integer> m = new HashMap<>();
        for (ClassNode cn : classes.values()) {
            for (MethodNode mn : cn.methods) {
                for (AbstractInsnNode n = mn.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n instanceof FieldInsnNode fi && fi.getOpcode() == Opcodes.GETSTATIC) {
                        m.merge(fi.owner + "." + fi.name + ":" + fi.desc, 1, Integer::sum);
                    }
                }
            }
        }
        return m;
    }
    static int countFieldWrites(String owner, String name, String desc) {
        int c = 0;
        for (ClassNode cn : classes.values()) {
            for (MethodNode mn : cn.methods) {
                for (AbstractInsnNode n = mn.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n instanceof FieldInsnNode fi && fi.getOpcode() == Opcodes.PUTSTATIC
                        && fi.owner.equals(owner) && fi.name.equals(name) && fi.desc.equals(desc)) c++;
                }
            }
        }
        return c;
    }
    static MethodNode getMethod(ClassNode cn, String name, String desc) {
        for (MethodNode m : cn.methods) if (m.name.equals(name) && m.desc.equals(desc)) return m;
        return null;
    }
    static FieldNode getField(ClassNode cn, String name, String desc) {
        for (FieldNode f : cn.fields) if (f.name.equals(name) && f.desc.equals(desc)) return f;
        return null;
    }
    static boolean hasLdc(MethodNode m, String s) {
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext())
            if (n instanceof LdcInsnNode l && s.equals(l.cst)) return true;
        return false;
    }
    static int[] realIndices(AbstractInsnNode[] arr) {
        int c = 0;
        for (AbstractInsnNode n : arr) if (n.getOpcode() >= 0) c++;
        int[] out = new int[c];
        int p = 0;
        for (int i = 0; i < arr.length; i++) if (arr[i].getOpcode() >= 0) out[p++] = i;
        return out;
    }
    static int nextRealIdx(AbstractInsnNode[] arr, int from) {
        for (int i = from; i < arr.length; i++) if (arr[i].getOpcode() >= 0) return i;
        return -1;
    }
    static int prevRealIdx(AbstractInsnNode[] arr, int from) {
        for (int i = from; i >= 0; i--) if (arr[i].getOpcode() >= 0) return i;
        return -1;
    }
    static AbstractInsnNode nextReal(AbstractInsnNode n) {
        n = n.getNext();
        while (n != null && n.getOpcode() < 0) n = n.getNext();
        return n;
    }
    static Integer intConst(AbstractInsnNode n) {
        int op = n.getOpcode();
        if (op >= Opcodes.ICONST_M1 && op <= Opcodes.ICONST_5) return op - Opcodes.ICONST_0;
        if (n instanceof IntInsnNode i && (op == Opcodes.BIPUSH || op == Opcodes.SIPUSH)) return i.operand;
        if (n instanceof LdcInsnNode l && l.cst instanceof Integer iv) return iv;
        return null;
    }
    static AbstractInsnNode pushInt(int v) {
        if (v >= -1 && v <= 5) return new InsnNode(Opcodes.ICONST_0 + v);
        if (v >= Byte.MIN_VALUE && v <= Byte.MAX_VALUE) return new IntInsnNode(Opcodes.BIPUSH, v);
        if (v >= Short.MIN_VALUE && v <= Short.MAX_VALUE) return new IntInsnNode(Opcodes.SIPUSH, v);
        return new LdcInsnNode(v);
    }
    static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192]; int r;
        while ((r = in.read(buf)) != -1) bos.write(buf, 0, r);
        return bos.toByteArray();
    }
}
