package org.sonicraft.backport;

import java.util.Random;
import net.minecraft.block.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.*;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.*;

/** Gold frame validation is independent of vanilla's obsidian-only portal Size. */
public final class IslandPortal49 extends BlockPortal {
 public static final IslandPortal49 BLOCK=new IslandPortal49();
 public static final Item IGNITER=new Igniter().setRegistryName("sonicraft","angel_island").setUnlocalizedName("sonicraft.angel_island").setCreativeTab(SonicraftLegacy.TAB);
 private IslandPortal49(){setRegistryName("sonicraft","angel_island_portal");setUnlocalizedName("sonicraft.angel_island_portal");setHardness(-1);setLightLevel(1);setTickRandomly(false);}
 static boolean empty(World w,BlockPos p){Block b=w.getBlockState(p).getBlock();return b==Blocks.AIR||b==Blocks.FIRE||b==BLOCK;}
 static final class Frame {
  final BlockPos base;final EnumFacing along;final int width,height;
  Frame(BlockPos b,EnumFacing a,int w,int h){base=b;along=a;width=w;height=h;}
  boolean complete(World w){for(int x=0;x<width;x++)for(int y=0;y<height;y++)if(w.getBlockState(base.offset(along,x).up(y)).getBlock()!=BLOCK)return false;return true;}
  void fill(World w){IBlockState state=BLOCK.getDefaultState().withProperty(AXIS,along.getAxis());for(int x=0;x<width;x++)for(int y=0;y<height;y++)w.setBlockState(base.offset(along,x).up(y),state,2);}
 }
 static Frame frame(World w,BlockPos pos,EnumFacing.Axis axis){
  if(axis==EnumFacing.Axis.Y||!empty(w,pos))return null;
  EnumFacing along=axis==EnumFacing.Axis.X?EnumFacing.EAST:EnumFacing.SOUTH;
  BlockPos base=pos;
  for(int i=0;i<21&&base.getY()>1&&empty(w,base.down());i++)base=base.down();
  for(int i=0;i<21&&empty(w,base.offset(along.getOpposite()));i++)base=base.offset(along.getOpposite());
  int width=0;while(width<22&&empty(w,base.offset(along,width)))width++;
  if(width<2||width>21)return null;
  for(int x=0;x<width;x++)if(w.getBlockState(base.offset(along,x).down()).getBlock()!=Content.BLOCKS.get("super_gold_block"))return null;
  for(int y=0;y<=21;y++){
   boolean roof=true;for(int x=0;x<width;x++)if(w.getBlockState(base.offset(along,x).up(y)).getBlock()!=Content.BLOCKS.get("super_gold_block"))roof=false;
   if(roof)return y>=3?new Frame(base,along,width,y):null;
   if(w.getBlockState(base.offset(along,-1).up(y)).getBlock()!=Content.BLOCKS.get("super_gold_block")||w.getBlockState(base.offset(along,width).up(y)).getBlock()!=Content.BLOCKS.get("super_gold_block"))return null;
   for(int x=0;x<width;x++)if(!empty(w,base.offset(along,x).up(y)))return null;
  }
  return null;
 }
 @Override public boolean trySpawnPortal(World w,BlockPos pos){for(EnumFacing.Axis axis:new EnumFacing.Axis[]{EnumFacing.Axis.X,EnumFacing.Axis.Z}){Frame f=frame(w,pos,axis);if(f!=null){f.fill(w);return true;}}return false;}
 @Override public void neighborChanged(IBlockState state,World w,BlockPos pos,Block block,BlockPos from){Frame f=frame(w,pos,state.getValue(AXIS));if(f==null||!f.complete(w))w.setBlockToAir(pos);}
 @Override public void updateTick(World w,BlockPos p,IBlockState s,Random r){} // No Nether pigmen.
 @Override public void onEntityCollidedWithBlock(World w,BlockPos pos,IBlockState state,Entity entity){
  if(w.isRemote||!(entity instanceof EntityPlayerMP)||entity.isRiding()||entity.isBeingRidden())return;
  if(entity.timeUntilPortal>0){entity.timeUntilPortal=80;return;}
  EntityPlayerMP player=(EntityPlayerMP)entity;
  net.minecraft.nbt.NBTTagCompound persisted=player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
  boolean returning=entity.dimension==Island49.dimensionId;
  if(!returning&&entity.dimension!=0&&entity.dimension!=MobiusWorld.dimensionId)return;
  int target=returning?(persisted.hasKey("Island49ReturnDim")?persisted.getInteger("Island49ReturnDim"):MobiusWorld.dimensionId):Island49.dimensionId;
  if(returning&&target!=0&&target!=MobiusWorld.dimensionId)target=MobiusWorld.dimensionId;
  BlockPos destination=returning&&persisted.hasKey("Island49ReturnPos")?BlockPos.fromLong(persisted.getLong("Island49ReturnPos")):pos;
  WorldServer targetWorld=player.getServer().getWorld(target);
  if(targetWorld==null)return;
  IslandTeleporter49 teleporter=new IslandTeleporter49(targetWorld,destination);
  if(!teleporter.prepare(player)){player.sendStatusMessage(new net.minecraft.util.text.TextComponentTranslation("sonicraft.portal.no_space"),true);player.timeUntilPortal=80;return;}
  if(!returning){persisted.setInteger("Island49ReturnDim",player.dimension);persisted.setLong("Island49ReturnPos",pos.toLong());player.getEntityData().setTag(EntityPlayer.PERSISTED_NBT_TAG,persisted);}
  player.timeUntilPortal=80;
  player.changeDimension(target,teleporter);
 }
 static final class Igniter extends Item {
  Igniter(){setMaxStackSize(1);setMaxDamage(64);}
  @Override public EnumActionResult onItemUse(EntityPlayer p,World w,BlockPos pos,EnumHand hand,EnumFacing face,float x,float y,float z){
   BlockPos inside=pos.offset(face);ItemStack stack=p.getHeldItem(hand);
   if(!p.canPlayerEdit(inside,face,stack))return EnumActionResult.FAIL;
   Frame frame=frame(w,inside,EnumFacing.Axis.X);if(frame==null)frame=frame(w,inside,EnumFacing.Axis.Z);if(frame==null)return EnumActionResult.FAIL;
   if(w.provider.getDimension()!=0&&w.provider.getDimension()!=MobiusWorld.dimensionId&&w.provider.getDimension()!=Island49.dimensionId)return EnumActionResult.FAIL;
   for(int ix=0;ix<frame.width;ix++)for(int iy=0;iy<frame.height;iy++)if(!p.canPlayerEdit(frame.base.offset(frame.along,ix).up(iy),face,stack))return EnumActionResult.FAIL;
   if(!w.isRemote){frame.fill(w);w.playSound(null,inside,SoundEvents.ITEM_FLINTANDSTEEL_USE,SoundCategory.BLOCKS,1,1);stack.damageItem(1,p);}
   return EnumActionResult.SUCCESS;
  }
 }
}
