import java.lang.reflect.Method;
public class MonitorLoad{
 public static void main(String[] args)throws Exception{
  Class<?> c=Class.forName("org.sonicraft.backport.CharacterMonitor43",false,MonitorLoad.class.getClassLoader());
  Method[] all=c.getDeclaredMethods();
  for(String name:new String[]{"func_149662_c","func_149686_d","func_180664_k","func_180634_a","items"}){
   int n=0;
   for(Method m:all)if(m.getName().equals(name)){
    if(m.isBridge()||m.isSynthetic())throw new AssertionError(m);
    n++;
   }
   if(n!=1)throw new AssertionError(name+" count "+n);
  }
  System.out.println("PASS JVM loaded CharacterMonitor43 and resolved "+all.length+" declared methods including registry, geometry, layer and collision");
 }
}
