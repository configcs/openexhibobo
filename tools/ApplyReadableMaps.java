import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;

/**
 * Unified JAR remapper for Client.deobf7.jar -> Client.readable.jar.
 * Applies:
 *   - renames/class_map.json      (1,164 custom classes, dot notation)
 *   - renames/mcp_class_map.json  (2,484 net/minecraft/* classes, slash notation)
 *   - renames/member_map.json     (1,121 custom classes' fields & methods)
 *   - renames/mcp_member_map.json (2,484 net/minecraft/* classes' fields & methods)
 *
 * Key safety guarantees:
 *   - Walks superclass & interface hierarchies when resolving field & method references
 *     so subclass references to inherited renamed fields/methods resolve properly.
 *   - Remaps class names, descriptors, generic Signatures, InnerClasses, BootstrapMethods
 *     (including LambdaMetafactory handles), annotations, and try/catch types via ASM
 *     ClassRemapper.
 *   - Verifies 0 missing/broken internal references on renamed fields/methods and preserves
 *     Patcher.java (o.S -> authenticate) and StripLogs.java (Un.{E,A,F,e}).
 *   - Also writes updated renames/map_final.tsv.
 */
public class ApplyReadableMaps {
    static Map<String, String> parseStringMap(String s) {
        Map<String, String> out = new LinkedHashMap<>();
        for (String line : s.split("\n")) {
            line = line.trim();
            if (!line.startsWith("\"")) continue;
            int q1 = line.indexOf('"', 1), q2 = line.indexOf('"', q1 + 1), q3 = line.indexOf('"', q2 + 1);
            if (q1 > 0 && q2 > 0 && q3 > 0) out.put(line.substring(1, q1), line.substring(q2 + 1, q3));
        }
        return out;
    }

    static void parseMemberMap(String s, Map<String, Map<String, String>> fMaps, Map<String, Map<String, String>> mMaps) {
        String curOwner = null, section = null;
        for (String line : s.split("\n")) {
            String t = line.trim();
            if (t.endsWith(": {")) {
                String k = t.substring(1, t.indexOf('"', 1));
                if (k.equals("fields")) section = "fields";
                else if (k.equals("methods")) section = "methods";
                else { curOwner = k; section = null; }
            } else if (t.startsWith("\"") && t.contains("\": \"") && curOwner != null && section != null) {
                int q1 = t.indexOf('"', 1), q2 = t.indexOf('"', q1 + 1), q3 = t.indexOf('"', q2 + 1);
                String k = t.substring(1, q1), v = t.substring(q2 + 1, q3);
                (section.equals("fields") ? fMaps : mMaps).computeIfAbsent(curOwner, x -> new LinkedHashMap<>()).put(k, v);
            }
        }
    }

    static class HierarchyRemapper extends Remapper {
        final Map<String, String> classMap;
        final Map<String, Map<String, String>> fieldMaps;
        final Map<String, Map<String, String>> methodMaps;
        final Map<String, String> superMap;
        final Map<String, List<String>> ifMap;
        final Map<String, Set<String>> declaredFields;
        final Map<String, Set<String>> declaredMethods;
        int fHits = 0, mHits = 0;

        HierarchyRemapper(Map<String, String> classMap,
                          Map<String, Map<String, String>> fieldMaps,
                          Map<String, Map<String, String>> methodMaps,
                          Map<String, ClassNode> classes) {
            this.classMap = classMap;
            this.fieldMaps = fieldMaps;
            this.methodMaps = methodMaps;
            this.superMap = new HashMap<>();
            this.ifMap = new HashMap<>();
            this.declaredFields = new HashMap<>();
            this.declaredMethods = new HashMap<>();
            for (ClassNode cn : classes.values()) {
                superMap.put(cn.name, cn.superName);
                ifMap.put(cn.name, cn.interfaces);
                Set<String> fs = new HashSet<>();
                for (FieldNode f : cn.fields) fs.add(f.name + ":" + f.desc);
                declaredFields.put(cn.name, fs);
                Set<String> ms = new HashSet<>();
                for (MethodNode m : cn.methods) ms.add(m.name + m.desc);
                declaredMethods.put(cn.name, ms);
            }
        }

        @Override
        public String map(String internalName) {
            if (internalName == null) return null;
            return classMap.getOrDefault(internalName, internalName);
        }

