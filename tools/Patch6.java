import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;
import java.util.*;
import java.nio.file.*;
import java.util.zip.*;

public class Patch6 {
 static final String ROOT="com/gali/ae2_auto_pattern_upload/", UTIL=ROOT+"util/AEUtil",
   PACK=ROOT+"network/crafting/PacketOpenCraftingAmount", BUF="io/netty/buffer/ByteBuf",
   VER="2.0.0-GTNH_293-Fix6",OLD="2.0.0-GTNH_293-Fix5";
 static MethodNode method(ClassNode c,String name){
  return c.methods.stream().filter(m->m.name.equals(name)&&(m.access&ACC_BRIDGE)==0).findFirst().orElseThrow();
 }
 static MethodInsnNode call(MethodNode m,String name){
  for(var i:m.instructions)if(i instanceof MethodInsnNode t && t.name.equals(name))return t;
  throw new Error(name);
 }
 static VarInsnNode a(int n){return new VarInsnNode(ALOAD,n);}
 static InsnList list(AbstractInsnNode... ins){var l=new InsnList();for(var i:ins)l.add(i);return l;}
 static String extra(String d){return d.replace(")V","J)V");}
 static final Set<String> path=Set.of("openCraftingAmountGui","openWirelessCraftingAmountGui","configureCraftingAmount");
 static void amounts(ClassNode c){
  // Keep public ABI and previous default for non-bookmark callers. Thread a
  // long through both wired and wireless branches, with no global pending state.
  int methods=0,defaults=0,links=0;
  for(MethodNode m:new ArrayList<>(c.methods)){
   if(!path.contains(m.name))continue;
   methods++;
   int slot=Type.getArgumentTypes(m.desc).length;
   if((m.access&ACC_STATIC)==0 || !m.desc.endsWith(")V"))throw new Error();
   if((m.access&ACC_PUBLIC)!=0){
    MethodNode bridge=new MethodNode(m.access,m.name,m.desc,null,null);
    for(int i=0;i<slot;i++)bridge.instructions.add(a(i));
    bridge.instructions.add(new LdcInsnNode(64L));
    bridge.instructions.add(new MethodInsnNode(INVOKESTATIC,UTIL,m.name,extra(m.desc),false));
    bridge.instructions.add(new InsnNode(RETURN));
    c.methods.add(bridge);
   }
   m.desc=extra(m.desc);m.localVariables=null;m.parameters=null;m.signature=null;
   for(var i:m.instructions.toArray()){
    if(i instanceof FrameNode f){
     if(f.type!=F_NEW || f.local.size()<slot)throw new Error(m.name);
     f.local.add(slot,LONG);
    }else if(i instanceof VarInsnNode v && v.var>=slot)v.var+=2;
    else if(i instanceof IincInsnNode inc && inc.var>=slot)inc.var+=2;
    else if(i instanceof MethodInsnNode t && t.owner.equals(UTIL)&&path.contains(t.name)){
     m.instructions.insertBefore(t,new VarInsnNode(LLOAD,slot));t.desc=extra(t.desc);links++;
    }else if(i instanceof LdcInsnNode val && Long.valueOf(64).equals(val.cst) && m.name.equals("configureCraftingAmount")){
     m.instructions.set(i,new VarInsnNode(LLOAD,slot));defaults++;
    }
   }
  }
  if(methods!=4 || defaults!=1 || links!=5)throw new Error("unexpected AE path "+links);
 }
 static boolean change(ClassNode c){
  if(c.name.equals(ROOT+"MyMod")){
   var mod=c.visibleAnnotations.stream().filter(x->x.desc.equals("Lcpw/mods/fml/common/Mod;")).findFirst().orElseThrow();
   if(!Collections.replaceAll(mod.values,OLD,VER))throw new Error();
  }else if(c.name.equals(ROOT+"Tags")){
   for(var f:c.fields)if(f.name.equals("VERSION"))f.value=VER;
  }else if(c.name.equals(ROOT+"CommonProxy")){
   for(var m:c.methods)for(var i:m.instructions)if(i instanceof LdcInsnNode v && v.cst instanceof String s)v.cst=s.replace(OLD,VER);
  }else if(c.name.equals(ROOT+"client/event/KeyInputHandler")){
   var m=method(c,"handleBookmarkPanelClick");var old=call(m,"handleMiddleClick");
   var ins=m.instructions;
   for(int slot:new int[]{6,1,0}){
    var v=(VarInsnNode)old.getPrevious();
    if(v.var!=slot||v.getOpcode()!=ALOAD)throw new Error();
    ins.remove(v);
   }
   ins.insertBefore(old,list(a(6),a(5),new VarInsnNode(ILOAD,2),new VarInsnNode(ILOAD,3)));
   ins.set(old,new MethodInsnNode(INVOKESTATIC,ROOT+"client/event/BookmarkAmount","send",
       "(Lnet/minecraft/item/ItemStack;Lcodechicken/nei/bookmark/BookmarksGridSlot;II)Z",false));
  }else if(c.name.equals(PACK)){
   c.fields.add(new FieldNode(ACC_PUBLIC,"bookmarkCount","J",null,null));
   for(String name:List.of("toBytes","fromBytes")){
    var m=method(c,name);var ins=m.instructions;
    var ret=ins.getLast();while(ret.getOpcode()!=RETURN)ret=ret.getPrevious();
    LabelNode done=new LabelNode();
    var frame=new FrameNode(F_NEW,2,new Object[]{PACK,BUF},0,null);
    if(name.equals("toBytes")){
     ins.insertBefore(ret,list(a(0),new FieldInsnNode(GETFIELD,PACK,"bookmarkCount","J"),new InsnNode(LCONST_0),
      new InsnNode(LCMP),new JumpInsnNode(IFLE,done),a(1),a(0),new FieldInsnNode(GETFIELD,PACK,"bookmarkCount","J"),
      new MethodInsnNode(INVOKEVIRTUAL,BUF,"writeLong","(J)L"+BUF+";",false),new InsnNode(POP),done,frame));
    }else{
     ins.insertBefore(ret,list(a(0),new LdcInsnNode(64L),new FieldInsnNode(PUTFIELD,PACK,"bookmarkCount","J"),
      a(1),new MethodInsnNode(INVOKEVIRTUAL,BUF,"readableBytes","()I",false),new IntInsnNode(BIPUSH,8),
      new JumpInsnNode(IF_ICMPNE,done),a(0),new InsnNode(LCONST_1),a(1),new MethodInsnNode(INVOKEVIRTUAL,BUF,"readLong","()J",false),
      new MethodInsnNode(INVOKESTATIC,"java/lang/Math","max","(JJ)J",false),
      new FieldInsnNode(PUTFIELD,PACK,"bookmarkCount","J"),done,frame));
    }
   }
  }else if(c.name.equals(PACK+"$Handler")){
   var m=method(c,"onMessage");var t=call(m,"openCraftingAmountGui");
   m.instructions.insertBefore(t,list(a(1),new FieldInsnNode(GETFIELD,PACK,"bookmarkCount","J")));
   t.desc=extra(t.desc);
  }else if(c.name.equals(UTIL))amounts(c);
  else return false;
  return true;
 }
 public static void main(String[]args)throws Exception{
  try(ZipFile z=new ZipFile(args[0])){
   for(var ent:Collections.list(z.entries())){
    if(!ent.getName().endsWith(".class"))continue;
    var c=new ClassNode();new ClassReader(z.getInputStream(ent)).accept(c,ClassReader.EXPAND_FRAMES);
    if(!change(c))continue;
    var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);
    var out=Path.of("classes",ent.getName());Files.createDirectories(out.getParent());Files.write(out,w.toByteArray());
   }
  }
 }
}
