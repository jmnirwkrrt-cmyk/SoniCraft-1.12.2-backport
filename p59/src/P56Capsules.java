package org.sonicraft.backport;
import net.minecraft.block.Block;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import java.util.*;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P56Capsules{
 static final String[] animals={"flicky","cucky","pecky","picky","pocky","ricky","rocky"};
 static final Set<String> shell=new HashSet<>(Arrays.asList("capsule_bottom_corner","capsule_bottom_edge","capsule_glass","capsule_middle_edge","capsule_top_center","capsule_top_corner","capsule_top_edge"));
 static boolean is(World w,BlockPos b,String key){return w.isBlockLoaded(b)&&w.getBlockState(b).getBlock()==Content.BLOCKS.get(key);}
 @SubscribeEvent public static void press(PlayerInteractEvent.RightClickBlock ev){
  EntityPlayer p=ev.getEntityPlayer();BlockPos button=ev.getPos();
  if(p.isSpectator()||!is(p.world,button,"capsule_button")||!is(p.world,button.down(3),"capsule_core"))return;
  ev.setCanceled(true);ev.setCancellationResult(EnumActionResult.SUCCESS);
  if(!p.world.isRemote)open(p,button);
 }
 @SubscribeEvent public static void touch(TickEvent.PlayerTickEvent ev){
  EntityPlayer p=ev.player;
  if(ev.phase!=TickEvent.Phase.END||p.world.isRemote||p.isSpectator()||!p.isEntityAlive()||!p.onGround)return;
  AxisAlignedBB box=p.getEntityBoundingBox();
  for(BlockPos b:BlockPos.getAllInBox(new BlockPos(box.minX+.01,box.minY-.13,box.minZ+.01),
    new BlockPos(box.maxX-.01,box.minY+.02,box.maxZ-.01))){
   if(is(p.world,b,"capsule_button")&&open(p,b))return;
  }
 }
 static boolean open(EntityPlayer p,BlockPos button){
  World w=p.world;BlockPos core=button.down(3);
  if(w.isRemote||p.isSpectator()||!p.isEntityAlive()||!w.isAreaLoaded(core,2)||!w.isBlockModifiable(p,button)||
    !is(w,button,"capsule_button")||!is(w,core,"capsule_core")||!is(w,button.down(),"capsule_top_center"))return false;
  // Consume the button once, even when click and landing arrive in the same tick.
  if(!w.setBlockToAir(button))return false;
  AxisAlignedBB bounds=new AxisAlignedBB(core).grow(1,0,1).expand(0,3,0);
  for(P55List.CapsuleCoreEntity m:w.getEntitiesWithinAABB(P55List.CapsuleCoreEntity.class,bounds))m.setDead();
  Set<String> inside=new HashSet<>();
  for(EntityLiving e:w.getEntitiesWithinAABB(EntityLiving.class,bounds)){
   ResourceLocation k=EntityList.getKey(e);
   if(k!=null&&"sonicraft".equals(k.getNamespace())&&Arrays.asList(animals).contains(k.getPath())){
    inside.add(k.getPath());e.setNoAI(false);e.setNoGravity(false);e.motionY=.35;
   }
  }
  w.setBlockToAir(core);
  for(BlockPos b:BlockPos.getAllInBox(core.add(-1,0,-1),core.add(1,2,1))){
   Block block=w.getBlockState(b).getBlock();ResourceLocation k=block.getRegistryName();
   if(k!=null&&"sonicraft".equals(k.getNamespace())&&shell.contains(k.getPath()))w.setBlockToAir(b);
  }
  w.playSound(null,core,SoundEvents.BLOCK_METAL_BREAK,SoundCategory.BLOCKS,1,.85f);
  if(w instanceof WorldServer)((WorldServer)w).spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL,core.getX()+.5,core.getY()+1.5,core.getZ()+.5,21,.9,.6,.9,.04);
  int j=0;
  for(String animal:animals){
   double angle=j++*Math.PI*2/animals.length;
   if(inside.contains(animal))continue;
   Entity a=P55Actors.spawn(w,animal,core.getX()+.5+Math.cos(angle)*.85,core.getY()+.2,core.getZ()+.5+Math.sin(angle)*.85);
   if(a!=null){a.setNoGravity(false);a.motionY=.35;a.motionX=Math.cos(angle)*.16;a.motionZ=Math.sin(angle)*.16;}
  }
  return true;
 }
}
