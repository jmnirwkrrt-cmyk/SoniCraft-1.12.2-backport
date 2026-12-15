package org.sonicraft.backport;
import java.util.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.biome.*;
import net.minecraft.world.chunk.*;
import net.minecraft.world.gen.*;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.*;
@Mod.EventBusSubscriber(modid="sonicraft")
public final class P58Null extends WorldProvider {
 static int id;
 static DimensionType type;
 static Biome biome;
 public static void register(){
  id=SonicraftLegacy.config.getInt("nullSpaceId","dimensions",1125,2,9999,"Null Space. Use the same free ID on both sides. Keep it fixed after visiting.");
  SonicraftLegacy.config.save();
  if(DimensionManager.isDimensionRegistered(id))throw new IllegalStateException("SoniCraft: occupied dimension "+id+", set dimensions.nullSpaceId in sonicraft.cfg");
  type=DimensionType.register("SoniCraft Null Space","_sonicraft_null_space",id,P58Null.class,false);
  DimensionManager.registerDimension(id,type);
 }
 public static final class Zone extends Biome {
  public Zone(){super(new BiomeProperties("Null Space").setTemperature(.675f).setRainfall(0).setRainDisabled());
   spawnableMonsterList.clear();spawnableCreatureList.clear();spawnableWaterCreatureList.clear();spawnableCaveCreatureList.clear();}
 }
 @SubscribeEvent public static void add(RegistryEvent.Register<Biome> event){
  biome=new Zone().setRegistryName("sonicraft","null_space");event.getRegistry().register(biome);
 }
 @Override public Biome getBiomeForCoords(BlockPos pos){return biome;}
 @Override public DimensionType getDimensionType(){return type;}
 @Override protected void init(){biomeProvider=new BiomeProviderSingle(biome);hasSkyLight=false;}
 @Override public String getSaveFolder(){return "DIM"+id;}
 @Override public boolean canRespawnHere(){return false;}
 @Override public boolean isSurfaceWorld(){return false;}
 @Override public boolean canDoRainSnowIce(Chunk c){return false;}
 @Override public boolean canDoLightning(Chunk c){return false;}
 @Override protected void generateLightBrightnessTable(){for(int i=0;i<16;i++)lightBrightnessTable[i]=.46f+.54f*i/15f;}
 @Override public float calculateCelestialAngle(long time,float partial){return .5f;}
 @Override @SideOnly(Side.CLIENT) public Vec3d getFogColor(float angle,float partial){return new Vec3d(.0196,.0118,.165);}
 @Override @SideOnly(Side.CLIENT) public float getCloudHeight(){return -100;}
 @Override public IChunkGenerator createChunkGenerator(){return new Generator(world);}
 static final class Generator implements IChunkGenerator {
  final World w;
  Generator(World w){this.w=w;}
  public Chunk generateChunk(int x,int z){
   ChunkPrimer cp=new ChunkPrimer();
   IBlockState stone=Content.BLOCKS.get("null_space_stone").getDefaultState(),grid=Content.BLOCKS.get("null_grid").getDefaultState();
   for(int a=0;a<16;a++)for(int b=0;b<16;b++){
    cp.setBlockState(a,73,b,grid);cp.setBlockState(a,74,b,grid);
    cp.setBlockState(a,P58Grid.FLOOR,b,stone);
   }
   Chunk c=new Chunk(w,cp,x,z);
   Arrays.fill(c.getBiomeArray(),(byte)Biome.getIdForBiome(biome));c.generateSkylightMap();return c;
  }
  public void populate(int x,int z){
   int[] p=P58Grid.site(w.getSeed(),Math.floorDiv(x,32),Math.floorDiv(z,32));
   if((p[0]>>4)!=x||(p[2]>>4)!=z)return;
   BlockPos b=new BlockPos(p[0],p[1]+2,p[2]);
   if(!w.getEntitiesWithinAABB(SoniBoss.Infinite.class,new AxisAlignedBB(b).grow(6)).isEmpty())return;
   SoniBoss.Infinite boss=new SoniBoss.Infinite(w);boss.enablePersistence();
   boss.setLocationAndAngles(b.getX()+.603,b.getY()+.113,b.getZ()+1.142,0,0);
   w.spawnEntity(boss);
  }
  public boolean generateStructures(Chunk c,int x,int z){return false;}
  public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType t,BlockPos b){return Collections.emptyList();}
  public BlockPos getNearestStructurePos(World world,String k,BlockPos b,boolean fresh){
   if(!"infinite_boss".equals(k)&&!"sonicraft:infinite_boss".equals(k))return null;
   int[] p=P58Grid.nearest(world.getSeed(),b.getX(),b.getZ());return new BlockPos(p[0],p[1],p[2]);
  }
  public void recreateStructures(Chunk c,int x,int z){}
  public boolean isInsideStructure(World w,String k,BlockPos b){
   BlockPos p=getNearestStructurePos(w,k,b,false);return p!=null&&p.distanceSq(b)<=9;
  }
 }
}
