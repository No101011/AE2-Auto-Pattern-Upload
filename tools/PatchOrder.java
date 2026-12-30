import java.nio.file.*;
import java.util.zip.ZipFile;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;

public final class PatchOrder {
    static final String ROOT="com/gali/ae2_auto_pattern_upload/", UTIL=ROOT+"util/";
    static final String ENTRY=UTIL+"ProviderCatalog$Entry", ROW=UTIL+"FillOrder";
    static final String AUTO="network/upload/AutoUploadPatternPacket$Handler";
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    static void change(ZipFile zip,String path,String target) throws Exception {
        String file=ROOT+path+".class";
        ClassNode c=new ClassNode();
        new ClassReader(zip.getInputStream(zip.getEntry(file))).accept(c,ClassReader.EXPAND_FRAMES);
        int changed=0;
        for(MethodNode m:c.methods) {
            if(!m.name.equals(target) || (m.access&ACC_BRIDGE)!=0)continue;
            if(target.equals("compare")) {
                // Collections.sort is stable. Keep the original identity and raw-name
                // comparisons, then preserve our snapshot order for equal names.
                int count=0;
                for(AbstractInsnNode i:m.instructions.toArray()) {
                    if(i instanceof JumpInsnNode jump && jump.getOpcode()==IFEQ && ++count==2) {
                        m.instructions.set(jump,new InsnNode(POP));
                        // Existing ILOAD 3 / IRETURN returns the raw-name comparison (including zero).
                        AbstractInsnNode ret=jump.label;
                        while(ret.getPrevious().getOpcode()<0)ret=ret.getPrevious();
                        check(ret.getPrevious().getOpcode()==IRETURN);
                        while(ret!=null){AbstractInsnNode next=ret.getNext();m.instructions.remove(ret);ret=next;}
                        m.localVariables=null;
                        changed++;
                        break;
                    }
                }
            } else {
                int collect=0, cast=0, slots=0;
                for(AbstractInsnNode i:m.instructions.toArray()) {
                    if(i instanceof MethodInsnNode call && call.owner.equals(UTIL+"UploadTargets") && call.name.equals("collect")){
                        call.owner=ROW;
                        collect++;
                    } else if(i instanceof TypeInsnNode t && t.getOpcode()==CHECKCAST && t.desc.equals(ENTRY)) {
                        t.desc=ROW;
                        cast++;
                    } else if(i instanceof FieldInsnNode f && f.owner.equals(ENTRY)) {
                        f.owner=ROW;
                        if(f.name.equals("provider") && i.getNext() instanceof MethodInsnNode call
                            && call.owner.equals(UTIL+"ProviderCatalog") && call.name.equals("inspectSlots")){
                            f.name="slots";
                            f.desc="L"+UTIL+"ProviderCatalog$SlotInfo;";
                            m.instructions.remove(call);
                            slots++;
                        }
                    } else if(i instanceof FrameNode frame && frame.local!=null) {
                        java.util.Collections.replaceAll(frame.local,ENTRY,ROW);
                    }
                }
                check(collect==1 && cast==1 && slots==1);
                m.localVariables=null;
                changed++;
            }
        }
        check(changed==1);
        ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);
        Path dest=Path.of("classes",file);
        Files.createDirectories(dest.getParent());Files.write(dest,out.toByteArray());
    }
    public static void main(String[] args)throws Exception{
        try(ZipFile zip=new ZipFile(args[0])){
            change(zip,"network/provider/RequestProvidersListPacket$Handler","onMessage");
            change(zip,"network/InstallCapacityCardPacket$Handler","refreshProvidersList");
            change(zip,AUTO,"findMatchingProvider");
            change(zip,AUTO+"$1","compare");
        }
    }
}
