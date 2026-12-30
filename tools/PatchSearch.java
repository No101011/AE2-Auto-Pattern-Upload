import java.nio.file.*;
import java.util.zip.ZipFile;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;

public final class PatchSearch {
    static final String DIR="com/gali/ae2_auto_pattern_upload/client/gui/";
    static final String GUI=DIR+"GuiProviderSelect", ENTRY=GUI+"$GroupEntry";
    public static void main(String[] args) throws Exception {
        ClassNode c=new ClassNode();
        try(ZipFile z=new ZipFile(args[0])) {
            new ClassReader(z.getInputStream(z.getEntry(GUI+".class"))).accept(c,ClassReader.EXPAND_FRAMES);
        }
        int edits=0,manual=0,labels=0;
        for(MethodNode m:c.methods) {
            if(m.name.equals("buildLabel")) {
                for(AbstractInsnNode i:m.instructions.toArray()) {
                    if(i instanceof FieldInsnNode f && f.owner.equals(ENTRY) && f.name.equals("name")){
                        m.instructions.insert(i,new MethodInsnNode(INVOKESTATIC,DIR+"ShapeNames","display","(Ljava/lang/String;)Ljava/lang/String;",false));
                        labels++;
                    }
                }
            }
            if(m.name.equals("buildGroups")) {
                // Keep the first usable entry in server order. Preserve the zero-slot/card fallback.
                for(AbstractInsnNode i:m.instructions.toArray()) {
                    if(i instanceof JumpInsnNode jump && jump.getOpcode()==IF_ICMPGE &&
                        i.getPrevious() instanceof FieldInsnNode f && f.owner.equals(ENTRY) && f.name.equals("bestSlots")){
                        m.instructions.insertBefore(jump,new InsnNode(POP2));
                        jump.setOpcode(GOTO);
                        manual++;
                    }
                }
            }
            if(!m.name.equals("matchesSearch") || !m.desc.equals("(L"+ENTRY+";Ljava/lang/String;)Z")) continue;
            // Reject conflicting numeric lists before the old text and pinyin fallbacks.
            MethodInsnNode normalize=null;
            for(AbstractInsnNode i:m.instructions) {
                if(i instanceof MethodInsnNode call && call.name.equals("normalizeName")) {
                    if(normalize!=null)throw new AssertionError();
                    normalize=call;
                }
            }
            if(normalize==null || !(normalize.getPrevious() instanceof VarInsnNode q) || q.var!=3 || q.getOpcode()!=ALOAD)
                throw new AssertionError("unexpected query local");
            InsnList guard=new InsnList();
            guard.add(new VarInsnNode(ALOAD,3));
            guard.add(new VarInsnNode(ALOAD,1));
            guard.add(new FieldInsnNode(GETFIELD,ENTRY,"name","Ljava/lang/String;"));
            guard.add(new VarInsnNode(ALOAD,1));
            guard.add(new FieldInsnNode(GETFIELD,ENTRY,"searchNames","Ljava/util/Set;"));
            guard.add(new MethodInsnNode(INVOKESTATIC,DIR+"NumberSearch","allows",
                "(Ljava/lang/String;Ljava/lang/String;Ljava/util/Set;)Z",false));
            LabelNode proceed=new LabelNode();
            guard.add(new JumpInsnNode(IFNE,proceed));
            guard.add(new InsnNode(ICONST_0));
            guard.add(new InsnNode(IRETURN));
            guard.add(proceed);
            guard.add(new FrameNode(F_NEW,4,new Object[]{GUI,ENTRY,"java/lang/String","java/lang/String"},0,null));
            m.instructions.insertBefore(q,guard);
            edits++;
        }
        if(edits!=1 || manual!=1 || labels!=1)throw new AssertionError("wrong GUI version");
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);
        c.accept(writer);
        Files.write(Path.of("tools/screen.class"),writer.toByteArray());
    }
}
