import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Dumps internal jar classes plus their external ancestors (from libs.jar and JDK modules). */
public class DumpFullHierarchy {
    static class Info { String name, sup; List<String> ifaces = new ArrayList<>(); int access; boolean internal, parsed; }
    static Map<String, byte[]> libBytes = new HashMap<>();
    static Map<String, Info> info = new LinkedHashMap<>();

    static byte[] loadBytes(String name) throws IOException {
        if (libBytes.containsKey(name)) return libBytes.get(name);
        byte[] b = null;
        InputStream in = ClassLoader.getSystemResourceAsStream(name + ".class");
        if (in != null) { b = in.readAllBytes(); in.close(); }
        return b;
    }

    static Info parse(String name, byte[] b, boolean internal) {
        Info i = info.get(name);
        if (i != null && i.parsed) return i;
        if (i == null) { i = new Info(); i.name = name; i.internal = internal; info.put(name, i); }
        if (b == null) { i.parsed = true; return i; }
        ClassReader cr = new ClassReader(b);
        i.sup = cr.getSuperName();
        i.ifaces = new ArrayList<>(Arrays.asList(cr.getInterfaces()));
        i.access = cr.getAccess();
        i.parsed = true;
        return i;
    }

    public static void main(String[] args) throws Exception {
        String jar = args[0], libsJar = args[1], out = args[2];
        Map<String, byte[]> own = new LinkedHashMap<>();
        try (ZipFile zf = new ZipFile(jar)) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) { ZipEntry e = en.nextElement(); if (e.getName().endsWith(".class") && !e.getName().startsWith("META-INF/")) own.put(e.getName().substring(0, e.getName().length()-6), zf.getInputStream(e).readAllBytes()); }
        }
        Map<String, byte[]> libs = new HashMap<>();
        try (ZipFile zf = new ZipFile(libsJar)) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) { ZipEntry e = en.nextElement(); if (e.getName().endsWith(".class")) libs.put(e.getName().substring(0, e.getName().length()-6), zf.getInputStream(e).readAllBytes()); }
        }
        for (var e : own.entrySet()) parse(e.getKey(), e.getValue(), true);
        // BFS external ancestors
        Deque<String> q = new ArrayDeque<>();
        for (Info i : new ArrayList<>(info.values())) { if (i.sup != null && !own.containsKey(i.sup)) q.add(i.sup); for (String f : i.ifaces) if (!own.containsKey(f)) q.add(f); }
        Set<String> seenExt = new HashSet<>();
        while (!q.isEmpty()) {
            String n = q.poll(); if (!seenExt.add(n)) continue;
            byte[] b = libs.get(n); if (b == null) b = loadBytes(n);
            if (b == null) { Info i = new Info(); i.name = n; i.parsed = true; info.putIfAbsent(n, i); continue; }
            Info i = parse(n, b, false);
            if (i.sup != null) q.add(i.sup); for (String f : i.ifaces) q.add(f);
        }
        // Emit lines
        StringBuilder sb = new StringBuilder();
        // Need fields/methods too: re-read bytes for every class in info that we care about (internal + external parsed)
        Map<String, byte[]> allBytes = new HashMap<>(own);
        for (String n : info.keySet()) { if (!owner(n)) { byte[] b = libs.get(n); if (b==null) b=loadBytes(n); if (b!=null) allBytes.put(n, b); } }
        for (var e : info.entrySet()) {
            Info i = e.getValue();
            String origin = own.containsKey(i.name) ? "I" : "X";
            sb.append("C\t").append(i.name).append('\t').append(origin).append('\t').append(i.sup == null ? "" : i.sup).append('\t').append(String.join(",", i.ifaces)).append('\t').append(i.access).append('\n');
            byte[] b = allBytes.get(i.name); if (b == null) continue;
            ClassNode cn = new ClassNode(); new ClassReader(b).accept(cn, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            for (FieldNode f : cn.fields) sb.append("F\t").append(i.name).append('\t').append(f.name).append('\t').append(f.desc).append('\t').append(f.access).append('\n');
            for (MethodNode m : cn.methods) sb.append("M\t").append(i.name).append('\t').append(m.name).append('\t').append(m.desc).append('\t').append(m.access).append('\n');
        }
        Files.writeString(Path.of(out), sb.toString(), StandardCharsets.UTF_8);
        System.out.println("classes=" + info.size() + " internal=" + own.size() + " -> " + out);
    }
    static boolean owner(String n) { return info.get(n) != null && info.get(n).internal; }
}
