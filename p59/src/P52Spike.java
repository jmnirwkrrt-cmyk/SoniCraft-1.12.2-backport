package org.sonicraft.backport;
import net.minecraft.client.model.*;
import net.minecraft.entity.Entity;
public final class P52Spike extends ModelBase {
 private final ModelRenderer orb1;
 public P52Spike(){
 textureWidth=16; textureHeight=16;
orb1=new ModelRenderer(this);
orb1.setTextureOffset(0,0);
orb1.addBox(-2.0f,-2.0f,-2.0f,4,4,4,0f);
orb1.setTextureOffset(0,0);
orb1.addBox(-0.5f,-3.0f,-0.5f,1,1,1,0f);
orb1.setTextureOffset(0,2);
orb1.addBox(-0.5f,2f,-0.5f,1,1,1,0f);
orb1.setTextureOffset(0,0);
orb1.addBox(2f,-0.5f,-0.5f,1,1,1,0f);
orb1.setTextureOffset(0,0);
orb1.addBox(-3.0f,-0.5f,-0.5f,1,1,1,0f);
orb1.setTextureOffset(0,0);
orb1.addBox(-0.5f,-0.5f,-3.0f,1,1,1,0f);
orb1.setTextureOffset(0,0);
orb1.addBox(-0.5f,-0.5f,2f,1,1,1,0f);
orb1.setRotationPoint(0f,21.0f,0f);
orb1.rotateAngleX=0f;
orb1.rotateAngleY=0f;
orb1.rotateAngleZ=1.5708f;
 } public void render(Entity e,float a,float b,float t,float yaw,float pitch,float scale){
orb1.rotateAngleX=t*.3f;
orb1.render(scale);
}}
