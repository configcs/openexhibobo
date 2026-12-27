import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Dumps class/field/method hierarchy and access flags of a jar for merge/audit scripts. */
public class DumpHierarchy {
    public static void main(String[] args) throws Exception {
        String jar = args[0], out = args[1];
        StringBuilder sb = new StringBuilder();
        try (ZipFile zf = new ZipFile(jar)) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            List<String> names = new ArrayList<>();
            while (en.hasMoreElements()) { ZipEntry e = en.nextElement(); if (e.getName().endsWith(".class") && !e.getName().startsWith("META-INF/")) names.add(e.getName()); }
            Collections.sort(names);
            for (String n : names) {
                byte[] b = zf.getInputStream(zf.getEntry(n)).readAllBytes();
                ClassReader cr = new ClassReader(b);
                ClassNode cn = new ClassNode();
                cr.accept(cn, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                sb.append("C\t").append(cn.name).append('\t').append(cn.superName == null ? "" : cn.superName).append('\t')
                  .append(String.join(",", cn.interfaces)).append('\t').append(cn.access).append('\n');
                for (FieldNode f : cn.fields) {
                    sb.append("F\t").append(cn.name).append('\t').append(f.name).append('\t').append(f.desc).append('\t').append(f.access).append('\n');
                }
                for (MethodNode m : cn.methods) {
                    sb.append("M\t").append(cn.name).append('\t').append(m.name).append('\t').append(m.desc).append('\t').append(m.access).append('\n');
                }
            }
        }
        Files.writeString(Path.of(out), sb.toString(), StandardCharsets.UTF_8);
        System.out.println("wrote " + out + " (" + sb.length() + " chars)");
    }
}
