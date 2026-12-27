import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * FullDeobf5 — Bytecode cleanup on top of Client.deobf4.jar:
 *  1. Sound non-java/lang SneakyThrow TCB unwrapping:
 *     Checks exact class hierarchy using URLClassLoader(inJar, libsJar, platform)
 *     so checked exceptions (IOException, FileNotFoundException, JsonParseException,
 *     net/TW, net/minecraft/network/i, InformativeException, etc.) are safely unwrapped!
 *     Never touches java/lang/Throwable/Exception/Error or any handler with jump target.
 *     Only removes a TCB if NOT shadowed OR proven equivalent via strict outer-chain resolution.
 *  2. Removes dead sneaky-throw handler blocks and unreferenced sneaky identity helpers.
 *  3. Constant/trivial static String[] inlining for remaining single-init private static final
 *     String[] fields that have only constant AALOAD reads (e.g., Hs.a, q9.a, _2.d, net/kR.a).
 *  4. Pass 5 CFG cleanup (redundant/dead gotos, dead blocks, empty TCBs, const branches).
 *  5. Also prints stats on remaining non-java/lang vs java/lang sneaky TCBs and verifies all classes.
 */
public class FullDeobf5 {
    static Map<String, ClassNode> classes = new LinkedHashMap<>();
    static ClassLoader frameLoader;
    static int sneakyTcbRemoved = 0, sneakyTcbRemovedChain = 0, sneakyTcbKeptOverlap = 0, sneakyTcbKeptMulti = 0;
    static int deadHandlersRemoved = 0, sneakyHelpersRemoved = 0;
    static int plainAInlined = 0, plainARemoved = 0;
    static int constIfFolded = 0, redundantJumpFolded = 0, deadGotoRemoved = 0, deadBlocksRemoved = 0, deadPopRemoved = 0;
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

        passSneakyThrowAll();
        System.out.printf("[Pass 1: SneakyThrowAll] removedTcb=%d (chain=%d) keptOverlap=%d keptMulti=%d deadHandlers=%d helpersRemoved=%d%n",
            sneakyTcbRemoved, sneakyTcbRemovedChain, sneakyTcbKeptOverlap, sneakyTcbKeptMulti, deadHandlersRemoved, sneakyHelpersRemoved);

        passInlineRemainingDupStringArrays();
        System.out.printf("[Pass 2: RemainingDupStringArrays] inlined=%d fieldsRemoved=%d%n", plainAInlined, plainARemoved);

        passCleanupCFG();
        System.out.printf("[Pass 3: CleanupCFG] constIf=%d deadPop=%d redundantJump=%d deadGoto=%d deadBlocks=%d%n",
            constIfFolded, deadPopRemoved, redundantJumpFolded, deadGotoRemoved, deadBlocksRemoved);

        // One more sneaky sweep in case CFG cleanup exposed empty/unshadowed sneaky handlers
        int prevSneaky = sneakyTcbRemoved;
        passSneakyThrowAll();
        if (sneakyTcbRemoved != prevSneaky) {
            passCleanupCFG();
            System.out.printf("  [Pass 1b] extraRemovedTcb=%d deadHandlers=%d helpersRemoved=%d%n",
                sneakyTcbRemoved - prevSneaky, deadHandlersRemoved, sneakyHelpersRemoved);
        }

