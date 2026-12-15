package org.sonicraft.backport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.relauncher.Side;
import java.util.*;

@Mod.EventBusSubscriber(modid="sonicraft",value=Side.CLIENT)
public final class P57Sprites {
 static final Map<String,String> shots=Content.read("shot57.json",Map.class);
 @SubscribeEvent public static void stitch(TextureStitchEvent.Pre event){
  for(String name:new HashSet<>(shots.values()))event.getMap().registerSprite(new ResourceLocation("sonicraft","shot57/"+name));
 }
 static void draw(RenderManager rm,String sprite,double x,double y,double z){
  Minecraft mc=Minecraft.getMinecraft();
  TextureAtlasSprite icon=mc.getTextureMapBlocks().getAtlasSprite("sonicraft:shot57/"+sprite);
  mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
  GlStateManager.pushMatrix();
  try{
   GlStateManager.translate(x,y+.12,z);
   GlStateManager.rotate(180-rm.playerViewY,0,1,0);
   GlStateManager.rotate((rm.options.thirdPersonView==2?-1:1)*-rm.playerViewX,1,0,0);
   GlStateManager.disableLighting();GlStateManager.disableCull();GlStateManager.color(1,1,1,1);
   double h=sprite.contains("bomb")||sprite.contains("fire")?.32:.19;
   Tessellator t=Tessellator.getInstance();BufferBuilder b=t.getBuffer();
   b.begin(7,DefaultVertexFormats.POSITION_TEX);
   b.pos(-h,-h,0).tex(icon.getMinU(),icon.getMaxV()).endVertex();
   b.pos(h,-h,0).tex(icon.getMaxU(),icon.getMaxV()).endVertex();
   b.pos(h,h,0).tex(icon.getMaxU(),icon.getMinV()).endVertex();
   b.pos(-h,h,0).tex(icon.getMinU(),icon.getMinV()).endVertex();t.draw();
  }finally{GlStateManager.enableCull();GlStateManager.enableLighting();GlStateManager.popMatrix();}
 }
}
