import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;
import java.util.*;
import java.nio.file.*;
import java.util.zip.*;

public class Patch5 {
 static final String ROOT="com/gali/ae2_auto_pattern_upload/",U=ROOT+"util/UploadUtil",R=ROOT+"util/Routing293";
 static final String VERSION="2.0.0-GTNH_293-Fix5", OLD="2.0.0-GTNH_290-Fix";
 static MethodNode method(ClassNode c,String name){
  return c.methods.stream().filter(m->m.name.equals(name)&&(m.access&ACC_BRIDGE)==0).findFirst().orElseThrow();
 }
 static MethodInsnNode call(MethodNode m,String name){
  for(var i:m.instructions)if(i instanceof MethodInsnNode t && t.name.equals(name))return t;
  throw new Error(name);
 }
 static void hook(ClassNode c,String event){
  MethodNode m=new MethodNode(ACC_PUBLIC,"fix5"+event,"(Lcpw/mods/fml/common/event/"+event+";)V",null,null);
  m.visitAnnotation("Lcpw/mods/fml/common/Mod$EventHandler;",true).visitEnd();
  m.instructions.add(new MethodInsnNode(INVOKESTATIC,U,"clearRecallSession","()V",false));
  m.instructions.add(new InsnNode(RETURN));c.methods.add(m);
 }
 static boolean change(ClassNode c){
  if(c.name.equals(ROOT+"MyMod")){
   var mod=c.visibleAnnotations.stream().filter(x->x.desc.equals("Lcpw/mods/fml/common/Mod;")).findFirst().orElseThrow();
   if(!Collections.replaceAll(mod.values,OLD,VERSION))throw new Error("missing version");
   hook(c,"FMLServerAboutToStartEvent");hook(c,"FMLServerStoppedEvent");
  }else if(c.name.equals(ROOT+"Tags")){
   for(var f:c.fields)if(f.name.equals("VERSION"))f.value=VERSION;
  }else if(c.name.equals(ROOT+"CommonProxy")){
   for(var m:c.methods)for(var i:m.instructions)if(i instanceof LdcInsnNode v && v.cst instanceof String text)v.cst=text.replace(OLD,VERSION);
  }else if(c.name.equals(U)){
   var take=method(c,"takeLastUploadedPattern");var ins=take.instructions;
   var first=call(take,"remove");
   var prev=first.getPrevious();
   while(!(prev instanceof FieldInsnNode))prev=prev.getPrevious();
   if(!((FieldInsnNode)prev).name.equals("LAST_UPLOADED_PATTERNS") || first.getNext().getOpcode()!=POP)throw new Error();
   // Only drop the erase in the provider-not-found branch. Keep the successful erase.
   var end=first.getNext().getNext();
   while(end.getOpcode()<0)end=end.getNext();
   if(end.getOpcode()!=ACONST_NULL)throw new Error();
   for(var i=prev;i!=end;){var next=i.getNext();if(i.getOpcode()>=0)ins.remove(i);i=next;}
   var eq=call(method(c,"removePatternFromProvider"),"isSamePatternIgnoringEncodingMetadata");
   eq.owner=R;eq.name="sameUpload";
   var clear=new MethodNode(ACC_PUBLIC|ACC_STATIC,"clearRecallSession","()V",null,null);
   clear.instructions.add(new FieldInsnNode(GETSTATIC,U,"LAST_UPLOADED_PATTERNS","Ljava/util/Map;"));
   clear.instructions.add(new MethodInsnNode(INVOKEINTERFACE,"java/util/Map","clear","()V",true));
   clear.instructions.add(new InsnNode(RETURN));c.methods.add(clear);
  }else if(c.name.equals(ROOT+"network/provider/PacketOpenProviderGui$Handler")){
   var m=method(c,"onMessage");var ins=m.instructions;
   var open=call(m,"open");open.name="openSelected";open.desc=open.desc.replace(")Z",")Lappeng/api/util/NamedDimensionalCoord;");
   var test=(JumpInsnNode)open.getNext();
   if(test.getOpcode()!=IFEQ)throw new Error();
   ins.insertBefore(test,new VarInsnNode(ASTORE,10));ins.insertBefore(test,new VarInsnNode(ALOAD,10));test.setOpcode(IFNULL);
   var send=call(m,"sendTeleportMessage");
   for(int k=2;k>=0;k--){
    var load=(VarInsnNode)send.getPrevious();
    if(load.getOpcode()!=ILOAD||load.var!=5+k)throw new Error();
    ins.remove(load);
   }
   for(String axis:List.of("x","y","z")){
    ins.insertBefore(send,new VarInsnNode(ALOAD,10));
    ins.insertBefore(send,new FieldInsnNode(GETFIELD,"appeng/api/util/DimensionalCoord",axis,"I"));
   }
  }else return false;
  return true;
 }
 public static void main(String[] args)throws Exception{
  try(ZipFile zip=new ZipFile(args[0])){
   for(var ent:Collections.list(zip.entries())){
    if(!ent.getName().endsWith(".class"))continue;
    var reader=new ClassReader(zip.getInputStream(ent));ClassNode c=new ClassNode();reader.accept(c,0);
    if(!change(c))continue;
    ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);
    c.accept(writer);Path out=Path.of("classes",ent.getName());Files.createDirectories(out.getParent());Files.write(out,writer.toByteArray());
   }
  }
 }
}
