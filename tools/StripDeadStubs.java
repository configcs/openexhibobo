import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Removes verified zero-reference dead stub array fields (owner<TAB>name<TAB>desc). */
public class StripDeadStubs {
    public static void main(String[] args) throws Exception {
        String inJar = args[0], outJar = args[1], tsv = args[2];
        Map<String, Set<String>> stubs = new LinkedHashMap<>();
        for (String line : Files.readAllLines(Path.of(tsv), StandardCharsets.UTF_8)) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] p = line.split("\t");
            stubs.computeIfAbsent(p[0], k -> new LinkedHashSet<>()).add(p[1] + ":" + p[2]);
        }
        Map<String, byte[]> classes = new LinkedHashMap<>();
        List<String> resources = new ArrayList<>();
        Map<String, byte[]> resBytes = new HashMap<>();
        try (ZipFile zf = new ZipFile(inJar)) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (e.isDirectory()) continue;
                byte[] b = zf.getInputStream(e).readAllBytes();
                if (e.getName().endsWith(".class") && !e.getName().startsWith("META-INF/")) {
                    classes.put(e.getName().substring(0, e.getName().length() - 6), b);
                } else {
                    resources.add(e.getName()); resBytes.put(e.getName(), b);
                }
            }
        }
        // Parse all classes fully and verify zero FieldInsn references to stubs
        Map<String, ClassNode> nodes = new LinkedHashMap<>();
        int refs = 0;
        for (var e : classes.entrySet()) {
            ClassNode cn = new ClassNode();
            new ClassReader(e.getValue()).accept(cn, 0);
            nodes.put(e.getKey(), cn);
            for (MethodNode m : cn.methods) {
                for (AbstractInsnNode insn : m.instructions) {
                    if (insn instanceof FieldInsnNode) {
                        FieldInsnNode f = (FieldInsnNode) insn;
                        Set<String> s = stubs.get(f.owner);
                        if (s != null && s.contains(f.name + ":" + f.desc)) {
                            refs++;
                            System.out.println("REF FOUND: " + cn.name + "." + m.name + m.desc + " -> " + f.owner + "." + f.name + ":" + f.desc);
                        }
                    }
                }
            }
        }
        if (refs > 0) throw new IllegalStateException("Dead stub fields are referenced by " + refs + " field instructions; aborting.");
        int removed = 0;
        try (ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(outJar)))) {
            for (var e : nodes.entrySet()) {
                ClassNode cn = e.getValue();
                Set<String> s = stubs.get(cn.name);
                if (s != null) {
                    Iterator<FieldNode> it = cn.fields.iterator();
                    while (it.hasNext()) {
                        FieldNode f = it.next();
                        if (s.remove(f.name + ":" + f.desc)) { it.remove(); removed++; }
                    }
                }
                ClassWriter cw = new ClassWriter(0);
                cn.accept(cw);
                ZipEntry ze = new ZipEntry(cn.name + ".class");
                zos.putNextEntry(ze); zos.write(cw.toByteArray()); zos.closeEntry();
            }
            for (String r : resources) {
                ZipEntry ze = new ZipEntry(r);
                zos.putNextEntry(ze); zos.write(resBytes.get(r)); zos.closeEntry();
            }
        }
        int notFound = 0;
        for (var e : stubs.entrySet()) notFound += e.getValue().size();
        System.out.println("Removed " + removed + " dead stub fields; unmatched=" + notFound + " -> " + outJar);
    }
}
