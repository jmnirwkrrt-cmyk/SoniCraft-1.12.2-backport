package org.sonicraft.backport;
import java.util.*;
public class Grid {
 public static void main(String[] args){
  for(String row:args){
   String[] a=row.split(",");
   int[] rule={Integer.parseInt(a[1]),Integer.parseInt(a[2]),Integer.parseInt(a[3])};
   Map<String,Integer> hits=new TreeMap<>();
   for(long seed:new long[]{1,-69,173294,42424242})
    for(int x=-96;x<96;x++)for(int z=-96;z<96;z++)if(P34Sites.hit(seed,x,z,rule)){
      String name=P50World.choose(a[0],seed,x,z);
      hits.put(name,hits.getOrDefault(name,0)+1);
    }
   System.out.println(hits);
   if(hits.size()!=Integer.parseInt(a[4])||hits.values().stream().mapToInt(Integer::intValue).sum()!=16384)throw new AssertionError();
  }
 }
}
