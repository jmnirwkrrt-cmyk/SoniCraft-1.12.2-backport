package org.sonicraft.backport;
import java.lang.reflect.*;
import net.minecraft.entity.*;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P52Warp {
    static Class<?> suit,tank,event;
    private static Method atmosphere,remaining,consume,duration;
    private static Field type;
    static {
        try{
            String wd="cr0s.warpdrive.";
            suit=Class.forName(wd+"item.ItemWarpArmor",false,LegacyCharacter.class.getClassLoader());
            tank=Class.forName(wd+"api.IAirContainerItem",false,LegacyCharacter.class.getClassLoader());
            remaining=tank.getMethod("getCurrentAirStorage",ItemStack.class);
            duration=tank.getMethod("getAirTicksPerConsumption",ItemStack.class);
            consume=tank.getMethod("consumeAir",ItemStack.class);
            atmosphere=Class.forName(wd+"data.CelestialObjectManager",false,LegacyCharacter.class.getClassLoader()).getMethod("hasAtmosphere",World.class,int.class,int.class);
            event=Class.forName("zmaster587.advancedRocketry.api.event.AtmosphereEvent$AtmosphereTickEvent",false,LegacyCharacter.class.getClassLoader());
            type=event.getField("atmosphere");
        }catch(ReflectiveOperationException|LinkageError ignored){}
    }
    static boolean piece(ItemStack s){return suit!=null&&suit.isInstance(s.getItem());}
    static boolean bottle(ItemStack s){return tank!=null&&tank.isInstance(s.getItem());}
    static boolean vacuum(LegacyCharacter m){
        try{return atmosphere!=null&&!((Boolean)atmosphere.invoke(null,m.world,m.getPosition().getX(),m.getPosition().getZ()));}
        catch(ReflectiveOperationException ignored){return false;}
    }
    static boolean sealed(LegacyCharacter m){
        for(EntityEquipmentSlot slot:P51Life.SLOTS)if(!piece(m.getItemStackFromSlot(slot)))return false;
        return true;
    }
    static boolean low(LegacyCharacter m){
        if(m.getEntityData().getLong("SC52AirCheck")<=m.world.getTotalWorldTime())return false;
        if(!sealed(m))return true;
        ItemStack s=m.getHeldItemOffhand();
        try{return !bottle(s)||remaining==null||((Number)remaining.invoke(s.getItem(),s)).intValue()<2;}
        catch(ReflectiveOperationException ignored){return true;}
    }
    // AR's atmosphere tick targets EntityLivingBase. WarpDrive's own non-player breathing remains native.
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void breathe(EntityEvent e){
        if(e.getClass()!=event||type==null||!(e.getEntity() instanceof LegacyCharacter))return;
        LegacyCharacter m=(LegacyCharacter)e.getEntity();
        if(m.world.isRemote||!piece(m.getItemStackFromSlot(EntityEquipmentSlot.HEAD))||!Companions42.mobian(m))return;
        try{
            Object a=type.get(e);
            String name=a.getClass().getSimpleName();
            if(!name.equals("AtmosphereVacuum")&&!name.equals("AtmosphereNoOxygen")&&!name.equals("AtmosphereLowOxygen"))return;
            long now=m.world.getTotalWorldTime();
            m.getEntityData().setLong("SC52AirCheck",now+40);
            if(!sealed(m))return;
            if(m.getEntityData().getLong("SC52Air")<=now){
                ItemStack s=m.getHeldItemOffhand();
                if(!bottle(s)||((Number)remaining.invoke(s.getItem(),s)).intValue()<=0)return;
                int ticks=((Number)duration.invoke(s.getItem(),s)).intValue();
                if(ticks<=0)return;
                ItemStack next=(ItemStack)consume.invoke(s.getItem(),s.copy());
                if(next==null)return;
                m.setItemStackToSlot(EntityEquipmentSlot.OFFHAND,next);
                m.getEntityData().setLong("SC52Air",now+ticks);
            }
            e.setCanceled(true);
        }catch(ReflectiveOperationException|LinkageError ignored){}
    }
}
