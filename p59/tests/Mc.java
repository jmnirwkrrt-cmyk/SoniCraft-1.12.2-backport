import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
public class Mc {
 public static void main(String[]args)throws Exception{
  Remap r=new Remap();for(String l:Files.readAllLines(Paths.get("names.tsv"))){String[] t=l.split(" ");r.mapping.put(t[0],t[1]);}
  ZipFile z=new ZipFile(args[0]);
  try(ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(Paths.get("mcSRG.jar")))){
   for(ZipEntry e:Collections.list(z.entries()))if(e.getName().endsWith(".class")){
    ClassReader cr=new ClassReader(z.getInputStream(e));ClassWriter w=new ClassWriter(0);
    cr.accept(new ClassRemapper(w,r),ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG);
    out.putNextEntry(new ZipEntry(e.getName()));out.write(w.toByteArray());out.closeEntry();
   }
  }
 }
}
