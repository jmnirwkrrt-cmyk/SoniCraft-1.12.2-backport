package org.sonicraft.backport;
import net.minecraft.entity.*;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.*;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.nbt.NBTTagCompound;

final class P52Speech {
    static void say(LegacyCharacter m,EntityPlayer p,String situation,boolean force){
        if(p==null||!p.isEntityAlive()||p.isSpectator()||m.getDistanceSq(p)>1024)return;
        long now=m.world.getTotalWorldTime();
        NBTTagCompound state=m.getEntityData(),player=p.getEntityData();
        if(!force&&(state.getLong("SC52Talk")>now||player.getLong("SC52Listen")>now||
           state.getLong("SC52Repeat"+situation)>now))return;
        String id=m.definition().id;
        P54Talk.line(p,id,new TextComponentTranslation("sonicraft.say."+id+"."+situation));
        player.setLong("SC52Listen",now+80);state.setLong("SC52Talk",now+140);
        state.setLong("SC52Repeat"+situation,now+900);
    }
    static void tick(LegacyCharacter m,EntityPlayer friend,P50Rad rad){
        EntityPlayer p=friend!=null?friend:m.world.getClosestPlayerToEntity(m,10);
        if(p==null||m.getDistanceSq(p)>1024)return;
        PotionEffect water=m.getActivePotionEffect(MobEffects.WATER_BREATHING);
        String line=null;
        if(m.getAir()<100||m.isInWater()&&water!=null&&water.getDuration()<160||
           P51Life.show(m)&&(P52Warp.low(m)||!P51Life.suit(m.getItemStackFromSlot(net.minecraft.inventory.EntityEquipmentSlot.HEAD))))line="air";
        else if(rad.sick||rad.urgent)line="rad";
        else if(m.getHealth()<=m.getMaxHealth()*.35f||m.isBurning())line="help";
        else if(friend!=null&&p.getEntityData().getBoolean("DeathsDoor_onDeathsDoor"))line="rescue";
        else if(m.getAttackTarget()!=null&&m.getAttackTarget().isEntityAlive())line="enemy";
        else if(m.ticksExisted%60<20){
            for(EntityLivingBase target:m.world.getEntitiesWithinAABB(EntityLivingBase.class,m.getEntityBoundingBox().grow(10))){
                if(target!=m&&target.isEntityAlive()&&(target instanceof IMob||target instanceof GroundBadnik||target instanceof SoniBoss)
                   &&m.canEntityBeSeen(target)&&!Companions42.protectedTarget(m,target)){line="enemy";break;}
            }
            if(line==null&&!(m instanceof P53Actors.Tangle)&&friend!=null&&m.getDistanceSq(p)<36&&m.getRNG().nextInt(70)==0)line="calm";
        }
        if(line!=null)say(m,p,line,false);
    }
}
