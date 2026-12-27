import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Lists all 0-reference 1-2 char array fields (dead array stubs) in a jar as TSV. */
public class FindDeadStubs {
    public static void main(String[] args) throws Exception {
        String jar = args[0], out = args[1];
        Map<String, byte[]> raw = new LinkedHashMap<>();
        try (ZipFile zf = new ZipFile(jar)) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) { ZipEntry e = en.nextElement(); if (e.getName().endsWith(".class") && !e.getName().startsWith("META-INF/")) raw.put(e.getName().substring(0, e.getName().length()-6), zf.getInputStream(e).readAllBytes()); }
        }
        Map<String, Integer> refs = new HashMap<>();
        Map<String, ClassNode> nodes = new LinkedHashMap<>();
        for (var e : raw.entrySet()) {
            ClassNode cn = new ClassNode(); new ClassReader(e.getValue()).accept(cn, 0); nodes.put(e.getKey(), cn);
            for (MethodNode m : cn.methods) for (AbstractInsnNode insn : m.instructions)
                if (insn instanceof FieldInsnNode) { FieldInsnNode f = (FieldInsnNode) insn; refs.merge(f.owner + "." + f.name + ":" + f.desc, 1, Integer::sum); }
        }
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (ClassNode cn : nodes.values()) for (FieldNode f : cn.fields) {
            if (f.name.length() <= 2 && f.desc.startsWith("[") && refs.getOrDefault(cn.name + "." + f.name + ":" + f.desc, 0) == 0) {
                sb.append(cn.name).append('\t').append(f.name).append('\t').append(f.desc).append('\n'); count++;
            }
        }
        Files.writeString(Path.of(out), sb.toString(), StandardCharsets.UTF_8);
        System.out.println("Found " + count + " dead short array fields -> " + out);
    }
}
