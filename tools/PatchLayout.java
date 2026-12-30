import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;

public final class PatchLayout {
    static final String ROOT="com/gali/ae2_auto_pattern_upload/client/gui/";
    static final String GUI=ROOT+"GuiProviderSelect", LAYOUT=ROOT+"ProviderLayout", DESC="L"+LAYOUT+";";
    static final String MC="net/minecraft/client/gui/", FONT="L"+MC+"FontRenderer;";
    static final String INIT="(L"+GUI+";"+FONT+"Ljava/util/List;II)V";
    static VarInsnNode self(){return new VarInsnNode(ALOAD,0);}
    static VarInsnNode integer(int i){return new VarInsnNode(ILOAD,i);}
    static FieldInsnNode get(String field,String descriptor){return new FieldInsnNode(GETFIELD,GUI,field,descriptor);}
    static InsnList code(AbstractInsnNode... nodes) {
        InsnList list=new InsnList();
        for(AbstractInsnNode n:nodes) list.add(n);
        return list;
    }
    static MethodInsnNode call(String name,String desc){return new MethodInsnNode(INVOKEVIRTUAL,LAYOUT,name,desc,false);}
    static AbstractInsnNode single(MethodNode m,java.util.function.Predicate<AbstractInsnNode> predicate){
        AbstractInsnNode found=null;
        for(AbstractInsnNode i:m.instructions) if(predicate.test(i)){
            if(found!=null) throw new AssertionError("multiple matches "+m.name);
            found=i;
        }
        if(found==null) throw new AssertionError("missing match "+m.name);
        return found;
    }
    static void replace(MethodNode m,AbstractInsnNode start,AbstractInsnNode stop,InsnList code){
        m.instructions.insertBefore(start,code);
        while(start!=stop){
            AbstractInsnNode next=start.getNext();
            m.instructions.remove(start);
            start=next;
        }
        m.localVariables=null;
        m.visibleLocalVariableAnnotations=null;
        m.invisibleLocalVariableAnnotations=null;
    }
    static void whole(MethodNode m,InsnList code) {
        m.tryCatchBlocks.clear();
        replace(m,m.instructions.getFirst(),null,code);
    }
    public static void main(String[] args) throws Exception {
        ClassNode c=new ClassNode();
        try(ZipFile zip=new ZipFile(args[0])) {
            new ClassReader(zip.getInputStream(zip.getEntry(GUI+".class"))).accept(c,ClassReader.EXPAND_FRAMES);
        }
        Set<String> fields=new HashSet<>(List.of("page","filtered","query","searchBox","mappingField"));
        for(FieldNode f:c.fields) if(fields.remove(f.name)) f.access&=~ACC_PRIVATE;
        if(!fields.isEmpty())throw new AssertionError(fields);
        c.fields.add(new FieldNode(ACC_PRIVATE,"providerLayout",DESC,null,null));
        int changed=0;
        for(MethodNode m:c.methods) {
            switch(m.name) {
            case "func_73866_w_":
                whole(m,code(self(),new TypeInsnNode(NEW,LAYOUT),new InsnNode(DUP),self(),
                    self(),get("field_146289_q",FONT),self(),get("field_146292_n","Ljava/util/List;"),
                    self(),get("field_146294_l","I"),self(),get("field_146295_m","I"),
                    new MethodInsnNode(INVOKESPECIAL,LAYOUT,"<init>",INIT,false),
                    new FieldInsnNode(PUTFIELD,GUI,"providerLayout",DESC),new InsnNode(RETURN)));
                break;
            case "func_73863_a":
                whole(m,code(self(),new MethodInsnNode(INVOKEVIRTUAL,GUI,"func_146276_q_","()V",false),
                    self(),get("providerLayout",DESC),call("draw","()V"),
                    self(),integer(1),integer(2),new VarInsnNode(FLOAD,3),
                    new MethodInsnNode(INVOKESPECIAL,MC+"GuiScreen",m.name,m.desc,false),new InsnNode(RETURN)));
                break;
            case "func_146284_a": {
                AbstractInsnNode page=single(m,i->i instanceof FieldInsnNode f && f.name.equals("page"));
                if(page.getNext().getNext().getOpcode()!=IMUL) throw new AssertionError();
                replace(m,page,page.getNext().getNext().getNext(),code(get("providerLayout",DESC),call("first","()I")));
                break;
            }
            case "func_73864_a": {
                AbstractInsnNode load=single(m,i->i instanceof FieldInsnNode f && f.name.equals("page") && f.getOpcode()==GETFIELD);
                AbstractInsnNode start=load;
                for(int op:new int[]{ALOAD,IF_ICMPNE,ICONST_1,ILOAD}){
                    do {start=start.getPrevious();} while(start.getOpcode()<0);
                    if(start.getOpcode()!=op)throw new AssertionError("unexpected guard opcode "+start.getOpcode());
                }
                if(!(start instanceof VarInsnNode v) || v.var!=3)
                    throw new AssertionError("right click guard");
                replace(m,start,null,code(self(),self(),get("providerLayout",DESC),integer(1),integer(2),integer(3),
                    call("pinAt","(III)I"),new MethodInsnNode(INVOKESPECIAL,GUI,"togglePin","(I)V",false),new InsnNode(RETURN)));
                break;
            }
            case "changePage": {
                AbstractInsnNode store=single(m,i->i instanceof VarInsnNode v && v.getOpcode()==ISTORE && v.var==2);
                replace(m,m.instructions.getFirst(),store,code(self(),get("providerLayout",DESC),call("count","()I")));
                break;
            }
            case "updateData": {
                AbstractInsnNode filter=single(m,i->i instanceof MethodInsnNode n && n.name.equals("applyFilter"));
                // The layout clamps the page after measuring all entries.
                replace(m,filter.getNext(),null,code(self(),new InsnNode(ICONST_1),
                    new FieldInsnNode(PUTFIELD,GUI,"needsRefresh","Z"),new InsnNode(RETURN)));
                break;
            }
            case "matchesSearch": {
                MethodInsnNode search=(MethodInsnNode)single(m,i->i instanceof MethodInsnNode n && n.owner.equals(ROOT+"ProviderSuffixCN") && n.name.equals("search"));
                search.owner=ROOT+"ProviderFormat";
                break;
            }
            default:continue;
            }
            changed++;
        }
        if(changed!=7) throw new AssertionError(changed);
        ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);
        c.accept(out);
        Files.write(Path.of("classes",GUI+".class"),out.toByteArray());
    }
}
