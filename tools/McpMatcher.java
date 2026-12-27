import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * McpMatcher — Maps ZKM-renamed net/minecraft/* classes, fields, and methods in Client.deobf4.jar
 * against vanilla 1.8.9 minecraft-client.jar + MCP stable_22 mappings.tiny (Tiny v2: official -> named).
 *
 * Strategy (multi-stage deterministic + structural matching, conservative against false positives):
 *   1. Load vanilla minecraft-client.jar (official notch names) and apply mappings.tiny in memory
 *      so every vanilla class, field, and method carries its exact MCP 1.8.9 name & descriptor.
 *      (We index MCP classes by name, package, superclass, interfaces, flags, string constants,
 *      numeric constants, field/method descriptors, and normalized bytecode opcode/call profiles.)
 *   2. Seed exact matches on net/minecraft/* classes in Client.deobf4.jar using:
 *      - Package constraint: Client's `net/minecraft/<pkg>/*` must map to MCP's `net/minecraft/<pkg>/*`
 *        (Wait: verify whether ZKM preserved inner-class `$` structure or flattened them!)
 *      - Strong unique structural fingerprints: unique string literals, enum constant counts+order,
 *        unique numeric LDC sets, unique method counts/descriptor multisets (with non-MC types exact
 *        and MC types wildcarded as "MC").
 *   3. Iteratively propagate matches via:
 *      - Exact superclass / interface constraints
 *      - Method descriptor compatibility (substituting already-matched MC class names!)
 *      - Field descriptor compatibility (substituting already-matched MC class names!)
 *      - Bytecode call-graph / field-access / string-literal similarity scoring with strict margin
 *        requirement (best score >= threshold AND best - second >= margin, unique 1-to-1 bijection).
 *   4. Once classes are matched, match methods and fields within every matched class:
 *      - Respect inheritance hierarchies (compute virtual override equivalence groups first, keeping
 *        interface/superclass/subclass method renames strictly unified!).
 *      - Match exact unique `(name-independent MCP-mapped desc, static/flags, exact strings/constants,
 *        opcode histogram, call targets)` — only accept unambiguous high-confidence matches!
 *   5. Write `renames/mcp_class_map.json`, `renames/mcp_member_map.json`, and a diagnostic summary.
 */
public class McpMatcher {
    static class MethodSig {
        final MethodNode mn;
        final String owner;
        final String origName, origDesc;
        final String skelDesc; // MC refs replaced with "L*;"
        final boolean isStatic, isAbstract, isSynth;
        final Set<String> strings = new HashSet<>();
        final Set<Object> nums = new HashSet<>();
        final Map<Integer, Integer> opHist = new HashMap<>();
        final int realInsns;
        final List<String> externalCalls = new ArrayList<>(); // non-MC owner calls (exact)
        final List<String> mcCallSkels = new ArrayList<>(); // calls to MC classes (method skel)
        final Set<String> newTypes = new HashSet<>(); // exact non-MC NEW types
        final int switchCount;
        final int branchCount;
        final List<String> fieldRefs = new ArrayList<>();

        MethodSig(String owner, MethodNode mn, Set<String> mcClasses) {
            this.owner = owner; this.mn = mn;
            this.origName = mn.name; this.origDesc = mn.desc;
            this.isStatic = (mn.access & Opcodes.ACC_STATIC) != 0;
            this.isAbstract = (mn.access & Opcodes.ACC_ABSTRACT) != 0;
            this.isSynth = (mn.access & Opcodes.ACC_SYNTHETIC) != 0;
            this.skelDesc = skeletonizeDesc(mn.desc, mcClasses);
            int ri = 0, sw = 0, br = 0;
            for (AbstractInsnNode n = mn.instructions.getFirst(); n != null; n = n.getNext()) {
                int op = n.getOpcode();
                if (op < 0) continue;
                ri++;
                opHist.merge(op, 1, Integer::sum);
                if (n instanceof LdcInsnNode) {
                    Object c = ((LdcInsnNode) n).cst;
                    if (c instanceof String) {
                        String s = (String) c;
                        if (!s.isEmpty() && s.length() <= 200) strings.add(s);
                    } else if (c instanceof Integer || c instanceof Long || c instanceof Float || c instanceof Double) {
                        nums.add(c);
                    }
                } else if (n instanceof IntInsnNode && op != Opcodes.NEWARRAY) {
                    nums.add(((IntInsnNode) n).operand);
                } else if (n instanceof MethodInsnNode) {
                    MethodInsnNode mi = (MethodInsnNode) n;
                    if (!mcClasses.contains(mi.owner)) {
                        externalCalls.add(mi.owner + "." + mi.name + skeletonizeDesc(mi.desc, mcClasses));
                    } else {
                        mcCallSkels.add(op + ":" + skeletonizeDesc(mi.desc, mcClasses));
                    }
                } else if (n instanceof TypeInsnNode && op == Opcodes.NEW) {
                    TypeInsnNode ti = (TypeInsnNode) n;
                    if (!mcClasses.contains(ti.desc)) newTypes.add(ti.desc);
                } else if (n instanceof FieldInsnNode) {
                    FieldInsnNode fi = (FieldInsnNode) n;
                    if (!mcClasses.contains(fi.owner)) fieldRefs.add(op + ":" + fi.owner + "." + fi.name + ":" + skeletonizeDesc(fi.desc, mcClasses));
                } else if (n instanceof TableSwitchInsnNode || n instanceof LookupSwitchInsnNode) sw++;
                if (n instanceof JumpInsnNode && op != Opcodes.GOTO) br++;
            }
            this.realInsns = ri; this.switchCount = sw; this.branchCount = br;
        }
    }

    static class ClassInfo {
        final ClassNode cn;
        final String name;
        final String pkg;
        final boolean isInterface, isEnum, isAbstract, isFinal;
        final String superName;
        final List<String> interfaces;
        final List<FieldNode> fields = new ArrayList<>();
        final List<MethodSig> methods = new ArrayList<>();
        final Set<String> strings = new HashSet<>();
        final Set<String> extCalls = new HashSet<>();
        final Set<String> extNewTypes = new HashSet<>();
        final Set<String> extFields = new HashSet<>();
        final Map<String, Integer> fieldSkelCounts = new HashMap<>();
        final Map<String, Integer> methodSkelCounts = new HashMap<>();
        final List<String> enumConsts = new ArrayList<>();
        final Set<Object> bigNums = new HashSet<>(); // distinctive float/double/int/long constants
        final int realInsnsTotal;

        ClassInfo(ClassNode cn, Set<String> mcClasses) {
            this.cn = cn; this.name = cn.name;
            int sl = name.lastIndexOf('/');
            this.pkg = sl >= 0 ? name.substring(0, sl) : "";
            this.isInterface = (cn.access & Opcodes.ACC_INTERFACE) != 0;
            this.isEnum = (cn.access & Opcodes.ACC_ENUM) != 0;
            this.isAbstract = (cn.access & Opcodes.ACC_ABSTRACT) != 0;
            this.isFinal = (cn.access & Opcodes.ACC_FINAL) != 0;
            this.superName = cn.superName;
            this.interfaces = new ArrayList<>(cn.interfaces);
            int total = 0;
            for (FieldNode f : cn.fields) {
                if ((f.access & Opcodes.ACC_SYNTHETIC) != 0 && f.name.equals("$VALUES")) continue;
                // Skip leftover ZKM fields (static String[] a / [J b / etc. already mostly removed)
                fields.add(f);
                String sk = ((f.access & Opcodes.ACC_STATIC) != 0 ? "S:" : "I:") + skeletonizeDesc(f.desc, mcClasses);
                fieldSkelCounts.merge(sk, 1, Integer::sum);
                if (isEnum && (f.access & Opcodes.ACC_ENUM) != 0) enumConsts.add(f.name);
            }
            for (MethodNode m : cn.methods) {
                if ((m.access & Opcodes.ACC_SYNTHETIC) != 0 && (m.name.startsWith("lambda$") || m.name.equals("$values"))) continue;
                MethodSig ms = new MethodSig(name, m, mcClasses);
                methods.add(ms);
                String sk = (ms.isStatic ? "S:" : "I:") + (m.name.equals("<init>") ? "<init>" : m.name.equals("<clinit>") ? "<clinit>" : "M") + ms.skelDesc;
                methodSkelCounts.merge(sk, 1, Integer::sum);
                strings.addAll(ms.strings);
                extCalls.addAll(ms.externalCalls);
                extNewTypes.addAll(ms.newTypes);
                extFields.addAll(ms.fieldRefs);
                total += ms.realInsns;
                for (Object num : ms.nums) {
                    if (num instanceof Integer) {
                        int iv = (Integer) num;
                        if (Math.abs(iv) >= 100 && iv != 255 && iv != 256 && iv != 1000 && iv != 1024) bigNums.add(iv);
                    } else if (num instanceof Long) {
                        long lv = (Long) num;
                        if (Math.abs(lv) >= 100) bigNums.add(lv);
                    } else if (num instanceof Float) {
                        float fv = (Float) num;
                        if (fv != 0f && fv != 1f && fv != -1f && fv != 2f && fv != 0.5f) bigNums.add(fv);
                    } else if (num instanceof Double) {
                        double dv = (Double) num;
                        if (dv != 0.0 && dv != 1.0 && dv != -1.0 && dv != 2.0 && dv != 0.5) bigNums.add(dv);
                    }
                }
            }
            this.realInsnsTotal = total;
        }
    }

