package org.sonicraft.backport;
import net.minecraft.world.*;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.*;
import net.minecraft.entity.projectile.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.event.entity.living.LivingEvent;
@Mod.EventBusSubscriber(modid="sonicraft")
public final class P53Robots{
 public static abstract class Unit extends LegacyCharacter implements IMob{
  int next;
  Unit(World w){super(w);
   if(!w.isRemote){
    targetTasks.addTask(1,new EntityAINearestAttackableTarget<EntityPlayer>(this,EntityPlayer.class,true));
    getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32);
   }
  }
  protected boolean canDespawn(){return true;}
  protected void dropFewItems(boolean hit,int looting){dropItem(Badniks.SCRAP,1+rand.nextInt(2));}
 }
 static final String[] ids={"e_101_beta","e_102_gamma","e_103_delta","e_104_epsilon","e_105_zeta","e_108_iota","e_109_kappa","e_110_lambda","e_111_mu","e_112_nu","e_113_xi","e_114_omicron","e_115_pi","e_116_rho"};
 public static final class E101Beta extends Unit{public E101Beta(World w){super(w);}}
 public static final class E102Gamma extends Unit{public E102Gamma(World w){super(w);}}
 public static final class E103Delta extends Unit{public E103Delta(World w){super(w);}}
 public static final class E104Epsilon extends Unit{public E104Epsilon(World w){super(w);}}
 public static final class E105Zeta extends Unit{public E105Zeta(World w){super(w);}}
 public static final class E108Iota extends Unit{public E108Iota(World w){super(w);}}
 public static final class E109Kappa extends Unit{public E109Kappa(World w){super(w);}}
 public static final class E110Lambda extends Unit{public E110Lambda(World w){super(w);}}
 public static final class E111Mu extends Unit{public E111Mu(World w){super(w);}}
 public static final class E112Nu extends Unit{public E112Nu(World w){super(w);}}
 public static final class E113Xi extends Unit{public E113Xi(World w){super(w);}}
 public static final class E114Omicron extends Unit{public E114Omicron(World w){super(w);}}
 public static final class E115Pi extends Unit{public E115Pi(World w){super(w);}}
 public static final class E116Rho extends Unit{public E116Rho(World w){super(w);}}
 public static final class SWATBot extends Unit{public SWATBot(World w){super(w);}}

 static boolean factory(String id){
  return id.equals("scrap_brain_zone")||id.equals("robotropolis")||id.equals("eggman_land")||id.equals("castle_eggman")||id.equals("launch_base_zone")||id.equals("chemical_plant_zone");
 }
 static String choose(String zone,int roll){
  if(!factory(zone))return null;
  if(zone.equals("scrap_brain_zone")&&roll%3!=0)return "swat_bot";
  return ids[(zone.equals("scrap_brain_zone")?roll/3:roll)%ids.length];
 }
 @SubscribeEvent public static void ai(LivingEvent.LivingUpdateEvent ev){
  if(!(ev.getEntityLiving() instanceof Unit))return;
  Unit m=(Unit)ev.getEntityLiving();
  if(m.world.isRemote)return;
  if(m.world.getDifficulty()==EnumDifficulty.PEACEFUL){m.setDead();return;}
  EntityLivingBase t=m.getAttackTarget();
  if(t==null||!t.isEntityAlive()||m.ticksExisted<m.next||!m.canEntityBeSeen(t)||m.isAIDisabled())return;
  double r=m.getDistanceSq(t);if(r<7||r>576)return;
  Vec3d a=m.getPositionEyes(1),b=t.getPositionEyes(1);
  m.faceEntity(t,180,180);m.swingArm(EnumHand.MAIN_HAND);
  P55Actors.fire(m,t,m instanceof SWATBot?"badnik_blaster_controller_projectile":"omega_bullet_projectile");m.next=m.ticksExisted+35+m.getRNG().nextInt(20);
 }
 @SubscribeEvent public static void spawn(TickEvent.WorldTickEvent ev){
  World w=ev.world;
  if(ev.phase!=TickEvent.Phase.END||w.isRemote||w.getDifficulty()==EnumDifficulty.PEACEFUL||!w.getGameRules().getBoolean("doMobSpawning")||w.getTotalWorldTime()%100!=20)return;
  if(w.isDaytime()&&w.rand.nextInt(4)!=0)return;
  int dim=w.provider.getDimension();
  if(dim!=MobiusWorld.dimensionId&&dim!=Island49.dimensionId&&dim!=0)return;
  for(EntityPlayer p:w.playerEntities){
   if(p.isSpectator()||!p.isEntityAlive()||w.rand.nextInt(3)!=0)continue;
   double a=w.rand.nextDouble()*Math.PI*2,r=28+w.rand.nextInt(24);
   BlockPos b=p.getPosition().add(r*Math.cos(a),0,r*Math.sin(a));
   if(!w.isBlockLoaded(b)||!(w.getBiome(b) instanceof ZoneBiome))continue;
   b=w.getHeight(b);
   String id=choose(w.getBiome(b).getRegistryName().getPath(),w.rand.nextInt(ids.length*3));
   if(id==null||!w.getWorldBorder().contains(b)||!P50Rad.walkable(w,b)||w.getClosestPlayer(b.getX(),b.getY(),b.getZ(),24,false)!=null||
    w.getEntitiesWithinAABB(Unit.class,new AxisAlignedBB(b).grow(72)).size()>=5)continue;
   Entity raw=EntityList.createEntityByIDFromName(new ResourceLocation("sonicraft",id),w);if(!(raw instanceof Unit))continue;
   Unit m=(Unit)raw;m.setLocationAndAngles(b.getX()+.5,b.getY(),b.getZ()+.5,w.rand.nextFloat()*360,0);
   if(m.isNotColliding()&&net.minecraftforge.event.ForgeEventFactory.canEntitySpawn(m,w,(float)m.posX,(float)m.posY,(float)m.posZ,false)!=Event.Result.DENY)w.spawnEntity(m);
  }
 }
}
