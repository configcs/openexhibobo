import java.io.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Restores ACC_ENUM (0x4000) on enum constant fields of enum classes (needed by decompilers). */
public class RestoreEnumFlags {
    public static void main(String[] args) throws Exception {
        String inJar = args[0], outJar = args[1];
        int classes = 0, fieldsFixed = 0;
        try (ZipFile zf = new ZipFile(inJar);
             ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(outJar)))) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (e.isDirectory()) continue;
                byte[] b = zf.getInputStream(e).readAllBytes();
                if (e.getName().endsWith(".class") && !e.getName().startsWith("META-INF/")) {
                    ClassNode cn = new ClassNode();
                    new ClassReader(b).accept(cn, 0);
                    if ((cn.access & Opcodes.ACC_ENUM) != 0) {
                        classes++;
                        String selfDesc = "L" + cn.name + ";";
                        for (FieldNode f : cn.fields) {
                            if (f.desc.equals(selfDesc) && (f.access & Opcodes.ACC_STATIC) != 0 && (f.access & Opcodes.ACC_FINAL) != 0
                                    && (f.access & Opcodes.ACC_ENUM) == 0) {
                                f.access |= Opcodes.ACC_ENUM;
                                fieldsFixed++;
                            }
                        }
                    }
                    ClassWriter cw = new ClassWriter(0);
                    cn.accept(cw);
                    b = cw.toByteArray();
                }
                zos.putNextEntry(new ZipEntry(e.getName()));
                zos.write(b);
                zos.closeEntry();
            }
        }
        System.out.println("Enum classes: " + classes + ", enum constant fields fixed: " + fieldsFixed + " -> " + outJar);
    }
}
