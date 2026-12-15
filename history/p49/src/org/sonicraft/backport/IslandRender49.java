package org.sonicraft.backport;
import net.minecraftforge.fml.common.Mod;import net.minecraftforge.fml.relauncher.Side;import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;import net.minecraftforge.client.event.ModelRegistryEvent;import net.minecraftforge.client.model.ModelLoader;import net.minecraft.client.renderer.block.model.ModelResourceLocation;
@Mod.EventBusSubscriber(modid="sonicraft",value=Side.CLIENT)
public final class IslandRender49 {
 @SubscribeEvent public static void models(ModelRegistryEvent e){ModelLoader.setCustomModelResourceLocation(IslandContent49.SHARD,0,new ModelResourceLocation("sonicraft:master_emerald_shard","inventory"));ModelLoader.setCustomModelResourceLocation(IslandPortal49.IGNITER,0,new ModelResourceLocation("sonicraft:angel_island","inventory"));}
}
