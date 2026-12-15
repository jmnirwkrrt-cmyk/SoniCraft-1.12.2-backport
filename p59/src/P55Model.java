package org.sonicraft.backport;
import net.minecraft.client.model.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.entity.Entity;
import net.minecraft.util.*;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

final class P55Model extends ModelBase {
 final ModelRenderer head,body,right_leg,left_leg,tail,tail2;
 static void install(){
  RenderingRegistry.registerEntityRenderingHandler(P55Town.Resident.class,rm->new RenderLiving<P55Town.Resident>(rm,new P55Model(),.39f){
   protected ResourceLocation getEntityTexture(P55Town.Resident v){
    return new ResourceLocation("sonicraft:textures/entities/resident/villager"+((v.getUniqueID().getLeastSignificantBits()&1)==0?"":"2")+".png");
   }
  });
 }
 ModelRenderer part(float x,float y,float z){ModelRenderer m=new ModelRenderer(this);m.setRotationPoint(x,y,z);return m;}
 void add(ModelRenderer m,int u,int v,float x,float y,float z,int w,int h,int d,boolean mirror){
  m.mirror=mirror;m.setTextureOffset(u,v).addBox(x,y,z,w,h,d);
 }
 final ModelRenderer[] hats=new ModelRenderer[6];
 final int[] colors={0xeaba50,0x71412c,0x9940b4,0x4d6370,0xcd5857,0x66af64};
 P55Model(){
  textureWidth=64;textureHeight=192;
  head=part(0,2,0);body=part(0,3,0);right_leg=part(-2,12,0);left_leg=part(2,12,0);
  tail=part(0,11,2);tail2=part(0,11,2);
    add(head,36,53,-3f,-8f,-3.5f,6,3,8,false);
  add(head,25,29,2f,-6.5f,-3f,3,6,8,false);
  add(head,0,0,-4f,-7f,-4f,8,8,8,false);
  add(head,0,0,-0.5f,-2.5f,-5.5f,1,1,3,false);
  add(head,8,52,-2f,-9f,-2f,4,4,8,false);
  add(head,0,54,-1.5f,-8f,6f,3,3,2,false);
  add(head,0,60,-1f,-7f,8f,2,2,1,false);
  add(head,0,60,1.75f,-3f,8f,2,2,1,false);
  add(head,8,52,1.75f,-4f,-2f,4,4,8,false);
  add(head,0,54,1.75f,-3.5f,6f,3,3,2,false);
  add(head,0,49,2.25f,-5.25f,8f,1,1,1,false);
  add(head,10,39,2.25f,-7.25f,-2f,3,3,8,false);
  add(head,0,44,2.25f,-6.25f,6f,2,2,2,false);
  add(head,0,44,-1f,-4.25f,7f,2,2,2,false);
  add(head,0,49,-0.5f,-3.25f,9f,1,1,1,false);
  add(head,10,39,-1.5f,-5.25f,-1f,3,3,8,false);
  add(head,16,30,-1f,-2f,3f,2,2,3,false);
  add(head,11,37,-0.5f,-1f,6f,1,1,1,false);
  add(head,36,81,-4.5f,-0.8999999999999986f,-4.5f,9,2,5,false);
  add(head,36,67,4.5f,-2.8999999999999986f,-4.5f,3,5,0,false);
  add(head,34,56,-6f,-9f,-3.75f,4,4,1,false);
  add(head,60,78,-0.5f,-1.25f,-5f,1,1,1,false);
  add(head,25,29,-5f,-6.5f,-3f,3,6,8,true);
  add(head,0,60,-3.75f,-3f,8f,2,2,1,true);
  add(head,8,52,-5.75f,-4f,-2f,4,4,8,true);
  add(head,0,54,-4.75f,-3.5f,6f,3,3,2,true);
  add(head,0,49,-3.25f,-5.25f,8f,1,1,1,true);
  add(head,10,39,-5.25f,-7.25f,-2f,3,3,8,true);
  add(head,0,44,-4.25f,-6.25f,6f,2,2,2,true);
  add(head,36,67,-7.5f,-2.8999999999999986f,-4.5f,3,5,0,true);
  add(head,34,56,2f,-9f,-3.75f,4,4,1,true);
  add(body,40,16,-4f,0f,-2f,8,8,4,false);
  add(body,14,18,-3f,1f,-3f,6,6,4,false);
  add(body,50,0,-0.5f,2f,4f,1,1,1,false);
  add(body,54,6,-0.5f,6f,0f,1,1,4,false);
  add(body,54,0,-1f,1f,1f,2,2,3,false);
  add(body,33,0,-6.5f,1.037700000000001f,-1.64643f,3,12,3,false);
  add(body,48,30,3f,9.287700000000001f,-2.14643f,4,4,4,false);
  add(body,36,67,3f,0f,-3f,3,5,0,false);
  add(body,48,30,-7f,9.287700000000001f,-2.14643f,4,4,4,true);
  add(body,33,0,3.5f,1.037700000000001f,-1.64643f,3,12,3,true);
  add(body,36,67,-6f,0f,-3f,3,5,0,true);
  add(tail,0,70,-2f,-3f,8f,6,6,10,false);
  add(tail,0,70,-1f,-2f,4f,4,4,13,false);
  add(tail,36,81,-1f,-2f,18f,4,4,3,false);
  add(tail,0,68,0f,-1f,0f,2,2,17,false);
  add(tail,56,81,0f,-1f,21f,2,2,2,false);
  add(tail2,0,70,-4f,-3f,8f,6,6,10,true);
  add(tail2,0,70,-3f,-2f,4f,4,4,13,true);
  add(tail2,36,81,-3f,-2f,18f,4,4,3,true);
  add(tail2,0,68,-2f,-1f,0f,2,2,17,true);
  add(tail2,56,81,-2f,-1f,21f,2,2,2,true);
  add(right_leg,0,16,-1.5f,-2.25f,-1.5f,3,14,3,false);
  add(right_leg,40,41,-2f,8f,-5f,4,4,7,true);
  add(left_leg,40,41,-2f,8f,-5f,4,4,7,false);
  add(left_leg,0,16,-1.5f,-2.25f,-1.5f,3,14,3,true);
  for(int i=0;i<hats.length;i++)hats[i]=part(0,0,0);
  hats[0].addBox(-7,-8,-6,14,1,13);hats[0].addBox(-4,-10,-4,8,2,8);
  for(int x:new int[]{-4,1}){
   hats[1].addBox(x,-4,-4.3f,3,1,1);hats[1].addBox(x,-2,-4.3f,3,1,1);
   hats[1].addBox(x,-3,-4.3f,1,1,1);hats[1].addBox(x+2,-3,-4.3f,1,1,1);
  }
  hats[1].addBox(-1,-3,-4.3f,2,1,1);
  hats[2].addBox(-5,-8,-4.2f,10,2,9);hats[2].addBox(-1,-10,-4.2f,2,2,2);
  hats[3].addBox(-5,-7,-4.5f,10,2,9);hats[3].addBox(-4,-9,-4,8,2,8);
  hats[4].addBox(-5,-7,-5,10,1,10);hats[4].addBox(-4,-10,-4,8,3,8);
  hats[5].addBox(-3,-8,-4,6,2,6);
 }
 @Override public void render(Entity e,float swing,float amount,float time,float yaw,float pitch,float s){
  P55Town.Resident v=(P55Town.Resident)e;
  GlStateManager.pushMatrix();
  if(v.isChild()){GlStateManager.translate(0,12*s,0);GlStateManager.scale(.5,.5,.5);}
  head.rotateAngleX=pitch*.0174533f;head.rotateAngleY=yaw*.0174533f;
  right_leg.rotateAngleX=MathHelper.cos(swing*.6662f)*1.25f*amount;left_leg.rotateAngleX=-right_leg.rotateAngleX;
  tail.rotateAngleX=tail2.rotateAngleX=.6127f+.07f*MathHelper.sin(time*.12f);
  tail.rotateAngleY=.365f;tail2.rotateAngleY=-.365f;tail.rotateAngleZ=.245f;tail2.rotateAngleZ=-.245f;
  head.render(s);body.render(s);right_leg.render(s);left_leg.render(s);tail.render(s);tail2.render(s);
  int job=Math.floorMod(v.getProfession(),6),rgb=colors[job];copyModelAngles(head,hats[job]);
  GlStateManager.disableTexture2D();GlStateManager.color((rgb>>16)/255f,((rgb>>8)&255)/255f,(rgb&255)/255f);
  hats[job].render(s);GlStateManager.color(1,1,1,1);GlStateManager.enableTexture2D();GlStateManager.popMatrix();
 }
}
