package org.sonicraft.backport;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.*;
import net.minecraft.init.*;
import net.minecraft.inventory.*;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.common.registry.*;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P51Shop implements IGuiHandler {
    static final int GUI=5101;
    static final int[] PRICES={35,5,15,15,10,5,5,15,5,45,64,64};
    final EmeraldMenu gems=new EmeraldMenu();
    static ItemStack product(int i){
        switch(i){
          case 0:return P50World.stack("chao_egg",1);
          case 1:return new ItemStack(Blocks.PUMPKIN);
          case 2:return new ItemStack(Items.SKULL);
          case 3:return P50World.stack("red_chao_fruit",1);
          case 4:return new ItemStack(Items.FLOWER_POT);
          case 5:return new ItemStack(Blocks.LOG);
          case 6:return new ItemStack(Items.APPLE);
          case 7:return new ItemStack(Items.BUCKET);
          case 8:return new ItemStack(Blocks.MELON_BLOCK);
          case 9:return new ItemStack(Items.NAME_TAG);
          case 10:return P50World.stack("speed_shoes_boots",1);
          case 11:return P50World.stack("piko_piko_hammer",1);
          default:return ItemStack.EMPTY;
        }
    }
    @SubscribeEvent public static void register(RegistryEvent.Register<EntityEntry> e){
        e.getRegistry().register(EntityEntryBuilder.<Trader>create().entity(Trader.class)
            .id(new ResourceLocation(P50World.TRADER),751).name("sonicraft.black_market_chao")
            .tracker(64,3,true).egg(0x29334e,0x62d8ff).build());
    }
    public static final class Trader extends EntityCreature {
        public Trader(World w){super(w);setSize(.55f,.95f);enablePersistence();}
        protected void initEntityAI(){tasks.addTask(0,new EntityAIWatchClosest(this,EntityPlayer.class,6f));}
        protected boolean canDespawn(){return false;}
        public boolean canBeLeashedTo(EntityPlayer p){return false;}
        public boolean canBePushed(){return false;}
        public boolean processInteract(EntityPlayer p,EnumHand hand){
            if(!world.isRemote&&hand==EnumHand.MAIN_HAND&&!p.isSpectator()){
                p.openGui(SonicraftLegacy.instance,GUI,world,getEntityId(),0,0);
                if(p instanceof EntityPlayerMP&&p.openContainer instanceof ShopContainer){
                    EntityPlayerMP player=(EntityPlayerMP)p;
                    net.minecraft.advancements.Advancement badge=player.getServerWorld().getAdvancementManager()
                        .getAdvancement(new ResourceLocation("sonicraft:black_market_advancement"));
                    if(badge!=null)player.getAdvancements().grantCriterion(badge,"black_market_advancement_0");
                }
            }
            return true;
        }
    }
    @SubscribeEvent public static void upgrade(PlayerInteractEvent.EntityInteract event){
        if(!(event.getTarget() instanceof EntityVillager)||event.getHand()!=EnumHand.MAIN_HAND)return;
        EntityVillager old=(EntityVillager)event.getTarget();
        if(!"Chao Black Market".equals(old.getCustomNameTag())||!old.isAIDisabled()||!old.isEntityAlive())return;
        event.setCanceled(true);event.setCancellationResult(EnumActionResult.SUCCESS);
        if(old.world.isRemote||old.isTrading()||event.getEntityPlayer().isSpectator())return;
        net.minecraft.nbt.NBTTagList offers=old.writeToNBT(new net.minecraft.nbt.NBTTagCompound()).getCompoundTag("Offers").getTagList("Recipes",10);
        if(offers.tagCount()!=4||!"sonicraft:chao_egg".equals(offers.getCompoundTagAt(3).getCompoundTag("sell").getString("id")))return;
        Trader t=new Trader(old.world);t.copyLocationAndAnglesFrom(old);
        if(old.world.spawnEntity(t)){old.setDead();t.processInteract(event.getEntityPlayer(),event.getHand());}
    }
    public Object getServerGuiElement(int id,EntityPlayer p,World w,int x,int y,int z){
        if(id!=GUI)return gems.getServerGuiElement(id,p,w,x,y,z);
        Entity e=w.getEntityByID(x);
        return e instanceof Trader&&e.getDistanceSq(p)<=36?new ShopContainer(p,e):null;
    }
    public Object getClientGuiElement(int id,EntityPlayer p,World w,int x,int y,int z){
        if(id!=GUI)return gems.getClientGuiElement(id,p,w,x,y,z);
        return P51Client.screen(p,w.getEntityByID(x));
    }
    static boolean ring(ItemStack s){return !s.isEmpty()&&new ResourceLocation("sonicraft","gold_ring").equals(s.getItem().getRegistryName());}
    static final class ShopContainer extends Container {
        final InventoryBasic payment=new InventoryBasic("Rings",true,1);
        final Entity trader;
        ShopContainer(EntityPlayer p,Entity t){
            trader=t;
            addSlotToContainer(new Slot(payment,0,241,70){
                public boolean isItemValid(ItemStack s){return ring(s);}
            });
            for(int row=0;row<3;row++)for(int col=0;col<9;col++)
                addSlotToContainer(new Slot(p.inventory,9+9*row+col,169+18*col,115+18*row));
            for(int col=0;col<9;col++)addSlotToContainer(new Slot(p.inventory,col,169+18*col,174));
        }
        public boolean canInteractWith(EntityPlayer p){
            return trader instanceof Trader&&trader.isEntityAlive()&&p.isEntityAlive()&&!p.isSpectator()&&p.world==trader.world&&p.getDistanceSq(trader)<=36;
        }
        public ItemStack transferStackInSlot(EntityPlayer p,int i){
            if(i<0||i>=inventorySlots.size())return ItemStack.EMPTY;
            Slot s=getSlot(i);ItemStack stack=s.getStack(),copy=stack.copy();
            if(stack.isEmpty()||!(i==0?mergeItemStack(stack,1,37,true):ring(stack)&&mergeItemStack(stack,0,1,false)))return ItemStack.EMPTY;
            if(stack.isEmpty())s.putStack(ItemStack.EMPTY);else s.onSlotChanged();
            return copy;
        }
        public boolean enchantItem(EntityPlayer p,int i){
            if(p.world.isRemote||p.openContainer!=this||!canInteractWith(p)||i<0||i>=PRICES.length)return false;
            ItemStack money=payment.getStackInSlot(0);
            if(!ring(money)||money.getCount()<PRICES[i])return false;
            ItemStack item=product(i);
            if(item.isEmpty())return false;
            payment.decrStackSize(0,PRICES[i]);
            p.inventory.placeItemBackInInventory(p.world,item);
            p.world.playSound(null,trader.getPosition(),SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,SoundCategory.NEUTRAL,.5f,1.4f);
            detectAndSendChanges();return true;
        }
        public void onContainerClosed(EntityPlayer p){
            super.onContainerClosed(p);
            if(!p.world.isRemote)clearContainer(p,p.world,payment);
        }
    }
}
