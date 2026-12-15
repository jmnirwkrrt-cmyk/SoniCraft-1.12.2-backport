package org.sonicraft.backport;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
@Mod.EventBusSubscriber(modid="sonicraft")
public final class P53Reap{
 static final Set<String> trunks=new HashSet<>(Arrays.asList("beachpalm_log","green_hill_palm_log","hillpine_log","budding_neo_palm_log","chilly_blossom_log","green_hill_palm_log_scorched","genesis_oak_log","hollow_chilly_blossom_log","stripped_hillpine_log"));
 static final Set<UUID> cutting=new HashSet<>();
 static Field enabled,tools;
 static Method accepts;
 static {
  try{
   ClassLoader l=P53Reap.class.getClassLoader();
   Class<?> api=Class.forName("de.maxhenkel.reap.proxy.CommonProxy",false,l);
   enabled=api.getField("enableTreeHarvest");tools=api.getField("allowedTreeTools");
   accepts=Class.forName("de.maxhenkel.reap.config.ItemStackSelector",false,l).getMethod("contains",List.class,ItemStack.class);
  }catch(ReflectiveOperationException|LinkageError ignored){}
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void fell(BlockEvent.BreakEvent ev){
  if(accepts==null||!(ev.getPlayer() instanceof EntityPlayerMP)||ev.getPlayer().isSneaking())return;
  EntityPlayerMP p=(EntityPlayerMP)ev.getPlayer();World w=p.world;Block log=ev.getState().getBlock();BlockPos base=ev.getPos();
  ResourceLocation id=log.getRegistryName();
  if(id==null||!id.getNamespace().equals("sonicraft")||!trunks.contains(id.getPath())||cutting.contains(p.getUniqueID()))return;
  ItemStack axe=p.getHeldItemMainhand();
  try{if(!enabled.getBoolean(null)||!(Boolean)accepts.invoke(null,tools.get(null),axe))return;}
  catch(ReflectiveOperationException|LinkageError e){return;}
  Block under=w.getBlockState(base.down()).getBlock();
  if(under==log||!w.getBlockState(base.down()).isTopSolid())return;
  Set<BlockPos> seen=new LinkedHashSet<>();ArrayDeque<BlockPos> queue=new ArrayDeque<>();seen.add(base);queue.add(base);
  boolean foliage=false;
  while(!queue.isEmpty()){
   BlockPos a=queue.remove();
   for(BlockPos b:BlockPos.getAllInBox(a.add(-1,-1,-1),a.add(1,1,1))){
    if(b.getY()<base.getY()||!w.isBlockLoaded(b)||seen.contains(b))continue;
    Block block=w.getBlockState(b).getBlock();
    if(block==log){if(seen.size()>=128)return;seen.add(b);queue.add(b);}
    else if(block.isLeaves(w.getBlockState(b),w,b)||block.getRegistryName()!=null&&block.getRegistryName().getPath().contains("leaves"))foliage=true;
   }
  }
  if(!foliage)return;
  cutting.add(p.getUniqueID());
  try{
   for(BlockPos b:seen)if(!b.equals(base)&&w.getBlockState(b).getBlock()==log){
    if(axe.isEmpty()||p.getHeldItemMainhand()!=axe||!p.canPlayerEdit(b,net.minecraft.util.EnumFacing.UP,axe)||!p.interactionManager.tryHarvestBlock(b))break;
   }
  }finally{cutting.remove(p.getUniqueID());}
 }
}
