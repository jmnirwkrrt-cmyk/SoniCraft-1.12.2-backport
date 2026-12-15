package org.sonicraft.backport;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.projectile.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.potion.PotionEffect;
import net.minecraft.init.MobEffects;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static org.sonicraft.backport.P55Actors.*;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P57Combat{
 static final SoundEvent SOUND=new SoundEvent(new ResourceLocation("sonicraft:fleets57")).setRegistryName("sonicraft:fleets57");
 @SubscribeEvent public static void sound(RegistryEvent.Register<SoundEvent> e){e.getRegistry().register(SOUND);}
 static String boss(String key){
  switch(key){
   case "egg_poison":return "egg_poison_projectile";
   case "death_egg_robot":return "death_egg_robot_projectile_projectile";
   case "infinite":case "infinite_boss":return "infinite_blaster_controller_projectile";
   case "metal_sonic_boss":return "booster_engine_projectile";
   default:return null;
  }
 }
 @SubscribeEvent public static void convert(EntityJoinWorldEvent ev){
  if(ev.getWorld().isRemote)return;
  Entity e=ev.getEntity();String id=null;EntityLivingBase actor=null;
  if(e instanceof BossShot){
   actor=((BossShot)e).getThrower();if(actor instanceof SoniBoss)id=boss(((SoniBoss)actor).bossId());
  }else if(e instanceof EntityArrow){
   Entity source=((EntityArrow)e).shootingEntity;
   if(!(source instanceof GroundBadnik))return;
   actor=(GroundBadnik)source;
   id=P55Combat.shot(((GroundBadnik)actor).definition().id);
   if(id==null)id="badnik_blaster_controller_projectile";
  }else if(e instanceof EggPawn46.Bullet){
   actor=((EggPawn46.Bullet)e).getThrower();
   if(actor instanceof GroundBadnik)id="badnik_blaster_controller_projectile";
  }
  if(id==null||actor==null||e.ticksExisted>0)return;
  Shot s=shot(e.world,id);if(s==null)return;
  s.source(actor);s.copyLocationAndAnglesFrom(e);s.motionX=e.motionX;s.motionY=e.motionY;s.motionZ=e.motionZ;
  if(e.world.spawnEntity(s))ev.setCanceled(true);
 }
 @SubscribeEvent public static void companion(net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent event){
  if(!(event.getEntityLiving() instanceof LegacyCharacter))return;
  LegacyCharacter m=(LegacyCharacter)event.getEntityLiving();
  if(m.world.isRemote||m.isAIDisabled()||m.ticksExisted%40!=0||!m.isEntityAlive())return;
  String k=m.definition().id;
  if(!k.equals("silver")&&!k.equals("espio"))return;
  EntityLivingBase t=m.getAttackTarget();
  if(t==null||!P55Combat.hostile(t)||!t.isEntityAlive()||m.getDistanceSq(t)<16||m.getDistanceSq(t)>400||!m.canEntityBeSeen(t))return;
  String projectile="shuriken_star_projectile";
  if(k.equals("silver"))switch(m.getRNG().nextInt(5)){
   case 0:projectile="pk_steel_container_projectile_projectile";break;
   case 1:projectile="pk_wooden_container_projectile_projectile";break;
   case 2:projectile="pk_blue_crate_projectile_projectile";break;
   default:projectile="psychic_knife_projectile";
  }
  fire(m,t,projectile);
 }
 static void impact(Shot s,RayTraceResult hit){
  Entity e=hit.entityHit;String id=s.id;World w=s.world;
  if(e!=null&&s.getEntityData().hasUniqueId("owner")&&e.getUniqueID().equals(s.getEntityData().getUniqueId("owner")))return;
  EntityLivingBase owner=s.getThrower();
  if(e!=null&&owner!=null&&(e==owner.getRidingEntity()||(owner instanceof Friend||owner instanceof LegacyCharacter&&("silver".equals(((LegacyCharacter)owner).definition().id)||"espio".equals(((LegacyCharacter)owner).definition().id)))&&!P55Combat.hostile(e)))return;
  if(e!=null&&owner!=null&&owner.isOnSameTeam(e)){s.setDead();return;}
  if(e!=null){
   float power=id.contains("missile")||id.startsWith("death_egg")?7:id.startsWith("pk_steel")?8:id.contains("mephiles")?6:4;
   if(e.attackEntityFrom(DamageSource.causeThrownDamage(s,owner),power)&&e instanceof EntityLivingBase){
    EntityLivingBase victim=(EntityLivingBase)e;
    if(id.contains("fire")||id.startsWith("booster"))e.setFire(2);
    if(id.startsWith("egg_poison"))victim.addPotionEffect(new PotionEffect(MobEffects.POISON,70,0));
    if(id.startsWith("mephiles")||id.startsWith("infinite_"))victim.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS,36,0));
    if(id.startsWith("canister")||id.startsWith("psychic"))victim.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,55,1));
   }
  }
  Vec3d b=hit.hitVec;
  if(id.startsWith("ball_hog")&&e==null)spawn(w,"ball_hog_bomb_entity",b.x,b.y+.1,b.z);
  else if(id.contains("bomb")||id.contains("missile")||id.contains("explosive"))w.createExplosion(s,b.x,b.y,b.z,1.4f,false);
  if(id.startsWith("egg_poison"))spawn(w,"egg_poison_mega_mack",b.x,b.y,b.z);
  ((WorldServer)w).spawnParticle(id.contains("fire")?EnumParticleTypes.FLAME:EnumParticleTypes.CRIT,b.x,b.y,b.z,6,.09,.09,.09,.05);
  s.setDead();
 }
}
