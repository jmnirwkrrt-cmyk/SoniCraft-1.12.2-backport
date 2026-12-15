package org.sonicraft.backport;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import org.sonicraft.backport.P52Island.*;
final class P52Render {
    static void install(){
        bind(Clamer.class,"clamer");bind(Orbinaut.class,"orbinaut_star_light");
        bind(Star.class,"star_pointer");bind(MkII.class,"orbinaut_launch_base");
        RenderingRegistry.registerEntityRenderingHandler(Spike.class,SpikeRender::new);
    }
    static <T extends Robot> void bind(Class<T> c,String name){
        RenderingRegistry.registerEntityRenderingHandler(c,rm->new RobotRender<T>(rm,name));
    }
    static final class RobotRender<T extends Robot> extends RenderLiving<T>{
        final ResourceLocation skin;
        RobotRender(RenderManager rm,String name){
            super(rm,name.equals("clamer")?new P52Clamer():new P52Orbinaut(),.35f);
            skin=new ResourceLocation("sonicraft:textures/entities/"+name+".png");
        }
        protected ResourceLocation getEntityTexture(T e){return skin;}
    }
    static final class SpikeRender extends Render<Spike>{
        final P52Spike model=new P52Spike();
        SpikeRender(RenderManager rm){super(rm);}
        protected ResourceLocation getEntityTexture(Spike e){return new ResourceLocation("sonicraft:textures/entities/clamer_spikeball.png");}
        public void doRender(Spike e,double x,double y,double z,float yaw,float f){
            GlStateManager.pushMatrix();GlStateManager.translate(x,y+.85,z);GlStateManager.scale(-1,-1,1);
            bindEntityTexture(e);model.render(e,0,0,e.ticksExisted+f,0,0,.0625f);GlStateManager.popMatrix();
        }
    }
}
