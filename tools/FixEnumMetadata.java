import java.io.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Adds synthetic ACC_ENUM field flags + MethodParameters names to enum constructors for decompilers. */
public class FixEnumMetadata {
    public static void main(String[] args) throws Exception {
        String inJar = args[0], outJar = args[1];
        int classes = 0, fieldsFixed = 0, ctors = 0;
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
                            if (f.desc.equals(selfDesc) && (f.access & Opcodes.ACC_STATIC) != 0 && (f.access & Opcodes.ACC_FINAL) != 0) {
                                if ((f.access & Opcodes.ACC_ENUM) == 0) { f.access |= Opcodes.ACC_ENUM; fieldsFixed++; }
                            }
                        }
                        for (MethodNode m : cn.methods) {
                            if (m.name.equals("<init>")) {
                                Type[] at = Type.getArgumentTypes(m.desc);
                                if (at.length >= 2 && at[0].getDescriptor().equals("Ljava/lang/String;") && at[1].getDescriptor().equals("I")) {
                                    m.parameters = new ArrayList<>();
                                    m.parameters.add(new ParameterNode("name", Opcodes.ACC_SYNTHETIC));
                                    m.parameters.add(new ParameterNode("ordinal", Opcodes.ACC_SYNTHETIC));
                                    for (int i = 2; i < at.length; i++) m.parameters.add(new ParameterNode("arg" + i, 0));
                                    ctors++;
                                }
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
        System.out.println("Enum classes: " + classes + ", fields fixed: " + fieldsFixed + ", ctors: " + ctors + " -> " + outJar);
    }
}
