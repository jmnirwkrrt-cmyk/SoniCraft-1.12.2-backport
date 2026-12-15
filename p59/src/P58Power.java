package org.sonicraft.backport;
import net.minecraft.entity.player.*;
import net.minecraft.item.*;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.*;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
@Mod.EventBusSubscriber(modid="sonicraft")
public final class P58Power {
 static final SoundEvent SOUND=P58Ruby.sound("super.transform");
 static final String STATE="SC58Super",GRACE="SC58Landing";
 @SubscribeEvent public static void register(RegistryEvent.Register<SoundEvent> e){e.getRegistry().register(SOUND);}
 static boolean full(EntityPlayer p){return (EmeraldProgression.stored(p)|EmeraldProgression.inventory(p))==127;}
 static int rings(EntityPlayer p,boolean take){
  int n=0;Item ring=Item.getItemFromBlock(Content.BLOCKS.get("gold_ring"));
  for(ItemStack s:p.inventory.mainInventory)if(!s.isEmpty()&&s.getItem()==ring){
   n+=s.getCount();if(take){s.shrink(1);p.inventory.markDirty();return 1;}
  }
  return n;
 }
 @SubscribeEvent public static void use(PlayerInteractEvent.RightClickItem e){
  EntityPlayer p=e.getEntityPlayer();
  if(e.getHand()!=EnumHand.MAIN_HAND||p.isSpectator())return;
  boolean gem=false;
  for(int i=0;i<7;i++)if(e.getItemStack().getItem()==EmeraldProgression.emerald(i))gem=true;
  if(!gem)return;
  e.setCanceled(true);e.setCancellationResult(EnumActionResult.SUCCESS);
  if(p.world.isRemote)return;
  if(p.getEntityData().hasKey(STATE)){stop(p);return;}
  if(!full(p)||(!p.capabilities.isCreativeMode&&rings(p,false)<50)){P58Ruby.msg(p,"need");return;}
  NBTTagCompound s=new NBTTagCompound();s.setInteger("charge",40);p.getEntityData().setTag(STATE,s);
  p.world.playSound(null,p.getPosition(),SOUND,SoundCategory.PLAYERS,.75f,1);
 }
 static void stop(EntityPlayer p){
  NBTTagCompound d=p.getEntityData();
  if(!d.hasKey(STATE))return;
  boolean granted=d.getCompoundTag(STATE).getBoolean("flight");d.removeTag(STATE);
  if(granted&&!p.capabilities.isCreativeMode&&!p.isSpectator()){
   p.capabilities.isFlying=false;p.capabilities.allowFlying=false;p.sendPlayerAbilities();
   p.fallDistance=0;d.setInteger(GRACE,100);
  }
 }
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){stop(e.player);}
 @SubscribeEvent public static void death(LivingDeathEvent e){if(e.getEntityLiving() instanceof EntityPlayerMP)stop((EntityPlayer)e.getEntityLiving());}
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.player instanceof EntityPlayerMP))return;
  EntityPlayer p=e.player;NBTTagCompound d=p.getEntityData();
  int grace=d.getInteger(GRACE);
  if(grace>0){p.fallDistance=0;if(p.onGround||grace==1)d.removeTag(GRACE);else d.setInteger(GRACE,grace-1);}
  if(!d.hasKey(STATE))return;
  if(!p.isEntityAlive()||p.isSpectator()||!full(p)){stop(p);return;}
  NBTTagCompound s=d.getCompoundTag(STATE);
  int charge=s.getInteger("charge");WorldServer w=(WorldServer)p.world;
  if(charge>0){
   if(charge%2==0)w.spawnParticle(EnumParticleTypes.SPELL_INSTANT,p.posX,p.posY+1,p.posZ,6,.45,.6,.45,.02);
   if(charge==1&&!p.capabilities.isCreativeMode&&rings(p,false)<50){stop(p);return;}
   s.setInteger("charge",charge-1);return;
  }
  int age=s.getInteger("age");
  if(age%20==0){
   if(!p.capabilities.isCreativeMode&&rings(p,true)==0){stop(p);return;}
   if(!p.capabilities.allowFlying){s.setBoolean("flight",true);p.capabilities.allowFlying=true;p.sendPlayerAbilities();}
   if(!p.capabilities.isCreativeMode)P58Ruby.msg(p,"rings",rings(p,false));
  }
  if(age%5==0){
   w.spawnParticle(EnumParticleTypes.FIREWORKS_SPARK,p.posX,p.posY+.75,p.posZ,4,.3,.45,.3,.04);
   p.addPotionEffect(new PotionEffect(MobEffects.SPEED,12,2,true,false));
   p.addPotionEffect(new PotionEffect(MobEffects.STRENGTH,12,1,true,false));
   p.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE,12,2,true,false));
  }
  p.fallDistance=0;s.setInteger("age",age+1);
 }
}
