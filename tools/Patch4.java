import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;
import java.util.*;
import java.nio.file.*;
import java.util.zip.*;
public class Patch4 {
 static final String ROOT="com/gali/ae2_auto_pattern_upload/", UTIL=ROOT+"util/", R=UTIL+"Routing293", U=UTIL+"UploadUtil", L=U+"$LastUploadedPattern",
 P=ROOT+"network/provider/PacketOpenProviderGui", S="Lappeng/api/storage/data/IAEStack;", BUF="Lio/netty/buffer/ByteBuf;",
 G="Lappeng/api/networking/IGrid;", E="Lnet/minecraft/entity/player/EntityPlayer;", PER="appeng/api/config/SecurityPermissions", B="L"+PER+";",
 D="Lnet/minecraftforge/common/util/ForgeDirection;", PROVIDER="Lappeng/api/networking/crafting/ICraftingProvider;", STR="Ljava/lang/String;";
 static final Map<String,String> perms=Map.of("UploadPatternPacket","INJECT","AutoUploadPatternPacket","INJECT","RequestProvidersListPacket","BUILD","RecallLastUploadedPatternPacket","EXTRACT","InstallCapacityCardPacket","EXTRACT");
 static VarInsnNode a(int i){return new VarInsnNode(ALOAD,i);}
 static InsnList list(AbstractInsnNode... nodes){InsnList l=new InsnList(); for(var n:nodes)l.add(n);return l;}
 static MethodInsnNode call(String n,String d){return new MethodInsnNode(INVOKESTATIC,R,n,d,false);}
 static FieldInsnNode perm(String n){return new FieldInsnNode(GETSTATIC,PER,n,B);}
 static boolean named(AbstractInsnNode n,String k){return n instanceof MethodInsnNode m && m.name.equals(k);}
 static MethodNode get(ClassNode c,String name){return c.methods.stream().filter(m->m.name.equals(name)&&(m.access&ACC_BRIDGE)==0).findFirst().orElseThrow();}
 static AbstractInsnNode find(MethodNode m,String name){for(var i:m.instructions)if(named(i,name))return i;throw new Error(name);}
 static String convert(String d){return d.replace("(J","("+STR).replace(")J",")"+STR);}
 static boolean change(ClassNode c) {
  String n=c.name,k=n.substring(n.lastIndexOf('/')+1).replace("$Handler","");
  if(n.equals(P)){
   c.fields.add(new FieldNode(ACC_PUBLIC,"target293",S,null,null));
   for(String type:List.of("fromBytes","toBytes")){
    MethodNode m=get(c,type);InsnList ins=m.instructions;AbstractInsnNode ret=ins.getLast();
    while(ret.getOpcode()!=RETURN)ret=ret.getPrevious();
    if(type.equals("fromBytes")){
     LabelNode done=new LabelNode();
     ins.insertBefore(ret,list(a(1),new MethodInsnNode(INVOKEVIRTUAL,"io/netty/buffer/ByteBuf","readableBytes","()I",false),
      new JumpInsnNode(IFEQ,done),a(0),a(1),new MethodInsnNode(INVOKESTATIC,"appeng/util/Platform","readStackByte","("+BUF+")"+S,false),
      new FieldInsnNode(PUTFIELD,P,"target293",S),done,new FrameNode(F_SAME,0,null,0,null)));
    }else{
     LabelNode done=new LabelNode();
     ins.insertBefore(ret,list(a(0),new FieldInsnNode(GETFIELD,P,"target293",S),new JumpInsnNode(IFNULL,done),
       a(0),new FieldInsnNode(GETFIELD,P,"target293",S),a(1),new MethodInsnNode(INVOKESTATIC,"appeng/util/Platform","writeStackByte","("+S+BUF+")V",false),
       done,new FrameNode(F_SAME,0,null,0,null)));
    }
   }
  }else if(n.endsWith("/GuiCraftingCPUMixin")){
   FieldNode fld=new FieldNode(ACC_PRIVATE,"hoveredStack",S,null,null);
   var ann=fld.visitAnnotation("Lorg/spongepowered/asm/mixin/Shadow;",true);ann.visit("remap",false);ann.visitEnd();c.fields.add(fld);
   MethodNode m=get(c,"onMouseClicked");
   m.instructions.insertBefore(find(m,"sendToServer"),list(new InsnNode(DUP),a(0),new FieldInsnNode(GETFIELD,n,"hoveredStack",S),new FieldInsnNode(PUTFIELD,P,"target293",S)));
  }else if(n.equals(P+"$Handler")){
   MethodNode m=get(c,"onMessage");InsnList ins=m.instructions;
   var start=find(m,"func_147438_o").getNext();
   while(start.getOpcode()!=ASTORE)start=start.getNext();
   var send=(MethodInsnNode)find(m,"sendTeleportMessage");
   while(ins.getLast()!=start)ins.remove(ins.getLast());
   m.localVariables=null;m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
   LabelNode done=new LabelNode();
   ins.add(list(a(3),a(9),a(8),a(1),new FieldInsnNode(GETFIELD,P,"target293",S),new VarInsnNode(ILOAD,5),new VarInsnNode(ILOAD,6),new VarInsnNode(ILOAD,7),
    call("open","(Lnet/minecraft/entity/player/EntityPlayerMP;Lnet/minecraft/tileentity/TileEntity;"+D+S+"III)Z"),
    new JumpInsnNode(IFEQ,done),a(0),a(3),new VarInsnNode(ILOAD,5),new VarInsnNode(ILOAD,6),new VarInsnNode(ILOAD,7),
    new MethodInsnNode(INVOKESPECIAL,n,send.name,send.desc,false),done,new FrameNode(F_APPEND,1,new Object[]{"net/minecraft/tileentity/TileEntity"},0,null),new InsnNode(ACONST_NULL),new InsnNode(ARETURN)));
  }else if(n.equals(L)){
   for(var f:c.fields)if(f.name.equals("providerId"))f.desc=STR;
   for(var m:c.methods){
    m.desc=convert(m.desc);m.localVariables=null;
    for(var i:m.instructions.toArray()){
     if(i instanceof FieldInsnNode v && v.name.equals("providerId"))v.desc=STR;
     if(i instanceof MethodInsnNode t && t.owner.equals(L))t.desc=convert(t.desc);
     if(i instanceof VarInsnNode v){if(v.getOpcode()==LLOAD)v.setOpcode(ALOAD);if(v.var>=3)v.var--;}
     if(i.getOpcode()==LRETURN)m.instructions.set(i,new InsnNode(ARETURN));
    }
   }
  }else if(n.equals(U)){
   for(String name:List.of("rememberLastUploadedPattern","takeLastUploadedPattern")){
    var m=get(c,name);var ins=m.instructions;
    for(var i:ins.toArray()){
     if(named(i,"identityHashCode")){
      if(i.getNext().getOpcode()!=I2L)throw new Error();
      ins.remove(i.getNext());ins.set(i,call("address","("+PROVIDER+")"+STR));
     }else if(i instanceof MethodInsnNode t && t.owner.equals(L))t.desc=convert(t.desc);
     else if(named(i,"findProviderById"))ins.set(i,call("find","("+G+STR+")"+PROVIDER));
    }
   }
  }else if(n.endsWith("$Handler")&&perms.containsKey(k)){
   var m=get(c,"onMessage");int count=0;
   for(var i:m.instructions.toArray())if(named(i,"getGrid")){
    m.instructions.insert(i,list(a(3),perm(perms.get(k)),call("check","("+G+E+B+")"+G)));count++;
   }
   if(count!=(k.startsWith("Recall")?2:1))throw new Error(k);
   if(k.startsWith("Auto")){
    var auto=get(c,"tryInstallCardAndPlacePattern");LabelNode ok=new LabelNode();
    auto.instructions.insert(list(a(1),a(2),perm("EXTRACT"),call("allowed","("+E+G+B+")Z"),new JumpInsnNode(IFNE,ok),
      new InsnNode(ICONST_0),new InsnNode(IRETURN),ok,new FrameNode(F_SAME,0,null,0,null)));
   }
  }else if(n.endsWith("/PacketScrollTransfer$Handler")){
   var m=get(c,"onMessage");var check=find(m,"hasGridPermission");var old=check.getPrevious();
   if(!(old instanceof FieldInsnNode f && f.name.equals("EXTRACT")))throw new Error();
   m.instructions.insertBefore(old,list(a(1),find(m,"access$100").clone(null),call("scroll","(I)"+B)));m.instructions.remove(old);
   m.instructions.set(check,call("allowed","("+E+G+B+")Z"));
  }else if(n.endsWith("/PacketExtractItem$Handler")){
   var m=get(c,"onMessage");var craft=find(m,"isCraftable");var j=(JumpInsnNode)craft.getNext();
   m.instructions.insert(j,list(a(3),a(4),perm("CRAFT"),call("allowed","("+E+G+B+")Z"),new JumpInsnNode(IFEQ,j.label)));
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
    System.out.println(out.getFileName());
   }
  }
 }
}
