import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;

public class StripLogs {
    public static void main(String[] args) throws Exception {
        byte[] in = Files.readAllBytes(Paths.get(args[0]));
        ClassReader cr = new ClassReader(in);
        ClassNode cn = new ClassNode();
        cr.accept(cn, 0);
        int patched = 0;
        for (MethodNode m : cn.methods) {
            if ((m.name.equals("E") || m.name.equals("A") || m.name.equals("F") || m.name.equals("e"))
                    && m.desc.equals("(Ljava/lang/String;)V")) {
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
                m.instructions.add(l0);
                m.instructions.add(new InsnNode(Opcodes.RETURN));
                m.instructions.add(l1);
                m.maxStack = 0;
                m.maxLocals = 1;
                patched++;
                System.out.println("stripped " + m.name + m.desc);
            }
        }
        if (patched != 4) throw new IllegalStateException("expected 4 logging methods, got " + patched);
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cn.accept(cw);
        Files.write(Paths.get(args[1]), cw.toByteArray());
        System.out.println("wrote " + args[1] + " bytes=" + cw.toByteArray().length);
    }
}