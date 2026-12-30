import java.nio.file.*;
import java.util.zip.ZipFile;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;

public final class PatchUI {
    static final String GUI = "com/gali/ae2_auto_pattern_upload/client/gui/";
    static final String LABEL = GUI + "ProviderLabelButton";
    static final String SCREEN = GUI + "GuiProviderSelect";
    static final String MC = "net/minecraft/client/gui/";
    static final String BUTTON = MC + "GuiButton";
    static final String FONT = "L" + MC + "FontRenderer;";

    static void get(InsnList code, String name, String desc) {
        code.add(new VarInsnNode(ALOAD, 0));
        code.add(new FieldInsnNode(GETFIELD, SCREEN, name, desc));
    }

    public static void main(String[] args) throws Exception {
        ClassNode c = new ClassNode();
        try (ZipFile z = new ZipFile(args[0])) {
            new ClassReader(z.getInputStream(z.getEntry(SCREEN + ".class"))).accept(c, 0);
        }
        int changed = 0, draws = 0;
        for (MethodNode m : c.methods) {
            if (m.name.equals("func_73866_w_") && m.desc.equals("()V")) {
                boolean found = false;
                TypeInsnNode alloc = null;
                for (AbstractInsnNode i : m.instructions.toArray()) {
                    if (i instanceof MethodInsnNode call && call.owner.equals(SCREEN) && call.name.equals("buildLabel")) {
                        found = true;
                    }
                    if (!found) continue;
                    if (i instanceof TypeInsnNode t && t.getOpcode() == NEW && t.desc.equals(BUTTON)) alloc = t;
                    if (i instanceof MethodInsnNode call && call.owner.equals(BUTTON) && call.name.equals("<init>")) {
                        if (alloc == null || !call.desc.equals("(IIIIILjava/lang/String;)V")
                            || !(i.getPrevious() instanceof VarInsnNode v) || v.var != 9) throw new AssertionError();
                        alloc.desc = LABEL;
                        InsnList code = new InsnList();
                        get(code, "field_146289_q", FONT);
                        m.instructions.insertBefore(i, code);
                        call.owner = LABEL;
                        call.desc = "(IIIIILjava/lang/String;" + FONT + ")V";
                        changed++;
                        found = false;
                    }
                }
            }
            if (m.name.equals("func_73863_a") && m.desc.equals("(IIF)V")) {
                for (AbstractInsnNode i : m.instructions.toArray()) {
                    if (!(i instanceof MethodInsnNode call) || !call.owner.equals(MC + "GuiScreen")
                        || !call.name.equals(m.name) || !call.desc.equals(m.desc)) continue;
                    InsnList code = new InsnList();
                    code.add(new VarInsnNode(ALOAD, 0));
                    get(code, "field_146292_n", "Ljava/util/List;");
                    code.add(new VarInsnNode(ILOAD, 1));
                    code.add(new VarInsnNode(ILOAD, 2));
                    get(code, "field_146294_l", "I");
                    code.add(new MethodInsnNode(INVOKESTATIC, LABEL, "tooltip", "(Ljava/util/List;III)Ljava/util/List;", false));
                    code.add(new VarInsnNode(ILOAD, 1));
                    code.add(new VarInsnNode(ILOAD, 2));
                    code.add(new MethodInsnNode(INVOKEVIRTUAL, SCREEN, "func_146283_a", "(Ljava/util/List;II)V", false));
                    m.instructions.insert(i, code);
                    draws++;
                }
            }
        }
        if (changed != 1 || draws != 1) throw new AssertionError("Unexpected provider screen layout");
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        c.accept(writer);
        Files.write(Path.of(args[1]), writer.toByteArray());
    }
}