    static String skeletonizeDesc(String desc, Set<String> mcClasses) {
        StringBuilder sb = new StringBuilder(desc.length());
        int i = 0;
        while (i < desc.length()) {
            char c = desc.charAt(i);
            if (c == 'L') {
                int semi = desc.indexOf(';', i);
                if (semi < 0) { sb.append(c); i++; continue; }
                String internal = desc.substring(i + 1, semi);
                if (mcClasses.contains(internal)) sb.append("L*;");
                else sb.append('L').append(internal).append(';');
                i = semi + 1;
            } else {
                sb.append(c); i++;
            }
        }
        return sb.toString();
    }

    static String mapDesc(String desc, Map<String, String> classMap) {
        StringBuilder sb = new StringBuilder(desc.length() + 16);
        int i = 0;
        while (i < desc.length()) {
            char c = desc.charAt(i);
            if (c == 'L') {
                int semi = desc.indexOf(';', i);
                if (semi < 0) { sb.append(c); i++; continue; }
                String internal = desc.substring(i + 1, semi);
                String mapped = classMap.getOrDefault(internal, internal);
                sb.append('L').append(mapped).append(';');
                i = semi + 1;
            } else {
                sb.append(c); i++;
            }
        }
        return sb.toString();
    }

    static boolean isMcClass(String name) {
        return name.startsWith("net/minecraft/");
    }

    // Check package compatibility (exact package match; note some inner classes might be flattened)
    static boolean pkgCompat(String cliPkg, String mcpPkg) {
        return cliPkg.equals(mcpPkg);
    }

    static double jaccard(Set<?> a, Set<?> b) {
        if (a.isEmpty() && b.isEmpty()) return 0.0;
        int inter = 0;
        Set<?> small = a.size() <= b.size() ? a : b;
        Set<?> big = a.size() <= b.size() ? b : a;
        for (Object x : small) if (big.contains(x)) inter++;
        return inter == 0 ? 0.0 : (double) inter / (a.size() + b.size() - inter);
    }

    static double multisetOverlap(Map<String, Integer> a, Map<String, Integer> b) {
        int inter = 0, totalA = 0, totalB = 0;
        for (int v : a.values()) totalA += v;
        for (int v : b.values()) totalB += v;
        if (totalA == 0 && totalB == 0) return 1.0;
        for (Map.Entry<String, Integer> e : a.entrySet()) {
            Integer bv = b.get(e.getKey());
            if (bv != null) inter += Math.min(e.getValue(), bv);
        }
        return (2.0 * inter) / Math.max(1, totalA + totalB);
    }

    static double histCosine(Map<Integer, Integer> a, Map<Integer, Integer> b) {
        double dot = 0, na = 0, nb = 0;
        for (Map.Entry<Integer, Integer> e : a.entrySet()) {
            double va = e.getValue(); na += va * va;
            Integer bv = b.get(e.getKey());
            if (bv != null) dot += va * bv;
        }
        for (int v : b.values()) nb += (double) v * v;
        if (na == 0 || nb == 0) return 0;
        return dot / (Math.sqrt(na) * Math.sqrt(nb));
    }

    static String mapType(String name, Map<String, String> cm) {
        if (name == null) return null;
        return cm.getOrDefault(name, name);
    }

