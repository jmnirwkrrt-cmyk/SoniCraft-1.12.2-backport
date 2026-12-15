import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public class UniqueMembers {
 public static void main(String[] args)throws Exception{
  int n=0,methods=0;
  try(ZipFile jar=new ZipFile(args[0])){
   for(ZipEntry e:Collections.list(jar.entries())){
    if(!e.getName().endsWith(".class"))continue;
    ClassNode c=new ClassNode();
    new ClassReader(jar.getInputStream(e)).accept(c,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
    Set<String> names=new HashSet<>();
    for(FieldNode f:c.fields)if(!names.add(f.name+" "+f.desc))throw new ClassFormatError(c.name+" duplicate field "+f.name+f.desc);
    names.clear();
    for(MethodNode m:c.methods){
     if(!names.add(m.name+m.desc))throw new ClassFormatError(c.name+" duplicate method "+m.name+m.desc);
     methods++;
    }
    n++;
   }
  }
  System.out.println("PASS unique fields and methods, "+n+" classes, "+methods+" methods");
 }
}
