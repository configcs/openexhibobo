import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;

public class Patcher {
    public static void main(String[] args) throws Exception {
        byte[] in = Files.readAllBytes(Paths.get(args[0]));
        ClassReader cr = new ClassReader(in);
        ClassNode cn = new ClassNode();
        cr.accept(cn, 0);
        boolean patched = false;
        for (MethodNode m : cn.methods) {
            if (m.name.equals("S") && m.desc.equals("(Ljava/lang/String;Ljava/lang/String;)LGD;")) {
                m.instructions.clear();
                m.tryCatchBlocks.clear();
                m.localVariables = null;
                m.visibleLocalVariableAnnotations = null;
                m.invisibleLocalVariableAnnotations = null;
                m.visibleTypeAnnotations = null;
                m.invisibleTypeAnnotations = null;
                m.parameters = null;
                m.annotationDefault = null;
                m.visibleAnnotations = null;
                m.invisibleAnnotations = null;
                m.exceptions.clear();
                LabelNode l0 = new LabelNode();
                LabelNode l1 = new LabelNode();
                InsnList il = m.instructions;
                il.add(l0);
                il.add(new TypeInsnNode(Opcodes.NEW, "GD"));
                il.add(new InsnNode(Opcodes.DUP));
                il.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, "GD", "<init>", "()V", false));
                il.add(new InsnNode(Opcodes.DUP));
                il.add(new InsnNode(Opcodes.ICONST_1));
                il.add(new FieldInsnNode(Opcodes.PUTFIELD, "GD", "X", "Z"));
                il.add(new InsnNode(Opcodes.DUP));
                il.add(new LdcInsnNode(Integer.valueOf(1337)));
                il.add(new FieldInsnNode(Opcodes.PUTFIELD, "GD", "j", "I"));
                il.add(l1);
                il.add(new InsnNode(Opcodes.ARETURN));
                m.maxStack = 4;
                m.maxLocals = 3;
                patched = true;
            }
        }
        if (!patched) throw new IllegalStateException("method S not found");
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cn.accept(cw);
        Files.write(Paths.get(args[1]), cw.toByteArray());
        System.out.println("patched " + args[1] + " bytes=" + cw.toByteArray().length);
    }
}