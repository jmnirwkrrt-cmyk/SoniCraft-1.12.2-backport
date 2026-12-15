package org.sonicraft.backport;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.math.*;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
@Mod.EventBusSubscriber(modid="sonicraft")
public final class P55Combat{
 static boolean hostile(Entity e){return e instanceof IMob||e instanceof GroundBadnik||e instanceof SoniBoss;}
 static String shot(String id){
  switch(id){
   case "crabmeat":return "crabmeat_bullet_projectile";
   case "rexon":return "rexon_bullet_projectile";
   case "ball_hog":return "ball_hog_bomb_projectile";
   case "coconuts":return "badnik_coconut_projectile";
   case "eggrobo":return "eggrobo_gun_projectile";
   case "egg_pawn":case "egg_pawn_bunny":return "egg_gun_projectile";
   case "shutterbug":return "canister_film_reel_projectile";
   case "woodrow":return "woodrow_bomb";
   default:return null;
  }
 }
 @SubscribeEvent public static void tick(LivingEvent.LivingUpdateEvent event){
  if(!(event.getEntityLiving() instanceof GroundBadnik))return;
  GroundBadnik b=(GroundBadnik)event.getEntityLiving();
  if(b.world.isRemote||b.ticksExisted%64!=0||b.isAIDisabled()||!b.isEntityAlive())return;
  EntityLivingBase target=b.getAttackTarget();
  if(target==null||!target.isEntityAlive()||b.getDistanceSq(target)<9||b.getDistanceSq(target)>324||!b.canEntityBeSeen(target))return;
  if(b instanceof EggPawn46||b instanceof AdditionalBadnik.Ranged)return;String id=shot(b.definition().id);
  if(id==null)return;
  if(id.equals("woodrow_bomb")){
   Entity bomb=P55Actors.spawn(b.world,id,b.posX,b.posY+b.height,b.posZ);
   if(bomb!=null){bomb.motionX=(target.posX-b.posX)*.06;bomb.motionZ=(target.posZ-b.posZ)*.06;bomb.motionY=.35;}
  }else P55Actors.fire(b,target,id);
 }
}
