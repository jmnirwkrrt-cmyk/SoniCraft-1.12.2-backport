package org.sonicraft.backport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import static net.minecraft.client.renderer.GlStateManager.*;

public final class P51Client {
    boolean holding;
    @SubscribeEvent public void held(net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent e){
        if(e.phase!=net.minecraftforge.fml.common.gameevent.TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.player==null){holding=false;return;}
        if(mc.currentScreen==null&&mc.player.getRidingEntity() instanceof P55Actors.Ride&&mc.player.ticksExisted%3==0){
            P55Actors.Ride ride=(P55Actors.Ride)mc.player.getRidingEntity();
            if(ride.id.endsWith("cyclone")){
                if(mc.gameSettings.keyBindJump.isKeyDown())EmeraldMenu.NET.sendToServer(new P52Lift(-58));
                if(mc.gameSettings.keyBindAttack.isKeyDown())EmeraldMenu.NET.sendToServer(new P52Lift(-59));
            }
        }
        boolean down=mc.currentScreen==null&&mc.gameSettings.keyBindUseItem.isKeyDown()&&Companions42.carried(mc.player.getHeldItemMainhand());
        if(holding&&!down||down&&mc.player.ticksExisted%4==0)EmeraldMenu.NET.sendToServer(new P52Lift(down?-56:-57));
        holding=down;
    }
    @SubscribeEvent public void pick(net.minecraftforge.client.event.MouseEvent e){
        if(e.getButton()!=2||!e.isButtonstate())return;
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.currentScreen!=null||mc.player==null||mc.objectMouseOver==null||!(mc.objectMouseOver.entityHit instanceof LegacyCharacter.Tails||mc.objectMouseOver.entityHit instanceof LegacyCharacter.Rouge))return;
        e.setCanceled(true);EmeraldMenu.NET.sendToServer(new P52Lift(mc.objectMouseOver.entityHit.getEntityId()));
    }
    public static void install(){
        P52Render.install();
        P55Model.install();
        P55Render.install();
        RenderingRegistry.registerEntityRenderingHandler(P54Studio.Popcorn.class,rm->new RenderSnowball<P54Studio.Popcorn>(rm,Item.REGISTRY.getObject(new ResourceLocation("sonicraft:piece_of_popcorn")),Minecraft.getMinecraft().getRenderItem()));
        P53CritterRender.install();
        RenderingRegistry.registerEntityRenderingHandler(P53Guide.Orb.class,m->new net.minecraft.client.renderer.entity.RenderSnowball<P53Guide.Orb>(m,P53Guide.TOTEM,Minecraft.getMinecraft().getRenderItem()));
        RenderingRegistry.registerEntityRenderingHandler(P51Shop.Trader.class,TraderRender::new);
        MinecraftForge.EVENT_BUS.register(new P51Client());
    }
    static Object screen(EntityPlayer p,Entity e){return new Screen(new P51Shop.ShopContainer(p,e));}
    static final class TraderRender extends RenderLiving<P51Shop.Trader>{
        TraderRender(RenderManager rm){super(rm,new P51Chao(),.25f);}
        protected ResourceLocation getEntityTexture(P51Shop.Trader t){
            return new ResourceLocation("sonicraft:textures/entities/chao_black_market.png");
        }
    }
    static final class Screen extends GuiContainer {
        final P51Shop.ShopContainer shop;
        final ItemStack[] items=new ItemStack[12];
        Screen(P51Shop.ShopContainer s){
            super(s);shop=s;xSize=338;ySize=200;
            for(int i=0;i<12;i++)items[i]=P51Shop.product(i);
        }
        public void initGui(){
            super.initGui();
            for(int i=0;i<12;i++)buttonList.add(new GuiButton(i,guiLeft+33+81*(i/6),guiTop+24+27*(i%6),40,20,""+P51Shop.PRICES[i]));
        }
        protected void actionPerformed(GuiButton b){if(b.enabled)mc.playerController.sendEnchantPacket(shop.windowId,b.id);}
        protected void drawGuiContainerBackgroundLayer(float t,int x,int y){
            color(1,1,1,1);
            mc.getTextureManager().bindTexture(new ResourceLocation("sonicraft:textures/screens/black_market_gui.png"));
            drawModalRectWithCustomSizedTexture(guiLeft,guiTop,0,0,338,200,338,200);
            String[] icons={"carved_pumpkin","skull","oak_log","melon"};
            int[] ids={1,2,5,8};
            for(int j=0;j<4;j++){
                mc.getTextureManager().bindTexture(new ResourceLocation("sonicraft:textures/screens/black_market_gui_"+icons[j]+".png"));
                drawModalRectWithCustomSizedTexture(guiLeft+7+81*(ids[j]/6),guiTop+25+27*(ids[j]%6),0,0,16,16,16,16);
            }
            drawCenteredString(fontRenderer,I18n.format("sonicraft.market.pay"),guiLeft+249,guiTop+33,0xffffff);
            ItemStack s=shop.payment.getStackInSlot(0);
            for(GuiButton b:buttonList)b.enabled=!items[b.id].isEmpty()&&P51Shop.ring(s)&&s.getCount()>=P51Shop.PRICES[b.id];
        }
        public void drawScreen(int x,int y,float t){
            drawDefaultBackground();super.drawScreen(x,y,t);renderHoveredToolTip(x,y);
            for(int i=0;i<12;i++)if(isPointInRegion(6+81*(i/6),24+27*(i%6),68,20,x,y)&&!items[i].isEmpty())
                renderToolTip(items[i],x,y);
        }
    }
    private final ModelBiped outer=new ModelBiped(1.05f),inner=new ModelBiped(.6f);
    @SubscribeEvent public void suits(RenderWorldLastEvent ev){
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.world==null||mc.player==null)return;
        RenderManager rm=mc.getRenderManager();
        float f=ev.getPartialTicks();
        for(Entity entity:mc.world.loadedEntityList){
            if(!(entity instanceof LegacyCharacter)||entity.isInvisible()||entity.getDistanceSq(mc.player)>4096)continue;
            LegacyCharacter m=(LegacyCharacter)entity;
            if((m instanceof P53Actors.Whisper||m instanceof LegacyCharacter.Shadow)&&!m.getHeldItemMainhand().isEmpty()){
                pushMatrix();
                try{
                    translate(m.lastTickPosX+(m.posX-m.lastTickPosX)*f-rm.viewerPosX,m.lastTickPosY+(m.posY-m.lastTickPosY)*f-rm.viewerPosY+m.height*.56,m.lastTickPosZ+(m.posZ-m.lastTickPosZ)*f-rm.viewerPosZ);
                    rotate(-m.rotationYawHead,0,1,0);rotate(m.rotationPitch,1,0,0);translate(-.22,0,.37);
                    rotate(-90,1,0,0);rotate(180,0,1,0);scale(.8,.8,.8);
                    mc.getItemRenderer().renderItemSide(m,m.getHeldItemMainhand(),net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND,false);
                }finally{popMatrix();}
            }
            if(!P51Life.show(m))continue;
            float s=m.height/1.83f;
            pushMatrix();
            translate(m.lastTickPosX+(m.posX-m.lastTickPosX)*f-rm.viewerPosX,
                      m.lastTickPosY+(m.posY-m.lastTickPosY)*f-rm.viewerPosY,
                      m.lastTickPosZ+(m.posZ-m.lastTickPosZ)*f-rm.viewerPosZ);
            rotate(180-m.renderYawOffset,0,1,0);scale(-s,-s,s);translate(0,-1.501,0);
            enableRescaleNormal();enableDepth();disableCull();RenderHelper.enableStandardItemLighting();
            int light=m.getBrightnessForRender();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,light&65535,light>>16);
            for(EntityEquipmentSlot slot:P51Life.SLOTS){
                ItemStack stack=m.getItemStackFromSlot(slot);
                if(!P51Life.suit(stack))continue;
                ModelBiped model=slot==EntityEquipmentSlot.LEGS?inner:outer;
                model.setVisible(false);
                switch(slot){
                    case HEAD:model.bipedHead.showModel=model.bipedHeadwear.showModel=true;break;
                    case CHEST:model.bipedBody.showModel=model.bipedLeftArm.showModel=model.bipedRightArm.showModel=true;break;
                    case LEGS:model.bipedBody.showModel=true;
                    case FEET:model.bipedLeftLeg.showModel=model.bipedRightLeg.showModel=true;break;
                    default:break;
                }
                for(String layer:new String[]{null,"overlay"}){
                    if(layer!=null&&P52Warp.piece(stack))continue;
                    String tex=stack.getItem().getArmorTexture(stack,m,slot,layer);
                    if(tex==null)continue;
                    mc.getTextureManager().bindTexture(new ResourceLocation(tex));
                    int tint=layer==null&&!P52Warp.piece(stack)?((ItemArmor)stack.getItem()).getColor(stack):0xffffff;
                    color(((tint>>16)&255)/255f,((tint>>8)&255)/255f,(tint&255)/255f,1);
                    model.render(m,m.limbSwing,m.limbSwingAmount,m.ticksExisted+f,m.rotationYawHead-m.renderYawOffset,m.rotationPitch,.0625f);
                }
            }
            RenderHelper.disableStandardItemLighting();enableCull();disableRescaleNormal();color(1,1,1,1);popMatrix();
        }
    }
}
