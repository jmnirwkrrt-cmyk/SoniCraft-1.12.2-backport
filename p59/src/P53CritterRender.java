package org.sonicraft.backport;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.model.ModelBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
final class P53CritterRender<T extends FreedAnimal> extends RenderLiving<T>{
 final ResourceLocation texture;
 P53CritterRender(RenderManager rm,ModelBase model,String id){super(rm,model,.15f);texture=new ResourceLocation("sonicraft:textures/entities/"+id+".png");}
 protected ResourceLocation getEntityTexture(T t){return texture;}
 static <A extends FreedAnimal> void bind(Class<A> type,ModelBase model,String id){
  RenderingRegistry.registerEntityRenderingHandler(type,m->new P53CritterRender<A>(m,model,id));
 }
 static void install(){
  bind(P53Rescue.Cucky.class,new P53Cucky(),"cucky");bind(P53Rescue.Pecky.class,new P53Pecky(),"pecky");
  bind(P53Rescue.Picky.class,new P53Picky(),"picky");bind(P53Rescue.Ricky.class,new P53Ricky(),"ricky");bind(P53Rescue.Rocky.class,new P53Rocky(),"rocky");
 }
}
