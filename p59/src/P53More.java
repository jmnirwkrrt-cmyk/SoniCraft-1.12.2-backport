package org.sonicraft.backport;
import net.minecraft.world.*;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.projectile.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
@Mod.EventBusSubscriber(modid="sonicraft")
public final class P53More{
 public static abstract class Wild extends LegacyCharacter {
  Wild(World w){super(w);}
  @Override public void setAttackTarget(EntityLivingBase t){}
  @Override public boolean canBreatheUnderwater(){return true;}
  @Override protected boolean canDespawn(){return true;}
 }
 public static abstract class Foe extends LegacyCharacter implements IMob{
  int next;
  Foe(World w){super(w);if(!w.isRemote)targetTasks.addTask(1,new EntityAINearestAttackableTarget<EntityPlayer>(this,EntityPlayer.class,true));}
  @Override protected boolean canDespawn(){return true;}
 }
 public static final class Canister extends Foe{public Canister(World w){super(w);}}
 public static final class Crawlton extends Foe{public Crawlton(World w){super(w);}}
 public static final class IceBomba extends Foe{public IceBomba(World w){super(w);}}
 public static final class IceBombaNoBomb extends Foe{public IceBombaNoBomb(World w){super(w);}}
 public static final class JuggleSaw extends Foe{public JuggleSaw(World w){super(w);}}
 public static final class NewtronBlue extends Foe{public NewtronBlue(World w){super(w);}}
 public static final class NewtronGreen extends Foe{public NewtronGreen(World w){super(w);}}
 public static final class RollerMkIi extends Foe{public RollerMkIi(World w){super(w);}}
 public static final class SplatsClassic extends Foe{public SplatsClassic(World w){super(w);}}
 public static final class Orca extends Wild{public Orca(World w){super(w);}}
 public static final class Froggy extends Wild{public Froggy(World w){super(w);}}
 public static final class IblisBiter extends Foe{public IblisBiter(World w){super(w);}}
 public static final class IblisTaker extends Foe{public IblisTaker(World w){super(w);}}
 public static final class IblisWorm extends Foe{public IblisWorm(World w){super(w);}}
 public static final class MicDrop extends Foe{public MicDrop(World w){super(w);}}
 public static final class Wingtail extends Foe{public Wingtail(World w){super(w);}}
 static String choose(String zone,int n){
  switch(zone){
   case "studiopolis_zone":return "canister";
   case "hill_top_zone":return "crawlton";
   case "press_garden_zone":return n%14<6?"ice_bomba":"juggle_saw";
   case "green_hill_zone":return n%18<7?"newtron_blue":n%18<14?"newtron_green":"splats_classic";
   case "mirage_saloon_zone":return "roller_mk_ii";
   case "seaside_hill_zone":return "orca";
   default:return null;
  }
 }
 @SubscribeEvent public static void spawn(TickEvent.WorldTickEvent ev){
  World w=ev.world;
  if(ev.phase!=TickEvent.Phase.END||w.isRemote||!w.getGameRules().getBoolean("doMobSpawning")||w.getTotalWorldTime()%120!=39)return;
  if(w.provider.getDimension()!=0&&w.provider.getDimension()!=MobiusWorld.dimensionId)return;
  for(EntityPlayer p:w.playerEntities){
   if(!p.isEntityAlive()||p.isSpectator()||w.rand.nextInt(4)!=0)continue;
   double a=w.rand.nextDouble()*2*Math.PI;
   BlockPos b=p.getPosition().add(Math.sin(a)*36,0,Math.cos(a)*36);
   if(!w.isBlockLoaded(b)||!(w.getBiome(b) instanceof ZoneBiome))continue;
   String k=choose(w.getBiome(b).getRegistryName().getPath(),w.rand.nextInt(126));
   if(k==null)continue;
   boolean sea=k.equals("orca");if(!sea&&w.isDaytime()&&w.rand.nextInt(4)!=0)continue;b=w.getHeight(b);
   if(sea){
    b=b.down(3);
    if(w.getBlockState(b).getMaterial()!=net.minecraft.block.material.Material.WATER||
      !w.getBlockState(b.up()).getMaterial().isLiquid()||!w.getEntitiesWithinAABB(Orca.class,new AxisAlignedBB(b).grow(96)).isEmpty())continue;
   }else if(w.getDifficulty()==EnumDifficulty.PEACEFUL||!P50Rad.walkable(w,b)||w.getEntitiesWithinAABB(Foe.class,new AxisAlignedBB(b).grow(72)).size()>=4)continue;
   if(!w.getWorldBorder().contains(b)||w.getClosestPlayer(b.getX(),b.getY(),b.getZ(),24,false)!=null)continue;
   Entity raw=EntityList.createEntityByIDFromName(new ResourceLocation("sonicraft",k),w);
   if(!(raw instanceof LegacyCharacter))continue;
   LegacyCharacter m=(LegacyCharacter)raw;
   m.setLocationAndAngles(b.getX()+.5,b.getY(),b.getZ()+.5,w.rand.nextFloat()*360,0);
   if(w.getCollisionBoxes(m,m.getEntityBoundingBox()).isEmpty()&&net.minecraftforge.event.ForgeEventFactory.canEntitySpawn(m,w,(float)m.posX,(float)m.posY,(float)m.posZ,false)!=Event.Result.DENY)w.spawnEntity(m);
  }
 }
 @SubscribeEvent public static void update(LivingEvent.LivingUpdateEvent ev){
  EntityLivingBase a=ev.getEntityLiving();if(a.world.isRemote)return;
  if(a instanceof Orca&&a.isInWater()){
   if(a.collidedHorizontally||a.ticksExisted%70==0)a.rotationYaw+=90;
   double yaw=Math.toRadians(a.rotationYaw);a.motionX=-.17*Math.sin(yaw);a.motionZ=.17*Math.cos(yaw);
   a.motionY=a.world.getBlockState(a.getPosition().up(2)).getMaterial().isLiquid()?.055:-.025;
   return;
  }
  if(!(a instanceof Foe))return;
  Foe m=(Foe)a;
  if(m.world.getDifficulty()==EnumDifficulty.PEACEFUL){m.setDead();return;}
  EntityLivingBase t=m.getAttackTarget();if(t==null||!t.isEntityAlive()||!m.canEntityBeSeen(t))return;
  double r=m.getDistanceSq(t);Vec3d v=t.getPositionVector().subtract(m.getPositionVector());
  if(m instanceof IblisTaker||m instanceof JuggleSaw||m instanceof IceBomba||m instanceof IceBombaNoBomb){
   m.fallDistance=0;m.motionY=Math.min(.18,Math.max(-.15,(v.y+(r>6?1.8:0))*.15));
  }
  if(m.ticksExisted<m.next||r>400)return;
  m.next=m.ticksExisted+35;
  if(m instanceof RollerMkIi||m instanceof SplatsClassic||m instanceof Crawlton||m instanceof IblisBiter){
   Vec3d vel=v.normalize().scale(.75);m.motionX=vel.x;m.motionZ=vel.z;m.motionY=m instanceof RollerMkIi?.1:.38;
  }else if(r>5&&!(m instanceof IceBombaNoBomb)){
   m.faceEntity(t,180,180);m.swingArm(EnumHand.MAIN_HAND);
   P55Actors.fire(m,t,m instanceof Canister?"canister_film_reel_projectile":m instanceof IblisTaker||m instanceof IblisWorm?"iblis_spikeball_projectile":m instanceof Wingtail?"booster_engine_projectile":m instanceof IceBomba?"ball_hog_bomb_projectile":"badnik_blaster_controller_projectile");
   if(m instanceof IceBomba){
    IceBombaNoBomb next=new IceBombaNoBomb(m.world);next.copyLocationAndAnglesFrom(m);next.setHealth(m.getHealth());next.setAttackTarget(t);
    if(m.world.spawnEntity(next))m.setDead();
   }
  }
 }
}
