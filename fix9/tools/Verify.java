import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import jdk.internal.org.objectweb.asm.tree.analysis.*;
import java.nio.file.*;
import java.util.zip.*;
import java.util.*;
public class Verify {
 public static void main(String[] args)throws Exception{
  int methods=0,files=0;
  try(ZipFile file=new ZipFile(args[0])){
   for(var entry:Collections.list(file.entries())){
    if(!entry.getName().endsWith(".class"))continue;
    ClassNode node=new ClassNode();
    new ClassReader(file.getInputStream(entry)).accept(node,ClassReader.EXPAND_FRAMES);
    files++;
    for(var method:node.methods){
     if((method.access & (Opcodes.ACC_ABSTRACT|Opcodes.ACC_NATIVE))!=0)continue;
     try {new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name,method);}
     catch(Exception e){System.err.println(node.name+"."+method.name);throw e;}
     methods++;
    }
   }
  }
  System.out.println(files+" classes / "+methods+" methods verified with ASM BasicVerifier");
 }
}