    public static void main(String[] args) throws Exception {
        String cliJarPath = args[0];
        String mcpMappedJarPath = args[1];
        String outClassMapPath = args[2];
        String outMemberMapPath = args[3];

        // 1. Load MCP mapped classes (only net/minecraft/*)
        Map<String, ClassNode> mcpNodes = new LinkedHashMap<>();
        try (ZipFile zf = new ZipFile(mcpMappedJarPath)) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (!e.getName().endsWith(".class")) continue;
                ClassNode cn = new ClassNode();
                new ClassReader(zf.getInputStream(e)).accept(cn, 0);
                if (isMcClass(cn.name)) mcpNodes.put(cn.name, cn);
            }
        }
        // 2. Load Client net/minecraft/* classes
        Map<String, ClassNode> cliNodes = new LinkedHashMap<>();
        try (ZipFile zf = new ZipFile(cliJarPath)) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (!e.getName().endsWith(".class")) continue;
                ClassNode cn = new ClassNode();
                new ClassReader(zf.getInputStream(e)).accept(cn, 0);
                if (isMcClass(cn.name)) cliNodes.put(cn.name, cn);
            }
        }
        System.out.printf("Loaded MCP=%d Client net/minecraft=%d%n", mcpNodes.size(), cliNodes.size());

        // Check package distribution & `$` inner class retention
        int cliInner = 0, mcpInner = 0;
        Set<String> cliPkgs = new TreeSet<>(), mcpPkgs = new TreeSet<>();
        for (String n : cliNodes.keySet()) { if (n.contains("$")) cliInner++; cliPkgs.add(n.substring(0, n.lastIndexOf('/'))); }
        for (String n : mcpNodes.keySet()) { if (n.contains("$")) mcpInner++; mcpPkgs.add(n.substring(0, n.lastIndexOf('/'))); }
        System.out.printf("Inner classes($): cli=%d mcp=%d | pkgs: cli=%d mcp=%d%n", cliInner, mcpInner, cliPkgs.size(), mcpPkgs.size());
        Set<String> onlyCliPkg = new TreeSet<>(cliPkgs); onlyCliPkg.removeAll(mcpPkgs);
        Set<String> onlyMcpPkg = new TreeSet<>(mcpPkgs); onlyMcpPkg.removeAll(cliPkgs);
        System.out.println("Only-cli pkgs: " + onlyCliPkg);
        System.out.println("Only-mcp pkgs: " + onlyMcpPkg);

        // Build ClassInfo maps
        Set<String> mcpSet = mcpNodes.keySet();
        Set<String> cliSet = cliNodes.keySet();
        Map<String, ClassInfo> mcpInfo = new LinkedHashMap<>(), cliInfo = new LinkedHashMap<>();
        for (ClassNode cn : mcpNodes.values()) mcpInfo.put(cn.name, new ClassInfo(cn, mcpSet));
        for (ClassNode cn : cliNodes.values()) cliInfo.put(cn.name, new ClassInfo(cn, cliSet));

        // Build string IDF (rare strings are super strong anchors!)
        Map<String, Integer> mcpStrFreq = new HashMap<>(), cliStrFreq = new HashMap<>();
        for (ClassInfo ci : mcpInfo.values()) for (String s : ci.strings) mcpStrFreq.merge(s, 1, Integer::sum);
        for (ClassInfo ci : cliInfo.values()) for (String s : ci.strings) cliStrFreq.merge(s, 1, Integer::sum);

        // Group MCP classes by package for fast candidate search
        Map<String, List<ClassInfo>> mcpByPkg = new HashMap<>();
        for (ClassInfo ci : mcpInfo.values()) mcpByPkg.computeIfAbsent(ci.pkg, x -> new ArrayList<>()).add(ci);
        Map<String, List<ClassInfo>> cliByPkg = new HashMap<>();
        for (ClassInfo ci : cliInfo.values()) cliByPkg.computeIfAbsent(ci.pkg, x -> new ArrayList<>()).add(ci);

        // Build reverse reference maps (which classes reference class C in fields/methods/supers/insns)
        Map<String, Set<String>> cliOutRefs = buildRefs(cliNodes, cliSet);
        Map<String, Set<String>> mcpOutRefs = buildRefs(mcpNodes, mcpSet);
        Map<String, Set<String>> cliInRefs = invert(cliOutRefs);
        Map<String, Set<String>> mcpInRefs = invert(mcpOutRefs);

        // Bidirectional maps
        Map<String, String> c2m = new LinkedHashMap<>();
        Map<String, String> m2c = new LinkedHashMap<>();

        // Stage 1: Exact unique string-set + kind + package anchors + unique big packages
        for (int round = 1; round <= 12; round++) {
            int added = 0;
            // Collect unmatched classes
            List<ClassInfo> remCli = new ArrayList<>();
            for (ClassInfo ci : cliInfo.values()) if (!c2m.containsKey(ci.name)) remCli.add(ci);

            // Compute best candidate for each unmatched cli class
            Map<String, String> bestM = new HashMap<>();
            Map<String, Double> bestScore = new HashMap<>();
            Map<String, Double> secondScore = new HashMap<>();

            // Also track reverse best (each mcp class -> best cli class) for mutual-best guarantee!
            Map<String, String> revBestC = new HashMap<>();
            Map<String, Double> revBestScore = new HashMap<>();

            double minThresh = round <= 2 ? 12.0 : round <= 4 ? 7.0 : round <= 7 ? 4.5 : round <= 10 ? 3.2 : 2.5;
            double minMargin = round <= 2 ? 3.5 : round <= 4 ? 2.0 : round <= 7 ? 1.2 : round <= 10 ? 0.7 : 0.45;
            boolean allowCrossPkg = (round >= 6); // handle ZKM-flattened inner classes / moved classes

            for (ClassInfo ci : remCli) {
                List<ClassInfo> cands;
                if (!allowCrossPkg && mcpByPkg.containsKey(ci.pkg)) {
                    cands = mcpByPkg.get(ci.pkg);
                } else if (round >= 6 && ci.strings.size() >= 2) {
                    // Find MCP candidates sharing at least one rare string
                    Set<ClassInfo> sc = new HashSet<>();
                    if (mcpByPkg.containsKey(ci.pkg)) sc.addAll(mcpByPkg.get(ci.pkg));
                    for (ClassInfo mi : mcpInfo.values()) {
                        if (m2c.containsKey(mi.name)) continue;
                        if (mi.isInterface != ci.isInterface || mi.isEnum != ci.isEnum) continue;
                        int shared = 0;
                        for (String s : ci.strings) if (mi.strings.contains(s) && mcpStrFreq.getOrDefault(s, 999) <= 5) { shared++; if (shared >= 1) break; }
                        if (shared >= 1) sc.add(mi);
                    }
                    cands = new ArrayList<>(sc);
                } else {
                    cands = mcpByPkg.getOrDefault(ci.pkg, Collections.emptyList());
                }

                String bName = null; double bSc = -1, sSc = -1;
                for (ClassInfo mi : cands) {
                    if (m2c.containsKey(mi.name)) continue;
                    if (mi.isInterface != ci.isInterface || mi.isEnum != ci.isEnum) continue;
                    if (ci.pkg.equals("net/minecraft/src") != mi.pkg.equals("net/minecraft/src")) continue;
                    double sc = scoreClassPair(ci, mi, c2m, m2c, mcpStrFreq, cliStrFreq, cliOutRefs, mcpOutRefs, cliInRefs, mcpInRefs, allowCrossPkg);
                    if (sc > bSc) { sSc = bSc; bSc = sc; bName = mi.name; }
                    else if (sc > sSc) { sSc = sc; }
                }
                if (bName != null) {
                    bestM.put(ci.name, bName);
                    bestScore.put(ci.name, bSc);
                    secondScore.put(ci.name, sSc < 0 ? 0 : sSc);
                    if (bSc > revBestScore.getOrDefault(bName, -1.0)) {
                        revBestScore.put(bName, bSc);
                        revBestC.put(bName, ci.name);
                    }
                }
            }

            // Accept mutual-best pairs passing threshold & margin (also check margin from mcp side via competing cli scores)
            Map<String, Double> revSecond = new HashMap<>();
            for (Map.Entry<String, String> e : bestM.entrySet()) {
                String c = e.getKey(), m = e.getValue();
                double sc = bestScore.get(c);
                if (!c.equals(revBestC.get(m))) {
                    revSecond.merge(m, sc, Math::max);
                }
            }

            List<String> accepted = new ArrayList<>();
            for (Map.Entry<String, String> e : bestM.entrySet()) {
                String c = e.getKey(), m = e.getValue();
                if (!c.equals(revBestC.get(m))) continue;
                double sc = bestScore.get(c);
                double sec = Math.max(secondScore.get(c), revSecond.getOrDefault(m, 0.0));
                if (sc >= minThresh && (sc - sec) >= minMargin) {
                    // Check superclass consistency if both superclasses are mapped
                    ClassInfo ci = cliInfo.get(c), mi = mcpInfo.get(m);
                    if (c2m.containsKey(ci.superName) && !c2m.get(ci.superName).equals(mi.superName)) continue;
                    if (!cliSet.contains(ci.superName) && !ci.superName.equals(mi.superName)) continue;
                    accepted.add(c);
                }
            }
            for (String c : accepted) {
                String m = bestM.get(c);
                if (!c2m.containsKey(c) && !m2c.containsKey(m)) {
                    c2m.put(c, m); m2c.put(m, c); added++;
                }
            }
            System.out.printf("  Round %2d (thresh=%.1f margin=%.2f crossPkg=%s): +%d (total=%d/%d)%n",
                round, minThresh, minMargin, allowCrossPkg, added, c2m.size(), cliInfo.size());
        }

        // Also do a special pass for remaining exact 1-to-1 unmatched classes inside the SAME package with matching super + exact descriptors
        for (int round = 1; round <= 4; round++) {
            int added = 0;
            // Inner-class propagation: if outer class `cliOuter` is mapped to `mcpOuter`, match anonymous/synthetic/inner classes referenced uniquely inside it
            for (ClassInfo ci : cliInfo.values()) {
                if (c2m.containsKey(ci.name)) continue;
                if (!ci.isEnum && !ci.isInterface && ci.realInsnsTotal < 15 && ci.fields.size() <= 2) {
                    // Check if single caller class (already mapped) references this small class + exact super/interfaces
                    Set<String> callers = cliInRefs.getOrDefault(ci.name, Collections.emptySet());
                    if (callers.size() == 1) {
                        String caller = callers.iterator().next();
                        String mCaller = c2m.get(caller);
                        if (mCaller == null) continue;
                        List<ClassInfo> cands = new ArrayList<>();
                        for (String mr : mcpOutRefs.getOrDefault(mCaller, Collections.emptySet())) {
                            if (m2c.containsKey(mr)) continue;
                            ClassInfo mi = mcpInfo.get(mr);
                            if (mi == null || !mi.pkg.equals(ci.pkg)) continue;
                            if (mi.isInterface != ci.isInterface || mi.isEnum != ci.isEnum) continue;
                            if (mi.fields.size() != ci.fields.size() || mi.methods.size() != ci.methods.size()) continue;
                            if (!mapType(ci.superName, c2m).equals(mi.superName)) continue;
                            if (ci.interfaces.size() != mi.interfaces.size()) continue;
                            boolean ifaceOk = true;
                            Set<String> ciIf = new HashSet<>();
                            for (String ifn : ci.interfaces) ciIf.add(mapType(ifn, c2m));
                            if (!ciIf.equals(new HashSet<>(mi.interfaces))) ifaceOk = false;
                            if (!ifaceOk) continue;
                            cands.add(mi);
                        }
                        if (cands.size() == 1) {
                            String m = cands.get(0).name;
                            c2m.put(ci.name, m); m2c.put(m, ci.name); added++;
                        }
                    }
                }
            }
            // Package + exact super + exact interfaces + exact mapped field/method descriptor match
            for (ClassInfo ci : cliInfo.values()) {
                if (c2m.containsKey(ci.name)) continue;
                String mSuper = mapType(ci.superName, c2m);
                if (cliSet.contains(ci.superName) && !c2m.containsKey(ci.superName)) continue;
                Set<String> mIf = new HashSet<>();
                boolean allIfMapped = true;
                for (String ifn : ci.interfaces) {
                    if (cliSet.contains(ifn) && !c2m.containsKey(ifn)) { allIfMapped = false; break; }
                    mIf.add(mapType(ifn, c2m));
                }
                if (!allIfMapped) continue;
                Map<String, Integer> cFieldMap = mappedFieldCounts(ci, c2m);
                Map<String, Integer> cMethMap = mappedMethodCounts(ci, c2m);
                List<ClassInfo> cands = new ArrayList<>();
                for (ClassInfo mi : mcpByPkg.getOrDefault(ci.pkg, Collections.emptyList())) {
                    if (m2c.containsKey(mi.name)) continue;
                    if (mi.isInterface != ci.isInterface || mi.isEnum != ci.isEnum) continue;
                    if (!mSuper.equals(mi.superName)) continue;
                    if (!mIf.equals(new HashSet<>(mi.interfaces))) continue;
                    if (multisetOverlap(cFieldMap, exactFieldCounts(mi)) < 0.90) continue;
                    if (multisetOverlap(cMethMap, exactMethodCounts(mi)) < 0.85) continue;
                    if (ci.realInsnsTotal > 0 && Math.abs(ci.realInsnsTotal - mi.realInsnsTotal) > Math.max(20, mi.realInsnsTotal * 0.25)) continue;
                    cands.add(mi);
                }
                if (cands.size() == 1) {
                    String m = cands.get(0).name;
                    c2m.put(ci.name, m); m2c.put(m, ci.name); added++;
                }
            }
            System.out.printf("  Structural fixpoint %d: +%d (total=%d/%d)%n", round, added, c2m.size(), cliInfo.size());
            if (added == 0) break;
        }

        // Report key anchors!
        System.out.println("\n=== Key Anchor Verification ===");
        for (String k : new String[]{"net/minecraft/client/i", "net/minecraft/entity/t", "net/minecraft/init/C", "net/minecraft/init/x", "net/minecraft/potion/N", "net/minecraft/world/e", "net/minecraft/block/x", "net/minecraft/item/f", "net/minecraft/entity/player/e", "net/minecraft/client/gui/F", "net/minecraft/util/h"}) {
            System.out.printf("  %-35s -> %s%n", k, c2m.getOrDefault(k, "<UNMAPPED>"));
        }

        // Check for duplicate target names (must be 0!)
        Set<String> seenTargets = new HashSet<>();
        for (String v : c2m.values()) if (!seenTargets.add(v)) System.err.println("COLLISION: " + v);

        // Stage 2: Match fields and methods within matched classes (respecting inheritance override groups!)
        Map<String, Map<String, String>> outFields = new LinkedHashMap<>();
        Map<String, Map<String, String>> outMethods = new LinkedHashMap<>();
        int matchedFields = 0, totalCliFields = 0, matchedMethods = 0, totalCliMethods = 0;

        // First match fields per class (exact mapped descriptor + enum order + string/registry puts + ConstantValue)
        for (Map.Entry<String, String> e : c2m.entrySet()) {
            ClassInfo ci = cliInfo.get(e.getKey()), mi = mcpInfo.get(e.getValue());
            Map<String, String> fMap = matchFields(ci, mi, c2m);
            totalCliFields += ci.fields.size();
            if (!fMap.isEmpty()) {
                outFields.put(ci.name, fMap);
                matchedFields += fMap.size();
            }
        }

        // Match methods per class (initial pass)
        Map<String, Map<String, String>> rawMethMaps = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : c2m.entrySet()) {
            ClassInfo ci = cliInfo.get(e.getKey()), mi = mcpInfo.get(e.getValue());
            Map<String, String> mMap = matchMethods(ci, mi, c2m, outFields, Collections.emptyMap());
            totalCliMethods += ci.methods.size();
            rawMethMaps.put(ci.name, mMap);
        }

        // Iterative cross-reference field & method refinement (3 rounds):
        // Use matched methods to disambiguate same-descriptor fields by co-occurrence inside aligned methods,
        // then use matched fields + matched methods to disambiguate remaining same-descriptor methods!
        for (int refRound = 1; refRound <= 3; refRound++) {
            int fAdded = refineFieldsByMethodUsage(cliInfo, mcpInfo, c2m, outFields, rawMethMaps);
            int mAdded = 0;
            for (Map.Entry<String, String> e : c2m.entrySet()) {
                ClassInfo ci = cliInfo.get(e.getKey()), mi = mcpInfo.get(e.getValue());
                Map<String, String> cur = rawMethMaps.computeIfAbsent(ci.name, x -> new LinkedHashMap<>());
                int before = cur.size();
                Map<String, String> extra = matchMethods(ci, mi, c2m, outFields, rawMethMaps);
                for (Map.Entry<String, String> me : extra.entrySet()) {
                    if (!cur.containsKey(me.getKey()) && !cur.containsValue(me.getValue())) {
                        // Actually allow overloads: check no duplicate targetName+mappedDesc
                        cur.put(me.getKey(), me.getValue());
                    }
                }
                mAdded += cur.size() - before;
            }
            System.out.printf("  Member refinement %d: +fields=%d +methods=%d%n", refRound, fAdded, mAdded);
            if (fAdded == 0 && mAdded == 0) break;
        }
        matchedFields = 0;
        for (Map<String, String> fm : outFields.values()) matchedFields += fm.size();

        // Propagate method renames along inheritance hierarchy (if parent has mapped name and child overrides same mapped desc, inherit!)
        // Wait: first find which MCP methods override parent MCP methods so we don't rename non-overriding methods or break overrides!
        Map<String, String> parentMap = new HashMap<>();
        Map<String, List<String>> ifMap = new HashMap<>();
        for (ClassInfo ci : cliInfo.values()) {
            parentMap.put(ci.name, ci.superName);
            ifMap.put(ci.name, ci.interfaces);
        }
        // Build Union-Find of (cliClass, sigKey) override groups across non-static non-private non-ctor methods
        Map<String, String> uf = new HashMap<>();
        for (ClassInfo ci : cliInfo.values()) {
            if (!c2m.containsKey(ci.name)) continue;
            for (MethodSig ms : ci.methods) {
                if (ms.isStatic || (ms.mn.access & Opcodes.ACC_PRIVATE) != 0 || ms.origName.startsWith("<")) continue;
                String key = ci.name + "." + ms.origName + ms.origDesc;
                uf.putIfAbsent(key, key);
                String md = mapDesc(ms.origDesc, c2m);
                // Walk superclasses and interfaces
                Set<String> supers = collectAllSupers(ci.name, parentMap, ifMap);
                for (String sup : supers) {
                    ClassInfo sci = cliInfo.get(sup);
                    if (sci == null || !c2m.containsKey(sup)) continue;
                    for (MethodSig sms : sci.methods) {
                        if (sms.isStatic || (sms.mn.access & Opcodes.ACC_PRIVATE) != 0 || sms.origName.startsWith("<")) continue;
                        if (sms.origName.equals(ms.origName) && sms.origDesc.equals(ms.origDesc)) {
                            String sk = sup + "." + sms.origName + sms.origDesc;
                            uf.putIfAbsent(sk, sk);
                            ufUnion(uf, key, sk);
                        }
                    }
                }
            }
        }
        // For each override group, vote on the highest-priority MCP name (root super/interface wins if consistent!)
        Map<String, List<String>> groups = new HashMap<>();
        for (String k : uf.keySet()) groups.computeIfAbsent(ufFind(uf, k), x -> new ArrayList<>()).add(k);
        Map<String, String> finalGroupName = new HashMap<>();
        for (Map.Entry<String, List<String>> ge : groups.entrySet()) {
            Map<String, Integer> votes = new HashMap<>();
            for (String member : ge.getValue()) {
                int dot = member.indexOf('.');
                String owner = member.substring(0, dot);
                String md = member.substring(dot + 1);
                String mn = rawMethMaps.getOrDefault(owner, Collections.emptyMap()).get(md);
                if (mn != null) votes.merge(mn, 1, Integer::sum);
            }
            if (votes.isEmpty()) continue;
            // Only apply if unanimous (or clear winner with >= 2x votes and check no collision in any owner!)
            String win = null; int winV = 0, totalV = 0;
            for (Map.Entry<String, Integer> ve : votes.entrySet()) {
                totalV += ve.getValue();
                if (ve.getValue() > winV) { winV = ve.getValue(); win = ve.getKey(); }
            }
            if (winV * 1.0 / totalV >= 0.70) {
                // Verify renaming won't collide with existing method name+desc in any class of the group
                boolean ok = true;
                for (String member : ge.getValue()) {
                    int dot = member.indexOf('.');
                    String owner = member.substring(0, dot);
                    String sig = member.substring(dot + 1);
                    int p = sig.indexOf('(');
                    String desc = sig.substring(p);
                    ClassInfo ci = cliInfo.get(owner);
                    for (MethodSig other : ci.methods) {
                        if ((other.origName + other.origDesc).equals(sig)) continue;
                        if (other.origName.equals(win) && other.origDesc.equals(desc)) { ok = false; break; }
                    }
                    if (!ok) break;
                }
                if (ok) {
                    for (String member : ge.getValue()) finalGroupName.put(member, win);
                }
            }
        }
        // Merge non-grouped (static/private) raw matches + unified group matches
        for (Map.Entry<String, String> e : c2m.entrySet()) {
            String cn = e.getKey();
            ClassInfo ci = cliInfo.get(cn);
            Map<String, String> mMap = new LinkedHashMap<>();
            Map<String, String> raw = rawMethMaps.getOrDefault(cn, Collections.emptyMap());
            // Track used (newName + origDesc) to prevent accidental collisions within same class
            Set<String> used = new HashSet<>();
            for (MethodSig ms : ci.methods) {
                String sig = ms.origName + ms.origDesc;
                if (sig.startsWith("<")) continue;
                String gk = cn + "." + sig;
                String target = uf.containsKey(gk) ? finalGroupName.get(gk) : raw.get(sig);
                if (target != null && !target.equals(ms.origName) && !target.startsWith("func_")) {
                    if (used.add(target + ms.origDesc)) {
                        mMap.put(sig, target);
                    }
                } else {
                    used.add(ms.origName + ms.origDesc);
                }
            }
            if (!mMap.isEmpty()) {
                outMethods.put(cn, mMap);
                matchedMethods += mMap.size();
            }
        }

        // Write outputs
        writeJsonClassMap(outClassMapPath, c2m);
        writeJsonMemberMap(outMemberMapPath, outFields, outMethods);

        System.out.printf("%n=== MCP 1.8.9 Matching Summary ===%n");
        System.out.printf("Matched classes: %d / %d (%.1f%%)%n", c2m.size(), cliInfo.size(), 100.0 * c2m.size() / cliInfo.size());
        System.out.printf("Matched fields : %d / %d (%.1f%%)%n", matchedFields, totalCliFields, 100.0 * matchedFields / Math.max(1, totalCliFields));
        System.out.printf("Matched methods: %d / %d (%.1f%%)%n", matchedMethods, totalCliMethods, 100.0 * matchedMethods / Math.max(1, totalCliMethods));
    }

    static double scoreClassPair(ClassInfo ci, ClassInfo mi, Map<String, String> c2m, Map<String, String> m2c,
                                 Map<String, Integer> mcpStrFreq, Map<String, Integer> cliStrFreq,
                                 Map<String, Set<String>> cliOutRefs, Map<String, Set<String>> mcpOutRefs,
                                 Map<String, Set<String>> cliInRefs, Map<String, Set<String>> mcpInRefs,
                                 boolean allowCrossPkg) {
        double score = 0;
        if (ci.pkg.equals(mi.pkg)) score += 1.0;
        else if (!allowCrossPkg) return -1;

        // Hard mismatch guards
        if (ci.isAbstract != mi.isAbstract) score -= 2.0;
        if (ci.isFinal != mi.isFinal) score -= 1.0;
        if (ci.isEnum && mi.isEnum) {
            if (ci.enumConsts.size() == mi.enumConsts.size()) score += 3.0;
            else score -= 4.0;
        }
        // Superclass / interfaces
        if (c2m.containsKey(ci.superName)) {
            if (c2m.get(ci.superName).equals(mi.superName)) score += 3.0;
            else return -1;
        } else if (!ci.superName.startsWith("net/minecraft/")) {
            if (ci.superName.equals(mi.superName)) score += 1.5;
            else return -1;
        }
        int ifMatch = 0;
        for (String ifn : ci.interfaces) {
            if (c2m.containsKey(ifn) && mi.interfaces.contains(c2m.get(ifn))) ifMatch += 2;
            else if (!ifn.startsWith("net/minecraft/") && mi.interfaces.contains(ifn)) ifMatch += 2;
        }
        score += ifMatch;
        if (ci.interfaces.size() == mi.interfaces.size()) score += 0.5;
        else score -= Math.abs(ci.interfaces.size() - mi.interfaces.size()) * 1.0;

        // String IDF similarity (biggest unique anchor!)
        double strScore = 0;
        int sharedStr = 0;
        for (String s : ci.strings) {
            if (mi.strings.contains(s)) {
                int df = mcpStrFreq.getOrDefault(s, 1);
                double w = df == 1 ? 4.5 : df == 2 ? 2.8 : df <= 5 ? 1.5 : 0.4;
                if (s.length() >= 10) w *= 1.3;
                strScore += w;
                sharedStr++;
            }
        }
        score += Math.min(28.0, strScore);
        if (!ci.strings.isEmpty() && !mi.strings.isEmpty() && sharedStr == 0) {
            // Only penalize lightly (some classes have extra OptiFine strings or minor differences)
            score -= 0.8;
        }

        // External calls (java.*, org.lwjgl.*, com.google.*, etc.) — untouched by ZKM!
        score += jaccard(ci.extCalls, mi.extCalls) * 6.0;
        score += jaccard(ci.extNewTypes, mi.extNewTypes) * 3.0;
        score += jaccard(ci.extFields, mi.extFields) * 2.5;
        score += jaccard(ci.bigNums, mi.bigNums) * 4.0;

        // Field & method descriptor multiset overlap (mapped when known, skeletonized otherwise)
        Map<String, Integer> cF = mappedFieldCounts(ci, c2m), mF = exactFieldCounts(mi);
        Map<String, Integer> cM = mappedMethodCounts(ci, c2m), mM = exactMethodCounts(mi);
        score += multisetOverlap(cF, mF) * 3.0;
        score += multisetOverlap(cM, mM) * 4.0;

        // Exact size sanity
        if (ci.fields.size() == mi.fields.size()) score += 0.5;
        else if (Math.abs(ci.fields.size() - mi.fields.size()) > 10) score -= 2.0;
        if (ci.methods.size() == mi.methods.size()) score += 0.6;
        else if (Math.abs(ci.methods.size() - mi.methods.size()) > 15) score -= 2.0;

        // Neighbor reference overlap with ALREADY-matched classes!
        Set<String> cOut = mapKnown(cliOutRefs.getOrDefault(ci.name, Collections.emptySet()), c2m);
        Set<String> mOut = intersectKeys(mcpOutRefs.getOrDefault(mi.name, Collections.emptySet()), m2c);
        if (!cOut.isEmpty() || !mOut.isEmpty()) score += jaccard(cOut, mOut) * 5.0;

        Set<String> cIn = mapKnown(cliInRefs.getOrDefault(ci.name, Collections.emptySet()), c2m);
        Set<String> mIn = intersectKeys(mcpInRefs.getOrDefault(mi.name, Collections.emptySet()), m2c);
        if (!cIn.isEmpty() || !mIn.isEmpty()) score += jaccard(cIn, mIn) * 4.0;

        // Instruction count proximity
        if (ci.realInsnsTotal > 0 || mi.realInsnsTotal > 0) {
            double ratio = (double) Math.min(ci.realInsnsTotal, mi.realInsnsTotal) / Math.max(1, Math.max(ci.realInsnsTotal, mi.realInsnsTotal));
            score += ratio * 1.5;
        }
        return score;
    }

    static Map<String, String> matchFields(ClassInfo ci, ClassInfo mi, Map<String, String> c2m) {
        Map<String, String> res = new LinkedHashMap<>();
        // Group client and MCP fields by (isStatic, mappedDesc)
        Map<String, List<FieldNode>> cfBy = new HashMap<>(), mfBy = new HashMap<>();
        for (FieldNode f : ci.fields) {
            String key = ((f.access & Opcodes.ACC_STATIC) != 0 ? "S:" : "I:") + mapDesc(f.desc, c2m);
            cfBy.computeIfAbsent(key, x -> new ArrayList<>()).add(f);
        }
        for (FieldNode f : mi.fields) {
            String key = ((f.access & Opcodes.ACC_STATIC) != 0 ? "S:" : "I:") + f.desc;
            mfBy.computeIfAbsent(key, x -> new ArrayList<>()).add(f);
        }
        // 1. Unique descriptor + static flag match
        for (Map.Entry<String, List<FieldNode>> e : cfBy.entrySet()) {
            List<FieldNode> cl = e.getValue();
            List<FieldNode> ml = mfBy.get(e.getKey());
            if (ml == null) continue;
            if (cl.size() == 1 && ml.size() == 1) {
                FieldNode cf = cl.get(0), mf = ml.get(0);
                if (!mf.name.startsWith("field_") && !cf.name.equals(mf.name)) {
                    res.put(cf.name + ":" + cf.desc, mf.name);
                }
            }
        }
        // 2. Enum constants in declaration order (Wait: check <clinit> PUTSTATIC order!)
        if (ci.isEnum && mi.isEnum) {
            List<String> cOrder = getEnumInitOrder(ci.cn);
            List<String> mOrder = getEnumInitOrder(mi.cn);
            if (cOrder.size() == mOrder.size() && !cOrder.isEmpty()) {
                for (int i = 0; i < cOrder.size(); i++) {
                    String cn = cOrder.get(i), mn = mOrder.get(i);
                    FieldNode cf = findField(ci.cn, cn);
                    if (cf != null && !mn.startsWith("field_") && !cn.equals(mn)) {
                        res.put(cf.name + ":" + cf.desc, mn);
                    }
                }
            }
        }
        // 3. Field access profile matching inside <clinit> for static String constants
        Map<String, String> cPutStr = extractFieldPutString(ci.cn);
        Map<String, String> mPutStr = extractFieldPutString(mi.cn);
        if (!cPutStr.isEmpty() && !mPutStr.isEmpty()) {
            // Invert mPutStr uniquely: stringValue -> mcpFieldName (strip ":desc"!)
            Map<String, String> mStrToF = new HashMap<>();
            Map<String, Integer> mStrCnt = new HashMap<>();
            for (Map.Entry<String, String> e : mPutStr.entrySet()) {
                String fk = e.getKey();
                int col = fk.indexOf(':');
                String fn = col >= 0 ? fk.substring(0, col) : fk;
                mStrToF.put(e.getValue(), fn);
                mStrCnt.merge(e.getValue(), 1, Integer::sum);
            }
            Set<String> usedTarget = new HashSet<>(res.values());
            for (Map.Entry<String, String> e : cPutStr.entrySet()) {
                String cfk = e.getKey();
                if (res.containsKey(cfk)) continue;
                String s = e.getValue();
                if (mStrCnt.getOrDefault(s, 0) != 1) continue;
                String mfn = mStrToF.get(s);
                if (mfn.startsWith("field_") || usedTarget.contains(mfn)) continue;
                String cfName = cfk.substring(0, cfk.indexOf(':'));
                if (!cfName.equals(mfn)) { res.put(cfk, mfn); usedTarget.add(mfn); }
            }
        }
        // 4. Blocks/Items/etc. special: `<clinit>` calls `getRegisteredBlock("stone")` -> PUTSTATIC field!
        if (ci.strings.size() >= 5) {
            Map<String, String> cReg = extractClinitRegistryPuts(ci.cn);
            Map<String, String> mReg = extractClinitRegistryPuts(mi.cn);
            if (!cReg.isEmpty() && !mReg.isEmpty()) {
                // Invert mReg: regKey -> mcpFieldName (strip ":desc"!)
                Map<String, String> mKeyToF = new HashMap<>();
                Map<String, Integer> mKeyCnt = new HashMap<>();
                for (Map.Entry<String, String> e : mReg.entrySet()) {
                    String fk = e.getKey();
                    int col = fk.indexOf(':');
                    String fn = col >= 0 ? fk.substring(0, col) : fk;
                    mKeyToF.put(e.getValue(), fn);
                    mKeyCnt.merge(e.getValue(), 1, Integer::sum);
                }
                Set<String> used = new HashSet<>(res.values());
                for (Map.Entry<String, String> e : cReg.entrySet()) {
                    String cfk = e.getKey();
                    if (res.containsKey(cfk)) continue;
                    String rk = e.getValue();
                    if (mKeyCnt.getOrDefault(rk, 0) != 1) continue;
                    String mfn = mKeyToF.get(rk);
                    if (mfn != null && !mfn.startsWith("field_") && !used.contains(mfn)) {
                        String cfName = cfk.substring(0, cfk.indexOf(':'));
                        if (!cfName.equals(mfn)) { res.put(cfk, mfn); used.add(mfn); }
                    }
                }
            }
        }
        // 5. Same-bucket positional/declaration order ONLY for final static String constants with identical ConstantValue!
        Map<Object, List<FieldNode>> cConst = new HashMap<>(), mConst = new HashMap<>();
        for (FieldNode f : ci.fields) if (f.value != null) cConst.computeIfAbsent(f.value, x -> new ArrayList<>()).add(f);
        for (FieldNode f : mi.fields) if (f.value != null) mConst.computeIfAbsent(f.value, x -> new ArrayList<>()).add(f);
        Set<String> usedTarget = new HashSet<>(res.values());
        for (Map.Entry<Object, List<FieldNode>> e : cConst.entrySet()) {
            List<FieldNode> cl = e.getValue(), ml = mConst.get(e.getKey());
            if (cl.size() == 1 && ml != null && ml.size() == 1) {
                FieldNode cf = cl.get(0), mf = ml.get(0);
                String cfk = cf.name + ":" + cf.desc;
                if (!res.containsKey(cfk) && !mf.name.startsWith("field_") && !cf.name.equals(mf.name) && !usedTarget.contains(mf.name)) {
                    res.put(cfk, mf.name); usedTarget.add(mf.name);
                }
            }
        }
        return res;
    }

    static int refineFieldsByMethodUsage(Map<String, ClassInfo> cliInfo, Map<String, ClassInfo> mcpInfo,
                                         Map<String, String> c2m, Map<String, Map<String, String>> outFields,
                                         Map<String, Map<String, String>> rawMethMaps) {
        // Index MCP methods by owner -> (name + desc) -> MethodSig
        Map<String, Map<String, MethodSig>> mcpMethBySig = new HashMap<>();
        for (String mName : c2m.values()) {
            ClassInfo mi = mcpInfo.get(mName);
            if (mi == null) continue;
            Map<String, MethodSig> mp = new HashMap<>();
            for (MethodSig ms : mi.methods) mp.put(ms.origName + ms.origDesc, ms);
            mcpMethBySig.put(mName, mp);
        }
        // Build field-pair vote counts from aligned matched methods (including <clinit> and unique <init>!)
        Map<String, Map<String, Map<String, Double>>> votes = new HashMap<>(); // cliOwner -> (cfk -> (mfn -> score))
        for (Map.Entry<String, String> e : c2m.entrySet()) {
            String cOwner = e.getKey(), mOwner = e.getValue();
            ClassInfo ci = cliInfo.get(cOwner), mi = mcpInfo.get(mOwner);
            Map<String, String> mm = rawMethMaps.getOrDefault(cOwner, Collections.emptyMap());
            Map<String, MethodSig> mBySig = mcpMethBySig.getOrDefault(mOwner, Collections.emptyMap());
            for (MethodSig cm : ci.methods) {
                MethodSig mMatch = null;
                if (cm.origName.equals("<clinit>")) mMatch = mBySig.get("<clinit>()V");
                else if (cm.origName.equals("<init>")) {
                    String md = mapDesc(cm.origDesc, c2m);
                    mMatch = mBySig.get("<init>" + md);
                } else {
                    String target = mm.get(cm.origName + cm.origDesc);
                    if (target != null) mMatch = mBySig.get(target + mapDesc(cm.origDesc, c2m));
                }
                if (mMatch == null) continue;
                // Extract ordered field accesses inside cm and mMatch (grouped by op:mappedOwner:mappedDesc)
                Map<String, List<String>> cSeq = new LinkedHashMap<>(), mSeq = new LinkedHashMap<>();
                for (AbstractInsnNode n = cm.mn.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n instanceof FieldInsnNode) {
                        FieldInsnNode fi = (FieldInsnNode) n;
                        if (!c2m.containsKey(fi.owner)) continue;
                        String mo = c2m.get(fi.owner);
                        String md = mapDesc(fi.desc, c2m);
                        String bucket = fi.getOpcode() + ":" + mo + ":" + md;
                        cSeq.computeIfAbsent(bucket, x -> new ArrayList<>()).add(fi.owner + "#" + fi.name + ":" + fi.desc);
                    }
                }
                for (AbstractInsnNode n = mMatch.mn.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n instanceof FieldInsnNode) {
                        FieldInsnNode fi = (FieldInsnNode) n;
                        if (!mcpInfo.containsKey(fi.owner)) continue;
                        String bucket = fi.getOpcode() + ":" + fi.owner + ":" + fi.desc;
                        mSeq.computeIfAbsent(bucket, x -> new ArrayList<>()).add(fi.name);
                    }
                }
                // For every bucket appearing the EXACT same count (1..8) in both aligned methods, pair positionally!
                for (Map.Entry<String, List<String>> be : cSeq.entrySet()) {
                    List<String> cl = be.getValue();
                    List<String> ml = mSeq.get(be.getKey());
                    if (ml == null || cl.size() != ml.size() || cl.size() > 8) continue;
                    // Check bucket uniqueness weight (1-element exact hit scores higher than 4-element sequence)
                    double w = cl.size() == 1 ? 2.0 : 1.0;
                    for (int k = 0; k < cl.size(); k++) {
                        String cfRef = cl.get(k);
                        int hash = cfRef.indexOf('#');
                        String fOwner = cfRef.substring(0, hash);
                        String cfk = cfRef.substring(hash + 1);
                        String mfn = ml.get(k);
                        if (mfn.startsWith("field_")) continue;
                        votes.computeIfAbsent(fOwner, x -> new HashMap<>())
                             .computeIfAbsent(cfk, x -> new HashMap<>())
                             .merge(mfn, w, Double::sum);
                    }
                }
            }
        }
        int added = 0;
        for (Map.Entry<String, Map<String, Map<String, Double>>> oe : votes.entrySet()) {
            String fOwner = oe.getKey();
            ClassInfo ci = cliInfo.get(fOwner), mi = mcpInfo.get(c2m.get(fOwner));
            if (ci == null || mi == null) continue;
            Map<String, String> fm = outFields.computeIfAbsent(fOwner, x -> new LinkedHashMap<>());
            Set<String> usedTargets = new HashSet<>(fm.values());
            // Keep existing field names if unmapped? Only prevent colliding with already mapped names
            Map<String, String> bestM = new HashMap<>();
            Map<String, Double> bestW = new HashMap<>(), secW = new HashMap<>();
            Map<String, String> revBestC = new HashMap<>();
            Map<String, Double> revW = new HashMap<>();
            for (Map.Entry<String, Map<String, Double>> fe : oe.getValue().entrySet()) {
                String cfk = fe.getKey();
                if (fm.containsKey(cfk)) continue;
                String cfName = cfk.substring(0, cfk.indexOf(':'));
                String cfDesc = cfk.substring(cfk.indexOf(':') + 1);
                String md = mapDesc(cfDesc, c2m);
                // Verify target exists on mi with exact descriptor & static flag
                FieldNode cf = findField(ci.cn, cfName);
                if (cf == null) continue;
                boolean cStatic = (cf.access & Opcodes.ACC_STATIC) != 0;
                String bm = null; double bw = 0, sw = 0;
                for (Map.Entry<String, Double> ve : fe.getValue().entrySet()) {
                    String mfn = ve.getKey();
                    if (usedTargets.contains(mfn)) continue;
                    FieldNode mf = findField(mi.cn, mfn);
                    if (mf == null || !mf.desc.equals(md) || ((mf.access & Opcodes.ACC_STATIC) != 0) != cStatic) continue;
                    double w = ve.getValue();
                    if (w > bw) { sw = bw; bw = w; bm = mfn; }
                    else if (w > sw) sw = w;
                }
                if (bm != null) {
                    bestM.put(cfk, bm); bestW.put(cfk, bw); secW.put(cfk, sw);
                    if (bw > revW.getOrDefault(bm, 0.0)) { revW.put(bm, bw); revBestC.put(bm, cfk); }
                }
            }
            for (Map.Entry<String, String> be : bestM.entrySet()) {
                String cfk = be.getKey(), mfn = be.getValue();
                if (!cfk.equals(revBestC.get(mfn))) continue;
                double bw = bestW.get(cfk), sw = secW.get(cfk);
                if (bw >= 2.0 && bw >= sw * 2.0 && (bw - sw) >= 1.5) {
                    String cfName = cfk.substring(0, cfk.indexOf(':'));
                    if (!cfName.equals(mfn) && usedTargets.add(mfn)) {
                        fm.put(cfk, mfn);
                        added++;
                    }
                }
            }
        }
        return added;
    }

    static Map<String, String> matchMethods(ClassInfo ci, ClassInfo mi, Map<String, String> c2m,
                                            Map<String, Map<String, String>> outFields,
                                            Map<String, Map<String, String>> rawMethMaps) {
        Map<String, String> res = new LinkedHashMap<>();
        Map<String, List<MethodSig>> cmBy = new HashMap<>(), mmBy = new HashMap<>();
        for (MethodSig m : ci.methods) {
            if (m.origName.startsWith("<")) continue;
            if (ci.isEnum && (m.origName.equals("values") || m.origName.equals("valueOf"))) continue;
            String key = (m.isStatic ? "S:" : "I:") + mapDesc(m.origDesc, c2m);
            cmBy.computeIfAbsent(key, x -> new ArrayList<>()).add(m);
        }
        for (MethodSig m : mi.methods) {
            if (m.origName.startsWith("<")) continue;
            if (mi.isEnum && (m.origName.equals("values") || m.origName.equals("valueOf"))) continue;
            String key = (m.isStatic ? "S:" : "I:") + m.origDesc;
            mmBy.computeIfAbsent(key, x -> new ArrayList<>()).add(m);
        }
        for (Map.Entry<String, List<MethodSig>> e : cmBy.entrySet()) {
            List<MethodSig> cl = e.getValue(), ml = mmBy.get(e.getKey());
            if (ml == null) continue;
            if (cl.size() == 1 && ml.size() == 1) {
                MethodSig cm = cl.get(0), mm = ml.get(0);
                if (!mm.origName.startsWith("func_") && !cm.origName.equals(mm.origName)
                        && isReasonablySimilarMethod(cm, mm)) {
                    res.put(cm.origName + cm.origDesc, mm.origName);
                }
                continue;
            }
            // Mutual-best scoring inside same-descriptor bucket!
            Map<MethodSig, MethodSig> best = new HashMap<>();
            Map<MethodSig, Double> bestSc = new HashMap<>(), secSc = new HashMap<>();
            Map<MethodSig, MethodSig> revBest = new HashMap<>();
            Map<MethodSig, Double> revSc = new HashMap<>();
            for (MethodSig cm : cl) {
                MethodSig bm = null; double bs = -1, ss = -1;
                for (MethodSig mm : ml) {
                    double sc = scoreMethodPair(cm, mm, c2m, outFields, rawMethMaps);
                    if (sc > bs) { ss = bs; bs = sc; bm = mm; }
                    else if (sc > ss) { ss = sc; }
                }
                if (bm != null) {
                    best.put(cm, bm); bestSc.put(cm, bs); secSc.put(cm, ss < 0 ? 0 : ss);
                    if (bs > revSc.getOrDefault(bm, -1.0)) { revSc.put(bm, bs); revBest.put(bm, cm); }
                }
            }
            for (Map.Entry<MethodSig, MethodSig> be : best.entrySet()) {
                MethodSig cm = be.getKey(), mm = be.getValue();
                if (revBest.get(mm) != cm) continue;
                double bs = bestSc.get(cm), ss = secSc.get(cm);
                if (bs >= 2.2 && (bs - ss) >= 0.45 && !mm.origName.startsWith("func_") && !cm.origName.equals(mm.origName)) {
                    res.put(cm.origName + cm.origDesc, mm.origName);
                }
            }
        }
        return res;
    }

    static boolean isReasonablySimilarMethod(MethodSig a, MethodSig b) {
        if (a.isAbstract != b.isAbstract) return false;
        if (a.isAbstract) return true;
        int min = Math.min(a.realInsns, b.realInsns), max = Math.max(a.realInsns, b.realInsns);
        if (max <= 5) return true;
        return (double) min / Math.max(1, max) >= 0.35;
    }

    static Set<String> mappedMethodFieldRefs(MethodSig cm, Map<String, String> c2m, Map<String, Map<String, String>> outFields) {
        Set<String> s = new HashSet<>();
        for (AbstractInsnNode n = cm.mn.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n instanceof FieldInsnNode) {
                FieldInsnNode fi = (FieldInsnNode) n;
                String mo = c2m.get(fi.owner);
                if (mo == null) continue;
                String fn = outFields.getOrDefault(fi.owner, Collections.emptyMap()).get(fi.name + ":" + fi.desc);
                if (fn != null) s.add(fi.getOpcode() + ":" + mo + "." + fn);
            }
        }
        return s;
    }

    static Set<String> mcpMethodFieldRefs(MethodSig mm) {
        Set<String> s = new HashSet<>();
        for (AbstractInsnNode n = mm.mn.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n instanceof FieldInsnNode) {
                FieldInsnNode fi = (FieldInsnNode) n;
                if (fi.owner.startsWith("net/minecraft/")) s.add(fi.getOpcode() + ":" + fi.owner + "." + fi.name);
            }
        }
        return s;
    }

    static Set<String> mappedMethodCallRefs(MethodSig cm, Map<String, String> c2m, Map<String, Map<String, String>> rawMethMaps) {
        Set<String> s = new HashSet<>();
        for (AbstractInsnNode n = cm.mn.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n instanceof MethodInsnNode) {
                MethodInsnNode mi = (MethodInsnNode) n;
                String mo = c2m.get(mi.owner);
                if (mo == null) continue;
                String mn = rawMethMaps.getOrDefault(mi.owner, Collections.emptyMap()).get(mi.name + mi.desc);
                if (mn != null) s.add(mo + "." + mn + mapDesc(mi.desc, c2m));
            }
        }
        return s;
    }

    static Set<String> mcpMethodCallRefs(MethodSig mm) {
        Set<String> s = new HashSet<>();
        for (AbstractInsnNode n = mm.mn.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n instanceof MethodInsnNode) {
                MethodInsnNode mi = (MethodInsnNode) n;
                if (mi.owner.startsWith("net/minecraft/")) s.add(mi.owner + "." + mi.name + mi.desc);
            }
        }
        return s;
    }

    static double scoreMethodPair(MethodSig a, MethodSig b, Map<String, String> c2m,
                                  Map<String, Map<String, String>> outFields,
                                  Map<String, Map<String, String>> rawMethMaps) {
        if (a.isAbstract != b.isAbstract) return -1;
        if (a.isAbstract) return 0.5;
        double sc = 0;
        sc += jaccard(a.strings, b.strings) * 4.0;
        sc += jaccard(new HashSet<>(a.externalCalls), new HashSet<>(b.externalCalls)) * 4.0;
        sc += jaccard(a.newTypes, b.newTypes) * 2.0;
        sc += jaccard(a.nums, b.nums) * 2.0;
        sc += histCosine(a.opHist, b.opHist) * 2.0;
        double lenRatio = (double) Math.min(a.realInsns, b.realInsns) / Math.max(1, Math.max(a.realInsns, b.realInsns));
        sc += lenRatio * 1.2;
        if (a.switchCount == b.switchCount && a.switchCount > 0) sc += 0.5;
        if (!outFields.isEmpty()) {
            Set<String> af = mappedMethodFieldRefs(a, c2m, outFields);
            if (!af.isEmpty()) {
                Set<String> bf = mcpMethodFieldRefs(b);
                int hit = 0; for (String x : af) if (bf.contains(x)) hit++;
                if (hit > 0) sc += Math.min(4.0, hit * 1.2);
            }
        }
        if (!rawMethMaps.isEmpty()) {
            Set<String> ac = mappedMethodCallRefs(a, c2m, rawMethMaps);
            if (!ac.isEmpty()) {
                Set<String> bc = mcpMethodCallRefs(b);
                int hit = 0; for (String x : ac) if (bc.contains(x)) hit++;
                if (hit > 0) sc += Math.min(4.0, hit * 1.2);
            }
        }
        return sc;
    }

    static List<String> getEnumInitOrder(ClassNode cn) {
        List<String> out = new ArrayList<>();
        MethodNode cl = cn.methods.stream().filter(m -> m.name.equals("<clinit>")).findFirst().orElse(null);
        if (cl == null) return out;
        for (AbstractInsnNode n = cl.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n.getOpcode() == Opcodes.PUTSTATIC) {
                FieldInsnNode fi = (FieldInsnNode) n;
                if (fi.owner.equals(cn.name) && fi.desc.equals("L" + cn.name + ";")) out.add(fi.name);
            }
        }
        return out;
    }

    static FieldNode findField(ClassNode cn, String name) {
        for (FieldNode f : cn.fields) if (f.name.equals(name)) return f;
        return null;
    }

    static Map<String, String> extractFieldPutString(ClassNode cn) {
        Map<String, String> out = new HashMap<>();
        MethodNode cl = cn.methods.stream().filter(m -> m.name.equals("<clinit>")).findFirst().orElse(null);
        if (cl == null) return out;
        AbstractInsnNode prev = null;
        for (AbstractInsnNode n = cl.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n.getOpcode() < 0) continue;
            if (n.getOpcode() == Opcodes.PUTSTATIC && prev instanceof LdcInsnNode && ((LdcInsnNode) prev).cst instanceof String) {
                FieldInsnNode fi = (FieldInsnNode) n;
                if (fi.owner.equals(cn.name) && fi.desc.equals("Ljava/lang/String;")) {
                    out.put(fi.name + ":" + fi.desc, (String) ((LdcInsnNode) prev).cst);
                }
            }
            prev = n;
        }
        return out;
    }

    static Map<String, String> extractClinitRegistryPuts(ClassNode cn) {
        Map<String, String> out = new HashMap<>();
        MethodNode cl = cn.methods.stream().filter(m -> m.name.equals("<clinit>")).findFirst().orElse(null);
        if (cl == null) return out;
        List<AbstractInsnNode> r = new ArrayList<>();
        for (AbstractInsnNode n = cl.instructions.getFirst(); n != null; n = n.getNext()) if (n.getOpcode() >= 0) r.add(n);
        for (int i = 0; i + 2 < r.size(); i++) {
            if (r.get(i) instanceof LdcInsnNode && ((LdcInsnNode) r.get(i)).cst instanceof String
                    && r.get(i + 1).getOpcode() == Opcodes.INVOKESTATIC) {
                String regKey = (String) ((LdcInsnNode) r.get(i)).cst;
                AbstractInsnNode p2 = r.get(i + 2);
                if (p2.getOpcode() == Opcodes.CHECKCAST && i + 3 < r.size()) p2 = r.get(i + 3);
                if (p2.getOpcode() == Opcodes.PUTSTATIC) {
                    FieldInsnNode fi = (FieldInsnNode) p2;
                    if (fi.owner.equals(cn.name)) out.put(fi.name + ":" + fi.desc, regKey);
                }
            }
        }
        return out;
    }

    static Map<String, Integer> mappedFieldCounts(ClassInfo ci, Map<String, String> c2m) {
        Map<String, Integer> out = new HashMap<>();
        for (FieldNode f : ci.fields) {
            String d = c2m.isEmpty() ? f.desc : mapDesc(f.desc, c2m);
            // Replace still-unmapped net/minecraft/* with L*;
            d = skeletonizeUnmapped(d);
            out.merge(((f.access & Opcodes.ACC_STATIC) != 0 ? "S:" : "I:") + d, 1, Integer::sum);
        }
        return out;
    }

    static Map<String, Integer> exactFieldCounts(ClassInfo mi) {
        Map<String, Integer> out = new HashMap<>();
        for (FieldNode f : mi.fields) out.merge(((f.access & Opcodes.ACC_STATIC) != 0 ? "S:" : "I:") + f.desc, 1, Integer::sum);
        return out;
    }

    static Map<String, Integer> mappedMethodCounts(ClassInfo ci, Map<String, String> c2m) {
        Map<String, Integer> out = new HashMap<>();
        for (MethodSig m : ci.methods) {
            String d = skeletonizeUnmapped(mapDesc(m.origDesc, c2m));
            String k = (m.isStatic ? "S:" : "I:") + (m.origName.equals("<init>") ? "<init>" : m.origName.equals("<clinit>") ? "<clinit>" : "M") + d;
            out.merge(k, 1, Integer::sum);
        }
        return out;
    }

    static Map<String, Integer> exactMethodCounts(ClassInfo mi) {
        Map<String, Integer> out = new HashMap<>();
        for (MethodSig m : mi.methods) {
            String k = (m.isStatic ? "S:" : "I:") + (m.origName.equals("<init>") ? "<init>" : m.origName.equals("<clinit>") ? "<clinit>" : "M") + m.origDesc;
            out.merge(k, 1, Integer::sum);
        }
        return out;
    }

    static String skeletonizeUnmapped(String desc) {
        StringBuilder sb = new StringBuilder(desc.length());
        int i = 0;
        while (i < desc.length()) {
            char c = desc.charAt(i);
            if (c == 'L') {
                int semi = desc.indexOf(';', i);
                if (semi < 0) { sb.append(c); i++; continue; }
                String internal = desc.substring(i + 1, semi);
                // Keep exact name if not obfuscated short name (<=2 chars after last slash)
                String simple = internal.substring(internal.lastIndexOf('/') + 1);
                if (internal.startsWith("net/minecraft/") && simple.length() <= 2) sb.append("L*;");
                else sb.append('L').append(internal).append(';');
                i = semi + 1;
            } else { sb.append(c); i++; }
        }
        return sb.toString();
    }

    static Map<String, Set<String>> buildRefs(Map<String, ClassNode> nodes, Set<String> mcSet) {
        Map<String, Set<String>> out = new HashMap<>();
        for (ClassNode cn : nodes.values()) {
            Set<String> refs = new HashSet<>();
            addTypeRef(refs, cn.superName, mcSet, cn.name);
            for (String i : cn.interfaces) addTypeRef(refs, i, mcSet, cn.name);
            for (FieldNode f : cn.fields) addDescRefs(refs, f.desc, mcSet, cn.name);
            for (MethodNode m : cn.methods) {
                addDescRefs(refs, m.desc, mcSet, cn.name);
                for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                    if (n instanceof FieldInsnNode) addTypeRef(refs, ((FieldInsnNode) n).owner, mcSet, cn.name);
                    else if (n instanceof MethodInsnNode) addTypeRef(refs, ((MethodInsnNode) n).owner, mcSet, cn.name);
                    else if (n instanceof TypeInsnNode) addTypeRef(refs, ((TypeInsnNode) n).desc, mcSet, cn.name);
                }
            }
            out.put(cn.name, refs);
        }
        return out;
    }

    static void addTypeRef(Set<String> refs, String t, Set<String> mcSet, String self) {
        if (t == null || t.equals(self)) return;
        if (t.startsWith("[")) { addDescRefs(refs, t, mcSet, self); return; }
        if (mcSet.contains(t)) refs.add(t);
    }

    static void addDescRefs(Set<String> refs, String d, Set<String> mcSet, String self) {
        int i = 0;
        while (i < d.length()) {
            if (d.charAt(i) == 'L') {
                int s = d.indexOf(';', i);
                if (s < 0) break;
                String t = d.substring(i + 1, s);
                if (!t.equals(self) && mcSet.contains(t)) refs.add(t);
                i = s + 1;
            } else i++;
        }
    }

    static Map<String, Set<String>> invert(Map<String, Set<String>> m) {
        Map<String, Set<String>> inv = new HashMap<>();
        for (Map.Entry<String, Set<String>> e : m.entrySet())
            for (String t : e.getValue()) inv.computeIfAbsent(t, x -> new HashSet<>()).add(e.getKey());
        return inv;
    }

    static Set<String> mapKnown(Set<String> src, Map<String, String> c2m) {
        Set<String> out = new HashSet<>();
        for (String s : src) { String v = c2m.get(s); if (v != null) out.add(v); }
        return out;
    }

    static Set<String> intersectKeys(Set<String> src, Map<String, String> m2c) {
        Set<String> out = new HashSet<>();
        for (String s : src) if (m2c.containsKey(s)) out.add(s);
        return out;
    }

    static Set<String> collectAllSupers(String start, Map<String, String> parent, Map<String, List<String>> ifaces) {
        Set<String> out = new HashSet<>();
        Deque<String> q = new ArrayDeque<>();
        q.add(start);
        while (!q.isEmpty()) {
            String cur = q.poll();
            String p = parent.get(cur);
            if (p != null && out.add(p)) q.add(p);
            for (String i : ifaces.getOrDefault(cur, Collections.emptyList())) if (out.add(i)) q.add(i);
        }
        return out;
    }

    static String ufFind(Map<String, String> uf, String x) {
        String p = uf.get(x);
        if (!p.equals(x)) { p = ufFind(uf, p); uf.put(x, p); }
        return p;
    }
    static void ufUnion(Map<String, String> uf, String a, String b) {
        String ra = ufFind(uf, a), rb = ufFind(uf, b);
        if (!ra.equals(rb)) uf.put(rb, ra);
    }

    static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    static void writeJsonClassMap(String path, Map<String, String> map) throws Exception {
        StringBuilder sb = new StringBuilder("{\n");
        int i = 0;
        for (Map.Entry<String, String> e : new TreeMap<>(map).entrySet()) {
            if (i++ > 0) sb.append(",\n");
            sb.append("  \"").append(esc(e.getKey())).append("\": \"").append(esc(e.getValue())).append("\"");
        }
        sb.append("\n}\n");
        Files.writeString(Path.of(path), sb.toString(), StandardCharsets.UTF_8);
    }

    static void writeJsonMemberMap(String path, Map<String, Map<String, String>> fields, Map<String, Map<String, String>> methods) throws Exception {
        Set<String> owners = new TreeSet<>(fields.keySet());
        owners.addAll(methods.keySet());
        StringBuilder sb = new StringBuilder("{\n");
        int oi = 0;
        for (String o : owners) {
            if (oi++ > 0) sb.append(",\n");
            sb.append("  \"").append(esc(o)).append("\": {\n");
            sb.append("    \"fields\": {");
            Map<String, String> fm = fields.getOrDefault(o, Collections.emptyMap());
            int fi = 0;
            for (Map.Entry<String, String> e : fm.entrySet()) {
                if (fi++ > 0) sb.append(",");
                sb.append("\n      \"").append(esc(e.getKey())).append("\": \"").append(esc(e.getValue())).append("\"");
            }
            sb.append(fm.isEmpty() ? "},\n" : "\n    },\n");
            sb.append("    \"methods\": {");
            Map<String, String> mm = methods.getOrDefault(o, Collections.emptyMap());
            int mi = 0;
            for (Map.Entry<String, String> e : mm.entrySet()) {
                if (mi++ > 0) sb.append(",");
                sb.append("\n      \"").append(esc(e.getKey())).append("\": \"").append(esc(e.getValue())).append("\"");
            }
            sb.append(mm.isEmpty() ? "}\n" : "\n    }\n");
            sb.append("  }");
        }
        sb.append("\n}\n");
        Files.writeString(Path.of(path), sb.toString(), StandardCharsets.UTF_8);
    }
}
