package org.sonicraft.backport;
import net.minecraft.client.model.*;
import net.minecraft.entity.Entity;
public final class P53Pecky extends ModelBase {
 private final ModelRenderer head,legL,legR,wingL,wingR,bb_main;
 public P53Pecky(){
 textureWidth=32; textureHeight=32;
head=new ModelRenderer(this);
head.setTextureOffset(0,0);
head.addBox(-2.5f,-5.6667f,-2.3333f,5,6,5,-0.25f);
head.setTextureOffset(15,2);
head.addBox(-1.0f,-1.4167f,-2.8333f,2,1,1,0f);
head.setTextureOffset(0,19);
head.addBox(-2.0f,-5.6667f,-2.3333f,4,2,3,0f);
head.setRotationPoint(0f,19.9167f,-0.1667f);
legL=new ModelRenderer(this);
legL.setTextureOffset(10,11);
legL.addBox(-1.0f,0f,-2.0f,2,1,3,0f);
legL.setRotationPoint(1f,23.0f,0.25f);
legR=new ModelRenderer(this);
legR.setTextureOffset(7,15);
legR.addBox(-1.0f,0f,-2.0f,2,1,3,0f);
legR.setRotationPoint(-1.0f,23.0f,0.25f);
wingL=new ModelRenderer(this);
wingL.setTextureOffset(14,15);
wingL.addBox(0f,-0.5f,-0.5f,2,1,1,0f);
wingL.setRotationPoint(1.5f,20.5f,0f);
wingR=new ModelRenderer(this);
wingR.setTextureOffset(15,0);
wingR.addBox(-2.0f,-0.5f,-0.5f,2,1,1,0f);
wingR.setRotationPoint(-1.5f,20.5f,0f);
bb_main=new ModelRenderer(this);
bb_main.setTextureOffset(0,11);
bb_main.addBox(-1.5f,-4.0f,-1.0f,3,3,2,0f);
bb_main.setRotationPoint(0f,24.0f,0f);
 } public void render(Entity e,float a,float b,float t,float yaw,float pitch,float scale){
head.rotateAngleY=yaw*.017453292f;
head.render(scale);
legL.rotateAngleX=-(float)Math.cos(a*.66)*b;
legL.render(scale);
legR.rotateAngleX=(float)Math.cos(a*.66)*b;
legR.render(scale);
wingL.rotateAngleZ=-(float)Math.cos(t*.55)*.32f;
wingL.render(scale);
wingR.rotateAngleZ=(float)Math.cos(t*.55)*.32f;
wingR.render(scale);
bb_main.render(scale);
}}
