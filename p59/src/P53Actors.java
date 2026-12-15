package org.sonicraft.backport;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.monster.IMob;
import net.minecraft.item.*;
import net.minecraft.init.*;
import net.minecraft.potion.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
@Mod.EventBusSubscriber(modid="sonicraft")
public final class P53Actors {
 public static Class<?> resolve(String name)throws ClassNotFoundException{
  switch(name.substring(name.lastIndexOf('$')+1)){
   case "E101Beta":return P53Robots.E101Beta.class;
   case "E102Gamma":return P53Robots.E102Gamma.class;
   case "E103Delta":return P53Robots.E103Delta.class;
   case "E104Epsilon":return P53Robots.E104Epsilon.class;
   case "E105Zeta":return P53Robots.E105Zeta.class;
   case "E108Iota":return P53Robots.E108Iota.class;
   case "E109Kappa":return P53Robots.E109Kappa.class;
   case "E110Lambda":return P53Robots.E110Lambda.class;
   case "E111Mu":return P53Robots.E111Mu.class;
   case "E112Nu":return P53Robots.E112Nu.class;
   case "E113Xi":return P53Robots.E113Xi.class;
   case "E114Omicron":return P53Robots.E114Omicron.class;
   case "E115Pi":return P53Robots.E115Pi.class;
   case "E116Rho":return P53Robots.E116Rho.class;
   case "SWATBot":return P53Robots.SWATBot.class;
   case "Canister":return P53More.Canister.class;
   case "Crawlton":return P53More.Crawlton.class;
   case "IceBomba":return P53More.IceBomba.class;
   case "IceBombaNoBomb":return P53More.IceBombaNoBomb.class;
   case "JuggleSaw":return P53More.JuggleSaw.class;
   case "NewtronBlue":return P53More.NewtronBlue.class;
   case "NewtronGreen":return P53More.NewtronGreen.class;
   case "RollerMkIi":return P53More.RollerMkIi.class;
   case "SplatsClassic":return P53More.SplatsClassic.class;
   case "Orca":return P53More.Orca.class;
   case "Froggy":return P53More.Froggy.class;
   case "IblisBiter":return P53More.IblisBiter.class;
   case "IblisTaker":return P53More.IblisTaker.class;
   case "IblisWorm":return P53More.IblisWorm.class;
   case "MicDrop":return P53More.MicDrop.class;
   case "Wingtail":return P53More.Wingtail.class;
   case "MotobugPet":return P53Guide.MotobugPet.class;
   case "BuzzBomberPet":return P53Guide.BuzzBomberPet.class;
   case "CrabmeatPet":return P53Guide.CrabmeatPet.class;
   case "NewtronPet":return P53Guide.NewtronPet.class;
   case "SplatsPet":return P53Guide.SplatsPet.class;
   case "CaterkillerPet":return P53Guide.CaterkillerPet.class;
   case "Tikal":return P53Guide.Tikal.class;
   case "OmochaoEntity":return P53Guide.OmochaoEntity.class;
   case "MephilesDisguise":return P53Guide.MephilesDisguise.class;
   case "ReplicaShadow":return P53Guide.ReplicaShadow.class;
   case "ReplicaMetalSonic":return P53Guide.ReplicaMetalSonic.class;
   case "ReplicaChaos":return P53Guide.ReplicaChaos.class;
   case "ChaosZero":return P53Guide.ChaosZero.class;
   case "GammaGuard":return P55Town.GammaGuard.class;
   case "HornetVan":return P54Studio.HornetVan.class;
   case "Minion":return Minion.class;
   case "Lanolin":return Lanolin.class;case "Whisper":return Whisper.class;
   case "Tangle":return Tangle.class;case "Sally":return Sally.class;
   case "PossessedAmy":return PossessedAmy.class;case "SonicExe":return SonicExe.class;case "TailsExe":return TailsExe.class;
   default:return Class.forName(name);
  }
 }
 public static final class Minion extends LegacyCharacter implements IMob{public Minion(World w){super(w);if(!w.isRemote)targetTasks.addTask(0,new EntityAINearestAttackableTarget<EntityPlayer>(this,EntityPlayer.class,true));}}
 public static final class Lanolin extends LegacyCharacter{public Lanolin(World w){super(w);}
  protected SoundEvent getAmbientSound(){return SoundEvents.ENTITY_SHEEP_AMBIENT;}
  protected SoundEvent getHurtSound(DamageSource d){return SoundEvents.ENTITY_SHEEP_HURT;}
  protected SoundEvent getDeathSound(){return SoundEvents.ENTITY_SHEEP_DEATH;}
 }
 public static final class Whisper extends LegacyCharacter{public Whisper(World w){super(w);}
  protected SoundEvent getAmbientSound(){return SoundEvents.ENTITY_WOLF_AMBIENT;}
  protected SoundEvent getHurtSound(DamageSource d){return SoundEvents.ENTITY_WOLF_HURT;}
  protected SoundEvent getDeathSound(){return SoundEvents.ENTITY_WOLF_DEATH;}
 }
 public static final class Tangle extends LegacyCharacter{public Tangle(World w){super(w);}
  int hugEnd;
  @Override public double getMountedYOffset(){return height*.46;}
  @Override public void updatePassenger(Entity rider){
   if(!isPassenger(rider))return;
   double a=Math.toRadians(renderYawOffset);
   rider.setPosition(posX-.39*Math.sin(a),posY+getMountedYOffset(),posZ+.39*Math.cos(a));rider.fallDistance=0;
  }
  @Override public void handleStatusUpdate(byte status){
   if(status==97){hugEnd=ticksExisted+35;return;}
   super.handleStatusUpdate(status);
  }
 }
 public static String pose(String original, LegacyCharacter m){
  if(m instanceof Tangle&&((Tangle)m).hugEnd>m.ticksExisted)return "hug";
  return original;
 }
 public static final class Sally extends LegacyCharacter{public Sally(World w){super(w);}}
 public static abstract class Haunted extends LegacyCharacter implements IMob{
  Haunted(World w){super(w);if(!w.isRemote)targetTasks.addTask(0,new EntityAINearestAttackableTarget<EntityPlayer>(this,EntityPlayer.class,true));}
 }
 public static final class PossessedAmy extends Haunted{public PossessedAmy(World w){super(w);}}
 public static final class SonicExe extends Haunted{public SonicExe(World w){super(w);}}
 public static final class TailsExe extends Haunted{public TailsExe(World w){super(w);}}
 static final String CURE="SC53Cure";
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void cure(PlayerInteractEvent.EntityInteract ev){
  if(!(ev.getTarget() instanceof Haunted))return;
  Haunted m=(Haunted)ev.getTarget();ItemStack s=ev.getItemStack();
  if(s.getItem()!=Items.GOLDEN_APPLE||s.getMetadata()!=0||!m.isPotionActive(MobEffects.WEAKNESS)||m.getEntityData().hasKey(CURE))return;
  ev.setCanceled(true);ev.setCancellationResult(EnumActionResult.SUCCESS);
  if(m.world.isRemote)return;
  if(!ev.getEntityPlayer().capabilities.isCreativeMode)s.shrink(1);
  m.removePotionEffect(MobEffects.WEAKNESS);m.enablePersistence();
  int ticks=3600+m.getRNG().nextInt(2401);m.getEntityData().setInteger(CURE,ticks);
  m.addPotionEffect(new PotionEffect(MobEffects.STRENGTH,ticks));m.world.playEvent(1027,m.getPosition(),0);
 }
 @SubscribeEvent public static void heal(LivingEvent.LivingUpdateEvent ev){
  if(!(ev.getEntityLiving() instanceof Haunted))return;
  Haunted m=(Haunted)ev.getEntityLiving();World w=m.world;
  if(w.isRemote||!m.isEntityAlive())return;
  if(!m.getEntityData().hasKey(CURE)){if(w.getDifficulty()==EnumDifficulty.PEACEFUL)m.setDead();return;}
  int time=m.getEntityData().getInteger(CURE)-1;m.getEntityData().setInteger(CURE,time);
  if(time>0)return;
  LegacyCharacter next=m instanceof PossessedAmy?new LegacyCharacter.AmyRose(w):m instanceof SonicExe?new LegacyCharacter.Sonic(w):new LegacyCharacter.Tails(w);
  next.setLocationAndAngles(m.posX,m.posY,m.posZ,m.rotationYaw,m.rotationPitch);
  if(m.hasCustomName())next.setCustomNameTag(m.getCustomNameTag());
  next.enablePersistence();
  if(w.spawnEntity(next)){m.setDead();w.playEvent(1026,next.getPosition(),0);Companions42.particles(next,EnumParticleTypes.HEART);}
  else m.getEntityData().setInteger(CURE,100);
 }
 @SubscribeEvent public static void spawn(TickEvent.WorldTickEvent ev){
  World w=ev.world;
  if(ev.phase!=TickEvent.Phase.END||w.isRemote||w.provider.getDimension()!=0||w.getDifficulty()==EnumDifficulty.PEACEFUL||
    !w.getGameRules().getBoolean("doMobSpawning")||w.getTotalWorldTime()%200!=0)return;
  for(EntityPlayer p:w.playerEntities){
   if(p.isSpectator()||!p.isEntityAlive()||w.rand.nextInt(14)!=0)continue;
   boolean surface=w.rand.nextInt(4)!=0;
   if(surface&&w.isDaytime())continue;
   double a=w.rand.nextDouble()*Math.PI*2;
   BlockPos b=p.getPosition().add(36*Math.sin(a),0,36*Math.cos(a));
   if(!w.isBlockLoaded(b))continue;
   if(surface)b=w.getHeight(b);
   else {b=b.up(5);for(int y=0;y<12&&!w.getBlockState(b.down()).isTopSolid();y++)b=b.down();}
   if(b.getY()<2||!w.getBlockState(b.down()).isTopSolid()||w.getLightFromNeighbors(b)>7||!w.getWorldBorder().contains(b)||
     w.getClosestPlayer(b.getX(),b.getY(),b.getZ(),24,false)!=null||!w.getEntitiesWithinAABB(Haunted.class,new AxisAlignedBB(b).grow(100)).isEmpty())continue;
   int n=w.rand.nextInt(3);Haunted m=n==0?new PossessedAmy(w):n==1?new SonicExe(w):new TailsExe(w);
   m.setLocationAndAngles(b.getX()+.5,b.getY(),b.getZ()+.5,w.rand.nextFloat()*360,0);
   if(m.isNotColliding()&&net.minecraftforge.event.ForgeEventFactory.canEntitySpawn(m,w,(float)m.posX,(float)m.posY,(float)m.posZ,false)!=Event.Result.DENY)w.spawnEntity(m);
  }
 }
}
