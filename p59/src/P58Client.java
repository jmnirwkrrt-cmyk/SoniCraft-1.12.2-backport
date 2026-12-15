package org.sonicraft.backport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
@Mod.EventBusSubscriber(modid="sonicraft",value=Side.CLIENT)
public final class P58Client {
 static PositionedSoundRecord song;
 static int delay;
 @SubscribeEvent public static void models(ModelRegistryEvent ev){
  for(Item i:new Item[]{P58Ruby.RUBY,P58Ruby.PROTO})ModelLoader.setCustomModelResourceLocation(i,0,new ModelResourceLocation(i.getRegistryName(),"inventory"));
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;
  Minecraft mc=Minecraft.getMinecraft();
  if(mc.world==null||!(mc.world.provider instanceof P58Null)){
   if(song!=null){mc.getSoundHandler().stopSound(song);song=null;delay=0;}
   return;
  }
  if(mc.isGamePaused()||delay-->0)return;
  if(song==null||!mc.getSoundHandler().isSoundPlaying(song)){
   song=PositionedSoundRecord.getMusicRecord(P58Ruby.MUSIC);mc.getSoundHandler().playSound(song);
  }
  delay=100;
 }
}
