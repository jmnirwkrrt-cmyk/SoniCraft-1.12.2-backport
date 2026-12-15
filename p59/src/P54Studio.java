package org.sonicraft.backport;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.*;
import java.util.*;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P54Studio {
 public static int ground(int[] samples,String key){
  if(!key.startsWith("district48_")&&!key.startsWith("studiobuilding"))return P32Sites.median(samples);
  int[] sorted=Arrays.stream(samples).filter(y->y>0).sorted().toArray();
  if(sorted.length<7||sorted[sorted.length-1]-sorted[0]>7)return -1;
  return sorted[1];
 }
 public static final class HornetVan extends LegacyCharacter {
  public HornetVan(World w){super(w);setNoAI(true);enablePersistence();}
  @Override public boolean processInteract(EntityPlayer p,EnumHand hand){
   if(p.isSneaking()||isBeingRidden())return false;
   return world.isRemote||p.startRiding(this);
  }
  // NoAI disables EntityLiving.isServerWorld(), which otherwise prevents travel entirely.
  @Override public boolean canPassengerSteer(){return !world.isRemote;}
  @Override public double getMountedYOffset(){return .63;}
  @Override public void onLivingUpdate(){
   super.onLivingUpdate();
   if(world.isRemote||getPassengers().isEmpty()||!(getPassengers().get(0) instanceof EntityPlayer))return;
   EntityPlayer p=(EntityPlayer)getPassengers().get(0);
   float f=MathHelper.clamp(p.moveForward,-.5f,1f);
   if(!Float.isFinite(f)||!Float.isFinite(p.rotationYaw))return;
   rotationYaw=renderYawOffset=rotationYawHead=p.rotationYaw;
   double yaw=Math.toRadians(rotationYaw);
   motionX=-Math.sin(yaw)*f*.35;motionZ=Math.cos(yaw)*f*.35;
  }
 }
 @SubscribeEvent public static void register(RegistryEvent.Register<EntityEntry> ev){
  ev.getRegistry().register(EntityEntryBuilder.<Popcorn>create().entity(Popcorn.class)
    .id(new ResourceLocation("sonicraft:popcorn"),821).name("sonicraft.popcorn").tracker(48,4,true).build());
 }
 public static final class Popcorn extends Entity {
  public Popcorn(World w){super(w);setSize(.20f,.2f);}
  protected void entityInit(){}
  protected void readEntityFromNBT(NBTTagCompound n){}
  protected void writeEntityToNBT(NBTTagCompound n){}
  @Override public void onUpdate(){
   super.onUpdate();
   if(world.isRemote)return;
   if(onGround||collidedHorizontally||ticksExisted==1||ticksExisted%60==0){
    motionX=(rand.nextDouble()-.5)*.24;motionZ=(rand.nextDouble()-.5)*.24;
    motionY=.55+rand.nextDouble()*.58;velocityChanged=true;
   }
   motionY=Math.max(-.55,motionY-.045);move(MoverType.SELF,motionX,motionY,motionZ);
  }
 }
 static Block door(String part){return Content.BLOCKS.get("workshop_garage_door"+part);}
 @SubscribeEvent public static void garage(PlayerInteractEvent.RightClickBlock ev){
  World w=ev.getWorld();BlockPos hit=ev.getPos();EntityPlayer p=ev.getEntityPlayer();
  Block panel=door(""),symbol=door("_symbol"),handle=door("_handle");
  if(handle==null||panel==null||symbol==null||ev.getHand()!=EnumHand.MAIN_HAND||p.isSpectator())return;
  Block clicked=w.getBlockState(hit).getBlock();
  if(clicked!=panel&&clicked!=symbol&&clicked!=handle)return;
  ev.setCanceled(true);ev.setCancellationResult(EnumActionResult.SUCCESS);
  if(w.isRemote)return;
  for(EnumFacing axis:new EnumFacing[]{EnumFacing.EAST,EnumFacing.SOUTH}){
   for(int dx=-1;dx<=1;dx++)for(int dy=-2;dy<=0;dy++){
    BlockPos bottom=hit.offset(axis,dx).up(dy);
    if(w.getBlockState(bottom).getBlock()!=handle||w.getBlockState(bottom.up()).getBlock()!=symbol)continue;
    if(change(w,p,bottom,axis,true))return;
   }
   if(clicked==handle&&change(w,p,hit.down(2),axis,false))return;
  }
 }
 static boolean change(World w,EntityPlayer p,BlockPos bottom,EnumFacing axis,boolean open){
  Block panel=door(""),symbol=door("_symbol"),handle=door("_handle");
  IBlockState ref=w.getBlockState(open?bottom:bottom.up(2));
  Map<BlockPos,IBlockState> edits=new LinkedHashMap<>();
  for(int x=-1;x<=1;x++)for(int y=0;y<3;y++){
   BlockPos q=bottom.offset(axis,x).up(y);
   Block closed=x==0&&y==0?handle:x==0&&y==1?symbol:panel;
   Block raised=y==2?(x==0?handle:panel):net.minecraft.init.Blocks.AIR;
   if(w.getBlockState(q).getBlock()!=(open?closed:raised)||!w.isBlockModifiable(p,q)||!p.canPlayerEdit(q,EnumFacing.UP,p.getHeldItemMainhand()))return false;
   if(!open&&y<2&&!w.getEntitiesWithinAABB(EntityLivingBase.class,new AxisAlignedBB(q)).isEmpty())return false;
   Block next=open?raised:closed;
   edits.put(q,next==net.minecraft.init.Blocks.AIR?next.getDefaultState():next.getStateFromMeta(handle.getMetaFromState(ref)));
  }
  edits.forEach((q,state)->w.setBlockState(q,state,2));
  w.playSound(null,bottom,open?SoundEvents.BLOCK_IRON_DOOR_OPEN:SoundEvents.BLOCK_IRON_DOOR_CLOSE,SoundCategory.BLOCKS,1,.7f);
  return true;
 }
}
