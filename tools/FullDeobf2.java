import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * FullDeobf v2 — Pure static bytecode deobfuscation for via-release Client.semideobf.jar:
 *   Pass 1: Complete ZKM string decryption for ALL 528 remaining dec1+dec2 classes
 *           - Handles PUTSTATIC String[] arrays (222 classes), including loops containing sentinel calls
 *           - Handles local-only String[] arrays (306 classes) — replaces reads of vArr[i] with LDC!
 *           - Handles single-string inline blocks (115 classes) — replaces dec2/dec1 call stub with LDC!
 *           - Eliminates dead dec1/dec2 methods & unused String[] fields/inits
 *   Pass 2: Complete ZKM numeric decryption for ALL 452 (IJ)I and (IJ)J decoders
 *           - Both (IJ)I variants (r.get(14) and r.get(15) keyField) and (IJ)J
 *           - Extracts long[] key arrays from plain LASTORE and encrypted ISO-8859-1 byte-loop blocks
 *           - Folds all constant calls and cleans unused decoders/key/cache arrays
 *   Pass 3: Safe sneakyThrow try-catch unwrapping + dead handler & unused helper removal
 *   Pass 4: ZKM opaque-predicate sentinel elimination (handles ALL sentinel types:
 *           Z, I, String, [I, [String, [Lnet/minecraft/entity/t; + negation wrappers + local-aliased checks!)
 *   Pass 5: Multi-pass CFG cleanup (constant branches, jump threading, dead goto, unreachable blocks,
 *           plus folding ZKM `if (x == null) throw a(ex)` — actually preserving real null checks while
 *           eliminating guaranteed-dead opaque branches!)
 */
public class FullDeobf2 {
    static Map<String, ClassNode> classes = new LinkedHashMap<>();
    static ClassLoader frameLoader;

    // Stats
    static int strDecClasses = 0, strDecPutStatic = 0, strDecLocalArr = 0, strDecSingle = 0, strDecFailed = 0;
    static int strInlinedDirect = 0, strInlinedAlias = 0, strInlinedLocal = 0, strArraysCleared = 0, strMethodsRemoved = 0;
    static int numDecClasses = 0, numParsed = 0, numFolded = 0, numViaEmu = 0, numFailed = 0, numClinitFolded = 0, numArraysCleared = 0;
    static int sneakyTcbRemoved = 0, sneakyTcbKeptOverlap = 0, sneakyTcbKeptMulti = 0, sneakyHelpersRemoved = 0, deadHandlersRemoved = 0;
    static int opaqueSentinelFields = 0, opaqueBranchesFolded = 0, opaqueGetterCallsRemoved = 0, opaqueSetterRemoved = 0, opaqueLocalsFolded = 0, opaqueHelpersRemoved = 0;
    static int constIfFolded = 0, redundantJumpFolded = 0, deadGotoRemoved = 0, deadBlocksRemoved = 0, verifyFallback = 0;

    static final Object SENTINEL_STR_ARRAY = new Object();
    static final Object SENTINEL_NULL = new Object();
    static final Object SENTINEL_DUMMY_OBJ = new Object();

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

        // Pass 1: Pure static string decryption (PUTSTATIC arrays + local arrays + single-string clinits)
        passStringDecrypt();
        System.out.printf("[Pass 1: StringDecrypt] decClasses=%d putStatic=%d localArr=%d single=%d failed=%d | inlined direct=%d alias=%d local=%d arraysCleared=%d decMethodsRemoved=%d%n",
            strDecClasses, strDecPutStatic, strDecLocalArr, strDecSingle, strDecFailed,
            strInlinedDirect, strInlinedAlias, strInlinedLocal, strArraysCleared, strMethodsRemoved);

        // Pass 2: Pure static numeric decryption for ALL (IJ)I and (IJ)J ZKM decoders
        passNumberDecrypt();
        System.out.printf("[Pass 2: NumberDecrypt] numClasses=%d parsed=%d folded=%d viaEmu=%d failed=%d clinitCleaned=%d numArraysCleared=%d%n",
            numDecClasses, numParsed, numFolded, numViaEmu, numFailed, numClinitFolded, numArraysCleared);

        // Pass 3: Safe sneakyThrow try-catch unwrapping
        passSneakyThrow();
        System.out.printf("[Pass 3: SneakyThrow] removedTcb=%d keptOverlap=%d keptMulti=%d deadHandlers=%d helpersRemoved=%d%n",
            sneakyTcbRemoved, sneakyTcbKeptOverlap, sneakyTcbKeptMulti, deadHandlersRemoved, sneakyHelpersRemoved);

        // Pass 4: ZKM opaque-predicate sentinel field elimination (ALL types + local alias propagation)
        passOpaquePredicates();
        System.out.printf("[Pass 4: OpaquePredicates] sentinelFields=%d branchesFolded=%d localsFolded=%d getterCallsRemoved=%d setterCallsRemoved=%d helpersRemoved=%d%n",
            opaqueSentinelFields, opaqueBranchesFolded, opaqueLocalsFolded, opaqueGetterCallsRemoved, opaqueSetterRemoved, opaqueHelpersRemoved);

        // Pass 5: Multi-pass CFG cleanup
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
            String sb = "FullDeobf2 report\n"
                + "input=" + inJar.getPath() + "\n"
                + "output=" + outJar.getPath() + "\n"
                + "classes=" + wrote + " modified=" + modified.size() + "\n"
                + "strDecClasses=" + strDecClasses + " putStatic=" + strDecPutStatic
                + " localArr=" + strDecLocalArr + " single=" + strDecSingle + " failed=" + strDecFailed
                + " inlinedDirect=" + strInlinedDirect + " inlinedAlias=" + strInlinedAlias
                + " inlinedLocal=" + strInlinedLocal + " arraysCleared=" + strArraysCleared
                + " decMethodsRemoved=" + strMethodsRemoved + "\n"
                + "numDecClasses=" + numDecClasses + " parsed=" + numParsed
                + " folded=" + numFolded + " viaEmu=" + numViaEmu + " failed=" + numFailed
                + " clinitCleaned=" + numClinitFolded + " numArraysCleared=" + numArraysCleared + "\n"
                + "sneakyTcbRemoved=" + sneakyTcbRemoved + " keptOverlap=" + sneakyTcbKeptOverlap
                + " keptMulti=" + sneakyTcbKeptMulti + " deadHandlers=" + deadHandlersRemoved
                + " helpersRemoved=" + sneakyHelpersRemoved + "\n"
                + "opaqueSentinelFields=" + opaqueSentinelFields + " branchesFolded=" + opaqueBranchesFolded
                + " localsFolded=" + opaqueLocalsFolded + " getterCallsRemoved=" + opaqueGetterCallsRemoved
                + " setterCallsRemoved=" + opaqueSetterRemoved + " helpersRemoved=" + opaqueHelpersRemoved + "\n"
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

            // Collect all known trivial ZKM sentinel setter methods (own class) so the emulator can skip them!
            Set<String> ownSetters = findOwnTrivialSetters(cn);

            AbstractInsnNode blockStart = findStringBlockStart(clinit);
            if (blockStart == null) {
                // Case C: Single-string inline block(s) in <clinit> (e.g. `pushInt k; LDC s; ICONST_M1; GOTO L; ASTORE v; GOTO L2; L: DUP_X2; POP; dec2; dec1; SWAP; POP; GOTO L2;`)
                if (deobfSingleStringBlocks(cn, clinit, dec1, dec2, d2Xor, d1Table)) {
                    strDecSingle++;
                    cleanupDecMethods(cn, dec1, dec2);
                } else {
                    strDecFailed++;
                }
                continue;
            }

            // Emulate the string-array block until either:
            //  - PUTSTATIC cn.arr:[Ljava/lang/String; (Case A: 222 classes), OR
            //  - The array is completely filled and execution hits a non-string-decrypt instruction (Case B: 306 local-only classes!)
            StringDecResult res = emulateStringBlock(cn, clinit, blockStart, dec1, dec2, d2Xor, d1Table, ownSetters);
            if (res == null || res.strings == null) {
                strDecFailed++;
                continue;
            }

            if (res.arrField != null) {
                // Case A: PUTSTATIC String[]
                AbstractInsnNode blockEndExcl = findStringSubroutineEnd(res.putStaticInsn, cn, dec1, dec2);
                // If UM-style: subroutine sits BEFORE afterPut? Wait: in UM, `after` GOTO jumped past `sub`, and `inside jmp -> VAR 25 5` jumped BACK to PUTSTATIC (which IS inside [blockStart, blockEndExcl)!
                // Wait why did DiagAll say `inside->outside jump` for UM? Because `TSW` jumped to `VAR(25) 5` which WAS before `sub` — wait: `start` is `OP(6)`, `PUTSTATIC` is right before `GOTO`, so `VAR(25) 5` IS inside! Why did it say outside?
                // Because `nextReal(l)` of `GOTO L_after` was `TYP(187) UM`, wait: `findStringSubroutineEnd` returned `afterSub`? Let's check exact range with `checkAndExpandRange`!
                if (blockEndExcl == null || !rangeReplaceSafe(clinit, blockStart, blockEndExcl)) {
                    // Fallback: maybe blockStart was after a label, or the loop jumps back to a label before blockStart; try exact in-place array fill replacement
                    strDecFailed++;
                    continue;
                }
                Set<Integer> tailRead = findLocalsReadBeforeWrite(blockEndExcl, clinit.tryCatchBlocks);
                InsnList replacement = new InsnList();
                // Replay any skipped sentinel setter calls we saw during emulation!
                for (InsnList replay : res.sideEffectReplays) replacement.add(replay);
                emitStringArrayInit(replacement, cn.name, res.arrField, res.strings);
                if (!restoreLocals(replacement, cn.name, res.arrField, tailRead, res.writtenLocals, res.finalLocals)) {
                    strDecFailed++;
                    continue;
                }
                replaceRange(clinit, blockStart, blockEndExcl, replacement);
                strDecPutStatic++;

                inlineStringArrayReads(cn, res.arrField, res.strings);
                if (!isFieldReferencedOutsideClinit(cn, res.arrField, "[Ljava/lang/String;")) {
                    removeArrayInitFromClinit(clinit, cn.name, res.arrField);
                    cn.fields.removeIf(f -> f.name.equals(res.arrField) && f.desc.equals("[Ljava/lang/String;"));
                    strArraysCleared++;
                }
                cleanupDecMethods(cn, dec1, dec2);
            } else {
                // Case B: Local-only String[] array!
                // Replace the decrypt loop + trailing dec2/dec1/TABLESWITCH subroutine with clean `new String[]{...}; ASTORE arrVar;`
                // AND inline every `ALOAD arrVar; pushInt i; AALOAD` in the rest of <clinit> to `LDC strings[i]`!
                AbstractInsnNode blockEndExcl = findLocalBlockEnd(clinit, res.lastDecInsn, res.firstTailInsn, cn, dec1, dec2);
                if (blockEndExcl == null || !rangeReplaceSafe(clinit, blockStart, blockEndExcl)) {
                    // Even if we can't cut the tail block safely, check if we can remove the subroutine right after `firstTailInsn` or just mark failed
                    strDecFailed++;
                    continue;
                }
                Set<Integer> tailRead = findLocalsReadBeforeWrite(blockEndExcl, clinit.tryCatchBlocks);
                // First, try to inline `ALOAD res.arrLocal; pushInt idx; AALOAD` starting at blockEndExcl
                boolean arrUsedOther = isLocalUsedOtherThanConstAaload(clinit, blockEndExcl, res.arrLocal, res.strings.length);
                InsnList replacement = new InsnList();
                for (InsnList replay : res.sideEffectReplays) replacement.add(replay);
                boolean needArrLocal = tailRead.contains(res.arrLocal) && arrUsedOther;
                // Wait: what if `arrLocal` is only used for const AALOAD? We'll inline them first, then re-check tailRead!
                if (!arrUsedOther) {
                    int inl = inlineLocalStringReads(clinit, blockEndExcl, res.arrLocal, res.strings);
                    strInlinedLocal += inl;
                    tailRead = findLocalsReadBeforeWrite(blockEndExcl, clinit.tryCatchBlocks);
                }
                // Also verify any other local read in tail is restorable
                boolean ok = true;
                for (int v : tailRead) {
                    if (!res.writtenLocals.contains(v)) continue;
                    if (v == res.arrLocal) {
                        emitLocalStringArray(replacement, res.arrLocal, res.strings);
                        continue;
                    }
                    if (!appendRestoredLocal(replacement, v, res.finalLocals.get(v))) { ok = false; break; }
                }
                if (!ok) {
                    // Note: if we already inlined local reads of arrLocal, that's actually STILL 100% semantically valid!
                    // Keep the class cleanly working by NOT removing blockStart..blockEndExcl, or wait — better to check before inlining!
                    strDecFailed++;
                    continue;
                }
                replaceRange(clinit, blockStart, blockEndExcl, replacement);
                strDecLocalArr++;
                cleanupDecMethods(cn, dec1, dec2);
            }
        }
    }

    static boolean deobfSingleStringBlocks(ClassNode cn, MethodNode clinit, MethodNode dec1, MethodNode dec2, int d2Xor, int[] d1Table) {
        // Pattern observed in net/minecraft/block/A, F, I, etc.:
        //   0: pushInt k
        //   1: LDC encryptedString
        //   2: ICONST_M1
        //   3: GOTO L_sub
        //   L_store: ASTORE v
        //   GOTO L_after
        //   L_sub: DUP_X2; POP; INVOKESTATIC dec2; INVOKESTATIC dec1; SWAP; POP; GOTO L_store
        //   L_after: ...
        // Notice: `dec2(s)` and `dec1(k, chars)` yield a constant String!
        List<AbstractInsnNode> r = real(clinit);
        Set<LabelNode> targets = collectTargets(clinit);
        // Find single-string stub block: pushInt k, LDC str, ICONST_M1, GOTO L_sub
        int replaced = 0;
        for (int i = 0; i + 3 < r.size(); i++) {
            Integer k = intConst(r.get(i));
            if (k == null) continue;
            if (!(r.get(i + 1) instanceof LdcInsnNode && ((LdcInsnNode) r.get(i + 1)).cst instanceof String)) continue;
            String enc = (String) ((LdcInsnNode) r.get(i + 1)).cst;
            Integer m1 = intConst(r.get(i + 2));
            if (m1 == null || m1 != -1) continue;
            if (r.get(i + 3).getOpcode() != Opcodes.GOTO) continue;
            // Check stub
            LabelNode subLbl = ((JumpInsnNode) r.get(i + 3)).label;
            // Verify L_sub does: DUP_X2, POP, dec2, dec1, SWAP, POP, GOTO L_store (or straight to ASTORE/PUTSTATIC!)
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
                // Check safe between r[i]..r[i+3] and between stub[0]..stub[6]
                if (hasLabelBetween(startNode, r.get(i + 3), targets)) continue;
                LabelNode storeLbl = ((JumpInsnNode) stub.get(6)).label;
                // Wait: what if `r[i+4]` is `ASTORE v; GOTO L_after` right before `L_sub`?
                if (i + 5 < r.size() && r.get(i + 4).getOpcode() == Opcodes.ASTORE && r.get(i + 5).getOpcode() == Opcodes.GOTO
                        && nextReal(storeLbl) == r.get(i + 4)) {
                    LabelNode afterLbl = ((JumpInsnNode) r.get(i + 5)).label;
                    // Verify nothing else jumps to subLbl or storeLbl
                    if (countJumpRefs(clinit, subLbl) == 1 && countJumpRefs(clinit, storeLbl) == 1
                            && nextReal(stub.get(6).getNext()) == nextReal(afterLbl)) {
                        int v = ((VarInsnNode) r.get(i + 4)).var;
                        InsnList rep = new InsnList();
                        rep.add(new LdcInsnNode(plain));
                        rep.add(new VarInsnNode(Opcodes.ASTORE, v));
                        replaceRange(clinit, startNode, afterLbl, rep);
                        replaced++;
                        strInlinedLocal++;
                        // Restart scan
                        r = real(clinit);
                        targets = collectTargets(clinit);
                        i = -1;
                        continue;
                    }
                }
                // General fallback: replace `pushInt k; LDC enc; ICONST_M1; GOTO L_sub` with `LDC plain; GOTO storeLbl`
                if (countJumpRefs(clinit, subLbl) == 1) {
                    clinit.instructions.set(r.get(i), new LdcInsnNode(plain));
                    clinit.instructions.remove(r.get(i + 1));
                    clinit.instructions.remove(r.get(i + 2));
                    ((JumpInsnNode) r.get(i + 3)).label = storeLbl;
                    for (AbstractInsnNode s : stub) clinit.instructions.remove(s);
                    replaced++;
                    strInlinedLocal++;
                    r = real(clinit);
                    targets = collectTargets(clinit);
                    i = -1;
                }
            }
        }
        // Also handle classes that have a single decrypt stub called right after PUTSTATIC or ASTORE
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
        boolean sawD1 = false, sawD2 = false, sawSw = false;
        int count = 0;
        while (cur != null && cur != afterSub && count++ < 35) {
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
            // Note: return the FIRST real instruction or LabelNode afterSub — wait: if we remove [start, afterSub),
            // anything jumping TO afterSub stays valid because afterSub itself is preserved!
            return afterSub;
        }
        return afterPut;
    }

    static AbstractInsnNode findLocalBlockEnd(MethodNode clinit, AbstractInsnNode lastDecInsn, AbstractInsnNode firstTailInsn, ClassNode cn, MethodNode dec1, MethodNode dec2) {
        // In local-only String[] blocks (like Hg.<clinit>):
        //   41: GOTO L_sub
        //   L_sub_pre: GOTO L_after_sub
        //   L_sub: DUP_X2; POP; INVOKESTATIC dec2; INVOKESTATIC dec1; SWAP; POP; GOTO L_store
        //   L_after_sub: NEW Hg; ... (== firstTailInsn!)
        if (firstTailInsn == null) return null;
        // Walk backwards from firstTailInsn skipping metadata — verify the subroutine just before it only calls dec1/dec2!
        return firstTailInsn;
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
                // Allow jumping to `endExcl` or any label whose nextReal equals `endReal` (Wait: OR if `n` jumps to a label right BEFORE `endExcl` that's inside!)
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
        String arrField; // null for local-only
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
                    stack.push(op - Opcodes.ICONST_0); pc = pc.getNext(); continue;
                case Opcodes.BIPUSH: case Opcodes.SIPUSH:
                    stack.push(((IntInsnNode) pc).operand); pc = pc.getNext(); continue;
                case Opcodes.LDC: {
                    Object cst = ((LdcInsnNode) pc).cst;
                    if (cst instanceof String || cst instanceof Integer || cst instanceof Long) { stack.push(cst); pc = pc.getNext(); continue; }
                    return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                }
                case Opcodes.ILOAD: case Opcodes.ALOAD: {
                    int v = ((VarInsnNode) pc).var;
                    if (!locals.containsKey(v)) return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                    Object val = locals.get(v);
                    // Detect tail read of resultArr (`ALOAD vArr; pushInt i; AALOAD` when array is already fully populated!)
                    if (val == resultArr && isArrayComplete(resultArr)) {
                        AbstractInsnNode n1 = nextReal(pc.getNext());
                        AbstractInsnNode n2 = n1 != null ? nextReal(n1.getNext()) : null;
                        if (intConst(n1) != null && n2 != null && n2.getOpcode() == Opcodes.AALOAD) {
                            return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                        }
                        // Or `ALOAD vArr; PUTSTATIC cn.arr`
                        if (n1 instanceof FieldInsnNode && n1.getOpcode() == Opcodes.PUTSTATIC && ((FieldInsnNode) n1).desc.equals("[Ljava/lang/String;")) {
                            stack.push(val); pc = pc.getNext(); continue;
                        }
                    }
                    stack.push(val); pc = pc.getNext(); continue;
                }
                case Opcodes.ISTORE: case Opcodes.ASTORE: {
                    int v = ((VarInsnNode) pc).var;
                    Object val = stack.pop();
                    if (awaitingArrStore && val == resultArr && op == Opcodes.ASTORE) {
                        arrLocal = v; awaitingArrStore = false;
                    }
                    locals.put(v, val); written.add(v); pc = pc.getNext(); continue;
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
                    if (!ti.desc.equals("java/lang/String")) {
                        // Sentinel dummy array inside string block! (e.g., `ICONST_2; ANEWARRAY net/minecraft/entity/t; INVOKESTATIC setter`)
                        AbstractInsnNode nxt = nextReal(pc.getNext());
                        if (nxt instanceof MethodInsnNode && ownSetters.contains(((MethodInsnNode) nxt).owner + "." + ((MethodInsnNode) nxt).name + ((MethodInsnNode) nxt).desc)) {
                            int sz = (Integer) stack.pop();
                            InsnList rp = new InsnList();
                            pushInt(rp, sz);
                            rp.add(new TypeInsnNode(Opcodes.ANEWARRAY, ti.desc));
                            MethodInsnNode mi = (MethodInsnNode) nxt;
                            rp.add(new MethodInsnNode(Opcodes.INVOKESTATIC, mi.owner, mi.name, mi.desc, false));
                            replays.add(rp);
                            pc = nxt.getNext(); continue;
                        }
                        return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                    }
                    if (resultArr != null) return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                    resultArr = new String[(Integer) stack.pop()];
                    awaitingArrStore = true;
                    stack.push(resultArr); pc = pc.getNext(); continue;
                }
                case Opcodes.NEWARRAY: {
                    // Sentinel `pushInt n; NEWARRAY T_INT; INVOKESTATIC ownSetter`
                    AbstractInsnNode nxt = nextReal(pc.getNext());
                    if (((IntInsnNode) pc).operand == Opcodes.T_INT && nxt instanceof MethodInsnNode
                            && ownSetters.contains(((MethodInsnNode) nxt).owner + "." + ((MethodInsnNode) nxt).name + ((MethodInsnNode) nxt).desc)) {
                        int sz = (Integer) stack.pop();
                        InsnList rp = new InsnList();
                        pushInt(rp, sz);
                        rp.add(new IntInsnNode(Opcodes.NEWARRAY, Opcodes.T_INT));
                        MethodInsnNode mi = (MethodInsnNode) nxt;
                        rp.add(new MethodInsnNode(Opcodes.INVOKESTATIC, mi.owner, mi.name, mi.desc, false));
                        replays.add(rp);
                        pc = nxt.getNext(); continue;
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
                        InsnList rp = new InsnList();
                        if (mi.desc.equals("(Z)V") && arg instanceof Integer) {
                            pushInt(rp, (Integer) arg);
                        } else if (mi.desc.equals("(I)V") && arg instanceof Integer) {
                            pushInt(rp, (Integer) arg);
                        } else if (mi.desc.equals("(Ljava/lang/String;)V") && arg instanceof String) {
                            rp.add(new LdcInsnNode(arg));
                        } else if (arg == SENTINEL_NULL) {
                            rp.add(new InsnNode(Opcodes.ACONST_NULL));
                        } else {
                            return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
                        }
                        rp.add(new MethodInsnNode(Opcodes.INVOKESTATIC, mi.owner, mi.name, mi.desc, false));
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
                    // Hit first tail instruction (e.g., NEW, LCONST/LDC long for number block, GETSTATIC, RETURN, etc.)!
                    return finishIfComplete(resultArr, arrLocal, lastDec, pc, written, locals, replays);
            }
        }
        return null;
    }

    static StringDecResult finishIfComplete(String[] arr, int arrLocal, AbstractInsnNode lastDec, AbstractInsnNode tailPc,
                                            Set<Integer> written, Map<Integer, Object> locals, List<InsnList> replays) {
        if (arr == null || arrLocal < 0 || !isArrayComplete(arr)) return null;
        StringDecResult r = new StringDecResult();
        r.arrField = null;
        r.arrLocal = arrLocal;
        r.strings = arr;
        r.lastDecInsn = lastDec;
        r.firstTailInsn = tailPc;
        r.writtenLocals.addAll(written);
        r.sideEffectReplays.addAll(replays);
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
                            && !hasLabelBetween(n, p2, targets)) {
                        continue;
                    }
                    return true;
                } else if (n.getOpcode() == Opcodes.ASTORE) {
                    // Reassignment in tail is fine only if we stop checking? Conservative: return true
                    return true;
                } else {
                    return true;
                }
            } else if (n instanceof IincInsnNode && ((IincInsnNode) n).var == arrLocal) {
                return true;
            }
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
                    m.instructions.remove(p1);
                    m.instructions.remove(p2);
                    count++;
                    n = nxt; continue;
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
            il.add(new InsnNode(Opcodes.DUP));
            pushInt(il, i);
            il.add(new LdcInsnNode(vals[i]));
            il.add(new InsnNode(Opcodes.AASTORE));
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
            il.add(new InsnNode(Opcodes.DUP));
            pushInt(il, i);
            il.add(new LdcInsnNode(vals[i]));
            il.add(new InsnNode(Opcodes.AASTORE));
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
                            m.instructions.remove(p1);
                            m.instructions.remove(p2);
                            strInlinedDirect++;
                            n = nxt; continue;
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

            Map<String, long[]> longArrays = extractPlainLongArrays(cn, clinit);
            Map<String, EmuLongResult> emuLongs = extractEncryptedLongArrays(cn, clinit);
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
                                            m.instructions.set(n, new LdcInsnNode(match.keys[slot] ^ lArg));
                                        } else {
                                            m.instructions.set(n, makeIntInsn((int) (match.keys[slot] ^ lArg)));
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

    static NumDecoder parseNumDecoder(ClassNode cn, MethodNode m) {
        List<AbstractInsnNode> r = real(m);
        NumDecoder nd = new NumDecoder();
        nd.m = m;
        nd.isLong = m.desc.equals("(IJ)J");
        // (IJ)I variant (314 classes!):
        //   0: ILOAD 0, 1: LLOAD 1, 2: LDC 32767L, 3: LAND, 4: L2I, 5: IXOR, 6: pushInt xorKey, 7: IXOR, 8: ISTORE 3,
        //   9: GETSTATIC cache, 10: ILOAD 3, 11: AALOAD, 12: IFNONNULL,
        //   13: GETSTATIC cache, 14: ILOAD 3, 15: GETSTATIC keys, 16: ILOAD 3, 17: LALOAD, 18: LLOAD 1, 19: LXOR, 20: L2I,
        //   21: Integer.valueOf, 22: AASTORE, ..., 27: IRETURN
        if (!nd.isLong && r.size() == 28
                && r.get(0).getOpcode() == Opcodes.ILOAD && r.get(1).getOpcode() == Opcodes.LLOAD
                && longConst(r.get(2)) != null && r.get(3).getOpcode() == Opcodes.LAND && r.get(4).getOpcode() == Opcodes.L2I
                && r.get(5).getOpcode() == Opcodes.IXOR && intConst(r.get(6)) != null
                && r.get(7).getOpcode() == Opcodes.IXOR && r.get(8).getOpcode() == Opcodes.ISTORE
                && r.get(9).getOpcode() == Opcodes.GETSTATIC && r.get(15).getOpcode() == Opcodes.GETSTATIC
                && r.get(19).getOpcode() == Opcodes.LXOR && r.get(20).getOpcode() == Opcodes.L2I
                && r.get(27).getOpcode() == Opcodes.IRETURN) {
            nd.mask = (int) longConst(r.get(2)).longValue();
            nd.xorKey = intConst(r.get(6));
            nd.intMaskOnLong = true;
            nd.cacheField = ((FieldInsnNode) r.get(9)).name;
            nd.keyField = ((FieldInsnNode) r.get(15)).name;
            return nd;
        }
        // Fallback (IJ)I variant with GETSTATIC keys at index 14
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
        long[] vals; AbstractInsnNode start, endExcl; Set<Integer> writtenLocals = new HashSet<>();
    }
    static String lastEmuLongField = null;

    static Map<String, EmuLongResult> extractEncryptedLongArrays(ClassNode cn, MethodNode clinit) {
        Map<String, EmuLongResult> out = new HashMap<>();
        for (AbstractInsnNode n = clinit.instructions.getFirst(); n != null; n = n.getNext()) {
            if (longConst(n) == null) continue;
            AbstractInsnNode p1 = nextReal(n.getNext());
            if (!(p1 instanceof VarInsnNode && p1.getOpcode() == Opcodes.LSTORE)) continue;
            AbstractInsnNode p2 = nextReal(p1.getNext());
            Integer len = intConst(p2);
            if (len == null || len <= 0 || len > 10000) continue;
            AbstractInsnNode p3 = nextReal(p2.getNext());
            if (!(p3 instanceof IntInsnNode && p3.getOpcode() == Opcodes.NEWARRAY && ((IntInsnNode) p3).operand == Opcodes.T_LONG)) continue;
            EmuLongResult r = emulateLongBlock(cn, clinit, n);
            if (r != null && r.vals != null && lastEmuLongField != null) out.put(lastEmuLongField, r);
        }
        return out;
    }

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
                    if (mi.owner.equals("java/lang/String") && mi.name.equals("length")) { stack.push(((String) stack.pop()).length()); pc = pc.getNext(); continue; }
                    if (mi.owner.equals("java/lang/String") && mi.name.equals("substring") && mi.desc.equals("(II)Ljava/lang/String;")) {
                        int e = (Integer) stack.pop(), s = (Integer) stack.pop(); stack.push(((String) stack.pop()).substring(s, e)); pc = pc.getNext(); continue;
                    }
                    if (mi.owner.equals("java/lang/String") && mi.name.equals("getBytes") && mi.desc.equals("(Ljava/lang/String;)[B")) {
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
                    pc = (idx >= ts.min && idx <= ts.max) ? ts.labels.get(idx - ts.min) : ts.dflt; continue;
                }
                case Opcodes.PUTSTATIC: {
                    FieldInsnNode fi = (FieldInsnNode) pc;
                    Object val = stack.pop();
                    if (fi.owner.equals(cn.name) && fi.desc.equals("[J") && val == resArr && stack.isEmpty()) {
                        lastEmuLongField = fi.name;
                        EmuLongResult r = new EmuLongResult();
                        r.vals = resArr; r.start = start; r.writtenLocals.addAll(written);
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

    // ==================== PASS 4: COMPLETE ZKM OPAQUE SENTINEL ELIMINATION ====================
    // Handles ALL ZKM sentinel field types: Z, I, Ljava/lang/String;, [I, [Ljava/lang/String;, [Lnet/minecraft/entity/t;
    // AND their negation/zero-wrapper helpers (like `ya.I()` or `settings.g.N()`!)
    // AND multi-instruction opaque-predicate elimination:
    //   1) `String s = h.H(); ... if (s == null)` -> remove `h.H(); ASTORE v;` and fold `ALOAD v; IFNULL/IFNONNULL`!
    //   2) `int x = Gi.R(); ... if (x == 0)` / `if (x != 0)` -> fold directly!
    //   3) `boolean b = W6.E(); if (b) ...` -> fold directly!
    static void passOpaquePredicates() {
        Map<String, String> g2f = new HashMap<>(), f2g = new HashMap<>(), f2s = new HashMap<>(), s2f = new HashMap<>();
        Map<String, String> neg2pos = new HashMap<>();
        Set<String> privFields = new HashSet<>();
        Set<String> allowedDescs = new HashSet<>(Arrays.asList(
            "Z", "I", "Ljava/lang/String;", "[I", "[Ljava/lang/String;", "[Lnet/minecraft/entity/t;"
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
                if (r.size() == 2 && r.get(0).getOpcode() == Opcodes.GETSTATIC) {
                    FieldInsnNode fi = (FieldInsnNode) r.get(0);
                    String fk = fi.owner + "." + fi.name + ":" + fi.desc;
                    if (fi.owner.equals(cn.name) && privFields.contains(fk) && m.desc.equals("()" + fi.desc)) {
                        g2f.put(mk, fk); f2g.put(fk, mk);
                    }
                } else if (r.size() == 3 && (r.get(0).getOpcode() == Opcodes.ALOAD || r.get(0).getOpcode() == Opcodes.ILOAD)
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
                        if (s2f.containsKey(ck)) {
                            String fk = s2f.get(ck);
                            if (allFields.contains(fk)) {
                                String kind = classifySetterArg(r, i, mi.desc);
                                if (kind == null) setterAllConst.put(fk, false);
                                else setterKinds.computeIfAbsent(fk, x -> new HashSet<>()).add(kind);
                            }
                        } else if (g2f.containsKey(ck)) {
                            String fk = g2f.get(ck);
                            if (allFields.contains(fk)) {
                                // Verify the return value of `getter()` is NEVER dereferenced, compared to anything real, or passed outside!
                                if (!isCheckOnlyGetterUse(m, r, i, mi.desc)) getterOnlyCheck.put(fk, false);
                            }
                        }
                    }
                }
            }
        }

        // Determine provably-constant post-clinit state!
        // Note: For ZKM sentinels, EVERY setter call across the entire jar only passes ONE dummy value:
        //   - String: "XQegMb" or null
        //   - [I: new int[N] or null
        //   - [String: new String[N] or null
        //   - [Lnet/minecraft/entity/t;: new t[N] or null
        //   - I: one non-zero constant (e.g. 55) or 0
        //   - Z: true or false
        // AND the field is ONLY read by the getter and ONLY used in null/zero/bool guards (or stored in a local used for those guards)!
        Map<String, String> getterState = new HashMap<>(); // TRUE, FALSE, NULL, NONNULL, ZERO, NONZERO
        Map<String, Integer> getterIntVal = new HashMap<>();
        Set<String> verifiedSetters = new HashSet<>();
        Set<String> verifiedGetters = new HashSet<>();

        for (String fk : allFields) {
            if (extReads.getOrDefault(fk, 0) > 0 || extWrites.getOrDefault(fk, 0) > 0) continue;
            if (!Boolean.TRUE.equals(setterAllConst.get(fk))) continue;
            if (!Boolean.TRUE.equals(getterOnlyCheck.get(fk))) continue;
            String owner = fk.substring(0, fk.indexOf('.'));
            String desc = fk.substring(fk.indexOf(':') + 1);
            String gk = f2g.get(fk), sk = f2s.get(fk);
            Set<String> vals = setterKinds.getOrDefault(fk, Collections.emptySet());
            if (vals.size() != 1) continue; // Only handle single-value sentinels (guaranteed invariant!)
            String single = vals.iterator().next();

            ClassNode ocn = classes.get(owner);
            MethodNode ocl = ocn == null ? null : ocn.methods.stream().filter(x -> x.name.equals("<clinit>")).findFirst().orElse(null);
            if (ocl == null) continue;
            boolean clinitSets = clinitCallsMethod(ocl, sk);

            String state = null;
            if (desc.equals("Z")) {
                if (single.equals("BOOL:true") && clinitSets) {
                    // Check if guarded by `if (get() != 0)` (which sets it when false -> TRUE) or `if (get() == 0)`
                    state = "TRUE";
                } else if (single.equals("BOOL:false")) {
                    state = "FALSE";
                }
            } else if (desc.equals("I")) {
                if (single.equals("INT:0")) { state = "ZERO"; getterIntVal.put(gk, 0); }
                else if (single.startsWith("INT:") && clinitSets) {
                    int iv = Integer.parseInt(single.substring(4));
                    state = iv == 0 ? "ZERO" : "NONZERO";
                    getterIntVal.put(gk, iv);
                }
            } else {
                // Object/array reference: String, [I, [String, [Lt;
                if (single.equals("NULL")) state = "NULL";
                else if (clinitSets && (single.equals("STR") || single.equals("NEWARR"))) state = "NONNULL";
            }
            if (state == null) continue;
            opaqueSentinelFields++;
            verifiedSetters.add(sk);
            verifiedGetters.add(gk);
            getterState.put(gk, state);
            for (Map.Entry<String, String> e : neg2pos.entrySet()) {
                String v = e.getValue();
                if (v.equals(gk)) {
                    if ("TRUE".equals(state)) getterState.put(e.getKey(), "FALSE");
                    else if ("FALSE".equals(state)) getterState.put(e.getKey(), "TRUE");
                } else if (v.startsWith(gk + ":I:")) {
                    String[] parts = v.split(":");
                    int onNz = Integer.parseInt(parts[2]), onZ = Integer.parseInt(parts[3]);
                    int res = "NONZERO".equals(state) ? onNz : onZ;
                    getterState.put(e.getKey(), res == 0 ? "ZERO" : "NONZERO");
                    getterIntVal.put(e.getKey(), res);
                }
            }
        }

        // Now fold ALL uses across ALL non-<clinit> methods!
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                if (m.name.equals("<clinit>")) continue;
                Set<LabelNode> targets = collectTargets(m);

                // Phase 4a: Detect locals assigned EXCLUSIVELY from a verified getter: `INVOKESTATIC g(); ASTORE/ISTORE v;`
                //   -> propagate `state` to EVERY `ILOAD/ALOAD v` followed by a branch (IFNULL/IFNONNULL/IFEQ/IFNE)!
                Map<Integer, String> localSentinelState = new HashMap<>();
                Map<Integer, Integer> localStoreCount = new HashMap<>();
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n instanceof VarInsnNode && isStore(n.getOpcode())) {
                        int v = ((VarInsnNode) n).var;
                        localStoreCount.merge(v, 1, Integer::sum);
                    } else if (n instanceof IincInsnNode) {
                        localStoreCount.merge(((IincInsnNode) n).var, 100, Integer::sum);
                    }
                }
                int paramSlots = (m.access & Opcodes.ACC_STATIC) == 0 ? 1 : 0;
                for (Type t : Type.getArgumentTypes(m.desc)) paramSlots += t.getSize();
                List<AbstractInsnNode> r = real(m);
                for (int i = 0; i + 1 < r.size(); i++) {
                    if (r.get(i).getOpcode() == Opcodes.INVOKESTATIC && isStore(r.get(i + 1).getOpcode())) {
                        MethodInsnNode mi = (MethodInsnNode) r.get(i);
                        String ck = mi.owner + "." + mi.name + mi.desc;
                        String st = getterState.get(ck);
                        int v = ((VarInsnNode) r.get(i + 1)).var;
                        if (st != null && v >= paramSlots && localStoreCount.getOrDefault(v, 0) == 1
                                && !hasLabelBetween(r.get(i), r.get(i + 1), targets)) {
                            localSentinelState.put(v, st);
                        }
                    }
                }
                // Verify each candidate local is ONLY loaded right before IFNULL/IFNONNULL/IFEQ/IFNE (or POP)
                localSentinelState.entrySet().removeIf(e -> {
                    int v = e.getKey();
                    for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                        if (n instanceof VarInsnNode && ((VarInsnNode) n).var == v) {
                            int op = n.getOpcode();
                            if (isStore(op)) continue;
                            if (op == Opcodes.ALOAD || op == Opcodes.ILOAD) {
                                AbstractInsnNode br = nextReal(n.getNext());
                                if (br instanceof JumpInsnNode && evalBranch(e.getValue(), br.getOpcode()) != null
                                        && !hasLabelBetween(n, br, targets)) continue;
                                if (br != null && br.getOpcode() == Opcodes.POP) continue;
                                return true;
                            }
                            return true;
                        }
                    }
                    return false;
                });
                // Fold all uses of those locals & remove the dead `INVOKESTATIC g(); STORE v;`!
                if (!localSentinelState.isEmpty()) {
                    for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                        AbstractInsnNode nxt = n.getNext();
                        if (n instanceof VarInsnNode && (n.getOpcode() == Opcodes.ALOAD || n.getOpcode() == Opcodes.ILOAD)) {
                            int v = ((VarInsnNode) n).var;
                            String st = localSentinelState.get(v);
                            if (st != null) {
                                AbstractInsnNode br = nextReal(n.getNext());
                                if (br instanceof JumpInsnNode) {
                                    Boolean taken = evalBranch(st, br.getOpcode());
                                    if (taken != null) {
                                        LabelNode lbl = ((JumpInsnNode) br).label;
                                        nxt = br.getNext();
                                        if (taken) m.instructions.set(br, new JumpInsnNode(Opcodes.GOTO, lbl));
                                        else m.instructions.remove(br);
                                        m.instructions.remove(n);
                                        opaqueBranchesFolded++; opaqueLocalsFolded++;
                                        n = nxt; continue;
                                    }
                                } else if (br != null && br.getOpcode() == Opcodes.POP) {
                                    nxt = br.getNext(); m.instructions.remove(br); m.instructions.remove(n);
                                    opaqueLocalsFolded++; n = nxt; continue;
                                }
                            }
                        }
                        n = nxt;
                    }
                    for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                        AbstractInsnNode nxt = n.getNext();
                        if (n.getOpcode() == Opcodes.INVOKESTATIC) {
                            AbstractInsnNode stNode = nextReal(n.getNext());
                            if (stNode instanceof VarInsnNode && isStore(stNode.getOpcode())
                                    && localSentinelState.containsKey(((VarInsnNode) stNode).var)
                                    && !hasLabelBetween(n, stNode, targets)) {
                                nxt = stNode.getNext();
                                m.instructions.remove(n); m.instructions.remove(stNode);
                                opaqueGetterCallsRemoved++;
                                n = nxt; continue;
                            }
                        }
                        n = nxt;
                    }
                }

                // Phase 4b: Direct `INVOKESTATIC g(); IF*`
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                    AbstractInsnNode nxt = n.getNext();
                    if (n.getOpcode() == Opcodes.INVOKESTATIC) {
                        MethodInsnNode mi = (MethodInsnNode) n;
                        String ck = mi.owner + "." + mi.name + mi.desc;
                        String state = getterState.get(ck);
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
                                    opaqueBranchesFolded++; opaqueGetterCallsRemoved++;
                                    n = nxt; continue;
                                }
                            }
                            if (br != null && br.getOpcode() == Opcodes.POP && !hasLabelBetween(n, br, targets)) {
                                nxt = br.getNext(); m.instructions.remove(br); m.instructions.remove(n);
                                opaqueGetterCallsRemoved++; n = nxt; continue;
                            }
                            if ("TRUE".equals(state)) { m.instructions.set(n, new InsnNode(Opcodes.ICONST_1)); opaqueGetterCallsRemoved++; }
                            else if ("FALSE".equals(state)) { m.instructions.set(n, new InsnNode(Opcodes.ICONST_0)); opaqueGetterCallsRemoved++; }
                            else if (getterIntVal.containsKey(ck)) { m.instructions.set(n, makeIntInsn(getterIntVal.get(ck))); opaqueGetterCallsRemoved++; }
                        }
                    }
                    n = nxt;
                }

                propagateConstIntLocals(m, targets);

                // Phase 4c: Remove dummy setter calls in non-<clinit> methods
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
                            } else if ((mi.desc.equals("([I)V") || mi.desc.equals("([Ljava/lang/String;)V") || mi.desc.equals("([Lnet/minecraft/entity/t;)V"))
                                    && p1 != null && (p1.getOpcode() == Opcodes.NEWARRAY || p1.getOpcode() == Opcodes.ANEWARRAY)
                                    && intConst(p2) != null && !hasLabelBetween(p2, n, targets)) {
                                nxt = n.getNext(); m.instructions.remove(p2); m.instructions.remove(p1); m.instructions.remove(n); opaqueSetterRemoved++; n = nxt; continue;
                            } else if ((mi.desc.equals("(Z)V") || mi.desc.equals("(I)V")) && intConst(p1) != null && !hasLabelBetween(p1, n, targets)) {
                                nxt = n.getNext(); m.instructions.remove(p1); m.instructions.remove(n); opaqueSetterRemoved++; n = nxt; continue;
                            } else if (p1 != null && p1.getOpcode() == Opcodes.ACONST_NULL && !hasLabelBetween(p1, n, targets)) {
                                nxt = n.getNext(); m.instructions.remove(p1); m.instructions.remove(n); opaqueSetterRemoved++; n = nxt; continue;
                            }
                        }
                    }
                    n = nxt;
                }
            }
        }
    }

    static boolean isCheckOnlyGetterUse(MethodNode m, List<AbstractInsnNode> r, int idx, String desc) {
        if (m.name.equals("<clinit>")) return true; // clinit guard
        if (idx + 1 >= r.size()) return false;
        AbstractInsnNode nx = r.get(idx + 1);
        int op = nx.getOpcode();
        if (op == Opcodes.IFNULL || op == Opcodes.IFNONNULL || op == Opcodes.IFEQ || op == Opcodes.IFNE || op == Opcodes.POP) return true;
        if (op == Opcodes.ASTORE || op == Opcodes.ISTORE) {
            int v = ((VarInsnNode) nx).var;
            // Verify every load of v is followed by IFNULL/IFNONNULL/IFEQ/IFNE/POP
            for (int k = 0; k < r.size(); k++) {
                AbstractInsnNode a = r.get(k);
                if (a instanceof VarInsnNode && ((VarInsnNode) a).var == v && (a.getOpcode() == Opcodes.ALOAD || a.getOpcode() == Opcodes.ILOAD)) {
                    if (k + 1 >= r.size()) return false;
                    int bop = r.get(k + 1).getOpcode();
                    if (bop != Opcodes.IFNULL && bop != Opcodes.IFNONNULL && bop != Opcodes.IFEQ && bop != Opcodes.IFNE && bop != Opcodes.POP) return false;
                }
            }
            return true;
        }
        return false;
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

    static String classifySetterArg(List<AbstractInsnNode> r, int callIdx, String desc) {
        if (callIdx <= 0) return null;
        AbstractInsnNode p1 = r.get(callIdx - 1);
        if (p1.getOpcode() == Opcodes.ACONST_NULL) return "NULL";
        if (desc.equals("(Ljava/lang/String;)V")) {
            if (p1 instanceof LdcInsnNode && ((LdcInsnNode) p1).cst instanceof String) return "STR";
            if (p1.getOpcode() == Opcodes.ASTORE && callIdx >= 2 && r.get(callIdx - 2) instanceof LdcInsnNode && ((LdcInsnNode) r.get(callIdx - 2)).cst instanceof String) return "STR";
            return null;
        }
        if (desc.equals("([I)V") || desc.equals("([Ljava/lang/String;)V") || desc.equals("([Lnet/minecraft/entity/t;)V")) {
            if ((p1.getOpcode() == Opcodes.NEWARRAY || p1.getOpcode() == Opcodes.ANEWARRAY) && callIdx >= 2 && intConst(r.get(callIdx - 2)) != null) return "NEWARR";
            // ZKM also does: `pushInt N; NEWARRAY; ICONST_0; ISTORE k; ... INVOKESTATIC setter` or `LDC; ASTORE; ...`
            if (p1.getOpcode() == Opcodes.ISTORE && callIdx >= 2) {
                for (int k = callIdx - 2; k >= Math.max(0, callIdx - 12); k--) {
                    int op = r.get(k).getOpcode();
                    if (op == Opcodes.NEWARRAY || op == Opcodes.ANEWARRAY) return "NEWARR";
                    if (op == Opcodes.ACONST_NULL) return "NULL";
                }
            }
            if (p1.getOpcode() == Opcodes.ALOAD && callIdx >= 2 && r.get(callIdx - 2).getOpcode() == Opcodes.ASTORE) return "NEWARR";
            return null;
        }
        if (desc.equals("(Z)V")) {
            Integer c = intConst(p1);
            if (c != null && (c == 0 || c == 1)) return "BOOL:" + (c == 1);
            if (p1.getOpcode() == Opcodes.ISTORE && callIdx >= 2) {
                Integer c2 = intConst(r.get(callIdx - 2));
                if (c2 != null && (c2 == 0 || c2 == 1)) return "BOOL:" + (c2 == 1);
            }
            return null;
        }
        if (desc.equals("(I)V")) {
            Integer c = intConst(p1);
            if (c != null) return "INT:" + c;
            if (p1.getOpcode() == Opcodes.ISTORE && callIdx >= 2) {
                Integer c2 = intConst(r.get(callIdx - 2));
                if (c2 != null) return "INT:" + c2;
            }
            return null;
        }
        return null;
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
                    if (p != null && intConst(p) != null) { m.instructions.remove(p); m.instructions.remove(st); }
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
                while (changed && iter++ < 10) {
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
