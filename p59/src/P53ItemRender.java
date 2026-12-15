package org.sonicraft.backport;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
@Mod.EventBusSubscriber(modid="sonicraft",value=Side.CLIENT)
public final class P53ItemRender{
 @SubscribeEvent public static void models(ModelRegistryEvent ev){
  for(net.minecraft.item.Item it:P55Actors.ITEMS.values())ModelLoader.setCustomModelResourceLocation(it,0,new ModelResourceLocation(it.getRegistryName(),"inventory"));
  ModelLoader.setCustomModelResourceLocation(P53Guide.TOTEM,0,new ModelResourceLocation(P53Guide.TOTEM.getRegistryName(),"inventory"));
 }
}