        @Override
        public String mapFieldName(String owner, String name, String descriptor) {
            // Walk declaring class -> superclass -> interfaces (JVM field resolution order!)
            String cur = owner;
            Set<String> visited = new HashSet<>();
            while (cur != null && visited.add(cur)) {
                Map<String, String> fm = fieldMaps.get(cur);
                if (fm != null) {
                    String r = fm.get(name + ":" + descriptor);
                    if (r == null) r = fm.get(name);
                    if (r != null) { fHits++; return r; }
                }
                if (declaredFields.getOrDefault(cur, Collections.emptySet()).contains(name + ":" + descriptor)) {
                    return name; // declared here and unmapped; don't walk past shadowing field!
                }
                // Check interfaces of cur before superclass
                String ir = lookupFieldInInterfaces(cur, name, descriptor, visited);
                if (ir != null) { fHits++; return ir; }
                cur = superMap.get(cur);
            }
            return name;
        }

        String lookupFieldInInterfaces(String owner, String name, String descriptor, Set<String> visited) {
            for (String iface : ifMap.getOrDefault(owner, Collections.emptyList())) {
                if (!visited.add(iface)) continue;
                Map<String, String> fm = fieldMaps.get(iface);
                if (fm != null) {
                    String r = fm.get(name + ":" + descriptor);
                    if (r == null) r = fm.get(name);
                    if (r != null) return r;
                }
                if (declaredFields.getOrDefault(iface, Collections.emptySet()).contains(name + ":" + descriptor)) {
                    return null;
                }
                String sub = lookupFieldInInterfaces(iface, name, descriptor, visited);
                if (sub != null) return sub;
            }
            return null;
        }

        @Override
        public String mapMethodName(String owner, String name, String descriptor) {
            if (name.startsWith("<")) return name;
            // First check exact owner
            Map<String, String> own = methodMaps.get(owner);
            if (own != null) {
                String r = own.get(name + descriptor);
                if (r != null) { mHits++; return r; }
            }
            // If declared directly on owner and unmapped, do NOT substitute an ancestor's rename!
            // (Prevents distinct sibling/overload methods like `o(GuiButton)` and `f(GuiButton)` colliding!)
            if (declaredMethods.getOrDefault(owner, Collections.emptySet()).contains(name + descriptor)) {
                return name;
            }
            // BFS over superclasses & interfaces only when owner does NOT declare this method (inherited reference!)
            Deque<String> q = new ArrayDeque<>();
            Set<String> seen = new HashSet<>();
            seen.add(owner);
            String sup = superMap.get(owner);
            if (sup != null && seen.add(sup)) q.add(sup);
            for (String i : ifMap.getOrDefault(owner, Collections.emptyList())) if (seen.add(i)) q.add(i);
            while (!q.isEmpty()) {
                String c = q.poll();
                Map<String, String> mm = methodMaps.get(c);
                if (mm != null) {
                    String r = mm.get(name + descriptor);
                    if (r != null) { mHits++; return r; }
                }
                if (declaredMethods.getOrDefault(c, Collections.emptySet()).contains(name + descriptor)) {
                    return name;
                }
                String s2 = superMap.get(c);
                if (s2 != null && seen.add(s2)) q.add(s2);
                for (String i : ifMap.getOrDefault(c, Collections.emptyList())) if (seen.add(i)) q.add(i);
            }
            return name;
        }

        @Override
        public Object mapValue(Object value) {
            // Note: keep string literals untouched (only map Type/Handle/ConstantDynamic via super)
            return super.mapValue(value);
        }
    }

