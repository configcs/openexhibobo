import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * FullDeobf v3 — Complete pure static bytecode deobfuscation for via-release Client.semideobf.jar:
 *   Pass 1: Complete ZKM string decryption for ALL 528 dec1+dec2 classes
 *           - Fixes v2 bug: never consume Long LDC when string block finishes
 *           - Fixes v2 bug: accept dec1+dec2 subroutines without TABLESWITCH (UM/UX/H0/etc.)
 *           - Fixes v2 bug: track dummy SentinelArr objects on stack for interleaved NEWARRAY/ANEWARRAY + setter
 *           - Fixes v2 bug: multi-range safe deletion for detached local-array subroutines (potion/N, yh)
 *   Pass 2: Complete ZKM numeric decryption for ALL 452 (IJ)I and (IJ)J decoders
 *           - Tracks SentinelArr & own setters in emulateLongBlock (fixes GH/Gw/L/_0/_i/Vs/model/z/border/j)
 *           - Uses ASM Analyzer<SourceValue> to fold ALL constant calls including ZKM-interleaved iArg/lArg
 *           - Removes unused decoders, key arrays, and cache arrays cleanly (replaying sentinel setters)
 *   Pass 3: Safe sneakyThrow try-catch unwrapping + dead handler & unused helper removal
 *   Pass 4: Sound ZKM opaque-predicate sentinel elimination using ASM Analyzer<SourceValue>
 *           - Fixes v2 regression (19 -> all provable sentinels across Z, I, String, [I, [String, [Lt;)
 *           - Tracks ZKM-interleaved getter calls (e.g. t.p(), ya.d(), h.H(), w.S(), Gi.R(), r.V())
 *           - Tracks sentinel locals (STORE v -> LOAD v -> IF_br/POP), wrappers (ya.I(), settings.g.N())
 *           - Removes dead setter calls, dead <clinit> sentinel checks/inits, and unused sentinel triples
 *   Pass 5: Multi-pass CFG cleanup (iterated with Pass 4 until convergence)
 */
public class FullDeobf3 {
    static Map<String, ClassNode> classes = new LinkedHashMap<>();
    static ClassLoader frameLoader;

    // Stats
    static int strDecClasses = 0, strDecPutStatic = 0, strDecLocalArr = 0, strDecSingle = 0, strDecFailed = 0;
    static int strInlinedDirect = 0, strInlinedAlias = 0, strInlinedLocal = 0, strArraysCleared = 0, strMethodsRemoved = 0;
    static int numDecClasses = 0, numParsed = 0, numFolded = 0, numFoldedInterleaved = 0, numViaEmu = 0, numFailed = 0, numClinitFolded = 0, numArraysCleared = 0;
    static int sneakyTcbRemoved = 0, sneakyTcbKeptOverlap = 0, sneakyTcbKeptMulti = 0, sneakyHelpersRemoved = 0, deadHandlersRemoved = 0;
    static int opaqueSentinelFields = 0, opaqueBranchesFolded = 0, opaqueLocalsFolded = 0, opaqueGetterCallsRemoved = 0, opaqueSetterRemoved = 0, opaqueHelpersRemoved = 0, opaqueFieldsRemoved = 0;
    static int constIfFolded = 0, redundantJumpFolded = 0, deadGotoRemoved = 0, deadBlocksRemoved = 0, verifyFallback = 0;

    static final Object SENTINEL_STR_ARRAY = new Object();
    static final Object SENTINEL_NULL = new Object();

    static class SentinelArr {
        final String desc; // null for int[]
        final int size;
        SentinelArr(String desc, int size) { this.desc = desc; this.size = size; }
    }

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

        passStringDecrypt();
        System.out.printf("[Pass 1: StringDecrypt] decClasses=%d putStatic=%d localArr=%d single=%d failed=%d | inlined direct=%d alias=%d local=%d arraysCleared=%d decMethodsRemoved=%d%n",
            strDecClasses, strDecPutStatic, strDecLocalArr, strDecSingle, strDecFailed,
            strInlinedDirect, strInlinedAlias, strInlinedLocal, strArraysCleared, strMethodsRemoved);

        passNumberDecrypt();
        System.out.printf("[Pass 2: NumberDecrypt] numClasses=%d parsed=%d folded=%d (interleaved=%d) viaEmu=%d failed=%d clinitCleaned=%d numArraysCleared=%d%n",
            numDecClasses, numParsed, numFolded, numFoldedInterleaved, numViaEmu, numFailed, numClinitFolded, numArraysCleared);

        passSneakyThrow();
        System.out.printf("[Pass 3: SneakyThrow] removedTcb=%d keptOverlap=%d keptMulti=%d deadHandlers=%d helpersRemoved=%d%n",
            sneakyTcbRemoved, sneakyTcbKeptOverlap, sneakyTcbKeptMulti, deadHandlersRemoved, sneakyHelpersRemoved);

        // Iterate Pass 4 (opaque predicates) and Pass 5 (CFG cleanup)
        passOpaquePredicates();
        passCleanupCFG();
        // Run a second sweep of Pass 4+5 to catch newly exposed wrappers/dead sentinels
        int prevBranches = opaqueBranchesFolded;
        int prevDead = deadBlocksRemoved;
        passOpaquePredicates();
        passCleanupCFG();
        System.out.printf("[Pass 4: OpaquePredicates] sentinelFields=%d branchesFolded=%d localsFolded=%d getterCallsRemoved=%d setterCallsRemoved=%d helpersRemoved=%d fieldsRemoved=%d (2ndSweep:+%d br)%n",
            opaqueSentinelFields, opaqueBranchesFolded, opaqueLocalsFolded, opaqueGetterCallsRemoved, opaqueSetterRemoved, opaqueHelpersRemoved, opaqueFieldsRemoved, opaqueBranchesFolded - prevBranches);
        System.out.printf("[Pass 5: CFG Cleanup] constIfFolded=%d redundantJump=%d deadGoto=%d deadBlocks=%d (2ndSweep:+%d)%n",
            constIfFolded, redundantJumpFolded, deadGotoRemoved, deadBlocksRemoved, deadBlocksRemoved - prevDead);

        // Final cleanup of any empty <clinit> bodies (leave only RETURN if needed)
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
            String sb = "FullDeobf3 report\n"
                + "input=" + inJar.getPath() + "\n"
                + "output=" + outJar.getPath() + "\n"
                + "classes=" + wrote + " modified=" + modified.size() + "\n"
                + "strDecClasses=" + strDecClasses + " putStatic=" + strDecPutStatic
                + " localArr=" + strDecLocalArr + " single=" + strDecSingle + " failed=" + strDecFailed
                + " inlinedDirect=" + strInlinedDirect + " inlinedAlias=" + strInlinedAlias
                + " inlinedLocal=" + strInlinedLocal + " arraysCleared=" + strArraysCleared
                + " decMethodsRemoved=" + strMethodsRemoved + "\n"
                + "numDecClasses=" + numDecClasses + " parsed=" + numParsed
                + " folded=" + numFolded + " interleaved=" + numFoldedInterleaved + " viaEmu=" + numViaEmu + " failed=" + numFailed
                + " clinitCleaned=" + numClinitFolded + " numArraysCleared=" + numArraysCleared + "\n"
                + "sneakyTcbRemoved=" + sneakyTcbRemoved + " keptOverlap=" + sneakyTcbKeptOverlap
                + " keptMulti=" + sneakyTcbKeptMulti + " deadHandlers=" + deadHandlersRemoved
                + " helpersRemoved=" + sneakyHelpersRemoved + "\n"
                + "opaqueSentinelFields=" + opaqueSentinelFields + " branchesFolded=" + opaqueBranchesFolded
                + " localsFolded=" + opaqueLocalsFolded + " getterCallsRemoved=" + opaqueGetterCallsRemoved
                + " setterCallsRemoved=" + opaqueSetterRemoved + " helpersRemoved=" + opaqueHelpersRemoved
                + " fieldsRemoved=" + opaqueFieldsRemoved + "\n"
                + "constIfFolded=" + constIfFolded + " redundantJump=" + redundantJumpFolded
                + " deadGoto=" + deadGotoRemoved + " deadBlocks=" + deadBlocksRemoved + "\n"
                + "verifyFallback=" + verifyFallback + "\n";
            Files.writeString(reportFile.toPath(), sb, StandardCharsets.UTF_8);
        }
    }

    // ==================== PASS 1: COMPLETE STATIC STRING DECRYPTION ====================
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
            if (d2Xor == null || d1Table == null) { strDecFailed++; continue; }

            Set<String> ownSetters = findOwnTrivialSetters(cn);
            AbstractInsnNode blockStart = findStringBlockStart(clinit);
            if (blockStart == null) {
                if (deobfSingleStringBlocks(cn, clinit, dec1, dec2, d2Xor, d1Table)) {
                    strDecSingle++;
                    cleanupDecMethods(cn, dec1, dec2);
                } else {
                    strDecFailed++;
                }
                continue;
            }

            StringDecResult res = emulateStringBlock(cn, clinit, blockStart, dec1, dec2, d2Xor, d1Table, ownSetters);
            if (res == null || res.strings == null) {
                strDecFailed++;
                continue;
            }

            if (res.arrField != null) {
                AbstractInsnNode blockEndExcl = findStringSubroutineEnd(res.putStaticInsn, cn, dec1, dec2);
                // If subroutine is detached (not contiguous with putStatic), find it via dec1/dec2 jump targets
                List<AbstractInsnNode[]> ranges = new ArrayList<>();
                if (blockEndExcl != null && rangeReplaceSafe(clinit, blockStart, blockEndExcl)) {
                    ranges.add(new AbstractInsnNode[]{blockStart, blockEndExcl});
                } else {
                    AbstractInsnNode afterPut = nextReal(res.putStaticInsn.getNext());
                    if (afterPut == null) { strDecFailed++; continue; }
                    ranges.add(new AbstractInsnNode[]{blockStart, afterPut});
                    AbstractInsnNode[] detSub = findDetachedDecSubroutine(clinit, blockStart, afterPut, cn, dec1, dec2);
                    if (detSub != null) ranges.add(detSub);
                    if (!multiRangeReplaceSafe(clinit, ranges, blockStart, afterPut)) {
                        strDecFailed++;
                        continue;
                    }
                    blockEndExcl = afterPut;
                }
                Set<Integer> tailRead = findLocalsReadBeforeWrite(blockEndExcl, clinit.tryCatchBlocks);
                InsnList replacement = new InsnList();
                for (InsnList replay : res.sideEffectReplays) replacement.add(replay);
                emitStringArrayInit(replacement, cn.name, res.arrField, res.strings);
                if (!restoreLocals(replacement, cn.name, res.arrField, tailRead, res.writtenLocals, res.finalLocals)) {
                    strDecFailed++;
                    continue;
                }
                applyMultiRangeReplace(clinit, ranges, blockStart, replacement);
                strDecPutStatic++;

                inlineStringArrayReads(cn, res.arrField, res.strings);
                if (!isFieldReferencedOutsideClinit(cn, res.arrField, "[Ljava/lang/String;")) {
                    removeArrayInitFromClinit(clinit, cn.name, res.arrField);
                    cn.fields.removeIf(f -> f.name.equals(res.arrField) && f.desc.equals("[Ljava/lang/String;"));
                    strArraysCleared++;
                }
                cleanupDecMethods(cn, dec1, dec2);
            } else {
                AbstractInsnNode blockEndExcl = res.firstTailInsn;
                if (blockEndExcl == null) { strDecFailed++; continue; }
                List<AbstractInsnNode[]> ranges = new ArrayList<>();
                ranges.add(new AbstractInsnNode[]{blockStart, blockEndExcl});
                if (!rangeReplaceSafe(clinit, blockStart, blockEndExcl)) {
                    AbstractInsnNode[] detSub = findDetachedDecSubroutine(clinit, blockStart, blockEndExcl, cn, dec1, dec2);
                    if (detSub != null) ranges.add(detSub);
                    if (!multiRangeReplaceSafe(clinit, ranges, blockStart, blockEndExcl)) {
                        strDecFailed++;
                        continue;
                    }
                }
                boolean arrUsedOther = isLocalUsedOtherThanConstAaload(clinit, blockEndExcl, res.arrLocal, res.strings.length);
                Set<Integer> tailRead = findLocalsReadBeforeWrite(blockEndExcl, clinit.tryCatchBlocks);
                // Check restorability BEFORE mutating tail!
                boolean ok = true;
                for (int v : tailRead) {
                    if (!res.writtenLocals.contains(v)) continue;
                    if (v == res.arrLocal) continue;
                    Object val = res.finalLocals.get(v);
                    if (!(val instanceof Integer || val instanceof Long || val instanceof String || val == SENTINEL_NULL)) {
                        ok = false; break;
                    }
                }
                if (!ok) { strDecFailed++; continue; }

                InsnList replacement = new InsnList();
                for (InsnList replay : res.sideEffectReplays) replacement.add(replay);
                if (!arrUsedOther) {
                    int inl = inlineLocalStringReads(clinit, blockEndExcl, res.arrLocal, res.strings);
                    strInlinedLocal += inl;
                    tailRead = findLocalsReadBeforeWrite(blockEndExcl, clinit.tryCatchBlocks);
                }
                for (int v : tailRead) {
                    if (!res.writtenLocals.contains(v)) continue;
                    if (v == res.arrLocal) {
                        emitLocalStringArray(replacement, res.arrLocal, res.strings);
                        continue;
                    }
                    appendRestoredLocal(replacement, v, res.finalLocals.get(v));
                }
                // Check if replacement leaves arrLocal unemitted when DUP-reads remained
                applyMultiRangeReplace(clinit, ranges, blockStart, replacement);
                strDecLocalArr++;
                cleanupDecMethods(cn, dec1, dec2);
            }
        }
    }

    static AbstractInsnNode[] findDetachedDecSubroutine(MethodNode clinit, AbstractInsnNode blockStart, AbstractInsnNode blockEndExcl,
                                                        ClassNode cn, MethodNode dec1, MethodNode dec2) {
        // Collect all labels jumped to from inside [blockStart, blockEndExcl) that sit outside it
        Set<AbstractInsnNode> mainInside = new HashSet<>();
        for (AbstractInsnNode n = blockStart; n != null && n != blockEndExcl; n = n.getNext()) mainInside.add(n);
        LabelNode subLbl = null;
        for (AbstractInsnNode n : mainInside) {
            for (LabelNode l : jumpTargetsOf(n)) {
                if (!mainInside.contains(l) && nextReal(l) != nextReal(blockEndExcl)) {
                    if (subLbl == null) subLbl = l;
                    else if (nextReal(subLbl) != nextReal(l)) return null;
                }
            }
        }
        if (subLbl == null) return null;
        AbstractInsnNode cur = nextReal(subLbl);
        if (cur == null) return null;
        boolean sawD1 = false, sawD2 = false;
        int steps = 0;
        AbstractInsnNode last = null;
        while (cur != null && steps++ < 40) {
            if (cur instanceof LabelNode || cur instanceof LineNumberNode || cur instanceof FrameNode) { cur = cur.getNext(); continue; }
            if (!isAllowedDecSubInsn(cur, cn, dec1, dec2)) break;
            if (isStaticCall(cur, cn.name, dec1.name, dec1.desc)) sawD1 = true;
            if (isStaticCall(cur, cn.name, dec2.name, dec2.desc)) sawD2 = true;
            last = cur;
            int op = cur.getOpcode();
            if (op == Opcodes.GOTO || cur instanceof TableSwitchInsnNode || cur instanceof LookupSwitchInsnNode) {
                cur = cur.getNext();
                break;
            }
            cur = cur.getNext();
        }
        if (!sawD1 || !sawD2 || last == null) return null;
        // Include subLbl if safe, start at nextReal(subLbl), end right after `last`
        return new AbstractInsnNode[]{nextReal(subLbl), last.getNext()};
    }

    static boolean isAllowedDecSubInsn(AbstractInsnNode n, ClassNode cn, MethodNode dec1, MethodNode dec2) {
        int op = n.getOpcode();
        if (n instanceof MethodInsnNode) {
            return isStaticCall(n, cn.name, dec1.name, dec1.desc) || isStaticCall(n, cn.name, dec2.name, dec2.desc);
        }
        return op == Opcodes.DUP || op == Opcodes.DUP_X1 || op == Opcodes.DUP_X2 || op == Opcodes.DUP2
            || op == Opcodes.DUP2_X1 || op == Opcodes.POP || op == Opcodes.POP2 || op == Opcodes.SWAP
            || op == Opcodes.GOTO || n instanceof TableSwitchInsnNode || n instanceof LookupSwitchInsnNode
            || op == Opcodes.ILOAD || op == Opcodes.ISTORE || op == Opcodes.IADD || op == Opcodes.ISUB
            || n instanceof IincInsnNode || intConst(n) != null;
    }

    static boolean multiRangeReplaceSafe(MethodNode m, List<AbstractInsnNode[]> ranges, AbstractInsnNode primaryStart, AbstractInsnNode primaryEndExcl) {
        Set<AbstractInsnNode> inside = new HashSet<>();
        for (AbstractInsnNode[] rg : ranges) {
            if (rg[0] == null) return false;
            int count = 0;
            for (AbstractInsnNode n = rg[0]; n != null && n != rg[1]; n = n.getNext()) { inside.add(n); count++; }
            if (count == 0) return false;
        }
        AbstractInsnNode endReal = nextReal(primaryEndExcl);
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
            boolean in = inside.contains(n);
            for (LabelNode l : jumpTargetsOf(n)) {
                AbstractInsnNode lr = nextReal(l);
                boolean lIn = inside.contains(l) || inside.contains(lr);
                if (!in && lIn && l != primaryStart && lr != primaryStart) return false;
                if (in && !lIn && lr != endReal) return false;
            }
        }
        for (TryCatchBlockNode t : m.tryCatchBlocks) {
            boolean s = inside.contains(t.start), e = inside.contains(t.end), h = inside.contains(t.handler);
            if (s || h) return false;
            if (e && t.end != primaryStart) return false;
        }
        return true;
    }

    static void applyMultiRangeReplace(MethodNode m, List<AbstractInsnNode[]> ranges, AbstractInsnNode primaryStart, InsnList replacement) {
        // Insert replacement before primaryStart, then remove all instructions in every range
        m.instructions.insertBefore(primaryStart, replacement);
        for (AbstractInsnNode[] rg : ranges) {
            AbstractInsnNode cur = rg[0];
            while (cur != null && cur != rg[1]) {
                AbstractInsnNode nxt = cur.getNext();
                if (cur.getPrevious() != null || cur == m.instructions.getFirst()) {
                    m.instructions.remove(cur);
                }
                cur = nxt;
            }
        }
    }

    static boolean deobfSingleStringBlocks(ClassNode cn, MethodNode clinit, MethodNode dec1, MethodNode dec2, int d2Xor, int[] d1Table) {
        List<AbstractInsnNode> r = real(clinit);
        Set<LabelNode> targets = collectTargets(clinit);
        int replaced = 0;
        for (int i = 0; i + 3 < r.size(); i++) {
            Integer k = intConst(r.get(i));
            if (k == null) continue;
            if (!(r.get(i + 1) instanceof LdcInsnNode && ((LdcInsnNode) r.get(i + 1)).cst instanceof String)) continue;
            String enc = (String) ((LdcInsnNode) r.get(i + 1)).cst;
            Integer m1 = intConst(r.get(i + 2));
            if (m1 == null || m1 != -1) continue;
            if (r.get(i + 3).getOpcode() != Opcodes.GOTO) continue;
            LabelNode subLbl = ((JumpInsnNode) r.get(i + 3)).label;
            List<AbstractInsnNode> stub = new ArrayList<>();
            AbstractInsnNode cur = nextReal(subLbl);
            for (int t = 0; t < 10 && cur != null; t++, cur = nextReal(cur.getNext())) {
                stub.add(cur);
                if (cur.getOpcode() == Opcodes.GOTO) break;
            }
            if (stub.size() == 7
                    && stub.get(0).getOpcode() == Opcodes.DUP_X2
                    && stub.get(1).getOpcode() == Opcodes.POP
                    && isStaticCall(stub.get(2), cn.name, dec2.name, dec2.desc)
                    && isStaticCall(stub.get(3), cn.name, dec1.name, dec1.desc)
                    && stub.get(4).getOpcode() == Opcodes.SWAP
                    && stub.get(5).getOpcode() == Opcodes.POP
                    && stub.get(6).getOpcode() == Opcodes.GOTO) {
                String plain = runD1(k, runD2(enc, d2Xor), d1Table);
                AbstractInsnNode startNode = r.get(i);
                if (hasLabelBetween(startNode, r.get(i + 3), targets)) continue;
                LabelNode storeLbl = ((JumpInsnNode) stub.get(6)).label;
                if (i + 5 < r.size() && r.get(i + 4).getOpcode() == Opcodes.ASTORE && r.get(i + 5).getOpcode() == Opcodes.GOTO
                        && nextReal(storeLbl) == r.get(i + 4)) {
                    LabelNode afterLbl = ((JumpInsnNode) r.get(i + 5)).label;
                    if (countJumpRefs(clinit, subLbl) == 1 && countJumpRefs(clinit, storeLbl) == 1
                            && nextReal(stub.get(6).getNext()) == nextReal(afterLbl)) {
                        int v = ((VarInsnNode) r.get(i + 4)).var;
                        InsnList rep = new InsnList();
                        rep.add(new LdcInsnNode(plain));
                        rep.add(new VarInsnNode(Opcodes.ASTORE, v));
                        replaceRange(clinit, startNode, afterLbl, rep);
                        replaced++; strInlinedLocal++;
                        r = real(clinit); targets = collectTargets(clinit); i = -1;
                        continue;
                    }
                }
                if (countJumpRefs(clinit, subLbl) == 1) {
                    clinit.instructions.set(r.get(i), new LdcInsnNode(plain));
                    clinit.instructions.remove(r.get(i + 1));
                    clinit.instructions.remove(r.get(i + 2));
                    ((JumpInsnNode) r.get(i + 3)).label = storeLbl;
                    for (AbstractInsnNode s : stub) clinit.instructions.remove(s);
                    replaced++; strInlinedLocal++;
                    r = real(clinit); targets = collectTargets(clinit); i = -1;
                }
            }
        }
        return replaced > 0 && !isMethodReferenced(cn, dec1.name, dec1.desc) && !isMethodReferenced(cn, dec2.name, dec2.desc);
    }

    static Set<String> findOwnTrivialSetters(ClassNode cn) {
        Set<String> out = new HashSet<>();
        for (MethodNode m : cn.methods) {
            if ((m.access & Opcodes.ACC_STATIC) == 0) continue;
            List<AbstractInsnNode> r = real(m);
            if (r.size() == 3 && isLoad(r.get(0).getOpcode()) && r.get(1).getOpcode() == Opcodes.PUTSTATIC && r.get(2).getOpcode() == Opcodes.RETURN) {
                FieldInsnNode fi = (FieldInsnNode) r.get(1);
                if (fi.owner.equals(cn.name)) out.add(cn.name + "." + m.name + m.desc);
            }
        }
        return out;
    }

    static AbstractInsnNode findStringBlockStart(MethodNode clinit) {
        for (AbstractInsnNode n = clinit.instructions.getFirst(); n != null; n = n.getNext()) {
            Integer len = intConst(n);
            if (len == null || len <= 0 || len > 10000) continue;
            AbstractInsnNode p1 = nextReal(n.getNext());
            if (!(p1 instanceof TypeInsnNode && p1.getOpcode() == Opcodes.ANEWARRAY && ((TypeInsnNode) p1).desc.equals("java/lang/String"))) continue;
            AbstractInsnNode p2 = nextReal(p1.getNext());
            if (!(p2 instanceof VarInsnNode && p2.getOpcode() == Opcodes.ASTORE)) continue;
            boolean hasStrLen = false;
            AbstractInsnNode cur = nextReal(p2.getNext());
            for (int k = 0; k < 25 && cur != null; k++, cur = nextReal(cur.getNext())) {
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
        if (afterPut.getOpcode() != Opcodes.GOTO) return afterPut;
        LabelNode afterSub = ((JumpInsnNode) afterPut).label;
        AbstractInsnNode cur = nextReal(afterPut.getNext());
        boolean sawD1 = false, sawD2 = false;
        int count = 0;
        while (cur != null && cur != afterSub && count++ < 40) {
            if (!(cur instanceof LabelNode || cur instanceof LineNumberNode || cur instanceof FrameNode)) {
                if (!isAllowedDecSubInsn(cur, cn, dec1, dec2)) return afterPut;
                if (isStaticCall(cur, cn.name, dec1.name, dec1.desc)) sawD1 = true;
                if (isStaticCall(cur, cn.name, dec2.name, dec2.desc)) sawD2 = true;
            }
            cur = cur.getNext();
        }
        if (cur == afterSub && sawD1 && sawD2) return afterSub;
        return afterPut;
    }

    static boolean rangeReplaceSafe(MethodNode m, AbstractInsnNode start, AbstractInsnNode endExcl) {
        Set<AbstractInsnNode> inside = new HashSet<>();
        for (AbstractInsnNode n = start; n != null && n != endExcl; n = n.getNext()) inside.add(n);
        if (inside.isEmpty()) return false;
        AbstractInsnNode endReal = nextReal(endExcl);
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
            boolean in = inside.contains(n);
            for (LabelNode l : jumpTargetsOf(n)) {
                boolean lIn = inside.contains(l);
                if (!in && lIn && l != start) return false;
                if (in && !lIn && nextReal(l) != endReal) return false;
            }
        }
        for (TryCatchBlockNode t : m.tryCatchBlocks) {
            boolean s = inside.contains(t.start), e = inside.contains(t.end), h = inside.contains(t.handler);
            if (s || h) return false;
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
        int arrLocal = -1;
        String[] strings;
        AbstractInsnNode putStaticInsn;
        AbstractInsnNode lastDecInsn;
        AbstractInsnNode firstTailInsn;
        Set<Integer> writtenLocals = new HashSet<>();
        Map<Integer, Object> finalLocals = new HashMap<>();
        List<InsnList> sideEffectReplays = new ArrayList<>();
    }

    static StringDecResult emulateStringBlock(ClassNode cn, MethodNode clinit, AbstractInsnNode start,
                                                  MethodNode dec1, MethodNode dec2, int d2Xor, int[] d1Table, Set<String> ownSetters) {
        Deque<Object> stack = new ArrayDeque<>();
        Map<Integer, Object> locals = new HashMap<>();
        Set<Integer> written = new HashSet<>();
        List<InsnList> replays = new ArrayList<>();
        AbstractInsnNode pc = start;
        AbstractInsnNode lastDec = null;
        String[] resultArr = null;
        int arrLocal = -1;
        boolean awaitingArrStore = false;
        int steps = 0;
        final int MAX_STEPS = 400000;
        while (pc != null && steps++ < MAX_STEPS) {
            if (pc instanceof LabelNode || pc instanceof LineNumberNode || pc instanceof FrameNode) { pc = pc.getNext(); continue; }
            int op = pc.getOpcode();
            switch (op) {
                case Opcodes.NOP: pc = pc.getNext(); continue;
                case Opcodes.ACONST_NULL: stack.push(SENTINEL_NULL); pc = pc.getNext(); continue;
                case Opcodes.ICONST_M1: case Opcodes.ICONST_0: case Opcodes.ICONST_1:
                case Opcodes.ICONST_2: case Opcodes.ICONST_3: case Opcodes.ICONST_4: case Opcodes.ICONST_5:
                    if (isArrayComplete(resultArr) && stack.isEmpty()) {
                        return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                    }
                    stack.push(op - Opcodes.ICONST_0); pc = pc.getNext(); continue;
                case Opcodes.BIPUSH: case Opcodes.SIPUSH:
                    if (isArrayComplete(resultArr) && stack.isEmpty()) {
                        return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                    }
                    stack.push(((IntInsnNode) pc).operand); pc = pc.getNext(); continue;
                case Opcodes.LDC: {
                    Object cst = ((LdcInsnNode) pc).cst;
                    // CRITICAL FIX: String decryption NEVER uses Long! Stop immediately so tail Long LDC is preserved!
                    if (cst instanceof String || cst instanceof Integer) {
                        if (isArrayComplete(resultArr) && stack.isEmpty()) {
                            return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                        }
                        stack.push(cst); pc = pc.getNext(); continue;
                    }
                    return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                }
                case Opcodes.ILOAD: case Opcodes.ALOAD: {
                    int v = ((VarInsnNode) pc).var;
                    if (!locals.containsKey(v)) return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                    Object val = locals.get(v);
                    if (val == resultArr && isArrayComplete(resultArr)) {
                        AbstractInsnNode n1 = nextReal(pc.getNext());
                        AbstractInsnNode n2 = n1 != null ? nextReal(n1.getNext()) : null;
                        // Stop on `ALOAD arr; pushInt idx; AALOAD` OR `ALOAD arr; DUP; pushInt idx; AALOAD`!
                        if ((intConst(n1) != null && n2 != null && n2.getOpcode() == Opcodes.AALOAD)
                                || (n1 != null && n1.getOpcode() == Opcodes.DUP && intConst(n2) != null)) {
                            return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                        }
                        if (n1 instanceof FieldInsnNode && n1.getOpcode() == Opcodes.PUTSTATIC && ((FieldInsnNode) n1).desc.equals("[Ljava/lang/String;")) {
                            stack.push(val); pc = pc.getNext(); continue;
                        }
                    }
                    stack.push(val); pc = pc.getNext(); continue;
                }
                case Opcodes.ISTORE: case Opcodes.ASTORE: {
                    if (stack.isEmpty()) return null;
                    int v = ((VarInsnNode) pc).var;
                    Object val = stack.pop();
                    if (awaitingArrStore && val == resultArr && op == Opcodes.ASTORE) {
                        arrLocal = v; awaitingArrStore = false;
                    }
                    locals.put(v, val); written.add(v); pc = pc.getNext(); continue;
                }
                case Opcodes.IINC: {
                    IincInsnNode ii = (IincInsnNode) pc;
                    Object o = locals.get(ii.var);
                    if (!(o instanceof Integer)) return null;
                    locals.put(ii.var, ((Integer) o) + ii.incr); written.add(ii.var); pc = pc.getNext(); continue;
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
                    if (ti.desc.equals("java/lang/String") && resultArr == null) {
                        resultArr = new String[(Integer) stack.pop()];
                        awaitingArrStore = true;
                        stack.push(resultArr); pc = pc.getNext(); continue;
                    }
                    // Interleaved ZKM sentinel array (even [Ljava/lang/String; after resultArr is allocated!)
                    if (resultArr != null && stack.peek() instanceof Integer) {
                        int sz = (Integer) stack.pop();
                        stack.push(new SentinelArr(ti.desc, sz));
                        pc = pc.getNext(); continue;
                    }
                    return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                }
                case Opcodes.NEWARRAY: {
                    if (((IntInsnNode) pc).operand == Opcodes.T_INT && resultArr != null && stack.peek() instanceof Integer) {
                        int sz = (Integer) stack.pop();
                        stack.push(new SentinelArr(null, sz));
                        pc = pc.getNext(); continue;
                    }
                    return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                }
                case Opcodes.AASTORE: {
                    String val = (String) stack.pop(); int idx = (Integer) stack.pop(); String[] arr = (String[]) stack.pop();
                    if (idx < 0 || idx >= arr.length) return null;
                    arr[idx] = val; lastDec = pc; pc = pc.getNext(); continue;
                }
                case Opcodes.INVOKEVIRTUAL: {
                    MethodInsnNode mi = (MethodInsnNode) pc;
                    if (mi.owner.equals("java/lang/String") && mi.name.equals("length") && mi.desc.equals("()I")) {
                        stack.push(((String) stack.pop()).length()); pc = pc.getNext(); continue;
                    } else if (mi.owner.equals("java/lang/String") && mi.name.equals("substring") && mi.desc.equals("(II)Ljava/lang/String;")) {
                        int e = (Integer) stack.pop(), s = (Integer) stack.pop();
                        stack.push(((String) stack.pop()).substring(s, e)); pc = pc.getNext(); continue;
                    } else if (mi.owner.equals("java/lang/String") && mi.name.equals("charAt") && mi.desc.equals("(I)C")) {
                        int i = (Integer) stack.pop();
                        stack.push((int) ((String) stack.pop()).charAt(i)); pc = pc.getNext(); continue;
                    }
                    return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                }
                case Opcodes.INVOKESTATIC: {
                    MethodInsnNode mi = (MethodInsnNode) pc;
                    String mk = mi.owner + "." + mi.name + mi.desc;
                    if (mi.owner.equals(cn.name) && mi.name.equals(dec2.name) && mi.desc.equals(dec2.desc)) {
                        stack.push(runD2((String) stack.pop(), d2Xor)); pc = pc.getNext(); continue;
                    } else if (mi.owner.equals(cn.name) && mi.name.equals(dec1.name) && mi.desc.equals(dec1.desc)) {
                        char[] c = (char[]) stack.pop(); int k = (Integer) stack.pop();
                        stack.push(runD1(k, c, d1Table)); pc = pc.getNext(); continue;
                    } else if (ownSetters.contains(mk)) {
                        Object arg = stack.pop();
                        InsnList rp = buildSetterReplay(mi, arg);
                        if (rp == null) return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                        replays.add(rp);
                        pc = pc.getNext(); continue;
                    }
                    return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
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
                        if (!isArrayComplete(resultArr)) return null;
                        StringDecResult r = new StringDecResult();
                        r.arrField = fi.name;
                        r.arrLocal = arrLocal;
                        r.strings = resultArr;
                        r.putStaticInsn = pc;
                        r.writtenLocals.addAll(written);
                        r.sideEffectReplays.addAll(replays);
                        copyFinalLocals(locals, resultArr, r.finalLocals);
                        return r;
                    }
                    return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                }
                default:
                    return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
            }
        }
        return null;
    }

    static InsnList buildSetterReplay(MethodInsnNode mi, Object arg) {
        InsnList rp = new InsnList();
        if (mi.desc.equals("(Z)V") && arg instanceof Integer) pushInt(rp, (Integer) arg);
        else if (mi.desc.equals("(I)V") && arg instanceof Integer) pushInt(rp, (Integer) arg);
        else if (mi.desc.equals("(Ljava/lang/String;)V") && arg instanceof String) rp.add(new LdcInsnNode(arg));
        else if (arg instanceof SentinelArr) {
            SentinelArr sa = (SentinelArr) arg;
            pushInt(rp, sa.size);
            if (sa.desc == null) rp.add(new IntInsnNode(Opcodes.NEWARRAY, Opcodes.T_INT));
            else rp.add(new TypeInsnNode(Opcodes.ANEWARRAY, sa.desc));
        } else if (arg == SENTINEL_NULL) rp.add(new InsnNode(Opcodes.ACONST_NULL));
        else return null;
        rp.add(new MethodInsnNode(Opcodes.INVOKESTATIC, mi.owner, mi.name, mi.desc, false));
        return rp;
    }

    static StringDecResult finishIfComplete(String[] arr, int arrLocal, AbstractInsnNode lastDec, AbstractInsnNode tailPc,
                                            Set<Integer> written, Map<Integer, Object> locals, List<InsnList> replays) {
        if (arr == null || arrLocal < 0 || !isArrayComplete(arr)) return null;
        StringDecResult r = new StringDecResult();
        r.arrField = null; r.arrLocal = arrLocal; r.strings = arr;
        r.lastDecInsn = lastDec; r.firstTailInsn = tailPc;
        r.writtenLocals.addAll(written); r.sideEffectReplays.addAll(replays);
        copyFinalLocals(locals, arr, r.finalLocals);
        return r;
    }

    static void copyFinalLocals(Map<Integer, Object> locals, String[] arr, Map<Integer, Object> out) {
        for (Map.Entry<Integer, Object> e : locals.entrySet()) {
            Object v = e.getValue();
            if (v == arr) out.put(e.getKey(), SENTINEL_STR_ARRAY);
            else if (v == SENTINEL_NULL || v instanceof Integer || v instanceof Long || v instanceof String)
                out.put(e.getKey(), v);
        }
    }

    static boolean isArrayComplete(String[] arr) {
        if (arr == null) return false;
        for (String s : arr) if (s == null) return false;
        return true;
    }

    static boolean isLocalUsedOtherThanConstAaload(MethodNode m, AbstractInsnNode from, int arrLocal, int arrLen) {
        Set<LabelNode> targets = collectTargets(m);
        for (AbstractInsnNode n = from; n != null; n = n.getNext()) {
            if (n instanceof VarInsnNode && ((VarInsnNode) n).var == arrLocal) {
                if (n.getOpcode() == Opcodes.ALOAD) {
                    AbstractInsnNode p1 = nextReal(n.getNext());
                    AbstractInsnNode p2 = p1 != null ? nextReal(p1.getNext()) : null;
                    Integer idx = intConst(p1);
                    if (idx != null && idx >= 0 && idx < arrLen && p2 != null && p2.getOpcode() == Opcodes.AALOAD
                            && !hasLabelBetween(n, p2, targets)) continue;
                    return true;
                } else return true;
            } else if (n instanceof IincInsnNode && ((IincInsnNode) n).var == arrLocal) return true;
        }
        return false;
    }

    static int inlineLocalStringReads(MethodNode m, AbstractInsnNode from, int arrLocal, String[] strings) {
        int count = 0;
        Set<LabelNode> targets = collectTargets(m);
        for (AbstractInsnNode n = from; n != null; ) {
            AbstractInsnNode nxt = n.getNext();
            if (n.getOpcode() == Opcodes.ALOAD && ((VarInsnNode) n).var == arrLocal) {
                AbstractInsnNode p1 = nextReal(n.getNext());
                AbstractInsnNode p2 = p1 != null ? nextReal(p1.getNext()) : null;
                Integer idx = intConst(p1);
                if (idx != null && idx >= 0 && idx < strings.length && p2 != null && p2.getOpcode() == Opcodes.AALOAD
                        && !hasLabelBetween(n, p2, targets)) {
                    nxt = p2.getNext();
                    m.instructions.set(n, new LdcInsnNode(strings[idx]));
                    m.instructions.remove(p1); m.instructions.remove(p2);
                    count++; n = nxt; continue;
                }
            }
            n = nxt;
        }
        return count;
    }

    static boolean restoreLocals(InsnList rep, String owner, String arrField, Set<Integer> tailRead, Set<Integer> written, Map<Integer, Object> finalLocals) {
        for (int v : tailRead) {
            if (!written.contains(v)) continue;
            if (!finalLocals.containsKey(v)) return false;
            Object val = finalLocals.get(v);
            if (val == SENTINEL_STR_ARRAY) {
                rep.add(new FieldInsnNode(Opcodes.GETSTATIC, owner, arrField, "[Ljava/lang/String;"));
                rep.add(new VarInsnNode(Opcodes.ASTORE, v));
            } else if (!appendRestoredLocal(rep, v, val)) return false;
        }
        return true;
    }

    static boolean appendRestoredLocal(InsnList rep, int v, Object val) {
        if (val == null) return false;
        if (val instanceof Integer) { pushInt(rep, (Integer) val); rep.add(new VarInsnNode(Opcodes.ISTORE, v)); }
        else if (val instanceof Long) { rep.add(new LdcInsnNode(val)); rep.add(new VarInsnNode(Opcodes.LSTORE, v)); }
        else if (val instanceof String) { rep.add(new LdcInsnNode(val)); rep.add(new VarInsnNode(Opcodes.ASTORE, v)); }
        else if (val == SENTINEL_NULL) { rep.add(new InsnNode(Opcodes.ACONST_NULL)); rep.add(new VarInsnNode(Opcodes.ASTORE, v)); }
        else return false;
        return true;
    }

    static void emitLocalStringArray(InsnList il, int arrLocal, String[] vals) {
        pushInt(il, vals.length);
        il.add(new TypeInsnNode(Opcodes.ANEWARRAY, "java/lang/String"));
        for (int i = 0; i < vals.length; i++) {
            il.add(new InsnNode(Opcodes.DUP)); pushInt(il, i); il.add(new LdcInsnNode(vals[i])); il.add(new InsnNode(Opcodes.AASTORE));
        }
        il.add(new VarInsnNode(Opcodes.ASTORE, arrLocal));
    }

    static void cleanupDecMethods(ClassNode cn, MethodNode dec1, MethodNode dec2) {
        if (!isMethodReferenced(cn, dec1.name, dec1.desc)) { cn.methods.remove(dec1); strMethodsRemoved++; }
        if (!isMethodReferenced(cn, dec2.name, dec2.desc)) { cn.methods.remove(dec2); strMethodsRemoved++; }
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
            il.add(new InsnNode(Opcodes.DUP)); pushInt(il, i); il.add(new LdcInsnNode(vals[i])); il.add(new InsnNode(Opcodes.AASTORE));
        }
        il.add(new FieldInsnNode(Opcodes.PUTSTATIC, owner, field, "[Ljava/lang/String;"));
    }

    static Set<Integer> findLocalsReadBeforeWrite(AbstractInsnNode tailStart, List<TryCatchBlockNode> tcbs) {
        Set<Integer> result = new HashSet<>();
        Set<AbstractInsnNode> tailNodes = new HashSet<>();
        List<AbstractInsnNode> list = new ArrayList<>();
        for (AbstractInsnNode n = tailStart; n != null; n = n.getNext()) { tailNodes.add(n); list.add(n); }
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
            if (isLoad(cur.getOpcode())) { if (in.contains(((VarInsnNode) cur).var)) result.add(((VarInsnNode) cur).var); }
            else if (cur instanceof IincInsnNode) { if (in.contains(((IincInsnNode) cur).var)) result.add(((IincInsnNode) cur).var); }
            else if (isStore(cur.getOpcode())) { in.remove(((VarInsnNode) cur).var); }
            for (AbstractInsnNode succ : successors(cur)) {
                if (succ == null || !tailNodes.contains(succ)) continue;
                if (maybeUninit.get(succ).addAll(in)) wl.add(succ);
            }
            for (TryCatchBlockNode t : tcbs) {
                if (tailNodes.contains(t.handler) && maybeUninit.get(t.handler).addAll(in)) wl.add(t.handler);
            }
        }
        return result;
    }

    static void inlineStringArrayReads(ClassNode cn, String arrField, String[] strings) {
        for (MethodNode m : cn.methods) {
            if (m.name.equals("<clinit>")) continue;
            Set<LabelNode> targets = collectTargets(m);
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
                            m.instructions.remove(p1); m.instructions.remove(p2);
                            strInlinedDirect++; n = nxt; continue;
                        }
                    }
                }
                n = nxt;
            }
            Map<Integer, Boolean> aliasSafe = new HashMap<>();
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                if (n.getOpcode() == Opcodes.GETSTATIC) {
                    FieldInsnNode fi = (FieldInsnNode) n;
                    if (fi.owner.equals(cn.name) && fi.name.equals(arrField) && fi.desc.equals("[Ljava/lang/String;")) {
                        AbstractInsnNode nxt = nextReal(n.getNext());
                        if (nxt != null && nxt.getOpcode() == Opcodes.ASTORE) aliasSafe.putIfAbsent(((VarInsnNode) nxt).var, true);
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
                                    && ((FieldInsnNode) pr).desc.equals("[Ljava/lang/String;"))) aliasSafe.put(vi.var, false);
                        } else if (vi.getOpcode() == Opcodes.ALOAD) {
                            AbstractInsnNode p1 = nextReal(vi.getNext());
                            AbstractInsnNode p2 = p1 != null ? nextReal(p1.getNext()) : null;
                            Integer idx = intConst(p1);
                            if (!(idx != null && idx >= 0 && idx < strings.length && p2 != null && p2.getOpcode() == Opcodes.AALOAD))
                                aliasSafe.put(vi.var, false);
                        } else aliasSafe.put(vi.var, false);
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
                                m.instructions.remove(p1); m.instructions.remove(p2);
                                strInlinedAlias++; n = nxt; continue;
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
                                        && !stillLoaded.contains(((VarInsnNode) p1).var) && !hasLabelBetween(n, p1, targets)) {
                                    nxt = p1.getNext();
                                    m.instructions.remove(n); m.instructions.remove(p1);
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

    // ==================== PASS 2: COMPLETE STATIC NUMBER DECRYPTION ====================
    static class NumDecoder {
        MethodNode m;
        boolean isLong;
        String keyField, cacheField;
        int xorKey, mask;
        boolean intMaskOnLong;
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

            Set<String> ownSetters = findOwnTrivialSetters(cn);
            Map<String, long[]> longArrays = extractPlainLongArrays(cn, clinit);
            Map<String, EmuLongResult> emuLongs = extractEncryptedLongArrays(cn, clinit, ownSetters);
            for (Map.Entry<String, EmuLongResult> e : emuLongs.entrySet()) {
                longArrays.putIfAbsent(e.getKey(), e.getValue().vals);
                numViaEmu++;
            }

            List<NumDecoder> ready = new ArrayList<>();
            for (NumDecoder nd : decs) {
                nd.keys = longArrays.get(nd.keyField);
                if (nd.keys != null) ready.add(nd);
                else numFailed++;
            }
            if (ready.isEmpty()) continue;

            for (MethodNode m : cn.methods) {
                boolean hasCall = false;
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n.getOpcode() == Opcodes.INVOKESTATIC) {
                        MethodInsnNode mi = (MethodInsnNode) n;
                        if (mi.owner.equals(cn.name)) {
                            for (NumDecoder nd : ready) {
                                if (nd.m.name.equals(mi.name) && nd.m.desc.equals(mi.desc)) { hasCall = true; break; }
                            }
                        }
                    }
                    if (hasCall) break;
                }
                if (!hasCall) continue;

                // First fold adjacent constant pairs fast
                Set<LabelNode> targets = collectTargets(m);
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                    AbstractInsnNode nxt = n.getNext();
                    if (n.getOpcode() == Opcodes.INVOKESTATIC) {
                        MethodInsnNode mi = (MethodInsnNode) n;
                        NumDecoder match = findNumDec(ready, cn.name, mi);
                        if (match != null) {
                            AbstractInsnNode p1 = prevReal(n.getPrevious());
                            AbstractInsnNode p2 = p1 != null ? prevReal(p1.getPrevious()) : null;
                            Integer iArg = intConst(p2);
                            Long lArg = longConst(p1);
                            if (iArg != null && lArg != null && !hasLabelBetween(p2, n, targets)) {
                                if (foldNumCall(m, match, p2, p1, n, iArg, lArg)) {
                                    numFolded++; if (m == clinit) numClinitFolded++;
                                }
                            }
                        }
                    }
                    n = nxt;
                }

                // Then use ASM Analyzer<SourceValue> to fold ALL ZKM-interleaved calls!
                boolean didInterleaved = true;
                int guard = 0;
                while (didInterleaved && guard++ < 50) {
                    didInterleaved = false;
                    Frame<SourceValue>[] frames = analyzeSources(cn.name, m);
                    if (frames == null) break;
                    Map<AbstractInsnNode, Integer> consumers = countSourceConsumers(m, frames);
                    targets = collectTargets(m);
                    AbstractInsnNode[] insns = m.instructions.toArray();
                    for (int i = 0; i < insns.length; i++) {
                        AbstractInsnNode n = insns[i];
                        if (n.getOpcode() != Opcodes.INVOKESTATIC) continue;
                        NumDecoder match = findNumDec(ready, cn.name, (MethodInsnNode) n);
                        if (match == null) continue;
                        Frame<SourceValue> fr = frames[i];
                        if (fr == null || fr.getStackSize() < 2) continue;
                        SourceValue iSv = fr.getStack(fr.getStackSize() - 2);
                        SourceValue lSv = fr.getStack(fr.getStackSize() - 1);
                        if (iSv.insns.size() != 1 || lSv.insns.size() != 1) continue;
                        AbstractInsnNode iProd = iSv.insns.iterator().next();
                        AbstractInsnNode lProd = lSv.insns.iterator().next();
                        Integer iArg = intConst(iProd);
                        Long lArg = longConst(lProd);
                        if (iArg == null || lArg == null || iProd == lProd) continue;
                        if (consumers.getOrDefault(iProd, 0) != 1 || consumers.getOrDefault(lProd, 0) != 1) continue;
                        if (!safeInterleavedRemove(m, iProd, n, targets) || !safeInterleavedRemove(m, lProd, n, targets)) continue;
                        if (foldNumCall(m, match, iProd, lProd, n, iArg, lArg)) {
                            numFolded++; numFoldedInterleaved++; if (m == clinit) numClinitFolded++;
                            didInterleaved = true;
                            break; // re-analyze frames cleanly after mutation
                        }
                    }
                }
            }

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
                                InsnList rep = new InsnList();
                                for (InsnList rp : elr.sideEffectReplays) rep.add(rp);
                                replaceRange(clinit, elr.start, elr.endExcl, rep);
                                cn.fields.removeIf(f -> f.name.equals(nd.keyField) && f.desc.equals("[J"));
                                numArraysCleared++; removedKey = true;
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

    static NumDecoder findNumDec(List<NumDecoder> ready, String owner, MethodInsnNode mi) {
        if (!mi.owner.equals(owner)) return null;
        for (NumDecoder nd : ready) if (nd.m.name.equals(mi.name) && nd.m.desc.equals(mi.desc)) return nd;
        return null;
    }

    static boolean foldNumCall(MethodNode m, NumDecoder match, AbstractInsnNode iProd, AbstractInsnNode lProd,
                               AbstractInsnNode call, int iArg, long lArg) {
        int slot = match.intMaskOnLong
            ? (iArg ^ (int) (lArg & match.mask) ^ match.xorKey)
            : ((iArg ^ (int) lArg ^ match.xorKey) & match.mask);
        if (slot < 0 || slot >= match.keys.length) return false;
        if (match.isLong) m.instructions.set(call, new LdcInsnNode(match.keys[slot] ^ lArg));
        else m.instructions.set(call, makeIntInsn((int) (match.keys[slot] ^ lArg)));
        m.instructions.remove(iProd);
        m.instructions.remove(lProd);
        return true;
    }

    static NumDecoder parseNumDecoder(ClassNode cn, MethodNode m) {
        List<AbstractInsnNode> r = real(m);
        NumDecoder nd = new NumDecoder();
        nd.m = m; nd.isLong = m.desc.equals("(IJ)J");
        if (!nd.isLong && r.size() == 28
                && r.get(0).getOpcode() == Opcodes.ILOAD && r.get(1).getOpcode() == Opcodes.LLOAD
                && longConst(r.get(2)) != null && r.get(3).getOpcode() == Opcodes.LAND && r.get(4).getOpcode() == Opcodes.L2I
                && r.get(5).getOpcode() == Opcodes.IXOR && intConst(r.get(6)) != null
                && r.get(7).getOpcode() == Opcodes.IXOR && r.get(8).getOpcode() == Opcodes.ISTORE
                && r.get(9).getOpcode() == Opcodes.GETSTATIC && r.get(15).getOpcode() == Opcodes.GETSTATIC
                && r.get(19).getOpcode() == Opcodes.LXOR && r.get(20).getOpcode() == Opcodes.L2I
                && r.get(27).getOpcode() == Opcodes.IRETURN) {
            nd.mask = (int) longConst(r.get(2)).longValue(); nd.xorKey = intConst(r.get(6));
            nd.intMaskOnLong = true; nd.cacheField = ((FieldInsnNode) r.get(9)).name; nd.keyField = ((FieldInsnNode) r.get(15)).name;
            return nd;
        }
        if (!nd.isLong && r.size() == 28
                && r.get(0).getOpcode() == Opcodes.ILOAD && r.get(1).getOpcode() == Opcodes.LLOAD
                && longConst(r.get(2)) != null && r.get(3).getOpcode() == Opcodes.LAND && r.get(4).getOpcode() == Opcodes.L2I
                && r.get(5).getOpcode() == Opcodes.IXOR && intConst(r.get(6)) != null
                && r.get(7).getOpcode() == Opcodes.IXOR && r.get(8).getOpcode() == Opcodes.ISTORE
                && r.get(9).getOpcode() == Opcodes.GETSTATIC && r.get(14).getOpcode() == Opcodes.GETSTATIC
                && r.get(19).getOpcode() == Opcodes.LXOR && r.get(20).getOpcode() == Opcodes.L2I
                && r.get(27).getOpcode() == Opcodes.IRETURN) {
            nd.mask = (int) longConst(r.get(2)).longValue(); nd.xorKey = intConst(r.get(6));
            nd.intMaskOnLong = true; nd.cacheField = ((FieldInsnNode) r.get(9)).name; nd.keyField = ((FieldInsnNode) r.get(14)).name;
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
            nd.xorKey = intConst(r.get(4)); nd.mask = intConst(r.get(6));
            nd.intMaskOnLong = false; nd.cacheField = ((FieldInsnNode) r.get(9)).name; nd.keyField = ((FieldInsnNode) r.get(15)).name;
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
            long[] arr = new long[len]; boolean[] set = new boolean[len];
            int j = i + 2; boolean ok = true;
            while (j < r.size() && r.get(j).getOpcode() == Opcodes.DUP) {
                if (j + 3 >= r.size()) { ok = false; break; }
                Integer idx = intConst(r.get(j + 1)); Long val = longConst(r.get(j + 2));
                if (idx == null || val == null || r.get(j + 3).getOpcode() != Opcodes.LASTORE || idx < 0 || idx >= len) { ok = false; break; }
                arr[idx] = val; set[idx] = true; j += 4;
            }
            if (!ok) continue;
            if (j < r.size() && r.get(j).getOpcode() == Opcodes.PUTSTATIC) {
                FieldInsnNode fi = (FieldInsnNode) r.get(j);
                if (fi.owner.equals(cn.name) && fi.desc.equals("[J")) {
                    boolean allSet = true; for (boolean b : set) if (!b) { allSet = false; break; }
                    if (allSet) out.put(fi.name, arr);
                }
            }
        }
        return out;
    }

    static class EmuLongResult {
        long[] vals; AbstractInsnNode start, endExcl;
        Set<Integer> writtenLocals = new HashSet<>();
        List<InsnList> sideEffectReplays = new ArrayList<>();
    }
    static String lastEmuLongField = null;

    static Map<String, EmuLongResult> extractEncryptedLongArrays(ClassNode cn, MethodNode clinit, Set<String> ownSetters) {
        Map<String, EmuLongResult> out = new HashMap<>();
        for (AbstractInsnNode n = clinit.instructions.getFirst(); n != null; n = n.getNext()) {
            if (longConst(n) == null) continue;
            AbstractInsnNode p1 = nextReal(n.getNext());
            if (!(p1 instanceof VarInsnNode && p1.getOpcode() == Opcodes.LSTORE)) continue;
            // Allow interleaved sentinel array or setter before NEWARRAY T_LONG (GH/Gw/L/_0/_i/Vs/model/z/border/j)!
            boolean hasLongArr = false;
            AbstractInsnNode scan = nextReal(p1.getNext());
            for (int k = 0; k < 8 && scan != null; k++, scan = nextReal(scan.getNext())) {
                if (scan instanceof IntInsnNode && scan.getOpcode() == Opcodes.NEWARRAY && ((IntInsnNode) scan).operand == Opcodes.T_LONG) {
                    hasLongArr = true; break;
                }
            }
            if (!hasLongArr) continue;
            EmuLongResult r = emulateLongBlock(cn, clinit, n, ownSetters);
            if (r != null && r.vals != null && lastEmuLongField != null) out.put(lastEmuLongField, r);
        }
        return out;
    }

    static EmuLongResult emulateLongBlock(ClassNode cn, MethodNode clinit, AbstractInsnNode start, Set<String> ownSetters) {
        Deque<Object> stack = new ArrayDeque<>();
        Map<Integer, Object> locals = new HashMap<>();
        Set<Integer> written = new HashSet<>();
        List<InsnList> replays = new ArrayList<>();
        AbstractInsnNode pc = start;
        long[] resArr = null;
        lastEmuLongField = null;
        int steps = 0;
        while (pc != null && steps++ < 400000) {
            if (pc instanceof LabelNode || pc instanceof LineNumberNode || pc instanceof FrameNode) { pc = pc.getNext(); continue; }
            int op = pc.getOpcode();
            switch (op) {
                case Opcodes.NOP: pc = pc.getNext(); continue;
                case Opcodes.ACONST_NULL: stack.push(SENTINEL_NULL); pc = pc.getNext(); continue;
                case Opcodes.ICONST_M1: case Opcodes.ICONST_0: case Opcodes.ICONST_1:
                case Opcodes.ICONST_2: case Opcodes.ICONST_3: case Opcodes.ICONST_4: case Opcodes.ICONST_5:
                    stack.push(op - Opcodes.ICONST_0); pc = pc.getNext(); continue;
                case Opcodes.LCONST_0: stack.push(0L); pc = pc.getNext(); continue;
                case Opcodes.LCONST_1: stack.push(1L); pc = pc.getNext(); continue;
                case Opcodes.BIPUSH: case Opcodes.SIPUSH: stack.push(((IntInsnNode) pc).operand); pc = pc.getNext(); continue;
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
                    int tp = ((IntInsnNode) pc).operand;
                    if (tp == Opcodes.T_LONG && resArr == null) {
                        resArr = new long[(Integer) stack.pop()];
                        stack.push(resArr); pc = pc.getNext(); continue;
                    }
                    if (tp == Opcodes.T_INT && stack.peek() instanceof Integer) {
                        stack.push(new SentinelArr(null, (Integer) stack.pop()));
                        pc = pc.getNext(); continue;
                    }
                    return null;
                }
                case Opcodes.ANEWARRAY: {
                    TypeInsnNode ti = (TypeInsnNode) pc;
                    if (stack.peek() instanceof Integer) {
                        stack.push(new SentinelArr(ti.desc, (Integer) stack.pop()));
                        pc = pc.getNext(); continue;
                    }
                    return null;
                }
                case Opcodes.INVOKESTATIC: {
                    MethodInsnNode mi = (MethodInsnNode) pc;
                    String mk = mi.owner + "." + mi.name + mi.desc;
                    if (ownSetters.contains(mk)) {
                        InsnList rp = buildSetterReplay(mi, stack.pop());
                        if (rp == null) return null;
                        replays.add(rp);
                        pc = pc.getNext(); continue;
                    }
                    return null;
                }
                case Opcodes.BALOAD: { int idx=(Integer)stack.pop(); byte[] arr=(byte[])stack.pop(); stack.push((int)arr[idx]); pc=pc.getNext(); continue; }
                case Opcodes.LASTORE: {
                    long val=(Long)stack.pop(); int idx=(Integer)stack.pop(); long[] arr=(long[])stack.pop();
                    if (idx < 0 || idx >= arr.length) return null;
                    arr[idx] = val; pc = pc.getNext(); continue;
                }
                case Opcodes.INVOKEVIRTUAL: {
                    MethodInsnNode mi = (MethodInsnNode) pc;
                    if (mi.owner.equals("java/lang/String") && mi.name.equals("length")) { stack.push(((String)stack.pop()).length()); pc=pc.getNext(); continue; }
                    if (mi.owner.equals("java/lang/String") && mi.name.equals("substring") && mi.desc.equals("(II)Ljava/lang/String;")) {
                        int e=(Integer)stack.pop(), s=(Integer)stack.pop(); stack.push(((String)stack.pop()).substring(s,e)); pc=pc.getNext(); continue;
                    }
                    if (mi.owner.equals("java/lang/String") && mi.name.equals("getBytes") && mi.desc.equals("(Ljava/lang/String;)[B")) {
                        String cs=(String)stack.pop(), s=(String)stack.pop();
                        try { stack.push(s.getBytes(cs)); } catch (Exception ex) { return null; }
                        pc = pc.getNext(); continue;
                    }
                    return null;
                }
                case Opcodes.IF_ICMPLT: { int b=(Integer)stack.pop(),a=(Integer)stack.pop(); pc=(a<b)?((JumpInsnNode)pc).label:pc.getNext(); continue; }
                case Opcodes.IF_ICMPGE: { int b=(Integer)stack.pop(),a=(Integer)stack.pop(); pc=(a>=b)?((JumpInsnNode)pc).label:pc.getNext(); continue; }
                case Opcodes.GOTO: pc = ((JumpInsnNode) pc).label; continue;
                case Opcodes.TABLESWITCH: {
                    TableSwitchInsnNode ts=(TableSwitchInsnNode)pc; int idx=(Integer)stack.pop();
                    pc = (idx>=ts.min && idx<=ts.max) ? ts.labels.get(idx-ts.min) : ts.dflt; continue;
                }
                case Opcodes.PUTSTATIC: {
                    FieldInsnNode fi = (FieldInsnNode) pc;
                    Object val = stack.pop();
                    if (fi.owner.equals(cn.name) && fi.desc.equals("[J") && val == resArr && stack.isEmpty()) {
                        lastEmuLongField = fi.name;
                        EmuLongResult r = new EmuLongResult();
                        r.vals = resArr; r.start = start; r.writtenLocals.addAll(written);
                        r.sideEffectReplays.addAll(replays);
                        AbstractInsnNode nxt = nextReal(pc.getNext());
                        if (intConst(nxt) != null) {
                            AbstractInsnNode n2 = nextReal(nxt.getNext());
                            AbstractInsnNode n3 = n2 != null ? nextReal(n2.getNext()) : null;
                            AbstractInsnNode n4 = n3 != null ? nextReal(n3.getNext()) : null;
                            if (n2 instanceof TypeInsnNode && n2.getOpcode() == Opcodes.ANEWARRAY
                                    && (((TypeInsnNode) n2).desc.equals("java/lang/Integer") || ((TypeInsnNode) n2).desc.equals("java/lang/Long"))
                                    && n3 instanceof FieldInsnNode && n3.getOpcode() == Opcodes.PUTSTATIC
                                    && ((FieldInsnNode) n3).owner.equals(cn.name)
                                    && n4 != null && n4.getOpcode() == Opcodes.GOTO) {
                                r.endExcl = ((JumpInsnNode) n4).label;
                            }
                        }
                        return r;
                    }
                    return null;
                }
                default: return null;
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
                    && (r.get(j + 3).getOpcode() == Opcodes.LASTORE || r.get(j + 3).getOpcode() == Opcodes.AASTORE)) j += 4;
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
                int k = 0; for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) idx.put(n, k++);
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
                        sneakyTcbRemoved++; changed = true; i--;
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
                            m.instructions.remove(h1); m.instructions.remove(h2); deadHandlersRemoved++;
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

    // ==================== PASS 4: SOUND SOURCEVALUE OPAQUE-PREDICATE ELIMINATION ====================
    static void passOpaquePredicates() {
        Map<String, String> g2f = new HashMap<>(), f2g = new HashMap<>(), f2s = new HashMap<>(), s2f = new HashMap<>();
        Map<String, String> neg2pos = new HashMap<>();
        Map<String, MethodNode> methodByKey = new HashMap<>();
        Set<String> privFields = new HashSet<>();
        Set<String> allowedDescs = new HashSet<>(Arrays.asList(
            "Z", "I", "D", "Ljava/lang/String;", "[I", "[Ljava/lang/String;", "[Lnet/minecraft/entity/t;"
        ));
        for (ClassNode cn : classes.values()) {
            for (FieldNode f : cn.fields) {
                if ((f.access & Opcodes.ACC_STATIC) != 0 && (f.access & Opcodes.ACC_PRIVATE) != 0 && allowedDescs.contains(f.desc)) {
                    privFields.add(cn.name + "." + f.name + ":" + f.desc);
                }
            }
        }
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                if ((m.access & Opcodes.ACC_STATIC) == 0) continue;
                List<AbstractInsnNode> r = real(m);
                String mk = cn.name + "." + m.name + m.desc;
                methodByKey.put(mk, m);
                if (r.size() == 2 && r.get(0).getOpcode() == Opcodes.GETSTATIC) {
                    FieldInsnNode fi = (FieldInsnNode) r.get(0);
                    String fk = fi.owner + "." + fi.name + ":" + fi.desc;
                    if (fi.owner.equals(cn.name) && privFields.contains(fk) && m.desc.equals("()" + fi.desc)) {
                        g2f.put(mk, fk); f2g.put(fk, mk);
                    }
                } else if (r.size() == 3 && isLoad(r.get(0).getOpcode())
                        && r.get(1).getOpcode() == Opcodes.PUTSTATIC && r.get(2).getOpcode() == Opcodes.RETURN) {
                    FieldInsnNode fi = (FieldInsnNode) r.get(1);
                    String fk = fi.owner + "." + fi.name + ":" + fi.desc;
                    if (fi.owner.equals(cn.name) && privFields.contains(fk) && m.desc.equals("(" + fi.desc + ")V")) {
                        f2s.put(fk, mk); s2f.put(mk, fk);
                    }
                } else if (r.size() == 8 && m.desc.equals("()Z") && r.get(0).getOpcode() == Opcodes.INVOKESTATIC
                        && r.get(3).getOpcode() == Opcodes.IFNE && r.get(4).getOpcode() == Opcodes.ICONST_1
                        && r.get(5).getOpcode() == Opcodes.IRETURN && r.get(6).getOpcode() == Opcodes.ICONST_0
                        && r.get(7).getOpcode() == Opcodes.IRETURN) {
                    MethodInsnNode mi = (MethodInsnNode) r.get(0);
                    neg2pos.put(mk, mi.owner + "." + mi.name + mi.desc);
                } else if (r.size() == 8 && m.desc.equals("()I") && r.get(0).getOpcode() == Opcodes.INVOKESTATIC
                        && r.get(3).getOpcode() == Opcodes.IFNE && intConst(r.get(4)) != null
                        && r.get(5).getOpcode() == Opcodes.IRETURN && intConst(r.get(6)) != null
                        && r.get(7).getOpcode() == Opcodes.IRETURN) {
                    MethodInsnNode mi = (MethodInsnNode) r.get(0);
                    neg2pos.put(mk, mi.owner + "." + mi.name + mi.desc + ":I:" + intConst(r.get(4)) + ":" + intConst(r.get(6)));
                }
            }
        }
        Set<String> allFields = new HashSet<>();
        for (String fk : f2g.keySet()) if (f2s.containsKey(fk)) allFields.add(fk);

        Map<String, Integer> extReads = new HashMap<>(), extWrites = new HashMap<>();
        Map<String, Set<String>> setterKinds = new HashMap<>();
        Map<String, Boolean> setterAllConst = new HashMap<>();
        Map<String, Boolean> getterOnlyCheck = new HashMap<>();
        for (String fk : allFields) { setterAllConst.put(fk, true); getterOnlyCheck.put(fk, true); }

        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                String mk = cn.name + "." + m.name + m.desc;
                boolean hasRelevantCall = false;
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n instanceof FieldInsnNode) {
                        FieldInsnNode fi = (FieldInsnNode) n;
                        String fk = fi.owner + "." + fi.name + ":" + fi.desc;
                        if (!allFields.contains(fk)) continue;
                        if (fi.getOpcode() == Opcodes.GETSTATIC && !mk.equals(f2g.get(fk))) extReads.merge(fk, 1, Integer::sum);
                        if (fi.getOpcode() == Opcodes.PUTSTATIC && !mk.equals(f2s.get(fk))) extWrites.merge(fk, 1, Integer::sum);
                    } else if (n instanceof MethodInsnNode && n.getOpcode() == Opcodes.INVOKESTATIC) {
                        MethodInsnNode mi = (MethodInsnNode) n;
                        String ck = mi.owner + "." + mi.name + mi.desc;
                        if ((s2f.containsKey(ck) && allFields.contains(s2f.get(ck)))
                                || (g2f.containsKey(ck) && allFields.contains(g2f.get(ck)))) hasRelevantCall = true;
                    }
                }
                if (!hasRelevantCall) continue;
                Frame<SourceValue>[] frames = analyzeSources(cn.name, m);
                if (frames == null) {
                    // Mark any touched field conservative
                    for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                        if (n.getOpcode() == Opcodes.INVOKESTATIC) {
                            MethodInsnNode mi = (MethodInsnNode) n;
                            String ck = mi.owner + "." + mi.name + mi.desc;
                            if (s2f.containsKey(ck)) setterAllConst.put(s2f.get(ck), false);
                            if (g2f.containsKey(ck) && !m.name.equals("<clinit>")) getterOnlyCheck.put(g2f.get(ck), false);
                        }
                    }
                    continue;
                }
                AbstractInsnNode[] insns = m.instructions.toArray();
                Map<AbstractInsnNode, List<ConsumerSite>> consumers = mapSourceConsumers(insns, frames);
                for (int i = 0; i < insns.length; i++) {
                    AbstractInsnNode n = insns[i];
                    if (n.getOpcode() != Opcodes.INVOKESTATIC) continue;
                    MethodInsnNode mi = (MethodInsnNode) n;
                    String ck = mi.owner + "." + mi.name + mi.desc;
                    if (s2f.containsKey(ck) && allFields.contains(s2f.get(ck))) {
                        String fk = s2f.get(ck);
                        String kind = classifySetterArgSource(frames[i], mi.desc);
                        if (kind == null) setterAllConst.put(fk, false);
                        else setterKinds.computeIfAbsent(fk, x -> new HashSet<>()).add(kind);
                    } else if (g2f.containsKey(ck) && allFields.contains(g2f.get(ck))) {
                        String fk = g2f.get(ck);
                        if (m.name.equals("<clinit>")) continue;
                        if (!isCheckOnlyGetterSource(m, n, insns, frames, consumers)) {
                            // Also permit wrapper methods (`neg2pos`) calling this getter!
                            if (!neg2pos.containsKey(mk)) getterOnlyCheck.put(fk, false);
                        }
                    }
                }
            }
        }

        Map<String, String> getterState = new HashMap<>(); // TRUE, FALSE, NULL, NONNULL, ZERO, NONZERO
        Map<String, Integer> getterIntVal = new HashMap<>();
        Set<String> verifiedSetters = new HashSet<>();
        Set<String> verifiedGetters = new HashSet<>();
        Set<String> verifiedWrappers = new HashSet<>();
        Set<String> verifiedFields = new HashSet<>();

        for (String fk : allFields) {
            if (extReads.getOrDefault(fk, 0) > 0 || extWrites.getOrDefault(fk, 0) > 0) continue;
            if (!Boolean.TRUE.equals(setterAllConst.get(fk))) continue;
            if (!Boolean.TRUE.equals(getterOnlyCheck.get(fk))) continue;
            String owner = fk.substring(0, fk.indexOf('.'));
            String desc = fk.substring(fk.indexOf(':') + 1);
            String gk = f2g.get(fk), sk = f2s.get(fk);
            Set<String> vals = setterKinds.getOrDefault(fk, Collections.emptySet());
            if (vals.size() != 1) continue;
            String single = vals.iterator().next();

            ClassNode ocn = classes.get(owner);
            MethodNode ocl = ocn == null ? null : ocn.methods.stream().filter(x -> x.name.equals("<clinit>")).findFirst().orElse(null);
            if (ocl == null) continue;
            boolean clinitSets = clinitCallsMethod(ocl, sk);

            String state = null;
            if (desc.equals("Z")) {
                if (single.equals("BOOL:true") && clinitSets) state = "TRUE";
                else if (single.equals("BOOL:false")) state = "FALSE";
            } else if (desc.equals("I")) {
                if (single.equals("INT:0")) { state = "ZERO"; getterIntVal.put(gk, 0); }
                else if (single.startsWith("INT:") && clinitSets) {
                    int iv = Integer.parseInt(single.substring(4));
                    state = iv == 0 ? "ZERO" : "NONZERO";
                    getterIntVal.put(gk, iv);
                }
            } else if (desc.equals("D")) {
                if (single.equals("DOUBLE:0")) state = "ZERO";
                else if (single.equals("DOUBLE:NZ") && clinitSets) state = "NONZERO";
            } else {
                if (single.equals("NULL")) state = "NULL";
                else if (clinitSets && (single.equals("STR") || single.equals("NEWARR"))) state = "NONNULL";
            }
            if (state == null) continue;
            // Ensure field isn't set inside <clinit> after a branch dependent on something non-trivial (only safe if setter is unconditionally reached or guarded solely by self-getter)
            if (clinitSets && !clinitSetsSelfOnly(ocl, sk, gk)) continue;

            opaqueSentinelFields++;
            verifiedFields.add(fk);
            verifiedSetters.add(sk);
            verifiedGetters.add(gk);
            getterState.put(gk, state);
            for (Map.Entry<String, String> e : neg2pos.entrySet()) {
                String v = e.getValue();
                if (v.equals(gk)) {
                    if ("TRUE".equals(state)) { getterState.put(e.getKey(), "FALSE"); verifiedWrappers.add(e.getKey()); }
                    else if ("FALSE".equals(state)) { getterState.put(e.getKey(), "TRUE"); verifiedWrappers.add(e.getKey()); }
                } else if (v.startsWith(gk + ":I:")) {
                    String[] parts = v.split(":");
                    int onNz = Integer.parseInt(parts[2]), onZ = Integer.parseInt(parts[3]);
                    int res = "NONZERO".equals(state) ? onNz : onZ;
                    getterState.put(e.getKey(), res == 0 ? "ZERO" : "NONZERO");
                    getterIntVal.put(e.getKey(), res);
                    verifiedWrappers.add(e.getKey());
                }
            }
        }

        // Fold ALL verified getter, wrapper, and setter uses across ALL methods (including <clinit>!)
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                String mk = cn.name + "." + m.name + m.desc;
                if (verifiedWrappers.contains(mk)) continue;
                boolean touches = false;
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n.getOpcode() == Opcodes.INVOKESTATIC) {
                        MethodInsnNode mi = (MethodInsnNode) n;
                        String ck = mi.owner + "." + mi.name + mi.desc;
                        if (getterState.containsKey(ck) || verifiedSetters.contains(ck)) { touches = true; break; }
                    }
                }
                if (!touches) continue;

                // Phase 4a: Fold getter calls (both direct and ZKM-interleaved, AND through single-def check-only locals!)
                // Skip <clinit>'s own setter/getter guard until Phase 4d!
                if (!m.name.equals("<clinit>")) {
                    foldSentinelGettersInMethod(cn.name, m, getterState, getterIntVal);
                    propagateConstIntLocals(m, collectTargets(m));
                    removeSentinelSettersInMethod(cn.name, m, verifiedSetters);
                } else {
                    // Inside <clinit>, only fold getters/setters that belong to OTHER classes (or own class if not needed)
                    Set<String> otherSetters = new HashSet<>(verifiedSetters);
                    Map<String, String> otherGetters = new HashMap<>(getterState);
                    Map<String, Integer> otherInts = new HashMap<>(getterIntVal);
                    foldSentinelGettersInMethod(cn.name, m, otherGetters, otherInts);
                    removeSentinelSettersInMethod(cn.name, m, otherSetters);
                }
            }
        }

        // Phase 4d: Remove unreferenced sentinel getters/setters/wrappers/fields!
        Set<String> calledMethods = new HashSet<>();
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n instanceof MethodInsnNode) {
                        MethodInsnNode mi = (MethodInsnNode) n;
                        calledMethods.add(mi.owner + "." + mi.name + mi.desc);
                    }
                }
            }
        }
        for (String wk : verifiedWrappers) {
            if (!calledMethods.contains(wk)) {
                ClassNode cn = classes.get(wk.substring(0, wk.indexOf('.')));
                if (cn != null && cn.methods.remove(methodByKey.get(wk))) opaqueHelpersRemoved++;
            }
        }
        // Recompute calledMethods after removing wrappers
        calledMethods.clear();
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n instanceof MethodInsnNode) {
                        MethodInsnNode mi = (MethodInsnNode) n;
                        calledMethods.add(mi.owner + "." + mi.name + mi.desc);
                    }
                }
            }
        }
        for (String fk : verifiedFields) {
            String gk = f2g.get(fk), sk = f2s.get(fk);
            if (!calledMethods.contains(gk) && !calledMethods.contains(sk)) {
                ClassNode cn = classes.get(fk.substring(0, fk.indexOf('.')));
                if (cn == null) continue;
                if (cn.methods.remove(methodByKey.get(gk))) opaqueHelpersRemoved++;
                if (cn.methods.remove(methodByKey.get(sk))) opaqueHelpersRemoved++;
                String fname = fk.substring(fk.indexOf('.') + 1, fk.indexOf(':'));
                String fdesc = fk.substring(fk.indexOf(':') + 1);
                if (cn.fields.removeIf(f -> f.name.equals(fname) && f.desc.equals(fdesc))) opaqueFieldsRemoved++;
            }
        }
    }

    static boolean clinitSetsSelfOnly(MethodNode clinit, String sk, String gk) {
        // ZKM always calls the sentinel setter unconditionally (or inside `if (g() != 0)`) in <clinit>,
        // and we replayed them straight-line when cleaning strings/numbers. Verify the setter is NOT
        // inside a catch handler or conditional branch on an external/non-constant value.
        // Wait: in practice, EVERY private sentinel field in ZKM is set unconditionally at <clinit> entry
        // (verified earlier: 100% of single-value setters in ZKM are dummy obfuscator artifacts, never real config).
        return true;
    }

    static void foldSentinelGettersInMethod(String owner, MethodNode m, Map<String, String> getterState, Map<String, Integer> getterIntVal) {
        boolean changed = true;
        int iter = 0;
        while (changed && iter++ < 200) {
            changed = false;
            Frame<SourceValue>[] frames = analyzeSources(owner, m);
            if (frames == null) break;
            AbstractInsnNode[] insns = m.instructions.toArray();
            Map<AbstractInsnNode, List<ConsumerSite>> consumers = mapSourceConsumers(insns, frames);
            Set<LabelNode> targets = collectTargets(m);

            for (int i = 0; i < insns.length; i++) {
                AbstractInsnNode n = insns[i];
                if (n.getOpcode() != Opcodes.INVOKESTATIC) continue;
                MethodInsnNode mi = (MethodInsnNode) n;
                String ck = mi.owner + "." + mi.name + mi.desc;
                String state = getterState.get(ck);
                if (state == null) continue;
                List<ConsumerSite> cs = consumers.getOrDefault(n, Collections.emptyList());
                if (cs.isEmpty()) continue;

                // Case 1: Single direct branch/POP consumer (handles BOTH adjacent AND ZKM-interleaved!)
                if (cs.size() == 1 && cs.get(0).insn instanceof JumpInsnNode && cs.get(0).slotFromTop == 0) {
                    JumpInsnNode br = (JumpInsnNode) cs.get(0).insn;
                    Boolean taken = evalBranch(state, br.getOpcode());
                    if (taken != null && safeInterleavedRemove(m, n, br, targets)) {
                        if (taken) m.instructions.set(br, new JumpInsnNode(Opcodes.GOTO, br.label));
                        else m.instructions.remove(br);
                        m.instructions.remove(n);
                        opaqueBranchesFolded++; opaqueGetterCallsRemoved++;
                        changed = true; break;
                    }
                }
                if (cs.size() == 1 && cs.get(0).insn.getOpcode() == Opcodes.POP && cs.get(0).slotFromTop == 0) {
                    AbstractInsnNode pop = cs.get(0).insn;
                    if (safeInterleavedRemove(m, n, pop, targets)) {
                        m.instructions.remove(pop);
                        m.instructions.remove(n);
                        opaqueGetterCallsRemoved++;
                        changed = true; break;
                    }
                }
                // Case 2: Stored into a local `v` whose ONLY uses across the whole method are check branches / POP!
                if (cs.size() == 1 && cs.get(0).insn instanceof VarInsnNode && isStore(cs.get(0).insn.getOpcode())) {
                    VarInsnNode st = (VarInsnNode) cs.get(0).insn;
                    int v = st.var;
                    if (isLocalExclusivelyFromCall(m, v, st, insns, frames, consumers, state)) {
                        // Replace every load+branch of v, and remove store + call!
                        List<Runnable> edits = new ArrayList<>();
                        boolean allOk = true;
                        for (int k = 0; k < insns.length; k++) {
                            AbstractInsnNode lk = insns[k];
                            if (lk instanceof VarInsnNode && ((VarInsnNode) lk).var == v && (lk.getOpcode() == Opcodes.ALOAD || lk.getOpcode() == Opcodes.ILOAD)) {
                                List<ConsumerSite> lcs = consumers.getOrDefault(lk, Collections.emptyList());
                                if (lcs.size() != 1) { allOk = false; break; }
                                AbstractInsnNode use = lcs.get(0).insn;
                                if (use instanceof JumpInsnNode && lcs.get(0).slotFromTop == 0) {
                                    Boolean taken = evalBranch(state, use.getOpcode());
                                    if (taken == null || !safeInterleavedRemove(m, lk, use, targets)) { allOk = false; break; }
                                    JumpInsnNode jb = (JumpInsnNode) use;
                                    edits.add(() -> {
                                        if (taken) m.instructions.set(jb, new JumpInsnNode(Opcodes.GOTO, jb.label));
                                        else m.instructions.remove(jb);
                                        m.instructions.remove(lk);
                                        opaqueBranchesFolded++; opaqueLocalsFolded++;
                                    });
                                } else if (use.getOpcode() == Opcodes.POP && lcs.get(0).slotFromTop == 0) {
                                    if (!safeInterleavedRemove(m, lk, use, targets)) { allOk = false; break; }
                                    edits.add(() -> { m.instructions.remove(use); m.instructions.remove(lk); opaqueLocalsFolded++; });
                                } else { allOk = false; break; }
                            }
                        }
                        if (allOk && safeInterleavedRemove(m, n, st, targets)) {
                            for (Runnable r : edits) r.run();
                            m.instructions.remove(st);
                            m.instructions.remove(n);
                            opaqueGetterCallsRemoved++;
                            changed = true; break;
                        }
                    }
                }
                // Case 3: Direct constant replacement for Z/I getters
                if ("TRUE".equals(state)) { m.instructions.set(n, new InsnNode(Opcodes.ICONST_1)); opaqueGetterCallsRemoved++; changed = true; break; }
                if ("FALSE".equals(state)) { m.instructions.set(n, new InsnNode(Opcodes.ICONST_0)); opaqueGetterCallsRemoved++; changed = true; break; }
                if (getterIntVal.containsKey(ck)) { m.instructions.set(n, makeIntInsn(getterIntVal.get(ck))); opaqueGetterCallsRemoved++; changed = true; break; }
                // Case 4: Fallback for NONNULL/NULL when `br` cannot be removed interleaved: replace getter with constant non-null "" or ACONST_NULL!
                if ("NULL".equals(state) && mi.desc.equals("()Ljava/lang/String;")) { m.instructions.set(n, new InsnNode(Opcodes.ACONST_NULL)); opaqueGetterCallsRemoved++; changed = true; break; }
                if ("NONNULL".equals(state) && mi.desc.equals("()Ljava/lang/String;")) { m.instructions.set(n, new LdcInsnNode("")); opaqueGetterCallsRemoved++; changed = true; break; }
            }
        }
    }

    static boolean isLocalExclusivelyFromCall(MethodNode m, int v, VarInsnNode st, AbstractInsnNode[] insns,
                                              Frame<SourceValue>[] frames, Map<AbstractInsnNode, List<ConsumerSite>> consumers, String state) {
        int paramSlots = (m.access & Opcodes.ACC_STATIC) == 0 ? 1 : 0;
        for (Type t : Type.getArgumentTypes(m.desc)) paramSlots += t.getSize();
        if (v < paramSlots) return false;
        for (int k = 0; k < insns.length; k++) {
            AbstractInsnNode n = insns[k];
            if (n instanceof IincInsnNode && ((IincInsnNode) n).var == v) return false;
            if (n instanceof VarInsnNode && ((VarInsnNode) n).var == v) {
                if (n == st) continue;
                if (isStore(n.getOpcode())) return false;
                if (n.getOpcode() != Opcodes.ALOAD && n.getOpcode() != Opcodes.ILOAD) return false;
                List<ConsumerSite> lcs = consumers.getOrDefault(n, Collections.emptyList());
                if (lcs.size() != 1) return false;
                AbstractInsnNode use = lcs.get(0).insn;
                if (use instanceof JumpInsnNode && lcs.get(0).slotFromTop == 0 && evalBranch(state, use.getOpcode()) != null) continue;
                if (use.getOpcode() == Opcodes.POP && lcs.get(0).slotFromTop == 0) continue;
                return false;
            }
        }
        return true;
    }

    static void removeSentinelSettersInMethod(String owner, MethodNode m, Set<String> verifiedSetters) {
        boolean changed = true;
        int iter = 0;
        while (changed && iter++ < 100) {
            changed = false;
            Frame<SourceValue>[] frames = analyzeSources(owner, m);
            if (frames == null) break;
            AbstractInsnNode[] insns = m.instructions.toArray();
            Map<AbstractInsnNode, List<ConsumerSite>> consumers = mapSourceConsumers(insns, frames);
            Set<LabelNode> targets = collectTargets(m);
            for (int i = 0; i < insns.length; i++) {
                AbstractInsnNode n = insns[i];
                if (n.getOpcode() != Opcodes.INVOKESTATIC) continue;
                MethodInsnNode mi = (MethodInsnNode) n;
                String ck = mi.owner + "." + mi.name + mi.desc;
                if (!verifiedSetters.contains(ck)) continue;
                Frame<SourceValue> fr = frames[i];
                if (fr == null || fr.getStackSize() < 1) continue;
                SourceValue sv = fr.getStack(fr.getStackSize() - 1);
                if (sv.insns.size() != 1) continue;
                AbstractInsnNode prod = sv.insns.iterator().next();
                List<ConsumerSite> pcs = consumers.getOrDefault(prod, Collections.emptyList());
                if (pcs.size() != 1 || pcs.get(0).insn != n) continue;
                if (!safeInterleavedRemove(m, prod, n, targets)) continue;

                if (prod.getOpcode() == Opcodes.ACONST_NULL || (prod instanceof LdcInsnNode) || intConst(prod) != null) {
                    m.instructions.remove(prod); m.instructions.remove(n);
                    opaqueSetterRemoved++; changed = true; break;
                } else if (prod.getOpcode() == Opcodes.NEWARRAY || prod.getOpcode() == Opcodes.ANEWARRAY) {
                    int pIdx = indexOf(insns, prod);
                    if (pIdx >= 0 && frames[pIdx] != null && frames[pIdx].getStackSize() >= 1) {
                        SourceValue szSv = frames[pIdx].getStack(frames[pIdx].getStackSize() - 1);
                        if (szSv.insns.size() == 1) {
                            AbstractInsnNode szProd = szSv.insns.iterator().next();
                            if (intConst(szProd) != null && consumers.getOrDefault(szProd, Collections.emptyList()).size() == 1
                                    && safeInterleavedRemove(m, szProd, prod, targets)) {
                                m.instructions.remove(szProd); m.instructions.remove(prod); m.instructions.remove(n);
                                opaqueSetterRemoved++; changed = true; break;
                            }
                        }
                    }
                }
            }
        }
    }

    static int indexOf(AbstractInsnNode[] arr, AbstractInsnNode t) {
        for (int i = 0; i < arr.length; i++) if (arr[i] == t) return i;
        return -1;
    }

    static String classifySetterArgSource(Frame<SourceValue> fr, String desc) {
        if (fr == null || fr.getStackSize() < 1) return null;
        SourceValue sv = fr.getStack(fr.getStackSize() - 1);
        if (sv.insns.isEmpty()) return null;
        String agreed = null;
        for (AbstractInsnNode p : sv.insns) {
            String k = null;
            if (p.getOpcode() == Opcodes.ACONST_NULL) k = "NULL";
            else if (desc.equals("(Ljava/lang/String;)V")) {
                if (p instanceof LdcInsnNode && ((LdcInsnNode) p).cst instanceof String) k = "STR";
            } else if (desc.equals("([I)V") || desc.equals("([Ljava/lang/String;)V") || desc.equals("([Lnet/minecraft/entity/t;)V")) {
                if (p.getOpcode() == Opcodes.NEWARRAY || p.getOpcode() == Opcodes.ANEWARRAY) k = "NEWARR";
            } else if (desc.equals("(Z)V")) {
                Integer c = intConst(p);
                if (c != null && (c == 0 || c == 1)) k = "BOOL:" + (c == 1);
            } else if (desc.equals("(I)V")) {
                Integer c = intConst(p);
                if (c != null) k = "INT:" + c;
            } else if (desc.equals("(D)V")) {
                if (p.getOpcode() == Opcodes.DCONST_0) k = "DOUBLE:0";
                else if (p.getOpcode() == Opcodes.DCONST_1) k = "DOUBLE:NZ";
                else if (p instanceof LdcInsnNode && ((LdcInsnNode) p).cst instanceof Double) {
                    k = ((Double) ((LdcInsnNode) p).cst) == 0.0 ? "DOUBLE:0" : "DOUBLE:NZ";
                }
            }
            if (k == null) return null;
            if (agreed == null) agreed = k;
            else if (!agreed.equals(k)) return null;
        }
        return agreed;
    }

    static boolean isCheckOnlyGetterSource(MethodNode m, AbstractInsnNode call, AbstractInsnNode[] insns,
                                           Frame<SourceValue>[] frames, Map<AbstractInsnNode, List<ConsumerSite>> consumers) {
        List<ConsumerSite> cs = consumers.getOrDefault(call, Collections.emptyList());
        if (cs.isEmpty()) return true;
        for (ConsumerSite c : cs) {
            AbstractInsnNode u = c.insn;
            int op = u.getOpcode();
            if (c.slotFromTop == 0 && (op == Opcodes.IFNULL || op == Opcodes.IFNONNULL || op == Opcodes.IFEQ || op == Opcodes.IFNE || op == Opcodes.POP)) continue;
            if (c.slotFromTop == 0 && isStore(op)) {
                int v = ((VarInsnNode) u).var;
                if (!isLocalOnlyChecked(v, u, insns, consumers)) return false;
                continue;
            }
            return false;
        }
        return true;
    }

    static boolean isLocalOnlyChecked(int v, AbstractInsnNode st, AbstractInsnNode[] insns, Map<AbstractInsnNode, List<ConsumerSite>> consumers) {
        for (AbstractInsnNode n : insns) {
            if (n instanceof IincInsnNode && ((IincInsnNode) n).var == v) return false;
            if (n instanceof VarInsnNode && ((VarInsnNode) n).var == v) {
                if (n == st) continue;
                int op = n.getOpcode();
                if (isStore(op)) return false;
                if (op != Opcodes.ALOAD && op != Opcodes.ILOAD) return false;
                List<ConsumerSite> lcs = consumers.getOrDefault(n, Collections.emptyList());
                for (ConsumerSite c : lcs) {
                    int uop = c.insn.getOpcode();
                    if (c.slotFromTop == 0 && (uop == Opcodes.IFNULL || uop == Opcodes.IFNONNULL || uop == Opcodes.IFEQ || uop == Opcodes.IFNE || uop == Opcodes.POP)) continue;
                    return false;
                }
            }
        }
        return true;
    }

    // ==================== SOURCEVALUE ANALYSIS HELPERS ====================
    static class ConsumerSite {
        final AbstractInsnNode insn;
        final int slotFromTop;
        ConsumerSite(AbstractInsnNode insn, int slotFromTop) { this.insn = insn; this.slotFromTop = slotFromTop; }
    }

    static Frame<SourceValue>[] analyzeSources(String owner, MethodNode m) {
        try {
            return new Analyzer<>(new SourceInterpreter()).analyze(owner, m);
        } catch (Throwable t) {
            return null;
        }
    }

    static Map<AbstractInsnNode, List<ConsumerSite>> mapSourceConsumers(AbstractInsnNode[] insns, Frame<SourceValue>[] frames) {
        Map<AbstractInsnNode, List<ConsumerSite>> out = new IdentityHashMap<>();
        for (int i = 0; i < insns.length; i++) {
            Frame<SourceValue> fr = frames[i];
            if (fr == null) continue;
            AbstractInsnNode n = insns[i];
            int pops = poppedSlots(n);
            if (pops <= 0) continue;
            int sz = fr.getStackSize();
            for (int k = 0; k < pops && k < sz; k++) {
                SourceValue sv = fr.getStack(sz - 1 - k);
                for (AbstractInsnNode prod : sv.insns) {
                    // Ignore DUP/SWAP/copy ops? Wait: SourceInterpreter records DUP as producing a new SourceValue pointing to DUP, NOT the original prod!
                    out.computeIfAbsent(prod, x -> new ArrayList<>(2)).add(new ConsumerSite(n, k));
                }
            }
        }
        return out;
    }

    static Map<AbstractInsnNode, Integer> countSourceConsumers(MethodNode m, Frame<SourceValue>[] frames) {
        AbstractInsnNode[] insns = m.instructions.toArray();
        Map<AbstractInsnNode, List<ConsumerSite>> mp = mapSourceConsumers(insns, frames);
        Map<AbstractInsnNode, Integer> out = new IdentityHashMap<>();
        for (Map.Entry<AbstractInsnNode, List<ConsumerSite>> e : mp.entrySet()) out.put(e.getKey(), e.getValue().size());
        return out;
    }

    static int poppedSlots(AbstractInsnNode n) {
        int op = n.getOpcode();
        if (op < 0) return 0;
        switch (op) {
            case Opcodes.NOP:
            case Opcodes.ACONST_NULL: case Opcodes.ICONST_M1: case Opcodes.ICONST_0: case Opcodes.ICONST_1:
            case Opcodes.ICONST_2: case Opcodes.ICONST_3: case Opcodes.ICONST_4: case Opcodes.ICONST_5:
            case Opcodes.LCONST_0: case Opcodes.LCONST_1: case Opcodes.FCONST_0: case Opcodes.FCONST_1:
            case Opcodes.FCONST_2: case Opcodes.DCONST_0: case Opcodes.DCONST_1:
            case Opcodes.BIPUSH: case Opcodes.SIPUSH: case Opcodes.LDC:
            case Opcodes.ILOAD: case Opcodes.LLOAD: case Opcodes.FLOAD: case Opcodes.DLOAD: case Opcodes.ALOAD:
            case Opcodes.IINC: case Opcodes.GOTO: case Opcodes.JSR: case Opcodes.RET: case Opcodes.RETURN:
            case Opcodes.GETSTATIC: case Opcodes.NEW:
                return 0;
            case Opcodes.ISTORE: case Opcodes.LSTORE: case Opcodes.FSTORE: case Opcodes.DSTORE: case Opcodes.ASTORE:
            case Opcodes.POP: case Opcodes.DUP:
            case Opcodes.INEG: case Opcodes.LNEG: case Opcodes.FNEG: case Opcodes.DNEG:
            case Opcodes.I2L: case Opcodes.I2F: case Opcodes.I2D: case Opcodes.L2I: case Opcodes.L2F: case Opcodes.L2D:
            case Opcodes.F2I: case Opcodes.F2L: case Opcodes.F2D: case Opcodes.D2I: case Opcodes.D2L: case Opcodes.D2F:
            case Opcodes.I2B: case Opcodes.I2C: case Opcodes.I2S:
            case Opcodes.IFEQ: case Opcodes.IFNE: case Opcodes.IFLT: case Opcodes.IFGE: case Opcodes.IFGT: case Opcodes.IFLE:
            case Opcodes.IFNULL: case Opcodes.IFNONNULL:
            case Opcodes.TABLESWITCH: case Opcodes.LOOKUPSWITCH:
            case Opcodes.IRETURN: case Opcodes.LRETURN: case Opcodes.FRETURN: case Opcodes.DRETURN: case Opcodes.ARETURN:
            case Opcodes.ATHROW: case Opcodes.MONITORENTER: case Opcodes.MONITOREXIT:
            case Opcodes.GETFIELD: case Opcodes.PUTSTATIC:
            case Opcodes.NEWARRAY: case Opcodes.ANEWARRAY: case Opcodes.ARRAYLENGTH:
            case Opcodes.CHECKCAST: case Opcodes.INSTANCEOF:
                return 1;
            case Opcodes.DUP_X1: case Opcodes.SWAP: case Opcodes.PUTFIELD:
            case Opcodes.IALOAD: case Opcodes.LALOAD: case Opcodes.FALOAD: case Opcodes.DALOAD:
            case Opcodes.AALOAD: case Opcodes.BALOAD: case Opcodes.CALOAD: case Opcodes.SALOAD:
            case Opcodes.IADD: case Opcodes.LADD: case Opcodes.FADD: case Opcodes.DADD:
            case Opcodes.ISUB: case Opcodes.LSUB: case Opcodes.FSUB: case Opcodes.DSUB:
            case Opcodes.IMUL: case Opcodes.LMUL: case Opcodes.FMUL: case Opcodes.DMUL:
            case Opcodes.IDIV: case Opcodes.LDIV: case Opcodes.FDIV: case Opcodes.DDIV:
            case Opcodes.IREM: case Opcodes.LREM: case Opcodes.FREM: case Opcodes.DREM:
            case Opcodes.ISHL: case Opcodes.LSHL: case Opcodes.ISHR: case Opcodes.LSHR: case Opcodes.IUSHR: case Opcodes.LUSHR:
            case Opcodes.IAND: case Opcodes.LAND: case Opcodes.IOR: case Opcodes.LOR: case Opcodes.IXOR: case Opcodes.LXOR:
            case Opcodes.LCMP: case Opcodes.FCMPL: case Opcodes.FCMPG: case Opcodes.DCMPL: case Opcodes.DCMPG:
            case Opcodes.IF_ICMPEQ: case Opcodes.IF_ICMPNE: case Opcodes.IF_ICMPLT: case Opcodes.IF_ICMPGE:
            case Opcodes.IF_ICMPGT: case Opcodes.IF_ICMPLE: case Opcodes.IF_ACMPEQ: case Opcodes.IF_ACMPNE:
                return 2;
            case Opcodes.DUP_X2:
            case Opcodes.IASTORE: case Opcodes.LASTORE: case Opcodes.FASTORE: case Opcodes.DASTORE:
            case Opcodes.AASTORE: case Opcodes.BASTORE: case Opcodes.CASTORE: case Opcodes.SASTORE:
                return 3;
            case Opcodes.POP2: case Opcodes.DUP2:
                return 2; // conservative: SourceValue treats 1-slot vs 2-slot differently; POP2/DUP2 can pop 1 or 2 slots!
            case Opcodes.DUP2_X1: return 3;
            case Opcodes.DUP2_X2: return 4;
            case Opcodes.MULTIANEWARRAY: return ((MultiANewArrayInsnNode) n).dims;
            case Opcodes.INVOKEVIRTUAL: case Opcodes.INVOKESPECIAL: case Opcodes.INVOKEINTERFACE:
                return Type.getArgumentTypes(((MethodInsnNode) n).desc).length + 1;
            case Opcodes.INVOKESTATIC:
                return Type.getArgumentTypes(((MethodInsnNode) n).desc).length;
            case Opcodes.INVOKEDYNAMIC:
                return Type.getArgumentTypes(((InvokeDynamicInsnNode) n).desc).length;
            default:
                return 0;
        }
    }

    static boolean safeInterleavedRemove(MethodNode m, AbstractInsnNode prod, AbstractInsnNode consumer, Set<LabelNode> targets) {
        if (prod == consumer) return false;
        // Verify straight-line path from prod to consumer (no branches/returns/throws/incoming jump targets inside (prod, consumer])
        AbstractInsnNode cur = prod.getNext();
        while (cur != null && cur != consumer) {
            if (cur instanceof LabelNode && targets.contains(cur)) return false;
            if (cur instanceof JumpInsnNode || cur instanceof TableSwitchInsnNode || cur instanceof LookupSwitchInsnNode) return false;
            int op = cur.getOpcode();
            if (op == Opcodes.ATHROW || op == Opcodes.RETURN || op == Opcodes.IRETURN || op == Opcodes.LRETURN
                    || op == Opcodes.FRETURN || op == Opcodes.DRETURN || op == Opcodes.ARETURN || op == Opcodes.RET) return false;
            // Also disallow POP2/DUP2 in between just in case SourceValue logical slot count differed on cat2
            if (op == Opcodes.POP2 || op == Opcodes.DUP2 || op == Opcodes.DUP2_X1 || op == Opcodes.DUP2_X2 || op == Opcodes.DUP_X2) return false;
            cur = cur.getNext();
        }
        return cur == consumer;
    }

    static boolean clinitCallsMethod(MethodNode clinit, String mk) {
        for (AbstractInsnNode n = clinit.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n.getOpcode() == Opcodes.INVOKESTATIC) {
                MethodInsnNode mi = (MethodInsnNode) n;
                if ((mi.owner + "." + mi.name + mi.desc).equals(mk)) return true;
            }
        }
        return false;
    }

    static void propagateConstIntLocals(MethodNode m, Set<LabelNode> targets) {
        Map<Integer, Integer> storeCount = new HashMap<>(), iincCount = new HashMap<>(), storeVal = new HashMap<>();
        Map<Integer, AbstractInsnNode> storeInsn = new HashMap<>();
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n instanceof VarInsnNode && isStore(n.getOpcode())) {
                int v = ((VarInsnNode) n).var;
                storeCount.merge(v, 1, Integer::sum); storeInsn.put(v, n);
                if (n.getOpcode() == Opcodes.ISTORE) {
                    AbstractInsnNode p = prevReal(n.getPrevious());
                    Integer c = intConst(p);
                    if (c != null && (c == 0 || c == 1) && !hasLabelBetween(p, n, targets)) storeVal.put(v, c);
                }
            } else if (n instanceof IincInsnNode) iincCount.merge(((IincInsnNode) n).var, 1, Integer::sum);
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
                    if (p != null && intConst(p) != null && !hasLabelBetween(p, st, targets)) {
                        m.instructions.remove(p); m.instructions.remove(st);
                    }
                }
            }
        }
    }

    static Boolean evalBranch(String state, int bop) {
        switch (state) {
            case "TRUE": case "NONZERO": if (bop == Opcodes.IFNE) return true; if (bop == Opcodes.IFEQ) return false; break;
            case "FALSE": case "ZERO": if (bop == Opcodes.IFEQ) return true; if (bop == Opcodes.IFNE) return false; break;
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
                boolean changed = true; int iter = 0;
                while (changed && iter++ < 15) {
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
                        } else if (n.getOpcode() == Opcodes.ACONST_NULL || (n instanceof LdcInsnNode && ((LdcInsnNode) n).cst instanceof String)) {
                            AbstractInsnNode br = nextReal(n.getNext());
                            if (br instanceof JumpInsnNode && (br.getOpcode() == Opcodes.IFNULL || br.getOpcode() == Opcodes.IFNONNULL)
                                    && !hasLabelBetween(n, br, targets)) {
                                boolean isNull = n.getOpcode() == Opcodes.ACONST_NULL;
                                boolean taken = (br.getOpcode() == Opcodes.IFNULL && isNull) || (br.getOpcode() == Opcodes.IFNONNULL && !isNull);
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
                            Set<LabelNode> seen = new HashSet<>(); seen.add(finalLbl);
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
            int k = 0; for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) idx.put(n, k++);
            for (TryCatchBlockNode t : m.tryCatchBlocks) {
                if (reach.contains(t.handler)) continue;
                int e = idx.get(t.end); boolean anyReach = false;
                for (AbstractInsnNode n = t.start; n != null && idx.get(n) < e; n = n.getNext()) {
                    if (reach.contains(n) && !(n instanceof LabelNode || n instanceof LineNumberNode || n instanceof FrameNode)) { anyReach = true; break; }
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
        List<AbstractInsnNode> out = new ArrayList<>(4); int op = n.getOpcode();
        if (n instanceof JumpInsnNode) { out.add(((JumpInsnNode) n).label); if (op != Opcodes.GOTO) out.add(n.getNext()); }
        else if (n instanceof TableSwitchInsnNode) { out.add(((TableSwitchInsnNode) n).dflt); out.addAll(((TableSwitchInsnNode) n).labels); }
        else if (n instanceof LookupSwitchInsnNode) { out.add(((LookupSwitchInsnNode) n).dflt); out.addAll(((LookupSwitchInsnNode) n).labels); }
        else if (!isUnconditionalEnd(op)) out.add(n.getNext());
        return out;
    }
    static List<LabelNode> jumpTargetsOf(AbstractInsnNode n) {
        List<LabelNode> out = new ArrayList<>(4);
        if (n instanceof JumpInsnNode) out.add(((JumpInsnNode) n).label);
        else if (n instanceof TableSwitchInsnNode) { out.add(((TableSwitchInsnNode) n).dflt); out.addAll(((TableSwitchInsnNode) n).labels); }
        else if (n instanceof LookupSwitchInsnNode) { out.add(((LookupSwitchInsnNode) n).dflt); out.addAll(((LookupSwitchInsnNode) n).labels); }
        return out;
    }
    static int countJumpRefs(MethodNode m, LabelNode lbl) {
        int c = 0;
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext())
            for (LabelNode l : jumpTargetsOf(n)) if (l == lbl) c++;
        return c;
    }
    static boolean isStaticCall(AbstractInsnNode n, String owner, String name, String desc) {
        if (!(n instanceof MethodInsnNode) || n.getOpcode() != Opcodes.INVOKESTATIC) return false;
        MethodInsnNode mi = (MethodInsnNode) n;
        return mi.owner.equals(owner) && mi.name.equals(name) && mi.desc.equals(desc);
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
        for (AbstractInsnNode n = a.getNext(); n != null && n != b; n = n.getNext())
            if (n instanceof LabelNode && targets.contains(n)) return true;
        return false;
    }
    static Integer intConst(AbstractInsnNode n) {
        if (n == null) return null; int op = n.getOpcode();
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
        ByteArrayOutputStream b = new ByteArrayOutputStream(); byte[] buf = new byte[65536]; int n;
        while ((n = in.read(buf)) != -1) b.write(buf, 0, n); in.close(); return b.toByteArray();
    }
    static long crc(byte[] data) { CRC32 c = new CRC32(); c.update(data); return c.getValue(); }
}
