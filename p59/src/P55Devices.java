package org.sonicraft.backport;
import net.minecraft.block.Block;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.init.*;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import static org.sonicraft.backport.P55Actors.*;

final class P55Devices{
 static void device(Device e){
  int t=e.ticksExisted;World w=e.world;String k=e.id;
  BlockPos b=e.getPosition();EntityPlayer p=w.getClosestPlayerToEntity(e,14);
  double d=p==null?999:e.getDistanceSq(p);
  switch(k){
   case "air_bubble_spawner_entity":
    if(t%45==0&&w.getBlockState(b).getMaterial().isLiquid())spawn(w,"air_bubble",e.posX,e.posY+.2,e.posZ);break;
   case "star_light_fan_entity":
    for(EntityLivingBase m:w.getEntitiesWithinAABB(EntityLivingBase.class,e.getEntityBoundingBox().grow(.7,.1,.7).expand(0,6,0))){
     m.motionY=Math.max(.31,m.motionY);m.velocityChanged=true;m.fallDistance=0;
    }break;
   case "press_garden_wood_chipper_entity":case "marble_crusher_cylinder_entity":case "scrap_brain_crusher_cylinder_entity":
    if(!k.startsWith("press")){
     if(!e.getEntityData().hasKey("Y"))e.getEntityData().setDouble("Y",e.posY);
     e.setPosition(e.posX,e.getEntityData().getDouble("Y")+1.5*Math.sin(t*.09),e.posZ);
    }
    if(t%10==0)for(EntityLivingBase m:w.getEntitiesWithinAABB(EntityLivingBase.class,e.getEntityBoundingBox().grow(.65)))m.attackEntityFrom(DamageSource.IN_WALL,4);break;
   case "labyrinth_gargoyle_entity":case "egg_crusher_bulb_entity":
    if(p!=null&&!p.capabilities.disableDamage&&t%65==0&&p.canEntityBeSeen(e))fire(e,p,k.startsWith("egg")?"egg_crusher_bulb_energy_orb_entity":"labyrinth_gargoyle_fireball_projectile");break;
   case "player_proximity_sensor_entity":case "weather_globe_sensor_entity":
    if(t%10!=0)return;
    for(BlockPos q:BlockPos.getAllInBox(b.add(-1,-1,-1),b.add(1,1,1))){
     Block off=Content.BLOCKS.get("player_proximity_sensor"),on=Content.BLOCKS.get("player_proximity_sensor_on");
     if(on!=null&&off!=null&&w.getBlockState(q).getBlock()==(d<36?off:on))w.setBlockState(q,(d<36?on:off).getDefaultState(),3);
    }
    if(k.startsWith("weather")&&d<49&&t%80==0)spawn(w,"weather_globe_effect_spawn",e.posX,e.posY+1,e.posZ);break;
   case "night_carnival_switch_entity":
    if(d<2&&p.onGround&&!e.getEntityData().getBoolean("pressed")){P50World.pulse(w,b,false);e.getEntityData().setBoolean("pressed",true);}
    if(d>4&&e.getEntityData().getBoolean("pressed")){P50World.pulse(w,b,true);e.getEntityData().setBoolean("pressed",false);}break;
   case "capsule_core_entity":
    if(t%40==0&&!P56Capsules.is(w,b,"capsule_core"))e.setDead();break;
   case "cheese_entity_magnet":case "eggman_entity_magnet":
    if(t%20==0)for(LegacyCharacter a:w.getEntitiesWithinAABB(LegacyCharacter.class,e.getEntityBoundingBox().grow(20))){
     if(a.definition().id.equals(k.startsWith("egg")?"eggman":"cream"))a.getNavigator().tryMoveToXYZ(e.posX,e.posY,e.posZ,1);
    }
    if(k.startsWith("cheese")&&d<9&&!e.getEntityData().getBoolean("called")){spawn(w,"cheese",e.posX,e.posY+1,e.posZ);e.getEntityData().setBoolean("called",true);}break;
   case "camera_entity":case "vision_target":
    if(p!=null)e.rotationYaw=(float)Math.toDegrees(Math.atan2(e.posZ-p.posZ,e.posX-p.posX))+90;break;
   case "hint_orb_entity":
    if(d<5&&t%80==0)p.sendStatusMessage(new net.minecraft.util.text.TextComponentTranslation("sonicraft.hint55"),true);break;
   case "weather_globe_tv_screen_entity":case "studiopolis_tv_antennae_entity":
    if(d<100&&t%30==0)e.particles(EnumParticleTypes.REDSTONE);break;
  }
 }
 static void effect(Effect e){
  int t=e.ticksExisted;String k=e.id;World w=e.world;
  EntityPlayer p=w.getClosestPlayerToEntity(e,4);
  if(k.equals("air_bubble")){
   e.setPosition(e.posX,e.posY+.065,e.posZ);
   if(t%3==0)e.particles(EnumParticleTypes.WATER_BUBBLE);
   if(p!=null&&e.getDistanceSq(p)<2){p.setAir(300);e.setDead();}
   if(!w.getBlockState(e.getPosition()).getMaterial().isLiquid()||t>200)e.setDead();return;
  }
  if(k.equals("asteron_platform")){
   for(EntityLivingBase a:w.getEntitiesWithinAABB(EntityLivingBase.class,e.getEntityBoundingBox().grow(.7,.5,.7)))
    if(a.motionY<=0&&a.posY>=e.posY){a.motionY=.35;a.fallDistance=0;a.velocityChanged=true;}
   return;
  }
  if(k.contains("ball_form")||k.equals("escaping_eggman")||k.endsWith("_flying")||k.startsWith("pk_")){
   double yaw=Math.toRadians(e.rotationYaw);
   e.move(MoverType.SELF,-Math.sin(yaw)*.24,k.equals("escaping_eggman")?.12:0,Math.cos(yaw)*.24);
  }
  if(k.startsWith("spinning")||k.contains("ring")||k.contains("pickaxe"))e.rotationYaw+=9;
  if(k.equals("cpz_metal_sonic_death_trigger")&&p!=null){e.particles(EnumParticleTypes.EXPLOSION_LARGE);e.setDead();}
  if(k.contains("damaged")||k.contains("defeated")){if(t%8==0)e.particles(EnumParticleTypes.SMOKE_LARGE);}
  if(k.startsWith("weather_globe")){
   if(k.endsWith("spawn")&&t==1)spawn(w,"weather_globe_rain_cloud",e.posX,e.posY+3,e.posZ);
   if(k.endsWith("cloud"))e.particles(EnumParticleTypes.WATER_DROP);
   if(k.endsWith("lightning")&&t==1&&p!=null)p.attackEntityFrom(DamageSource.LIGHTNING_BOLT,4);
  }
  if(k.equals("magnet_effect"))for(net.minecraft.entity.item.EntityItem i:w.getEntitiesWithinAABB(net.minecraft.entity.item.EntityItem.class,e.getEntityBoundingBox().grow(6))){
   i.motionX=(e.posX-i.posX)*.12;i.motionY=(e.posY-i.posY)*.12;i.motionZ=(e.posZ-i.posZ)*.12;
  }
  if(p!=null&&e.getDistanceSq(p)<4){
   if(k.equals("shutterbug_flash_trigger"))p.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS,45));
   if(k.equals("gum_bubble_trigger")||k.endsWith("crystal_cage"))p.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,40,4));
   if(k.equals("egg_poison_mega_mack"))p.addPotionEffect(new PotionEffect(MobEffects.POISON,80));
  }
  if(k.equals("tails_swipe")||k.contains("ball_form"))for(net.minecraft.entity.monster.EntityMob m:w.getEntitiesWithinAABB(net.minecraft.entity.monster.EntityMob.class,e.getEntityBoundingBox().grow(.7)))m.attackEntityFrom(DamageSource.MAGIC,5);
  if(t>(k.contains("trigger")||k.equals("tails_swipe")?12:100))e.setDead();
 }
}
