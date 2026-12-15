package org.sonicraft.backport;
import net.minecraft.client.model.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.entity.*;
import net.minecraft.util.*;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import java.io.*;
import java.util.*;

final class P55Render<T extends Entity> extends Render<T>{
 final ResourceLocation texture;
 final Shape shape;final String sprite;
 final boolean invisible;
 static void install(){P55Actors.TYPES.forEach((id,c)->bind(c,id));}
 static <A extends Entity> void bind(Class<A> type,String id){
  RenderingRegistry.registerEntityRenderingHandler(type,rm->new P55Render<A>(rm,id));
 }
 P55Render(RenderManager rm,String id){
  super(rm);sprite=P57Sprites.shots.get(id);String[] pair=P55Actors.MODELS.get(id);
  invisible=pair[0].isEmpty()&&!id.contains("projectile")&&!id.equals("air_bubble")&&!id.equals("egg_crusher_bulb_energy_orb_entity");
  texture=pair[1].isEmpty()?new ResourceLocation("minecraft:textures/blocks/glowstone.png"):new ResourceLocation("sonicraft:textures/entities/p55/"+pair[1]+".png");
  shape=invisible||sprite!=null?null:new Shape(pair[0]);
 }
 static ResourceLocation chao(String k){return new ResourceLocation("sonicraft:textures/chao57/chao_"+k+".png");}
 protected ResourceLocation getEntityTexture(T e){
  if(e instanceof P55List.Chao){
   String c=e.getDataManager().get(P55Actors.Pet.COLOR);
   return chao("neutral_child"+(c.isEmpty()?"":"_"+c));
  }
  return texture;
 }
 public void doRender(T e,double x,double y,double z,float yaw,float partial){
  if(e.isInvisible())return;
  if(sprite!=null){P57Sprites.draw(renderManager,sprite,x,y,z);return;}
  if(invisible)return;
  GlStateManager.pushMatrix();
  try{
   GlStateManager.translate(x,y+1.5,z);GlStateManager.rotate(180-yaw,0,1,0);GlStateManager.scale(-1,-1,1);
   GlStateManager.disableCull();GlStateManager.enableRescaleNormal();GlStateManager.color(1,1,1,1);
   bindEntityTexture(e);shape.draw(e,e.ticksExisted+partial);
   if(e instanceof P55List.Chao){
    P55List.Chao c=(P55List.Chao)e;
    for(net.minecraft.inventory.EntityEquipmentSlot slot:new net.minecraft.inventory.EntityEquipmentSlot[]{net.minecraft.inventory.EntityEquipmentSlot.HEAD,net.minecraft.inventory.EntityEquipmentSlot.CHEST}){
     String a=P57Chao.accessory(c.getItemStackFromSlot(slot));
     if(!a.isEmpty()){
      bindTexture(chao(a));
      shape.layer(slot==net.minecraft.inventory.EntityEquipmentSlot.CHEST?"jewel":a.equals("journalist_hat")?"hat":"skull");
     }
    }
   }
  }finally{GlStateManager.disableRescaleNormal();GlStateManager.enableCull();GlStateManager.popMatrix();}
  super.doRender(e,x,y,z,yaw,partial);
 }
 static class Shape extends ModelBase{
  final List<ModelRenderer> roots=new ArrayList<>(),legs=new ArrayList<>(),wheels=new ArrayList<>();
  final List<Float> rest=new ArrayList<>();
  final Map<String,ModelRenderer> pieces=new HashMap<>();
  void layer(String name){
   ModelRenderer part=pieces.get(name);if(part==null)return;
   GlStateManager.pushMatrix();
   try{
    pieces.get("root").postRender(.0625f);pieces.get("root_pivot").postRender(.0625f);
    pieces.get("body").postRender(.0625f);
    if(!name.equals("jewel")){pieces.get("neck").postRender(.0625f);pieces.get("head").postRender(.0625f);}
    part.showModel=true;part.render(.0625f);
   }finally{part.showModel=false;GlStateManager.popMatrix();}
  }
  Shape(String model){
   if(model.isEmpty()){textureWidth=textureHeight=16;ModelRenderer box=new ModelRenderer(this,0,0);box.addBox(-2,20,-2,4,4,4);roots.add(box);return;}
   try(BufferedReader br=new BufferedReader(new InputStreamReader(P55Render.class.getResourceAsStream("/assets/sonicraft/p55/"+model+".txt")))){
    String[] header=br.readLine().split(" ");textureWidth=Integer.parseInt(header[0]);textureHeight=Integer.parseInt(header[1]);
    List<ModelRenderer> parts=new ArrayList<>();String line;ModelRenderer p=null;
    while((line=br.readLine())!=null){
     String[] a=line.split(" ");
     if(a[0].equals("p")){
      p=new ModelRenderer(this);int parent=Integer.parseInt(a[2]);if(parent<0)roots.add(p);else parts.get(parent).addChild(p);
      parts.add(p);p.setRotationPoint(f(a,3),f(a,4),f(a,5));p.rotateAngleX=f(a,6);p.rotateAngleY=f(a,7);p.rotateAngleZ=f(a,8);
      String key=a[1].toLowerCase(Locale.ROOT);
      if(model.equals("modelchao")){
       pieces.put(key,p);
       if(key.matches("skull|hat|jewel|dark_tail|dark_hair|hero_hair1|hero_hair2"))p.showModel=false;
      }
      if(key.startsWith("wheel"))wheels.add(p);
      if(key.matches("(right|left)?_?leg(_?[lr12])?")){legs.add(p);rest.add(p.rotateAngleX);}
     }else{
      p.mirror=a[3].equals("1");p.setTextureOffset((int)f(a,1),(int)f(a,2)).addBox(f(a,4),f(a,5),f(a,6),Math.round(f(a,7)),Math.round(f(a,8)),Math.round(f(a,9)),f(a,10));
     }
    }
   }catch(IOException ex){throw new IllegalStateException(model,ex);}
  }
  static float f(String[] a,int i){return Float.parseFloat(a[i]);}
  void draw(Entity e,float time){
   float speed=(float)Math.min(1,Math.hypot(e.posX-e.prevPosX,e.posZ-e.prevPosZ)*5);
   for(int i=0;i<legs.size();i++)legs.get(i).rotateAngleX=rest.get(i)+(i%2==0?1:-1)*speed*(float)Math.cos(time*.6);
   if(!pieces.isEmpty()){
    float flap=.69f+.31f*(float)Math.sin(time*.49);
    pieces.get("right_wing").rotateAngleY=flap;pieces.get("left_wing").rotateAngleY=-flap;
    pieces.get("right_arm").rotateAngleX=speed*(float)Math.cos(time*.6);pieces.get("left_arm").rotateAngleX=-pieces.get("right_arm").rotateAngleX;
   }
   for(ModelRenderer p:wheels)p.rotateAngleX=speed*time;
   for(ModelRenderer p:roots)p.render(.0625f);
  }
 }
}