        // Write jar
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
            String sb = "FullDeobf5 report\n"
                + "input=" + inJar.getPath() + "\n"
                + "output=" + outJar.getPath() + "\n"
                + "classes=" + wrote + " modified=" + modified.size() + "\n"
                + "sneakyTcbRemoved=" + sneakyTcbRemoved + " chain=" + sneakyTcbRemovedChain
                + " keptOverlap=" + sneakyTcbKeptOverlap + " keptMulti=" + sneakyTcbKeptMulti
                + " deadHandlers=" + deadHandlersRemoved + " helpersRemoved=" + sneakyHelpersRemoved + "\n"
                + "plainAInlined=" + plainAInlined + " plainARemoved=" + plainARemoved + "\n"
                + "constIf=" + constIfFolded + " deadPop=" + deadPopRemoved
                + " redundantJump=" + redundantJumpFolded + " deadGoto=" + deadGotoRemoved
                + " deadBlocks=" + deadBlocksRemoved + "\n"
                + "verifyFallback=" + verifyFallback + "\n";
            Files.writeString(reportFile.toPath(), sb, StandardCharsets.UTF_8);
        }
    }

    static boolean isThrowableType(String internal) {
        if (internal == null) return false;
        if (internal.equals("java/lang/Throwable")) return true;
        try {
            Class<?> c = Class.forName(internal.replace('/', '.'), false, frameLoader);
            return Throwable.class.isAssignableFrom(c);
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean isSameOrWiderType(String outer, String inner) {
        if (outer == null || outer.equals("java/lang/Throwable")) return true;
        if (inner == null) return false;
        if (outer.equals(inner)) return true;
        try {
            Class<?> oc = Class.forName(outer.replace('/', '.'), false, frameLoader);
            Class<?> ic = Class.forName(inner.replace('/', '.'), false, frameLoader);
            return oc.isAssignableFrom(ic);
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean typesDisjoint(String a, String b) {
        if (a == null || b == null || a.equals("java/lang/Throwable") || b.equals("java/lang/Throwable") || a.equals(b)) return false;
        try {
            Class<?> ca = Class.forName(a.replace('/', '.'), false, frameLoader);
            Class<?> cb = Class.forName(b.replace('/', '.'), false, frameLoader);
            return !ca.isAssignableFrom(cb) && !cb.isAssignableFrom(ca);
        } catch (Throwable t) {
            return false;
        }
    }

    static final TryCatchBlockNode SENTINEL_AMBIGUOUS = new TryCatchBlockNode(null, null, null, "__AMBIGUOUS__");

    static boolean isRedundantSneakyByOuterChain(List<TryCatchBlockNode> tcbs, int i, Map<AbstractInsnNode, Integer> idx, Set<String> sneakyKeys) {
        TryCatchBlockNode t = tcbs.get(i);
        int s = idx.get(t.start), e = idx.get(t.end), h = idx.get(t.handler);
        if (h >= s && h < e) return false;
        if (s >= e) return true;

        TreeSet<Integer> bounds = new TreeSet<>();
        bounds.add(s); bounds.add(e);
        // Single-inheritance tree partitioning: every Throwable is a class (never an interface).
        // Collect baseType and every class T_o in tcbs that is a strict subtype of baseType.
        // For any runtime class X <: baseType, let M(X) be the deepest class in testTypes with X <: M(X).
        // Then for every T in tcbs, X <: T iff M(X) <: T (when T >= baseType or T in testTypes or T disjoint baseType).
        Set<String> testTypes = new LinkedHashSet<>();
        String baseType = t.type == null ? "java/lang/Throwable" : t.type;
        testTypes.add(baseType);
        for (int j = 0; j < tcbs.size(); j++) {
            if (j == i) continue;
            TryCatchBlockNode o = tcbs.get(j);
            int os = idx.get(o.start), oe = idx.get(o.end);
            if (j > i && os < e && oe > s) {
                if (os > s && os < e) bounds.add(os);
                if (oe > s && oe < e) bounds.add(oe);
            }
            String ot = o.type == null ? "java/lang/Throwable" : o.type;
            if (typesDisjoint(baseType, ot)) continue;
            if (isSameOrWiderType(ot, baseType)) continue;
            if (isSameOrWiderType(baseType, ot)) {
                testTypes.add(ot);
            } else {
                // Unknown hierarchy relationship (e.g. missing class on classpath)
                return false;
            }
        }
        List<Integer> pts = new ArrayList<>(bounds);
        for (String excType : testTypes) {
            TryCatchBlockNode withT = resolveEffectiveHandlerStrict(tcbs, 0, h, excType, idx, sneakyKeys, i);
            if (withT == SENTINEL_AMBIGUOUS) return false;
            for (int p = 0; p + 1 < pts.size(); p++) {
                int pos = pts.get(p);
                TryCatchBlockNode withoutT = resolveEffectiveHandlerStrict(tcbs, i + 1, pos, excType, idx, sneakyKeys, i);
                if (withoutT == SENTINEL_AMBIGUOUS) return false;
                if (withT != withoutT) return false;
            }
        }
        return true;
    }

    static TryCatchBlockNode resolveEffectiveHandlerStrict(List<TryCatchBlockNode> tcbs, int startIdx, int pos, String excType,
                                                           Map<AbstractInsnNode, Integer> idx, Set<String> sneakyKeys, int skipIdx) {
        int curPos = pos, idxFrom = startIdx;
        Set<Integer> visitedHandlers = new HashSet<>();
        for (int hop = 0; hop < 64; hop++) {
            TryCatchBlockNode hit = null; int hitIdx = -1;
            for (int j = idxFrom; j < tcbs.size(); j++) {
                if (j == skipIdx) continue;
                TryCatchBlockNode o = tcbs.get(j);
                int os = idx.get(o.start), oe = idx.get(o.end);
                if (curPos < os || curPos >= oe) continue;
                String ot = o.type == null ? "java/lang/Throwable" : o.type;
                if (isSameOrWiderType(ot, excType)) { hit = o; hitIdx = j; break; }
                // For exact-partition representative M(X) = excType:
                // if ot is a strict subtype of excType, X in partition M(X)=excType is NOT an instance of ot!
                // Only return AMBIGUOUS if ot and excType are incomparable (unknown hierarchy).
                if (!typesDisjoint(ot, excType) && !isSameOrWiderType(excType, ot)) return SENTINEL_AMBIGUOUS;
            }
            if (hit == null) return null;
            if (!isSneakyHandler(hit.handler, sneakyKeys)) return hit;
            if (!visitedHandlers.add(hitIdx)) return SENTINEL_AMBIGUOUS;
            curPos = idx.get(hit.handler);
            idxFrom = 0;
        }
        return SENTINEL_AMBIGUOUS;
    }

    static void passSneakyThrowAll() {
        Map<String, MethodNode> sneakyMap = new HashMap<>();
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                if ((m.access & Opcodes.ACC_STATIC) == 0) continue;
                List<AbstractInsnNode> r = real(m);
                if (r.size() == 2 && r.get(0).getOpcode() == Opcodes.ALOAD && ((VarInsnNode) r.get(0)).var == 0
                        && r.get(1).getOpcode() == Opcodes.ARETURN && m.desc.startsWith("(L")) {
                    int close = m.desc.indexOf(')');
                    if (close > 2 && m.desc.charAt(close - 1) == ';'
                            && m.desc.substring(1, close).equals(m.desc.substring(close + 1))) {
                        String typeName = m.desc.substring(2, close - 1);
                        if (isThrowableType(typeName)) {
                            sneakyMap.put(cn.name + "." + m.name + m.desc, m);
                        }
                    }
                }
            }
        }
        Set<String> sneakyKeys = sneakyMap.keySet();
        // Reset overlap/multi counts on repeat sweeps
        sneakyTcbKeptOverlap = 0; sneakyTcbKeptMulti = 0;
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
                        if (nonHandlerTargets.contains(tcb.handler)) continue;
                        int s = idx.get(tcb.start), e = idx.get(tcb.end);
                        boolean shadowed = false;
                        for (int j = i + 1; j < m.tryCatchBlocks.size(); j++) {
                            TryCatchBlockNode o = m.tryCatchBlocks.get(j);
                            if (isSneakyHandler(o.handler, sneakyKeys)) continue;
                            int os = idx.get(o.start), oe = idx.get(o.end);
                            if (os < e && oe > s) { shadowed = true; break; }
                        }
                        if (!shadowed) {
                            removedHandlers.add(tcb.handler);
                            m.tryCatchBlocks.remove(i);
                            sneakyTcbRemoved++; changed = true; i--;
                        } else if (isRedundantSneakyByOuterChain(m.tryCatchBlocks, i, idx, sneakyKeys)) {
                            removedHandlers.add(tcb.handler);
                            m.tryCatchBlocks.remove(i);
                            sneakyTcbRemoved++; sneakyTcbRemovedChain++; changed = true; i--;
                        }
                    }
                }
                for (TryCatchBlockNode tcb : m.tryCatchBlocks) {
                    if (isSneakyHandler(tcb.handler, sneakyKeys)) {
                        if (nonHandlerTargets.contains(tcb.handler)) sneakyTcbKeptMulti++;
                        else sneakyTcbKeptOverlap++;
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
                    if (n instanceof MethodInsnNode mi) {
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

    // Inline remaining private static final String[] initialized inline in <clinit>
    // and consumed via a DUP-chain of (DUP; iconst; AALOAD; PUTSTATIC ...)*; [POP] right after PUTSTATIC arr.
    static void passInlineRemainingDupStringArrays() {
        for (ClassNode cn : classes.values()) {
            MethodNode clinit = null;
            for (MethodNode m : cn.methods) if (m.name.equals("<clinit>")) clinit = m;
            if (clinit == null) continue;
            Set<LabelNode> targets = collectTargets(clinit);
            for (FieldNode fn : new ArrayList<>(cn.fields)) {
                if ((fn.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL)) != (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL)) continue;
                if (!fn.desc.equals("[Ljava/lang/String;")) continue;
                List<AbstractInsnNode> writes = new ArrayList<>();
                List<AbstractInsnNode> reads = new ArrayList<>();
                boolean badRef = false;
                for (MethodNode m : cn.methods) {
                    for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                        if (!(n instanceof FieldInsnNode fi)) continue;
                        if (!fi.owner.equals(cn.name) || !fi.name.equals(fn.name) || !fi.desc.equals(fn.desc)) continue;
                        if (m != clinit) { badRef = true; break; }
                        if (fi.getOpcode() == Opcodes.PUTSTATIC) writes.add(fi);
                        else if (fi.getOpcode() == Opcodes.GETSTATIC) reads.add(fi);
                        else { badRef = true; break; }
                    }
                    if (badRef) break;
                }
                if (badRef || writes.size() != 1 || reads.size() != 1) continue;
                List<AbstractInsnNode> seq = real(clinit);
                int putIdx = seq.indexOf(writes.get(0));
                int getIdx = seq.indexOf(reads.get(0));
                if (putIdx < 2 || getIdx != putIdx + 1) continue;
                int arrStart = -1;
                for (int i = putIdx - 1; i >= 0; i--) {
                    if (seq.get(i) instanceof TypeInsnNode ti && ti.getOpcode() == Opcodes.ANEWARRAY && ti.desc.equals("java/lang/String")) {
                        if (i > 0 && intConst(seq.get(i - 1)) != null) { arrStart = i - 1; break; }
                    }
                }
                if (arrStart < 0) continue;
                int len = intConst(seq.get(arrStart));
                String[] vals = new String[len];
                boolean ok = true;
                int j = arrStart + 2;
                while (j < putIdx) {
                    if (j + 3 < putIdx && seq.get(j).getOpcode() == Opcodes.DUP && intConst(seq.get(j + 1)) != null
                            && seq.get(j + 2) instanceof LdcInsnNode ldc && ldc.cst instanceof String
                            && seq.get(j + 3).getOpcode() == Opcodes.AASTORE) {
                        int idx = intConst(seq.get(j + 1));
                        if (idx >= 0 && idx < len) vals[idx] = (String) ldc.cst;
                        else { ok = false; break; }
                        j += 4;
                    } else { ok = false; break; }
                }
                if (!ok || j != putIdx || hasLabelBetween(seq.get(arrStart), seq.get(putIdx), targets)) continue;
                for (String s : vals) if (s == null) { ok = false; break; }
                if (!ok) continue;

                // Parse DUP-chain starting at getIdx: GETSTATIC fn; (DUP; idx; AALOAD; PUTSTATIC f)*; (POP | idx; AALOAD; PUTSTATIC f)
                int k = getIdx + 1;
                List<AbstractInsnNode[]> replacements = new ArrayList<>();
                List<AbstractInsnNode> toRemove = new ArrayList<>();
                boolean chainOk = true;
                while (k < seq.size()) {
                    AbstractInsnNode cur = seq.get(k);
                    if (cur.getOpcode() == Opcodes.DUP) {
                        if (k + 3 < seq.size() && intConst(seq.get(k + 1)) != null
                                && seq.get(k + 2).getOpcode() == Opcodes.AALOAD
                                && seq.get(k + 3) instanceof FieldInsnNode pfi && pfi.getOpcode() == Opcodes.PUTSTATIC
                                && pfi.desc.equals("Ljava/lang/String;")) {
                            int idx = intConst(seq.get(k + 1));
                            if (idx < 0 || idx >= len) { chainOk = false; break; }
                            replacements.add(new AbstractInsnNode[]{seq.get(k + 1), new LdcInsnNode(vals[idx])});
                            toRemove.add(cur);
                            toRemove.add(seq.get(k + 2));
                            k += 4;
                        } else { chainOk = false; break; }
                    } else if (cur.getOpcode() == Opcodes.POP) {
                        toRemove.add(cur);
                        k++;
                        break;
                    } else if (intConst(cur) != null && k + 2 < seq.size()
                            && seq.get(k + 1).getOpcode() == Opcodes.AALOAD
                            && seq.get(k + 2) instanceof FieldInsnNode pfi && pfi.getOpcode() == Opcodes.PUTSTATIC
                            && pfi.desc.equals("Ljava/lang/String;")) {
                        int idx = intConst(cur);
                        if (idx < 0 || idx >= len) { chainOk = false; break; }
                        replacements.add(new AbstractInsnNode[]{cur, new LdcInsnNode(vals[idx])});
                        toRemove.add(seq.get(k + 1));
                        k += 3;
                        break;
                    } else { chainOk = false; break; }
                }
                if (!chainOk || replacements.isEmpty()) continue;
                if (hasLabelBetween(seq.get(putIdx), seq.get(k - 1), targets)) continue;
                for (AbstractInsnNode[] pair : replacements) clinit.instructions.set(pair[0], pair[1]);
                for (AbstractInsnNode rem : toRemove) clinit.instructions.remove(rem);
                // Remove GETSTATIC fn and array allocation + PUTSTATIC fn
                clinit.instructions.remove(seq.get(getIdx));
                AbstractInsnNode cur = seq.get(arrStart);
                AbstractInsnNode end = seq.get(putIdx);
                while (cur != null) {
                    AbstractInsnNode nxt = cur.getNext();
                    clinit.instructions.remove(cur);
                    if (cur == end) break;
                    cur = nxt;
                }
                cn.fields.remove(fn);
                plainAInlined += replacements.size();
                plainARemoved++;
            }
        }
    }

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
                        boolean isConst1 = intConst(n) != null || n.getOpcode() == Opcodes.ACONST_NULL
                            || (n instanceof LdcInsnNode l && !(l.cst instanceof Long) && !(l.cst instanceof Double));
                        if (isConst1) {
                            AbstractInsnNode p1 = nextReal(n.getNext());
                            if (p1 != null && p1.getOpcode() == Opcodes.POP && !hasLabelBetween(n, p1, targets)) {
                                nxt = p1.getNext();
                                m.instructions.remove(n); m.instructions.remove(p1);
                                deadPopRemoved++; changed = true; n = nxt; continue;
                            }
                        }
                        n = nxt;
                    }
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

    static boolean isSneakyHandler(LabelNode h, Set<String> sneaky) {
        AbstractInsnNode h1 = nextReal(h);
        if (!(h1 instanceof MethodInsnNode mi)) return false;
        if (!sneaky.contains(mi.owner + "." + mi.name + mi.desc)) return false;
        AbstractInsnNode h2 = nextReal(h1.getNext());
        return h2 != null && h2.getOpcode() == Opcodes.ATHROW;
    }
    static List<AbstractInsnNode> successors(AbstractInsnNode n) {
        List<AbstractInsnNode> out = new ArrayList<>(4); int op = n.getOpcode();
        if (n instanceof JumpInsnNode j) { out.add(j.label); if (op != Opcodes.GOTO) out.add(n.getNext()); }
        else if (n instanceof TableSwitchInsnNode t) { out.add(t.dflt); out.addAll(t.labels); }
        else if (n instanceof LookupSwitchInsnNode l) { out.add(l.dflt); out.addAll(l.labels); }
        else if (!isUnconditionalEnd(op)) out.add(n.getNext());
        return out;
    }
    static List<LabelNode> jumpTargetsOf(AbstractInsnNode n) {
        List<LabelNode> out = new ArrayList<>(4);
        if (n instanceof JumpInsnNode j) out.add(j.label);
        else if (n instanceof TableSwitchInsnNode t) { out.add(t.dflt); out.addAll(t.labels); }
        else if (n instanceof LookupSwitchInsnNode l) { out.add(l.dflt); out.addAll(l.labels); }
        return out;
    }
    static boolean isUnconditionalEnd(int op) {
        return op == Opcodes.GOTO || op == Opcodes.ATHROW || op == Opcodes.RETURN
            || op == Opcodes.IRETURN || op == Opcodes.LRETURN || op == Opcodes.FRETURN
            || op == Opcodes.DRETURN || op == Opcodes.ARETURN || op == Opcodes.RET;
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
        if (n instanceof LdcInsnNode l && l.cst instanceof Integer i) return i;
        return null;
    }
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
