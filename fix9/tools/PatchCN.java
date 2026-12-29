import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;
import java.util.zip.*;
import java.nio.file.*;
public class PatchCN {
 public static void main(String[] args)throws Exception {
  String dir="com/gali/ae2_auto_pattern_upload/client/gui/",gui=dir+"GuiProviderSelect",helper=dir+"ProviderSuffixCN";
  String str="Ljava/lang/String;";
  ClassNode c=new ClassNode();
  try(ZipFile z=new ZipFile(args[0])){
   new ClassReader(z.getInputStream(z.getEntry(gui+".class"))).accept(c,0);
  }
  int labels=0,search=0;
  for(MethodNode m:c.methods){
   if(m.name.equals("buildLabel")){
    for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f && f.getOpcode()==GETFIELD && f.owner.equals(gui+"$GroupEntry") && f.name.equals("name")){
     m.instructions.insert(i,new MethodInsnNode(INVOKESTATIC,helper,"display","("+str+")"+str,false));labels++;
    }
   }
   if(m.name.equals("matchesSearch")){
    // Keep original English, normalized and phonetic searches, plus a display-only Chinese fallback.
    AbstractInsnNode ret=m.instructions.getLast();
    while(ret.getOpcode()!=IRETURN)ret=ret.getPrevious();
    var zero=ret.getPrevious();
    if(zero.getOpcode()!=ICONST_0)throw new Error("unexpected matchesSearch");
    InsnList l=new InsnList();l.add(new VarInsnNode(ALOAD,1));
    l.add(new FieldInsnNode(GETFIELD,gui+"$GroupEntry","name",str));
    l.add(new VarInsnNode(ALOAD,2));l.add(new MethodInsnNode(INVOKESTATIC,helper,"search","("+str+str+")Z",false));
    m.instructions.insertBefore(zero,l);m.instructions.remove(zero);search++;
   }
  }
  if(labels!=1||search!=1)throw new Error("wrong method count");
  ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
  Files.write(Path.of("classes",gui+".class"),writer.toByteArray());
 }
}
