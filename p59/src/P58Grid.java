package org.sonicraft.backport;
import java.util.Random;
public final class P58Grid {
 public static final int FLOOR=87;
 public static int[] site(long seed,int rx,int rz){
  Random rand=new Random(seed+341873128712L*rx+132897987541L*rz+205246591L);
  int x=(32*rx+rand.nextInt(10))*16+8,z=(32*rz+rand.nextInt(10))*16+8;return new int[]{x,88+rand.nextInt(3),z};
 }
 public static int[] nearest(long seed,int x,int z){
  int[] best=null;long score=Long.MAX_VALUE;
  for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
   int[] p=site(seed,Math.floorDiv(x,512)+dx,Math.floorDiv(z,512)+dz);
   long a=p[0]-x,b=p[2]-z,d=a*a+b*b;
   if(d<score){score=d;best=p;}
  }
  return best;
 }
}
