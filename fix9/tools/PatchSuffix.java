import java.nio.file.*;
import java.util.zip.ZipFile;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;

public class PatchSuffix {
    static final String ROOT="com/gali/ae2_auto_pattern_upload/client/gui/";
    public static void main(String[] args)throws Exception{
        boolean layout=args[0].endsWith("LayoutExp2-Lens.jar");
        String type=ROOT+(layout?"ProviderLayout":"GuiProviderSelect");
        String method=layout?"<init>":"buildLabel";
        try(ZipFile file=new ZipFile(args[0])){
            ClassReader r=new ClassReader(file.getInputStream(file.getEntry(type+".class")));
            ClassNode c=new ClassNode();
            r.accept(c,0);
            int edits=0, legacy=0;
            for(MethodNode m:c.methods)if(m.name.equals(method)){
                for(AbstractInsnNode i:m.instructions.toArray()) {
                    if(!layout && i instanceof MethodInsnNode prior && prior.owner.equals(ROOT+"ShapeNames") && prior.name.equals("display")){
                        m.instructions.remove(i);
                        legacy++;
                    }
                    if(i instanceof MethodInsnNode call && call.getOpcode()==Opcodes.INVOKESTATIC &&
                       call.owner.equals(ROOT+"LensNames") && call.name.equals(layout?"display":"compact") &&
                       call.desc.equals("(Ljava/lang/String;)Ljava/lang/String;")){
                        call.owner=ROOT+"SuffixLabels";
                        call.name=layout?"display":"compact";
                        edits++;
                    }
                }
            }
            if(edits!=1 || legacy!=(layout?0:1))throw new AssertionError("Unexpected display call count: "+edits);
            ClassWriter w=new ClassWriter(r,0);
            c.accept(w);
            Files.write(Path.of("tools/display.class"),w.toByteArray());
        }
    }
}
