package org.sonicraft.backport;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.lang.reflect.*;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P56Siege{
 public static final class Miner extends EggPawn46{
  public Miner(World w){super(w);getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(48);}
  protected void initEntityAI(){
   tasks.addTask(0,new EntityAISwimming(this));tasks.addTask(1,new EntityAIAttackMelee(this,1.14,true));
   tasks.addTask(5,new EntityAIWander(this,.84));
   targetTasks.addTask(1,new EntityAIHurtByTarget(this,false));
   targetTasks.addTask(2,new EntityAINearestAttackableTarget<EntityPlayer>(this,EntityPlayer.class,10,false,false,p->!p.capabilities.disableDamage&&!p.isSpectator()));
  }
  @Override public void onLivingUpdate(){
   super.onLivingUpdate();
   EntityLivingBase target=getAttackTarget();
   if(world.isRemote||ticksExisted%30!=0||target==null||!target.isEntityAlive()||isAIDisabled()||
      !ForgeEventFactory.getMobGriefingEvent(world,this)||getDistanceSq(target)>2304)return;
   if(!collidedHorizontally&&!getNavigator().noPath())return;
   Vec3d from=getPositionEyes(1),dir=target.getPositionEyes(1).subtract(from).normalize();
   if(canEntityBeSeen(target)&&!collidedHorizontally)return;
   for(int h=0;h<2;h++){
    Vec3d start=from.add(0,-h*.85,0);
    RayTraceResult hit=world.rayTraceBlocks(start,start.add(dir.scale(1.85)),false,true,false);
    if(hit==null||hit.typeOfHit!=RayTraceResult.Type.BLOCK)continue;
    BlockPos b=hit.getBlockPos();IBlockState s=world.getBlockState(b);
    float hardness=s.getBlockHardness(world,b);
    if(hardness<0||hardness>4||s.getMaterial().isLiquid()||world.getTileEntity(b)!=null||
       b.getY()<getPosition().getY()||!world.getWorldBorder().contains(b)||!s.getBlock().canEntityDestroy(s,world,b,this)||
       !ForgeEventFactory.onEntityDestroyBlock(this,b,s))continue;
    swingArm(EnumHand.MAIN_HAND);world.destroyBlock(b,true);break;
   }
  }
 }
 static boolean checked;
 static Method tonight,skip;
 static Class<?> config,advanced;
 static net.minecraftforge.common.capabilities.Capability<?> capability;
 static Field ticks;
 static boolean checkedTimer;
 // Only pause HWI's dimension return timer for a player currently defending Mobius.
 @SubscribeEvent public static void stay(TickEvent.PlayerTickEvent ev){
  EntityPlayer p=ev.player;
  if(ev.phase!=TickEvent.Phase.START||!P55Town.mobius(p.world)||p.world.isDaytime()||
      p.world.getDifficulty()==EnumDifficulty.PEACEFUL||!p.world.getGameRules().getBoolean("doMobSpawning"))return;
  try{
   if(!checkedTimer){
    checkedTimer=true;
    capability=(net.minecraftforge.common.capabilities.Capability<?>)Class.forName("com.corosus.inv.Invasion").getField("PLAYER_DATA_INSTANCE").get(null);
    ticks=Class.forName("com.corosus.inv.capabilities.PlayerDataInstance").getField("ticksNotInOverworld");
   }
   if(capability==null||ticks==null||!active(p))return;
   Object instance=p.getCapability(capability,null);
   if(instance!=null&&config.getField("forcePlayersToOverworldDuringInvasion").getBoolean(null))ticks.setInt(instance,-2);
  }catch(ReflectiveOperationException|LinkageError ex){ticks=null;}
 }
 static String played;
 static boolean active(EntityPlayer p){
  try{
   if(!checked){
    checked=true;
    Class<?> c=Class.forName("com.corosus.inv.InvasionManager");
    config=Class.forName("com.corosus.inv.config.ConfigInvasion");
    advanced=Class.forName("com.corosus.inv.config.ConfigAdvancedOptions");
    skip=c.getMethod("isPlayerSkippingInvasion",EntityPlayer.class);
    tonight=c.getMethod("isInvasionTonight",World.class);
   }
   if(tonight==null||!(Boolean)tonight.invoke(null,p.world)||(Boolean)skip.invoke(null,p))return false;
   String names=(String)advanced.getField("blackListPlayers").get(null);
   boolean listed=false;
   for(String n:names.split(","))if(p.getName().equalsIgnoreCase(n.trim()))listed=true;
   if(listed!=advanced.getField("useBlacklistAsWhitelist").getBoolean(null))return false;
   if(config.getField("invasionCountingPerPlayer").getBoolean(null)){
    if(played==null)played=(String)Class.forName("CoroUtil.difficulty.DynamicDifficulty").getField("dataPlayerServerTicks").get(null);
    if(p.getEntityData().getLong(played)/24000+1<config.getField("firstInvasionNight").getInt(null))return false;
   }
   return true;
  }catch(ReflectiveOperationException|LinkageError ex){tonight=null;return false;}
 }
 @SubscribeEvent public static void tick(TickEvent.WorldTickEvent ev){
  World w=ev.world;
  if(ev.phase!=TickEvent.Phase.END||!P55Town.mobius(w)||w.getTotalWorldTime()%600!=0||w.isDaytime()||
      w.getDifficulty()==EnumDifficulty.PEACEFUL||!w.getGameRules().getBoolean("doMobSpawning"))return;
  for(EntityPlayer p:w.playerEntities){
   if(p.isSpectator()||p.capabilities.disableDamage||!p.isEntityAlive()||!active(p))continue;
   int remaining=Math.min(4,12-w.getEntitiesWithinAABB(EggPawn46.class,p.getEntityBoundingBox().grow(80)).size());
   for(int attempt=0;attempt<24&&remaining>0;attempt++){
    double a=w.rand.nextDouble()*Math.PI*2,r=23+w.rand.nextInt(14);
    BlockPos b=p.getPosition().add(Math.sin(a)*r,0,Math.cos(a)*r);if(!w.isBlockLoaded(b))continue;
    b=w.getHeight(b);
    if(!P56World.free(w,b)||!w.getWorldBorder().contains(b)||Math.abs(b.getY()-p.posY)>12||w.getClosestPlayer(b.getX(),b.getY(),b.getZ(),16,false)!=null)continue;
    EggPawn46 m=remaining%4==0?new Miner(w):new EggPawn46(w);
    m.setLocationAndAngles(b.getX()+.5,b.getY(),b.getZ()+.5,0,0);
    if(!m.isNotColliding()||ForgeEventFactory.canEntitySpawn(m,w,(float)m.posX,(float)m.posY,(float)m.posZ,false)==net.minecraftforge.fml.common.eventhandler.Event.Result.DENY)continue;
    m.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(48);m.setAttackTarget(p);
    if(w.spawnEntity(m))remaining--;
   }
  }
 }
}
