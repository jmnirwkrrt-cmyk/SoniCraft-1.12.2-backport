package org.sonicraft.backport;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.*;
import net.minecraftforge.fml.common.network.simpleimpl.*;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.sonicraft.backport.LegacyCharacter.Tails;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P52Lift implements IMessage {
    static final String KEY="SC52Lift";
    private int id;
    public P52Lift(){}
    P52Lift(int target){id=target;}
    public void toBytes(ByteBuf b){b.writeInt(id);}
    public void fromBytes(ByteBuf b){id=b.readInt();}
    public static void register(){EmeraldMenu.NET.registerMessage(Handler.class,P52Lift.class,52,Side.SERVER);}
    public static final class Handler implements IMessageHandler<P52Lift,IMessage>{
        public IMessage onMessage(P52Lift msg,MessageContext ctx){
            EntityPlayerMP p=ctx.getServerHandler().player;
            p.getServerWorld().addScheduledTask(()->request(p,msg.id));
            return null;
        }
    }
    static boolean carrying(LegacyCharacter m){return m instanceof Tails&&m.getEntityData().hasKey(KEY);}
    static void request(EntityPlayerMP p,int id){
        if(id==-58||id==-59){
            if(p.getRidingEntity() instanceof P55Actors.Ride)((P55Actors.Ride)p.getRidingEntity()).pilot(p,id);
            return;
        }
        if(id==-56||id==-57){
            if(!Companions42.carried(p.getHeldItemMainhand()))return;
            NBTTagCompound tag=p.getHeldItemMainhand().getTagCompound();
            if(!tag.hasKey(Companions42.START)||tag.getBoolean("SC53Refuse"))return;
            if(id==-56)p.getEntityData().setLong("SC56Held",p.world.getTotalWorldTime());
            else {tag.removeTag(Companions42.START);tag.removeTag("SC43HugReward");p.inventory.markDirty();}
            return;
        }
        Entity e=p.world.getEntityByID(id);
        if(e instanceof LegacyCharacter.Rouge){P53Friends.barter((LegacyCharacter)e,p);return;}
        if(!(e instanceof Tails)||!SonicraftLegacy.tailsFlight||!p.isEntityAlive()||p.isSpectator()||p.isRiding()||
           p.getDistanceSq(e)>25||!e.isEntityAlive()||e.isBeingRidden()||e.isRiding()||!p.canEntityBeSeen(e))return;
        Tails t=(Tails)e;
        if(!Companions42.ownedBy(t,p)){Companions42.message(p,"tails","sonicraft.lift.friend");return;}
        NBTTagCompound d=t.getEntityData();
        if(t.isAIDisabled()||t.getLeashed()||d.getLong("SC52Rest")>t.world.getTotalWorldTime()||t.isInWater())return;
        AxisAlignedBB room=t.getEntityBoundingBox().expand(0,drop(p)+.6,0).grow(.06,0,.06);
        if(!p.world.getCollisionBoxes(t,room).isEmpty()||t.posY>251){Companions42.message(p,"tails","sonicraft.lift.space");return;}
        if(!p.startRiding(t))return;
        t.setPositionAndUpdate(t.posX,t.posY+drop(p),t.posZ);
        if(t.flight.airborne())t.flight.resetTask();
        t.getNavigator().clearPath();t.setAttackTarget(null);
        d.setInteger(KEY,0);d.setDouble("SC52Top",Math.min(252,t.posY+9));
        t.setNoAI(true);t.setNoGravity(true);t.setFlightPhase(1);seat(t,p);
        t.motionX=t.motionY=t.motionZ=0;t.fallDistance=p.fallDistance=0;
        P52Speech.say(t,p,"lift",true);
    }
    static double drop(Entity p){return Math.max(.4,p.height-.32);}
    public static void seat(Tails t,Entity p){
        if(p.getRidingEntity()==t)p.setPosition(t.posX,t.posY-(t.controlledFlight()?drop(p):-t.getMountedYOffset()),t.posZ);
    }
    static double speed(int ticks,int hover){
        if(hover<0)return .20;
        return ticks-hover<50?0:-.085;
    }
    @SubscribeEvent public static void tick(LivingEvent.LivingUpdateEvent ev){
        if(!(ev.getEntityLiving() instanceof Tails))return;
        Tails t=(Tails)ev.getEntityLiving();
        if(t.world.isRemote||!carrying(t))return;
        NBTTagCompound d=t.getEntityData();
        int ticks=d.getInteger(KEY)+1;d.setInteger(KEY,ticks);
        Entity passenger=t.getPassengers().isEmpty()?null:t.getPassengers().get(0);
        boolean valid=passenger instanceof EntityPlayer&&passenger.isEntityAlive()&&Companions42.ownedBy(t,(EntityPlayer)passenger);
        int hover=d.hasKey("SC52Hover")?d.getInteger("SC52Hover"):-1;
        if(!valid||ticks>110)hover=0;
        if(hover<0&&(ticks>46||t.posY+.2>d.getDouble("SC52Top")||
           !t.world.getCollisionBoxes(t,t.getEntityBoundingBox().expand(0,.24,0).grow(.06,0,.06)).isEmpty())){
            hover=ticks;d.setInteger("SC52Hover",hover);
        }
        double dy=valid?speed(ticks,hover):-.085;
        t.motionX=t.motionZ=0;
        AxisAlignedBB envelope=t.getEntityBoundingBox();
        if(valid){
            EntityPlayer pilot=(EntityPlayer)passenger;
            envelope=envelope.union(pilot.getEntityBoundingBox());
            double yaw=Math.toRadians(pilot.rotationYaw),forward=pilot.moveForward,side=pilot.moveStrafing;
            double scale=.34/Math.max(1,Math.hypot(forward,side));
            double x=(side*Math.cos(yaw)-forward*Math.sin(yaw))*scale,z=(forward*Math.cos(yaw)+side*Math.sin(yaw))*scale;
            if(Double.isFinite(x+z)&&t.world.getCollisionBoxes(t,envelope.expand(x,dy,z)).isEmpty()){
                t.motionX=x;t.motionZ=z;t.rotationYawHead=t.rotationYaw=pilot.rotationYaw;
            }
        }
        t.motionY=dy;t.fallDistance=0;t.velocityChanged=true;
        if(passenger!=null)passenger.fallDistance=0;
        t.setFlightPhase(dy>0?1:dy==0?2:3);
        if((dy<0&&(t.onGround||t.isInWater()||!t.world.getCollisionBoxes(t,envelope.offset(0,-.095,0)).isEmpty()))||
           ticks>3400||t.posY<1||!t.isEntityAlive()){
            double landing=t.posY-(valid?drop(passenger):0);
            t.removePassengers();
            if(valid){passenger.setPositionAndUpdate(t.posX,landing,t.posZ);passenger.fallDistance=0;}t.setNoAI(false);t.setNoGravity(false);t.setFlightPhase(0);
            t.motionY=0;d.removeTag(KEY);d.removeTag("SC52Hover");d.setLong("SC52Rest",t.world.getTotalWorldTime()+100);
        }
    }
}
