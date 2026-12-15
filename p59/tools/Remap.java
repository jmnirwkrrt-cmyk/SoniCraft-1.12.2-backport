import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import java.nio.file.*;
import java.io.*;
import java.util.*;
public class Remap extends Remapper{
 Map<String,String> mapping=new HashMap<>();
 Map<String,List<String>> hierarchy=new HashMap<>();
 String lookup(String o,String key){
  if(o==null||o.startsWith("java/"))return null;
  String r=mapping.get(o+"/"+key);if(r!=null)return r;
  if(!hierarchy.containsKey(o)){
   List<String> supers=new ArrayList<>();hierarchy.put(o,supers);
   try{ClassReader c=new ClassReader(o);supers.add(c.getSuperName());supers.addAll(Arrays.asList(c.getInterfaces()));}catch(IOException ignored){}
  }
  for(String p:hierarchy.get(o)){r=lookup(p,key);if(r!=null)return r;}return null;
 }
 String mapRef(String o,String n,String d){
  if(!o.startsWith("org/sonicraft/backport/")&&!o.startsWith("net/minecraft/")&&!o.startsWith("net/minecraftforge/"))return n;
  String v=lookup(o,n+d);if(v==null){if(o.startsWith("net/minecraft/")&&!n.startsWith("<"))System.out.println("keep "+o+"."+n+d);return n;}return v;
 }
 public String mapMethodName(String o,String n,String d){return mapRef(o,n,d);}
 public String mapFieldName(String o,String n,String d){return mapRef(o,n,"");}
 public static void main(String[] args)throws Exception{
  Remap r=new Remap();for(String l:Files.readAllLines(Paths.get("names.tsv"))){String[] t=l.split(" ");r.mapping.put(t[0],t[1]);}
  for(String a:args){
   ClassReader cr=new ClassReader(Files.readAllBytes(Paths.get(a)));ClassWriter w=new ClassWriter(0);
   cr.accept(new ClassRemapper(w,r),0);
   Path dest=Paths.get("dist",cr.getClassName()+".class");Files.createDirectories(dest.getParent());Files.write(dest,w.toByteArray());
  }
 }
}