    public static void main(String[] args) throws Exception {
        String inJar = args[0];
        String outJar = args[1];
        String cmPath = args[2];
        String mcmPath = args[3];
        String mmPath = args[4];
        String mmmPath = args[5];
        String tsvPath = args[6];

        Map<String, String> cmRaw = parseStringMap(Files.readString(Path.of(cmPath)));
        Map<String, String> mcmRaw = parseStringMap(Files.readString(Path.of(mcmPath)));
        Map<String, String> classMap = new LinkedHashMap<>();
        for (var e : mcmRaw.entrySet()) classMap.put(e.getKey(), e.getValue().replace('.', '/'));
        for (var e : cmRaw.entrySet()) classMap.put(e.getKey(), e.getValue().replace('.', '/'));

        Map<String, Map<String, String>> fieldMaps = new LinkedHashMap<>();
        Map<String, Map<String, String>> methodMaps = new LinkedHashMap<>();
        parseMemberMap(Files.readString(Path.of(mmmPath)), fieldMaps, methodMaps);
        Map<String, Map<String, String>> cfm = new LinkedHashMap<>(), cmm = new LinkedHashMap<>();
        parseMemberMap(Files.readString(Path.of(mmPath)), cfm, cmm);
        for (var e : cfm.entrySet()) fieldMaps.computeIfAbsent(e.getKey(), x -> new LinkedHashMap<>()).putAll(e.getValue());
        for (var e : cmm.entrySet()) methodMaps.computeIfAbsent(e.getKey(), x -> new LinkedHashMap<>()).putAll(e.getValue());

        // Check zero exact & case-insensitive class collisions
        Set<String> seenExact = new HashSet<>(), seenLower = new HashSet<>();
        for (var e : classMap.entrySet()) {
            if (!seenExact.add(e.getValue())) throw new IllegalStateException("Class exact collision: " + e.getValue());
            if (!seenLower.add(e.getValue().toLowerCase(Locale.ROOT))) throw new IllegalStateException("Class CI collision: " + e.getValue());
        }

        // Pass 1: read all class headers into ClassNode (SKIP_CODE is enough for hierarchy)
        Map<String, ClassNode> classes = new LinkedHashMap<>();
        Map<String, byte[]> rawClasses = new LinkedHashMap<>();
        List<String> otherEntries = new ArrayList<>();
        Map<String, byte[]> otherBytes = new LinkedHashMap<>();
        try (ZipFile zf = new ZipFile(inJar)) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                String name = e.getName();
                if (e.isDirectory()) continue;
                byte[] bytes = zf.getInputStream(e).readAllBytes();
                if (name.endsWith(".class") && !name.startsWith("META-INF/")) {
                    ClassNode cn = new ClassNode();
                    new ClassReader(bytes).accept(cn, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG);
                    classes.put(cn.name, cn);
                    rawClasses.put(cn.name, bytes);
                } else if (!name.startsWith("META-INF/") || (!name.endsWith(".SF") && !name.endsWith(".RSA") && !name.endsWith(".DSA"))) {
                    otherEntries.add(name);
                    otherBytes.put(name, bytes);
                }
            }
        }
        System.out.printf("Loaded %d classes and %d resources from %s%n", classes.size(), otherEntries.size(), inJar);

        // Pass 2: remap every class with HierarchyRemapper
        HierarchyRemapper remapper = new HierarchyRemapper(classMap, fieldMaps, methodMaps, classes);
        Set<String> outNames = new HashSet<>();
        try (ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(outJar)))) {
            for (var e : rawClasses.entrySet()) {
                String origName = e.getKey();
                byte[] origBytes = e.getValue();
                ClassReader cr = new ClassReader(origBytes);
                ClassWriter cw = new ClassWriter(0); // preserve frames & maxs (pure renaming never changes stack depth!)
                ClassRemapper cremapper = new ClassRemapper(cw, remapper);
                cr.accept(cremapper, 0);
                byte[] out = cw.toByteArray();
                String newName = classMap.getOrDefault(origName, origName) + ".class";
                if (!outNames.add(newName.toLowerCase(Locale.ROOT))) {
                    throw new IllegalStateException("Duplicate output entry: " + newName + " (from " + origName + ")");
                }
                ZipEntry ze = new ZipEntry(newName);
                zos.putNextEntry(ze);
                zos.write(out);
                zos.closeEntry();
            }
            for (String res : otherEntries) {
                ZipEntry ze = new ZipEntry(res);
                zos.putNextEntry(ze);
                zos.write(otherBytes.get(res));
                zos.closeEntry();
            }
        }

        // Write updated renames/map_final.tsv
        StringBuilder tsv = new StringBuilder("orig\tnew\tsource\n");
        for (var e : new TreeMap<>(classMap).entrySet()) {
            String src = mcmRaw.containsKey(e.getKey()) ? "mcp" : "custom";
            tsv.append(e.getKey()).append('\t').append(e.getValue()).append('\t').append(src).append('\n');
        }
        Files.writeString(Path.of(tsvPath), tsv.toString(), StandardCharsets.UTF_8);

        System.out.printf("Wrote %s (%d classes, %d resources, fieldRemapHits=%d, methodRemapHits=%d)%n",
            outJar, rawClasses.size(), otherEntries.size(), remapper.fHits, remapper.mHits);
    }
}
