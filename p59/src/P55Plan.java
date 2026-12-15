package org.sonicraft.backport;
import net.minecraft.block.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import java.util.*;
import java.io.*;

final class P55Plan {
 static final Map<String,List<String[]>> plans=new HashMap<>();
 static List<String[]> read(String id){
  if(!plans.containsKey(id)){
   List<String[]> rows=new ArrayList<>();
   try(BufferedReader br=new BufferedReader(new InputStreamReader(P55Plan.class.getResourceAsStream("/assets/sonicraft/village/mobian_"+id+".txt")))){
    br.readLine();String line;while((line=br.readLine())!=null)rows.add(line.split(" "));
   }catch(IOException e){throw new IllegalStateException(id,e);}
   plans.put(id,rows);
  }
  return plans.get(id);
 }
 final LinkedHashMap<BlockPos,IBlockState> map=new LinkedHashMap<>();
 void block(int x,int y,int z,Block b){map.put(new BlockPos(x,y,z),b.getDefaultState());}
 void house(String id,int x,int y,int z,Rotation r){
  for(String[] row:read(id)){
   Block b=Block.REGISTRY.getObject(new ResourceLocation(row[3]));
   if(b==null||b==Blocks.AIR)throw new IllegalArgumentException(row[3]);
   BlockPos local=new BlockPos(Integer.parseInt(row[0]),Integer.parseInt(row[1]),Integer.parseInt(row[2]));
   IBlockState state=b.getStateFromMeta(Integer.parseInt(row[4])).withRotation(r);
   if(b==Blocks.ICE)state=Blocks.WATER.getDefaultState();
   map.put(local.rotate(r).add(x,y,z),state);
  }
 }
 void cottage(int x,int z,boolean south,boolean library){
  Block wood=Content.BLOCKS.get("hillpine_planks"),stone=Content.BLOCKS.get("cobbled_chaostone");
  for(int i=-1;i<=9;i++)for(int j=-1;j<=7;j++){
   int u=x+i,v=z+j;
   block(u,5,v,wood);if(i<0||i>8||j<0||j>6)continue;
   block(u,0,v,stone);
   if(i==0||j==0||i==8||j==6){
    for(int h=1;h<=4;h++)block(u,h,v,(i==0||i==8)&&(j==0||j==6)?Content.BLOCKS.get("hillpine_log"):
     h==2&&(i==2||i==6||j==3)?Blocks.GLASS_PANE:h==1?stone:wood);
   }
   if(i>=1&&i<=7&&j>=1&&j<=5)block(u,6,v,wood);
  }
  int door=south?6:0;
  for(int i=4;i<=5;i++){
   map.put(new BlockPos(x+i,1,z+door),Blocks.OAK_DOOR.getStateFromMeta(south?3:1));
   map.put(new BlockPos(x+i,2,z+door),Blocks.OAK_DOOR.getStateFromMeta(i==4?8:9));
  }
  for(int i=1;i<=7;i++){
   int v=z+(south?1:5);
   block(x+i,1,v,library?Blocks.BOOKSHELF:i==1?Blocks.CRAFTING_TABLE:i==2?Blocks.ANVIL:i==4?Blocks.CHEST:Blocks.FURNACE);
   if(library)block(x+i,2,v,Blocks.BOOKSHELF);
  }
  // Side entrance and skylight-free covered interior for village door detection.
  for(int j=3;j<=4;j++){
   map.put(new BlockPos(x+8,1,z+j),Blocks.OAK_DOOR.getStateFromMeta(2));
   map.put(new BlockPos(x+8,2,z+j),Blocks.OAK_DOOR.getStateFromMeta(j==3?8:9));
  }
  block(x+4,4,z+3,Blocks.GLOWSTONE);
  for(int i:new int[]{2,6})block(x+i,1,z+(south?7:-1),Blocks.TORCH);
 }
 void farm(int x,int z){
  for(int i=0;i<9;i++)for(int j=0;j<7;j++){
   if(i==0||j==0||i==8||j==6)block(x+i,0,z+j,Content.BLOCKS.get("hillpine_log"));
   else if(i==4)block(x+i,0,z+j,Blocks.WATER);
   else{
    map.put(new BlockPos(x+i,0,z+j),Blocks.FARMLAND.getStateFromMeta(7));
    block(x+i,1,z+j,i<4?Blocks.WHEAT:Blocks.CARROTS);
   }
  }
 }
 void layout(){
  for(int i=-21;i<=21;i++)for(int j=-21;j<=21;j++)
   if(Math.abs(i)<=2||Math.abs(j)<=2||Math.abs(Math.abs(i)-6)<=1||Math.abs(Math.abs(j)-10)<=1)block(i,0,j,Blocks.GRAVEL);
  house("well",-4,-6,-3,Rotation.NONE);
  house("big_house_1",7,0,-16,Rotation.NONE);
  house("great_hall",7,0,3,Rotation.NONE);
  house("small_house_2",-16,0,-10,Rotation.NONE);
  house("small_house_2",-16,0,3,Rotation.NONE);
  house("small_house_1",-4,0,-20,Rotation.NONE);
  house("small_house_1",3,0,20,Rotation.CLOCKWISE_180);
  cottage(-19,-20,true,true);cottage(-19,14,false,false);
  farm(9,15);farm(-5,4);
  for(int x:new int[]{-6,6})for(int z:new int[]{-12,12}){
   for(int y=1;y<=3;y++)block(x,y,z,Blocks.OAK_FENCE);
   block(x,4,z,Blocks.GLOWSTONE);block(x,5,z,Blocks.TORCH);
  }
 }
 static int surface(World w,BlockPos b){
  if(!P55Town.safe(w,b))return -1;
  ZoneBiome biome=(ZoneBiome)w.getBiome(b);
  Block top=Content.BLOCKS.get(biome.definition.top),fill=Content.BLOCKS.get(biome.definition.filler);
  int y=w.getHeight(b).getY()-1;
  for(int h=y;h>=Math.max(4,y-32);h--){
   BlockPos q=new BlockPos(b.getX(),h,b.getZ());Block a=w.getBlockState(q).getBlock();
   if(a==top||a==fill||a==Blocks.GRASS||a==Blocks.DIRT||a==Blocks.SAND)return h;
   if(!natural(w,q))return -1;
  }return -1;
 }
 static boolean natural(World w,BlockPos b){
  IBlockState s=w.getBlockState(b);Block block=s.getBlock();
  if(s.getMaterial().isLiquid()||block.hasTileEntity(s)||block==Blocks.BEDROCK)return false;
  if(w.isAirBlock(b)||s.getMaterial().isReplaceable()||block.isLeaves(s,w,b)||block instanceof BlockLog)return true;
  if(block.getRegistryName()!=null&&"sonicraft".equals(block.getRegistryName().getNamespace())){
   String id=block.getRegistryName().getPath();
   if(id.endsWith("_log")||id.endsWith("_leaves")||id.contains("_flower")||id.equals("gold_ring")||id.endsWith("_ore"))return true;
  }
  if(block==Blocks.STONE||block==Blocks.DIRT||block==Blocks.GRAVEL||block==Blocks.GRASS||block==Blocks.SAND)return true;
  if(!(w.getBiome(b) instanceof ZoneBiome))return false;
  Content.BiomeDef d=((ZoneBiome)w.getBiome(b)).definition;
  return block==Content.BLOCKS.get(d.top)||block==Content.BLOCKS.get(d.filler)||block==Content.BLOCKS.get("chaostone");
 }
 void compact(){
  for(int i=-13;i<=13;i++)for(int j=-13;j<=13;j++)if(Math.abs(i)<3||Math.abs(j)<3)block(i,0,j,Blocks.GRAVEL);
  house("well",-4,-6,-3,Rotation.NONE);
  house("small_house_1",-12,0,-12,Rotation.NONE);
  house("small_house_2",4,0,-12,Rotation.NONE);
  cottage(-12,5,false,true);farm(4,5);
  for(int x:new int[]{-6,6})for(int y=1;y<=4;y++)block(x,y,0,y==4?Blocks.GLOWSTONE:Blocks.OAK_FENCE);
 }
 static BlockPos place(World w,BlockPos center){
  BlockPos b=attempt(w,center,false);
  if(b!=null)return b;
  for(int i:new int[]{0,-12,12})for(int j:new int[]{0,-12,12}){
   BlockPos c=center.add(i,0,j);if(!w.isAreaLoaded(c,15))continue;
   b=attempt(w,c,true);if(b!=null)return b;
  }return null;
 }
 static BlockPos attempt(World w,BlockPos center,boolean small){
  int radius=small?13:21,step=small?6:10;
  int[] samples=new int[25];int k=0;
  for(int i=-2*step;i<=2*step;i+=step)for(int j=-2*step;j<=2*step;j+=step)samples[k++]=surface(w,center.add(i,0,j));
  Arrays.sort(samples);
  if(samples[0]<10||samples[24]>235||samples[24]-samples[0]>9)return null;
  BlockPos origin=new BlockPos(center.getX(),samples[12],center.getZ());
  if(!w.getEntitiesWithinAABB(net.minecraft.entity.player.EntityPlayer.class,new AxisAlignedBB(origin).grow(25,14,25)).isEmpty())return null;
  P55Plan p=new P55Plan();if(small)p.compact();else p.layout();
  Map<BlockPos,Integer> levels=new LinkedHashMap<>();
  for(int i=-radius;i<=radius+(small?0:1);i++)for(int j=-radius;j<=radius;j++){
   BlockPos b=origin.add(i,0,j);int y=surface(w,b);
   if(Math.abs(y-origin.getY())>6)return null;
   levels.put(b,y);
   for(int h=Math.min(y,origin.getY());h<=Math.max(y,origin.getY()+10);h++)
    if(!natural(w,new BlockPos(b.getX(),h,b.getZ())))return null;
  }
  for(BlockPos b:p.map.keySet())if(b.getY()<0&&!natural(w,origin.add(b)))return null;
  levels.forEach((b,y)->{
   Content.BiomeDef d=((ZoneBiome)w.getBiome(b)).definition;
   for(int h=b.getY()+10;h>b.getY();h--)if(!w.isAirBlock(b.up(h-b.getY())))w.setBlockState(b.up(h-b.getY()),Blocks.AIR.getDefaultState(),2);
   for(int h=y;h<b.getY();h++)w.setBlockState(new BlockPos(b.getX(),h,b.getZ()),Content.BLOCKS.get(d.filler).getDefaultState(),2);
   w.setBlockState(b,Content.BLOCKS.get(d.top).getDefaultState(),2);
  });
  for(int phase=0;phase<3;phase++)for(Map.Entry<BlockPos,IBlockState> e:p.map.entrySet()){
   IBlockState state=e.getValue();Block b=state.getBlock();
   int pass=b==Blocks.TORCH||b==Blocks.CARPET||b==Blocks.BED||b==Blocks.WOODEN_PRESSURE_PLATE||b instanceof BlockCrops?2:b==Blocks.WATER||b instanceof BlockDoor?1:0;
   if(phase==pass)w.setBlockState(origin.add(e.getKey()),state,2);
  }
  int job=0;
  for(int[] xy:new int[][]{{-6,-2},{-6,2},{6,2},{6,-2},{0,-5},{0,5}}){
   BlockPos b=origin.add(xy[0],1,xy[1]);P55Town.Resident r=new P55Town.Resident(w);
   r.setProfession(job++%5);r.setLocationAndAngles(b.getX()+.5,b.getY(),b.getZ()+.5,0,0);
   if(r.isNotColliding()){r.finalizeMobSpawn(w.getDifficultyForLocation(b),null,false);w.spawnEntity(r);}
  }
  return origin;
 }
}
