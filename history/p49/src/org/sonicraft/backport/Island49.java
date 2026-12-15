package org.sonicraft.backport;
import net.minecraft.world.*;import net.minecraft.world.gen.*;import net.minecraft.world.chunk.Chunk;import net.minecraft.init.Blocks;import net.minecraft.util.math.BlockPos;import net.minecraftforge.common.DimensionManager;
/** Dedicated nine-zone Angel Island; 1.12 terrain adaptation, separate from Mobius. */
public final class Island49 extends WorldProvider {
 public static int group(String id){switch(id){case "scorched_angel_island_jungle":case "marble_garden_zone":return 1;case "carnival_night_zone":return 2;case "launch_base_zone":case "lava_reef_zone":return 0;default:return -1;}}
 static DimensionType TYPE;static int dimensionId;
 static final String[] ZONES={"angel_island_jungle","scorched_angel_island_jungle","marble_garden_zone","carnival_night_zone","ice_cap_zone","launch_base_zone","mushroom_hill_zone","sandopolis_zone","lava_reef_zone"};
 public static void register(){dimensionId=SonicraftLegacy.config.getInt("angelIslandId","dimensions",1124,2,9999,"Angel Island dimension ID. Choose a free ID before first visit; do not change it for an existing island.");if(DimensionManager.isDimensionRegistered(dimensionId))throw new IllegalStateException("SoniCraft: Angel Island DIM "+dimensionId+" occupied; choose a free dimensions.angelIslandId in sonicraft.cfg.");TYPE=DimensionType.register("SoniCraft Angel Island","_sonicraft_angel_island",dimensionId,Island49.class,false);DimensionManager.registerDimension(dimensionId,TYPE);SonicraftLegacy.config.save();}
 public DimensionType getDimensionType(){return TYPE;}
 protected void init(){hasSkyLight=true;biomeProvider=new MobiusWorld.Provider(world.getSeed(),ZONES,true,RegionalBiomes.biomeZoom,RegionalBiomes.regionZoom);}
 public boolean isSurfaceWorld(){return true;}public boolean canRespawnHere(){return false;}public double getMovementFactor(){return 1;}public String getSaveFolder(){return "DIM"+getDimension();}
 public IChunkGenerator createChunkGenerator(){return new Generator(world);}
 static class Generator extends ChunkGeneratorOverworld {
  Generator(World w){super(w,w.getSeed(),false,"{\"useWaterLakes\":false,\"useLavaLakes\":false,\"useDungeons\":false}");}
  public Chunk generateChunk(int x,int z){Chunk c=super.generateChunk(x,z);BlockPos.MutableBlockPos p=new BlockPos.MutableBlockPos();for(int dx=0;dx<16;dx++)for(int dz=0;dz<16;dz++)for(int y=1;y<256;y++){p.setPos(dx,y,dz);net.minecraft.block.Block b=c.getBlockState(p).getBlock();if(b==Blocks.STONE)c.setBlockState(p,Content.BLOCKS.get("chaostone").getDefaultState());else if(b==Blocks.WATER||b==Blocks.FLOWING_WATER)c.setBlockState(p,Blocks.AIR.getDefaultState());}c.generateSkylightMap();return c;}
 }
}
