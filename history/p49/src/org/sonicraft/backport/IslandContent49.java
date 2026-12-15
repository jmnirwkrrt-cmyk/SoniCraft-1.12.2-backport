package org.sonicraft.backport;
import net.minecraft.block.Block;import net.minecraft.item.Item;import net.minecraftforge.event.RegistryEvent;import net.minecraftforge.fml.common.Mod;import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
@Mod.EventBusSubscriber(modid="sonicraft")
public final class IslandContent49 {
 public static final Item SHARD=new Item().setRegistryName("sonicraft","master_emerald_shard").setUnlocalizedName("sonicraft.master_emerald_shard").setCreativeTab(SonicraftLegacy.TAB);
 @SubscribeEvent public static void unlock(net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent e){
  net.minecraft.entity.player.EntityPlayer p=e.player;if(e.phase!=net.minecraftforge.fml.common.gameevent.TickEvent.Phase.END||p.world.isRemote||p.ticksExisted%100!=0||p.isSpectator()||!p.isEntityAlive())return;
  net.minecraft.nbt.NBTTagCompound n=p.getEntityData().getCompoundTag(net.minecraft.entity.player.EntityPlayer.PERSISTED_NBT_TAG);
  if(n.getBoolean("Island49ShardsClaimed")||(EmeraldProgression.stored(p)|EmeraldProgression.inventory(p))!=127)return;
  n.setBoolean("Island49ShardsClaimed",true);p.getEntityData().setTag(net.minecraft.entity.player.EntityPlayer.PERSISTED_NBT_TAG,n);
  net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(p,new net.minecraft.item.ItemStack(SHARD,3));p.sendMessage(new net.minecraft.util.text.TextComponentTranslation("sonicraft.island.unlocked"));
 }
 @SubscribeEvent public static void clonePlayer(net.minecraftforge.event.entity.player.PlayerEvent.Clone e){
  net.minecraft.nbt.NBTTagCompound old=e.getOriginal().getEntityData().getCompoundTag(net.minecraft.entity.player.EntityPlayer.PERSISTED_NBT_TAG),n=e.getEntityPlayer().getEntityData().getCompoundTag(net.minecraft.entity.player.EntityPlayer.PERSISTED_NBT_TAG);
  for(String k:new String[]{"Island49ShardsClaimed","Island49ReturnDim","Island49ReturnPos"})if(old.hasKey(k))n.setTag(k,old.getTag(k).copy());
  e.getEntityPlayer().getEntityData().setTag(net.minecraft.entity.player.EntityPlayer.PERSISTED_NBT_TAG,n);
 }

 @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> e){e.getRegistry().register(IslandPortal49.BLOCK);}
 @SubscribeEvent public static void items(RegistryEvent.Register<Item> e){e.getRegistry().register(IslandPortal49.IGNITER);e.getRegistry().register(SHARD);}
}
