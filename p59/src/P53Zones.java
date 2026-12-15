package org.sonicraft.backport;
import net.minecraft.world.World;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import java.util.*;
public final class P53Zones {
 public static void exclude(){Collections.addAll(World48.ISLAND,"neo_green_hill","robotropolis","eggman_land","castle_eggman");}
 public static int group(String id){
  if(id.equals("neo_green_hill"))return 1;
  if(id.equals("robotropolis")||id.equals("eggman_land")||id.equals("castle_eggman"))return 0;
  return Island49.group(id);
 }
 static String encounter(String name){
  switch(name){
   case "sky_sanctuary_p53":return "mecha_sonic";
   case "robotropolisbuilding":return "neo_metal_sonic";
   case "castleeggmanbuilding":return "mephiles";
   case "eggmanlandbuilding":return "eggman_boss";
   case "neogreenhillloop":return "egg_drillster_boss";
   default:return null;
  }
 }
 public static boolean place(World w,BlockPos at,StructurePort.Template t,Rotation rot,boolean foundations){
  boolean sky=t.name.equals("sky_sanctuary_p53");
  String id=encounter(t.name);
  boolean surface=t.name.equals("robotropolisbuilding")||t.name.equals("castleeggmanbuilding")||t.name.equals("eggmanlandbuilding")||t.name.equals("freedomhq");
  if(id==null||!sky&&new Random(CityComplexWorldgen.mix(w.getSeed(),at.getX(),at.getZ())).nextInt(24)!=0)
   return StructurePort.place(w,at,t,rot,foundations||surface);
  int width=StructurePort.rotatedWidth(t,rot),depth=StructurePort.rotatedDepth(t,rot);
  BlockPos center=at.add(width/2,0,depth/2);
  StructurePort.Template probe=new StructurePort.Template(t.name,1,1,1);
  probe.portedBossMarkers.put(id,Collections.singletonList(BlockPos.ORIGIN));
  boolean free=Arenas47.allowed(w,center,probe,Rotation.NONE);
  if(sky&&!free)return false;
  if(!StructurePort.place(w,at,t,rot,foundations||surface))return false;
  if(!free)return true;
  for(int ring=0;ring<=4;ring++)for(int x=-ring;x<=ring;x++)for(int z=-ring;z<=ring;z++){
   if(Math.max(Math.abs(x),Math.abs(z))!=ring||Math.abs(x)>=width/2||Math.abs(z)>=depth/2)continue;
   BlockPos p=center.add(x,sky?4:t.height,z);
   if(!sky)while(p.getY()>at.getY()+1&&w.isAirBlock(p.down()))p=p.down();
   if(!w.getBlockState(p.down()).isTopSolid()||!w.isAirBlock(p)||!w.isAirBlock(p.up()))continue;
   if(BossRoster.spawn(w,id,p)!=null){Arenas47.placed(w,center,probe,Rotation.NONE);return true;}
  }
  return true;
 }
}
