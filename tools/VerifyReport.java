import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Audits a remapped Client jar and prints machine-readable metrics. */
public class VerifyReport {
    static final Set<String> ALLOWED_SHORT_FIELDS = new HashSet<>(Arrays.asList("x","y","z","r","g","b","a","id","mc","i","j","k","w","h","d","e","f","c","m","n","o","p","q","s","t","u","v"));
    static boolean shortName(String n) { return n.length() <= 2; }

    public static void main(String[] args) throws Exception {
        String jar = args[0], out = args.length > 1 ? args[1] : null;
        Map<String, ClassNode> classes = new LinkedHashMap<>();
        Map<String, byte[]> raw = new LinkedHashMap<>();
        List<String> resources = new ArrayList<>();
        try (ZipFile zf = new ZipFile(jar)) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (e.isDirectory()) continue;
                String n = e.getName();
                if (n.endsWith(".class") && !n.startsWith("META-INF/")) {
                    byte[] b = zf.getInputStream(e).readAllBytes();
                    ClassNode cn = new ClassNode();
                    new ClassReader(b).accept(cn, 0);
                    classes.put(cn.name, cn); raw.put(cn.name, b);
                } else resources.add(n);
            }
        }
        Map<String, Integer> fieldRefs = new HashMap<>();
        int brokenFields = 0, brokenMethods = 0, brokenTypes = 0, fieldRefTotal = 0, methodRefTotal = 0;
        List<String> brokenSamples = new ArrayList<>();
        // collect all field refs first (for dead stub detection)
        for (ClassNode cn : classes.values()) {
            for (MethodNode m : cn.methods) {
                for (AbstractInsnNode insn : m.instructions) {
                    if (insn instanceof FieldInsnNode) {
                        FieldInsnNode f = (FieldInsnNode) insn;
                        fieldRefs.merge(f.owner + "." + f.name + ":" + f.desc, 1, Integer::sum);
                        fieldRefTotal++;
                        if (classes.containsKey(f.owner) && !resolveField(classes, f.owner, f.name, f.desc)) {
                            brokenFields++;
                            if (brokenSamples.size() < 20) brokenSamples.add("FIELD " + cn.name + "." + m.name + m.desc + " -> " + f.owner + "." + f.name + ":" + f.desc);
                        }
                    } else if (insn instanceof MethodInsnNode) {
                        MethodInsnNode mi = (MethodInsnNode) insn;
                        methodRefTotal++;
                        if (classes.containsKey(mi.owner) && !resolveMethod(classes, mi.owner, mi.name, mi.desc)) {
                            brokenMethods++;
                            if (brokenSamples.size() < 40) brokenSamples.add("METHOD " + cn.name + "." + m.name + m.desc + " -> " + mi.owner + "." + mi.name + mi.desc);
                        }
                    } else if (insn instanceof TypeInsnNode) {
                        TypeInsnNode ti = (TypeInsnNode) insn;
                        String t = ti.desc;
                        if (t.startsWith("L") && t.endsWith(";")) {
                            String cn2 = t.substring(1, t.length() - 1);
                            if (cn2.startsWith("net/") || cn2.startsWith("client/") || cn2.startsWith("exhibition/")) {
                                // only check if it looks internal-ish (starts with known internal roots) -- may be external net/viaversion
                                if ((cn2.startsWith("client/") || cn2.startsWith("exhibition/")) && !classes.containsKey(cn2)) { brokenTypes++; if (brokenSamples.size() < 50) brokenSamples.add("TYPE " + cn.name + " -> " + cn2); }
                            }
                        }
                    }
                }
            }
        }
        // duplicates + short names
        int dupFields = 0, dupMethods = 0, dupMethodsParam = 0;
        Map<String, Integer> shortFieldsCustom = new TreeMap<>(), shortMethodsCustom = new TreeMap<>(), shortFieldsMc = new TreeMap<>(), shortMethodsMc = new TreeMap<>();
        int totalFields = 0, totalMethods = 0;
        List<String> shortFieldList = new ArrayList<>(), shortMethodList = new ArrayList<>();
        List<String> digitClasses = new ArrayList<>();
        int shortClassNames = 0, ciCollisions = 0;
        Map<String, String> lower = new HashMap<>();
        for (ClassNode cn : classes.values()) {
            boolean mc = cn.name.startsWith("net/minecraft/");
            if (shortName(cn.name.substring(cn.name.lastIndexOf('/') + 1))) shortClassNames++;
            if (cn.name.substring(cn.name.lastIndexOf('/') + 1).matches(".*\\d+.*")) digitClasses.add(cn.name);
            String lc = cn.name.toLowerCase(Locale.ROOT);
            if (lower.put(lc, cn.name) != null) ciCollisions++;
            Set<String> fnames = new HashSet<>(); Set<String> msig = new HashSet<>(), mparam = new HashSet<>();
            for (FieldNode f : cn.fields) {
                totalFields++;
                if (!fnames.add(f.name)) dupFields++;
                if (shortName(f.name)) {
                    String k = cn.name + "." + f.name + ":" + f.desc;
                    (mc ? shortFieldsMc : shortFieldsCustom).merge(f.name, 1, Integer::sum);
                    shortFieldList.add(k);
                }
            }
            for (MethodNode m : cn.methods) {
                totalMethods++;
                if (m.name.startsWith("<")) continue;
                if (!msig.add(m.name + m.desc)) dupMethods++;
                String ps = m.name + m.desc.substring(0, m.desc.indexOf(')') + 1);
                if (!mparam.add(ps)) dupMethodsParam++;
                if (shortName(m.name)) {
                    String k = cn.name + "." + m.name + m.desc;
                    (mc ? shortMethodsMc : shortMethodsCustom).merge(m.name, 1, Integer::sum);
                    shortMethodList.add(k);
                }
            }
        }
        int deadStubs = 0;
        for (ClassNode cn : classes.values()) {
            for (FieldNode f : cn.fields) {
                String d = f.desc;
                if ((d.equals("[Ljava/lang/Integer;") || d.equals("[Ljava/lang/String;") || d.equals("[J")) && shortName(f.name)) {
                    if (fieldRefs.getOrDefault(cn.name + "." + f.name + ":" + d, 0) == 0) deadStubs++;
                }
            }
        }
        int desClasses = 0;
        for (var e : raw.entrySet()) {
            String s = new String(e.getValue(), StandardCharsets.ISO_8859_1);
            if (s.contains("DESKeySpec") || s.contains("DES/CBC/PKCS5Padding")) desClasses++;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"jar\": ").append(q(jar)).append(",\n");
        sb.append("  \"classes\": ").append(classes.size()).append(",\n");
        sb.append("  \"resources\": ").append(resources.size()).append(",\n");
        sb.append("  \"totalFields\": ").append(totalFields).append(",\n");
        sb.append("  \"totalMethods\": ").append(totalMethods).append(",\n");
        sb.append("  \"dupFieldsByName\": ").append(dupFields).append(",\n");
        sb.append("  \"dupMethodsBySig\": ").append(dupMethods).append(",\n");
        sb.append("  \"dupMethodsByParamSig\": ").append(dupMethodsParam).append(",\n");
        sb.append("  \"brokenFieldRefs\": ").append(brokenFields).append(",\n");
        sb.append("  \"brokenMethodRefs\": ").append(brokenMethods).append(",\n");
        sb.append("  \"brokenTypeRefs\": ").append(brokenTypes).append(",\n");
        sb.append("  \"shortClassNames\": ").append(shortClassNames).append(",\n");
        sb.append("  \"ciClassCollisions\": ").append(ciCollisions).append(",\n");
        sb.append("  \"digitClassCount\": ").append(digitClasses.size()).append(",\n");
        sb.append("  \"shortFieldsCustom\": ").append(shortFieldsCustom.values().stream().mapToInt(Integer::intValue).sum()).append(",\n");
        sb.append("  \"shortMethodsCustom\": ").append(shortMethodsCustom.values().stream().mapToInt(Integer::intValue).sum()).append(",\n");
        sb.append("  \"shortFieldsMc\": ").append(shortFieldsMc.values().stream().mapToInt(Integer::intValue).sum()).append(",\n");
        sb.append("  \"shortMethodsMc\": ").append(shortMethodsMc.values().stream().mapToInt(Integer::intValue).sum()).append(",\n");
        sb.append("  \"deadStubFields\": ").append(deadStubs).append(",\n");
        sb.append("  \"desClasses\": ").append(desClasses).append(",\n");
        sb.append("  \"shortFieldList\": ").append(jsonList(shortFieldList)).append(",\n");
        sb.append("  \"shortMethodList\": ").append(jsonList(shortMethodList)).append(",\n");
        sb.append("  \"digitClasses\": ").append(jsonList(digitClasses)).append(",\n");
        sb.append("  \"brokenSamples\": ").append(jsonList(brokenSamples)).append("\n");
        sb.append("}\n");
        if (out != null) Files.writeString(Path.of(out), sb.toString());
        System.out.println(sb.toString().substring(0, Math.min(sb.length(), 4000)));

        // bytecode check of preserved patches
        System.out.println("--- PATCH CHECKS ---");
        for (String cn : classes.keySet()) {
            ClassNode c = classes.get(cn);
            if (cn.endsWith("/MineSenseAuthClient") || c.name.equals("exhibition/util/security/MineSenseAuthClient")) {
                for (MethodNode m : c.methods) if (m.name.equals("authenticate")) System.out.println("FOUND authenticate " + m.desc + " in " + cn);
            }
            if (cn.equals("exhibition/util/security/AuthLogger") || c.name.endsWith("/AuthLogger")) {
                for (MethodNode m : c.methods) {
                    if (Arrays.asList("debugAuth","errorAuth","debugIrc","errorIrc").contains(m.name)) {
                        int ops = 0; boolean onlyReturn = true;
                        for (AbstractInsnNode insn : m.instructions) { if (insn.getOpcode() >= 0) { ops++; if (insn.getOpcode() != Opcodes.RETURN) onlyReturn = false; } }
                        System.out.println("AuthLogger." + m.name + m.desc + " ops=" + ops + " onlyReturn=" + onlyReturn);
                    }
                }
            }
        }
    }
    static String q(String s) { return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""; }
    static String jsonList(List<String> l) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < l.size(); i++) { if (i > 0) sb.append(","); sb.append(q(l.get(i))); }
        return sb.append("]").toString();
    }
    static boolean resolveField(Map<String, ClassNode> classes, String owner, String name, String desc) {
        Deque<String> q = new ArrayDeque<>(); Set<String> seen = new HashSet<>(); q.add(owner);
        while (!q.isEmpty()) {
            String c = q.poll(); if (!seen.add(c)) continue;
            ClassNode cn = classes.get(c); if (cn == null) return true; // external ancestor -> assume ok
            for (FieldNode f : cn.fields) if (f.name.equals(name) && f.desc.equals(desc)) return true;
            if (cn.superName != null) q.add(cn.superName);
            q.addAll(cn.interfaces);
        }
        return false;
    }
    static boolean resolveMethod(Map<String, ClassNode> classes, String owner, String name, String desc) {
        Deque<String> q = new ArrayDeque<>(); Set<String> seen = new HashSet<>(); q.add(owner);
        boolean sawExternal = false;
        while (!q.isEmpty()) {
            String c = q.poll(); if (!seen.add(c)) continue;
            ClassNode cn = classes.get(c);
            if (cn == null) { sawExternal = true; continue; }
            for (MethodNode m : cn.methods) if (m.name.equals(name) && m.desc.equals(desc)) return true;
            if (cn.superName != null) q.add(cn.superName);
            q.addAll(cn.interfaces);
        }
        return sawExternal; // if any external ancestor exists, assume resolvable there
    }
}
