package org.sonicraft.backport;
import net.minecraft.world.World;
import net.minecraft.entity.*;
import net.minecraft.util.math.*;
import net.minecraft.potion.PotionEffect;
import net.minecraft.init.MobEffects;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.event.entity.living.*;
@Mod.EventBusSubscriber(modid="sonicraft")
public abstract class P53Boss extends SoniBoss{
 static final String[] ids={"egg_drillster_boss","mecha_sonic","super_mecha_sonic","mephiles","neo_metal_sonic","metal_overlord","eggman_boss"};
 static final String[] models={"eggmobile_geckolib","mecha_sonic","super_mecha_sonic","mephiles","neo_metal_sonic","metal_overlord","eggmobile_geckolib"};
 static final double[] hp={100,75,75,300,75,1000,100},armor={0,.8,3,0,.8,24,0},speed={.2,.46,.42,.3,.4,.32,.25};
 public static void add(){
  BossRoster.TYPES.put(ids[0],Drill.class);BossRoster.TYPES.put(ids[1],Mecha.class);BossRoster.TYPES.put(ids[2],Super.class);
  BossRoster.TYPES.put(ids[3],Dark.class);BossRoster.TYPES.put(ids[4],Neo.class);BossRoster.TYPES.put(ids[5],Overlord.class);BossRoster.TYPES.put(ids[6],Doctor.class);
 }
 static boolean known(String s){for(String k:ids)if(s.equals("sonicraft:"+k))return true;return false;}
 public static final class Drill extends P53Boss{public Drill(World w){super(w);}int n(){return 0;}}
 public static final class Mecha extends P53Boss{public Mecha(World w){super(w);}int n(){return 1;}}
 public static final class Super extends P53Boss{public Super(World w){super(w);}int n(){return 2;}}
 public static final class Dark extends P53Boss{public Dark(World w){super(w);}int n(){return 3;}}
 public static final class Neo extends P53Boss{public Neo(World w){super(w);}int n(){return 4;}}
 public static final class Overlord extends P53Boss{public Overlord(World w){super(w);}int n(){return 5;}}
 public static final class Doctor extends P53Boss{public Doctor(World w){super(w);}int n(){return 6;}}
 P53Boss(World w){super(w);}
 abstract int n();
 String bossId(){return ids[n()];}String geoId(){return models[n()];}
 String textureId(){return n()==0?"eggmobile_drillster":n()==6?(lowHealth()?"eggmobile_damaged":"eggmobile"):bossId();}
 double bossHealth(){return hp[n()];}double bossArmor(){return armor[n()];}double bossSpeed(){return speed[n()];}
 float bossWidth(){return n()==5?5:n()==0||n()==6?2:.85f;}
 float bossHeight(){return n()==5?6:n()==0||n()==6?2:1.75f;}
 boolean hovering(){return n()>=2&&n()!=4;}
 double kindHeight(){return n()==5?5:2.6;}
 int attackDelay(){return (lowHealth()?26:43)+(n()==5?10:0);}
 double attackRange(){return n()==5?36:n()<2?12:22;}
 String animationName(){
  if(swingProgress>0&&n()==5)return new String[]{"shoot_claw","shoot_spine","shoot_fire","shoot_crystal"}[(ticksExisted/40)%4];
  return swingProgress>0&&n()>0&&n()<5?"attack":"idle";
 }
 void dash(EntityLivingBase t,double v){
  Vec3d a=t.getPositionVector().subtract(getPositionVector()).normalize().scale(v);
  motionX=a.x;motionZ=a.z;motionY=Math.max(-.5,Math.min(.5,a.y+.15));velocityChanged=true;
  getEntityData().setInteger("SC53Rush",12);
 }
 void performAttack(EntityLivingBase t){
  swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
  int phase=getEntityData().getInteger("SC53Phase");getEntityData().setInteger("SC53Phase",(phase+1)%4);
  switch(n()){
   case 0:dash(t,1.35);break;
   case 1:if(phase%2==0)dash(t,1.6);else P55Actors.fire(this,t,"mecha_sonic_projectiles_projectile");break;
   case 2:if(phase==0)dash(t,1.8);else {P55Actors.fire(this,t,"mecha_sonic_projectiles_projectile");if(getDistanceSq(t)<25)shockwave(6,5);}break;
   case 3:
    if(phase==0){
     Vec3d pt=t.getPositionVector().subtract(t.getLookVec().scale(3));
     attemptTeleport(pt.x,t.posY,pt.z);
    }else if(phase==2&&world.getEntitiesWithinAABB(P53Actors.Minion.class,getEntityBoundingBox().grow(24)).size()<3){
     P53Actors.Minion a=new P53Actors.Minion(world);a.setPosition(posX+1,posY,posZ+1);a.setAttackTarget(t);
     if(a.isNotColliding())world.spawnEntity(a);
    }else P55Actors.fire(this,t,"mephiles_projectile_projectile");break;
   case 4:if(phase==1)dash(t,1.55);else if(phase==2)shockwave(5,5);else P55Actors.fire(this,t,"booster_engine_projectile");break;
   case 5:
    if(phase==3)P55Actors.spawn(world,"metal_overlord_crystal_cage",t.posX,t.posY,t.posZ);
    else P55Actors.fire(this,t,new String[]{"metal_overlord_claw_missile_projectile","metal_overlord_spine_missile_projectile","metal_overlord_fire_projectile"}[phase]);if(phase==0)shockwave(10,8);
    if(phase==3&&canEntityBeSeen(t))t.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,50,1));break;
   case 6:launch(t,0,.95f);if(lowHealth())shockwave(4,4);
  }
 }
 @SubscribeEvent public static void rush(LivingEvent.LivingUpdateEvent ev){
  if(!(ev.getEntityLiving() instanceof P53Boss))return;
  P53Boss b=(P53Boss)ev.getEntityLiving();if(b.world.isRemote)return;
  int i=b.getEntityData().getInteger("SC53Rush");if(i<=0)return;
  b.getEntityData().setInteger("SC53Rush",i-1);
  if(b.getAttackTarget()!=null&&b.getDistanceSq(b.getAttackTarget())<6){b.shockwave(7,3);b.getEntityData().removeTag("SC53Rush");}
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void transform(LivingDeathEvent ev){
  EntityLivingBase b=ev.getEntityLiving();
  if(b.world.isRemote||!(b instanceof Mecha||b instanceof Neo)||b.getEntityData().getBoolean("SC53Form"))return;
  P53Boss next=b instanceof Mecha?new Super(b.world):new Overlord(b.world);
  next.setLocationAndAngles(b.posX,b.posY+1,b.posZ,b.rotationYaw,0);
  if(b.world.spawnEntity(next))b.getEntityData().setBoolean("SC53Form",true);
 }
}
