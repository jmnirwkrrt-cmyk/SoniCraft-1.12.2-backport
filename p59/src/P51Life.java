package org.sonicraft.backport;
import java.lang.reflect.Method;
import net.minecraft.block.material.Material;
import net.minecraft.entity.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.*;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.network.datasync.*;
import net.minecraft.potion.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P51Life {
    static final EntityEquipmentSlot[] SLOTS={EntityEquipmentSlot.HEAD,EntityEquipmentSlot.CHEST,EntityEquipmentSlot.LEGS,EntityEquipmentSlot.FEET};
    // Allocate only after the superclass data parameters have been registered.
    private static final class Keys {
        static final DataParameter<Boolean> SHOW=EntityDataManager.createKey(LegacyCharacter.class,DataSerializers.BOOLEAN);
    }
    static final String AWAY="SC51Emergency";
    static Method handler,atmosphere,breathable;
    static Class<?> armor;
    static {
        try{
            String path="zmaster587.advancedRocketry.";
            armor=Class.forName(path+"armor.ItemSpaceArmor",false,LegacyCharacter.class.getClassLoader());
            Class<?> c=Class.forName(path+"atmosphere.AtmosphereHandler",false,LegacyCharacter.class.getClassLoader());
            handler=c.getMethod("getOxygenHandler",int.class);
            atmosphere=c.getMethod("getAtmosphereType",Entity.class);
            breathable=Class.forName(path+"api.IAtmosphere",false,LegacyCharacter.class.getClassLoader()).getMethod("isBreathable");
        }catch(ReflectiveOperationException|LinkageError ignored){breathable=null;}
    }
    static boolean suit(ItemStack stack){
        return P52Warp.piece(stack)||armor!=null&&stack.getItem() instanceof ItemArmor&&armor.isInstance(stack.getItem());
    }
    public static void reserve(){if(Keys.SHOW==null)throw new IllegalStateException();}
    static void init(LegacyCharacter m){m.getDataManager().register(Keys.SHOW,false);}
    static boolean show(LegacyCharacter m){return Boolean.TRUE.equals(m.getDataManager().get(Keys.SHOW));}
    static void updateSuit(LegacyCharacter m){
        if(m.ticksExisted%10!=0)return;
        boolean worn=false,hostile=false;
        for(EntityEquipmentSlot s:SLOTS)if(suit(m.getItemStackFromSlot(s))){worn=true;break;}
        if(worn&&breathable!=null)try{
            Object h=handler.invoke(null,m.dimension);
            Object a=h==null?null:atmosphere.invoke(h,m);
            // AR processes equipped stacks and oxygen itself. Calling isImmune here would charge twice.
            hostile=a!=null&&!((Boolean)breathable.invoke(a));
        }catch(ReflectiveOperationException|LinkageError ignored){}
        if(worn&&!hostile)hostile=P52Warp.vacuum(m);
        if(hostile!=show(m))m.getDataManager().set(Keys.SHOW,hostile);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void equip(PlayerInteractEvent.EntityInteract ev){
        if(!(ev.getTarget() instanceof LegacyCharacter)||ev.getHand()!=EnumHand.MAIN_HAND)return;
        LegacyCharacter m=(LegacyCharacter)ev.getTarget();
        EntityPlayer p=ev.getEntityPlayer();
        if(p.isSpectator()||!Companions42.mobian(m)||!Companions42.ownedBy(m,p))return;
        ItemStack stack=p.getHeldItemMainhand();
        PotionEffect water=null;
        if(stack.getItem()==Items.POTIONITEM)for(PotionEffect e:PotionUtils.getEffectsFromStack(stack))
            if(e.getPotion()==MobEffects.WATER_BREATHING)water=e;
        EntityEquipmentSlot slot=null;
        if(suit(stack))slot=((ItemArmor)stack.getItem()).armorType;
        else if(P52Warp.bottle(stack))slot=EntityEquipmentSlot.OFFHAND;
        else if(p.isSneaking()&&stack.isEmpty()&&P52Warp.bottle(m.getHeldItemOffhand()))slot=EntityEquipmentSlot.OFFHAND;
        else if(p.isSneaking()&&stack.isEmpty())for(EntityEquipmentSlot s:SLOTS)
            if(suit(m.getItemStackFromSlot(s))){slot=s;break;}
        if(water==null&&slot==null)return;
        ev.setCanceled(true);ev.setCancellationResult(EnumActionResult.SUCCESS);
        if(m.world.isRemote)return;
        if(water!=null){
            PotionEffect old=m.getActivePotionEffect(MobEffects.WATER_BREATHING);
            if(old!=null&&old.getDuration()>=water.getDuration())return;
            m.addPotionEffect(new PotionEffect(water));
            if(!p.capabilities.isCreativeMode){
                stack.shrink(1);p.inventory.placeItemBackInInventory(p.world,new ItemStack(Items.GLASS_BOTTLE));
            }
            m.playSound(SoundEvents.ENTITY_GENERIC_DRINK,1,1);
        }else{
            ItemStack old=m.getItemStackFromSlot(slot);
            if(!old.isEmpty()&&!suit(old)&&!P52Warp.bottle(old))return;
            ItemStack replacement=stack.isEmpty()?ItemStack.EMPTY:stack.splitStack(1);
            m.setItemStackToSlot(slot,replacement);
            m.setDropChance(slot,replacement.isEmpty()?.085f:2f);
            if(!old.isEmpty())p.inventory.placeItemBackInInventory(p.world,old);
            m.playSound(SoundEvents.ITEM_ARMOR_EQUIP_IRON,1,1);
        }
    }
    static boolean timeToRise(int left,int depth){return left<Math.max(160,depth*12+80);}
    static boolean water(LegacyCharacter m){
        if(!m.isInWater()||m.isRiding())return false;
        PotionEffect effect=m.getActivePotionEffect(MobEffects.WATER_BREATHING);
        int left=effect==null?0:effect.getDuration();
        int depth=0;
        BlockPos eye=new BlockPos(m.posX,m.posY+m.getEyeHeight(),m.posZ);
        while(depth<128&&m.world.getBlockState(eye.up(depth)).getMaterial()==Material.WATER)depth++;
        boolean ascend=timeToRise(left,depth);
        if(ascend&&depth>0){
            m.motionY=Math.max(m.motionY,.2);
            if(!m.world.isAirBlock(eye.up(depth))){
                for(int r=1;r<=5;r++)for(EnumFacing dir:EnumFacing.HORIZONTALS){
                    BlockPos side=eye.offset(dir,r);
                    if(m.world.isBlockLoaded(side)&&m.world.isAirBlock(side.up(depth))){
                        m.motionX=dir.getXOffset()*.14;m.motionZ=dir.getZOffset()*.14;return true;
                    }
                }
            }
            return true;
        }
        if(!Companions42.follows(m)||m.getEntityData().getBoolean("SC51SeekSafety"))return false;
        java.util.UUID id=Companions42.owner(m);
        EntityPlayer p=id==null?null:m.world.getPlayerEntityByUUID(id);
        if(p==null||!p.isEntityAlive()||!p.isInWater()||m.getDistanceSq(p)>1024)return false;
        if(ascend&&p.isInsideOfMaterial(Material.WATER)){m.motionY=.05;return true;}
        if(ascend)return false;
        Vec3d v=p.getPositionVector().subtract(m.getPositionVector());
        m.getNavigator().clearPath();
        m.getLookHelper().setLookPositionWithEntity(p,30,30);
        Vec3d drive=v.lengthSquared()>2.25?v.normalize().scale(.18):Vec3d.ZERO;
        m.motionX=drive.x;m.motionY=drive.y;m.motionZ=drive.z;
        return true;
    }
}
