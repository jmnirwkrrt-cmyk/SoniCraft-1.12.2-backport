package org.sonicraft.backport;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import static org.sonicraft.backport.Companions42.*;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P50 extends EntityAIBase {
    static final String MODE="SC50Mode", X="SC50X", Y="SC50Y", Z="SC50Z", DIM="SC50Dim";
    static final String[] names={"wander","hold","guard","follow"};
    final LegacyCharacter mob;
    final P50Rad rad=new P50Rad();
    Vec3d goal;
    int nextSpeech;
    int nextCheck, nextDodge, nextHit;
    boolean freeze;
    P50(LegacyCharacter m){mob=m;setMutexBits(7);}
    public static void install(LegacyCharacter m,EntityAITasks tasks,EntityAITasks targets){
        P51Life.init(m);if(mobian(m)){tasks.addTask(-1,new P50(m));tasks.addTask(2,new Follow(m));targets.addTask(0,new Defend(m));}
    }
    static int mode(LegacyCharacter m){
        if(follows(m))return 3;
        int n=m.getEntityData().getInteger(MODE);
        return n==1||n==2?n:0;
    }
    static void anchor(LegacyCharacter m){
        NBTTagCompound d=m.getEntityData();
        d.setDouble(X,m.posX);d.setDouble(Y,m.posY);d.setDouble(Z,m.posZ);d.setInteger(DIM,m.dimension);
    }
    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void order(PlayerInteractEvent.EntityInteract event){
        EntityPlayer p=event.getEntityPlayer();
        if(!(event.getTarget() instanceof LegacyCharacter)||event.getHand()!=EnumHand.MAIN_HAND||
            !p.getHeldItemMainhand().isEmpty()||p.isSneaking())return;
        LegacyCharacter m=(LegacyCharacter)event.getTarget();
        if(!mobian(m)||!ownedBy(m,p))return;
        event.setCanceled(true);event.setCancellationResult(EnumActionResult.SUCCESS);
        if(p.world.isRemote)return;
        int n=(mode(m)+1)%4;
        m.getEntityData().setBoolean(FOLLOW,n==3);
        m.getEntityData().setInteger(MODE,n);
        m.getEntityData().removeTag(P51Life.AWAY);anchor(m);m.getNavigator().clearPath();
        if(n==1){m.setAttackTarget(null);m.setRevengeTarget(null);}
        message(p,m.definition().id,"sonicraft.order."+m.definition().id+"."+names[n]);
    }
    public static void after(LegacyCharacter m){
        if(m.world.isRemote||!mobian(m)||!m.isEntityAlive())return;
        if(m.ticksExisted%600==0&&owner(m)==null)P56Friends.record(m,false);
        P51Life.updateSuit(m);
        P53Friends.tick(m);
        if(P52Lift.carrying(m))return;
        if(P51Life.water(m)||m.getEntityData().getBoolean(P51Life.AWAY))return;
        NBTTagCompound d=m.getEntityData();
        if(d.getInteger(MODE)!=1||m.isRiding()||!m.isEntityAlive()||m.world.isRemote)return;
        if(d.getInteger(DIM)!=m.dimension||m.getDistanceSq(d.getDouble(X),d.getDouble(Y),d.getDouble(Z))>64)anchor(m);
        if(m.getDistanceSq(d.getDouble(X),d.getDouble(Y),d.getDouble(Z))>0.0001){
            AxisAlignedBB box=m.getEntityBoundingBox().offset(d.getDouble(X)-m.posX,d.getDouble(Y)-m.posY,d.getDouble(Z)-m.posZ);
            if(m.world.getCollisionBoxes(m,box).isEmpty())m.setPosition(d.getDouble(X),d.getDouble(Y),d.getDouble(Z));
            else anchor(m);
        }
        m.motionX=m.motionY=m.motionZ=0;m.fallDistance=0;
    }
    boolean enemy(EntityLivingBase t){
        return t!=null&&t.isEntityAlive()&&!protectedTarget(mob,t)&&!mob.isOnSameTeam(t)&&
            (!(t instanceof EntityPlayer)||!((EntityPlayer)t).capabilities.disableDamage);
    }
    boolean decide(){
        goal=null;freeze=false;
        UUID id=owner(mob);
        EntityPlayer p=id==null?null:mob.world.getPlayerEntityByUUID(id);
        if(mob.ticksExisted>=nextSpeech){nextSpeech=mob.ticksExisted+20;P52Speech.tick(mob,p,rad);}
        int n=id==null?0:mode(mob);
        NBTTagCompound d=mob.getEntityData();
        boolean hold=n==1;
        if(p!=null&&p.isEntityAlive()&&p.getEntityData().getBoolean("DeathsDoor_onDeathsDoor")&&
           (n==3||mob.getDistanceSq(p)<=144)&&mob.getDistanceSq(p)<=4096){
            if(mob.getDistanceSq(p)<9&&mob.canEntityBeSeen(p)){
                if(p.getHealth()<1)p.heal(6);
                freeze=true;return true;
            }
            if(!hold){
                if(n==3&&mob.getDistanceSq(p)>256&&!mob.getLeashed())safePosition(mob,p,true);
                goal=p.getPositionVector();return true;
            }
        }
        boolean emergency=rad.respond(mob,id!=null,p,hold);
        if(emergency) d.setBoolean("SC51SeekSafety",true);
        else d.removeTag("SC51SeekSafety");
        if(hold&&rad.urgent)d.setBoolean(P51Life.AWAY,true);
        if(emergency){goal=rad.goal;freeze=goal==null;return true;}
        if(hold&&d.getBoolean(P51Life.AWAY)){
            if(mob.dimension!=d.getInteger(DIM))anchor(mob);
            if(rad.urgent||mob.ticksExisted<rad.safeAfter){freeze=true;return true;}
            Vec3d home=new Vec3d(d.getDouble(X),d.getDouble(Y),d.getDouble(Z));
            if(home.squareDistanceTo(mob.getPositionVector())>1){goal=home;return true;}
            d.removeTag(P51Life.AWAY);
        }
        if(hold){mob.setAttackTarget(null);freeze=true;return true;}
        if(n==3&&p!=null&&p.isInWater()&&mob.isInWater()){
            freeze=true;return true;
        }
        Vec3d away=P56Friends.evade(mob);if(away!=null){goal=away;return true;}
        if(d.getLong("SC53Hug")>mob.world.getTotalWorldTime()&&mob.isBeingRidden()){freeze=true;return true;}
        if(dodge(id))return true;
        if(mob instanceof P53Actors.Whisper&&enemy(mob.getAttackTarget())){
            EntityLivingBase focus=mob.getAttackTarget();
            double range=mob.getDistanceSq(focus);
            if(range>=9&&range<=900&&mob.canEntityBeSeen(focus)&&(n!=2||focus.getDistanceSq(d.getDouble(X),d.getDouble(Y),d.getDouble(Z))<400)){
                mob.getLookHelper().setLookPositionWithEntity(focus,90,90);freeze=true;return true;
            }
        }
        if(mob instanceof P53Actors.Tangle&&p!=null&&p.isEntityAlive()&&!p.isRiding()&&!p.isSneaking()&&mob.getAttackTarget()==null&&n!=2&&mob.canEntityBeSeen(p)){
            double dist=mob.getDistanceSq(p);long now=mob.world.getTotalWorldTime();
            if(dist<36&&now>d.getLong("SC53Next")&&mob.getRNG().nextInt(115)==0){
                d.setLong("SC53Approach",now+80);d.setLong("SC53Next",now+600);
            }
            if(d.getLong("SC53Approach")>now){
                if(dist>1.55){goal=p.getPositionVector();return true;}
                d.removeTag("SC53Approach");
                if(!mob.isBeingRidden()&&!p.capabilities.isFlying&&!p.isInWater()&&!p.isSpectator()&&
                   p.world.getCollisionBoxes(p,p.getEntityBoundingBox().offset(mob.posX-p.posX,mob.posY+mob.getMountedYOffset()-p.posY,mob.posZ-p.posZ)).isEmpty()
                   &&p.startRiding(mob,true))d.setUniqueId("SC54Passenger",p.getUniqueID());else return false;
                P52Speech.say(mob,p,"calm",true);d.setLong("SC53Hug",now+35);
                mob.world.setEntityState(mob,(byte)97);particles(mob,EnumParticleTypes.HEART);
            }
            if(d.getLong("SC53Hug")>now&&dist<4){
                mob.faceEntity(p,180,90);freeze=true;return true;
            }
        }
        if(n!=2)return false;
        if(d.getInteger(DIM)!=mob.dimension)anchor(mob);
        Vec3d home=new Vec3d(d.getDouble(X),d.getDouble(Y),d.getDouble(Z));
        EntityLivingBase t=mob.getRevengeTarget();
        if(!enemy(t)||mob.getDistanceSq(t)>256)t=mob.getAttackTarget();
        if(!enemy(t)||home.squareDistanceTo(t.getPositionVector())>400){
            t=null;double best=144;
            for(EntityLivingBase a:mob.world.getEntitiesWithinAABB(EntityLivingBase.class,mob.getEntityBoundingBox().grow(12))){
                if(a instanceof IMob&&enemy(a)&&mob.getDistanceSq(a)<best&&mob.canEntityBeSeen(a)&&home.squareDistanceTo(a.getPositionVector())<=256){
                    best=mob.getDistanceSq(a);t=a;
                }
            }
        }
        if(home.squareDistanceTo(mob.getPositionVector())>576)t=null;
        mob.setAttackTarget(t);
        if(t!=null){
            mob.getLookHelper().setLookPositionWithEntity(t,30,30);
            if(mob.getDistanceSq(t)<4&&mob.canEntityBeSeen(t)){
                freeze=true;
                if(mob.ticksExisted>=nextHit){
                    mob.attackEntityAsMob(t);nextHit=mob.ticksExisted+20;
                }
            }else goal=t.getPositionVector();
        }else if(home.squareDistanceTo(mob.getPositionVector())>0.64)goal=home;
        else freeze=true;
        return true;
    }
    static Class<?> gun(){
        try{return Class.forName("techguns.api.guns.IGenericGun");}
        catch(ReflectiveOperationException|LinkageError ignored){return null;}
    }
    static final Class<?> GUN=gun();
    boolean dodge(UUID friend){
        if(GUN==null||mob.ticksExisted<nextDodge)return false;
        for(EntityPlayer p:mob.world.playerEntities){
            if(p.getUniqueID().equals(friend)||p.isSpectator()||mob.getDistanceSq(p)>1024||
              !(GUN.isInstance(p.getHeldItemMainhand().getItem())||GUN.isInstance(p.getHeldItemOffhand().getItem())))continue;
            Vec3d start=p.getPositionEyes(1),look=p.getLookVec();
            if(mob.getEntityBoundingBox().grow(.12).calculateIntercept(start,start.add(look.scale(32)))==null||!p.canEntityBeSeen(mob))continue;
            Vec3d side=new Vec3d(-look.z,0,look.x).normalize().scale(mob.getRNG().nextBoolean()?2.8:-2.8);
            for(int sign:new int[]{1,-1}){
                Vec3d v=mob.getPositionVector().add(side.scale(sign));
                if(P50Rad.walkable(mob.world,new BlockPos(v))&&mob.getNavigator().getPathToXYZ(v.x,v.y,v.z)!=null){
                    goal=v;nextDodge=mob.ticksExisted+24;return true;
                }
            }
        }
        return false;
    }
    boolean active;
    public boolean shouldExecute(){
        if(mob.isRiding())return false;
        if(mob.ticksExisted>=nextCheck){
            nextCheck=mob.ticksExisted+5;active=decide();
            Vec3d passage=goal;
            if(!active&&follows(mob)&&owner(mob)!=null){
                EntityPlayer leader=mob.world.getPlayerEntityByUUID(owner(mob));
                if(leader!=null)passage=leader.getPositionVector();
            }
            if(!active&&passage==null&&mob.getNavigator().getPath()!=null&&mob.getNavigator().getPath().getFinalPathPoint()!=null){
                net.minecraft.pathfinding.PathPoint point=mob.getNavigator().getPath().getFinalPathPoint();
                passage=new Vec3d(point.x+.5,point.y,point.z+.5);
            }
            P51Door.pass(mob,passage);
            if(active){
                if(freeze)mob.getNavigator().clearPath();
                else if(goal!=null){
                    Vec3d delta=goal.subtract(mob.getPositionVector());
                    Vec3d dest=delta.lengthSquared()>225?mob.getPositionVector().add(delta.normalize().scale(14)):goal;
                    mob.getNavigator().tryMoveToXYZ(dest.x,dest.y,dest.z,1.25);
                }
            }
        }
        return active;
    }
    public boolean shouldContinueExecuting(){return shouldExecute();}
    public void resetTask(){mob.getNavigator().clearPath();nextCheck=0;}
    @SubscribeEvent public static void tick(TickEvent.WorldTickEvent ev){
        World w=ev.world;
        if(ev.phase!=TickEvent.Phase.END||w.isRemote)return;
        P50World.switches(w);
        if(w.getTotalWorldTime()%600!=0||!w.getGameRules().getBoolean("doMobSpawning")||
            (w.provider.getDimension()!=0&&w.provider.getDimension()!=MobiusWorld.dimensionId)||
            !SonicraftLegacy.config.getBoolean("naturalSpawns","characters",true,"Rare heroes"))return;
        for(EntityPlayer p:w.playerEntities){
            if(p.isSpectator()||!p.isEntityAlive())continue;
            double a=w.rand.nextDouble()*Math.PI*2,r=32+w.rand.nextInt(32);
            BlockPos b=p.getPosition().add(Math.cos(a)*r,0,Math.sin(a)*r);
            if(!w.isBlockLoaded(b))continue;
            b=w.getHeight(b);
            int chance=w.provider.getDimension()==MobiusWorld.dimensionId?4:Content.BIOMES.containsValue(w.getBiome(b))?12:40;
            if(w.rand.nextInt(chance)!=0||w.getClosestPlayer(b.getX(),b.getY(),b.getZ(),24,false)!=null||
               !P50Rad.walkable(w,b)||w.getLight(b)<8||!w.getWorldBorder().contains(b))continue;
            int count=0;
            for(LegacyCharacter m:w.getEntitiesWithinAABB(LegacyCharacter.class,new AxisAlignedBB(b).grow(96)))
                if(mobian(m)&&owner(m)==null)count++;
            if(count>=3)continue;
            String[] ids=MOBIANS.toArray(new String[0]);
            String key=ids[w.rand.nextInt(ids.length)];
            if(w.provider.getDimension()==MobiusWorld.dimensionId&&w.rand.nextBoolean())
                key=new String[]{"whisper","lanolin","tangle","sally"}[w.rand.nextInt(4)];
            else if(key.equals("infinite")&&w.provider.getDimension()!=MobiusWorld.dimensionId)continue;
            key=P56Friends.prefer(w,b,key);if(!P56Friends.allowed(w,b,key,p))continue;
            Entity e=EntityList.createEntityByIDFromName(new ResourceLocation("sonicraft",key),w);
            if(!(e instanceof LegacyCharacter))continue;
            e.setLocationAndAngles(b.getX()+.5,b.getY(),b.getZ()+.5,w.rand.nextFloat()*360,0);
            LegacyCharacter m=(LegacyCharacter)e;
            if(m.isNotColliding()&&net.minecraftforge.event.ForgeEventFactory.canEntitySpawn(m,w,(float)e.posX,(float)e.posY,(float)e.posZ,false)!=Event.Result.DENY){
                m.onInitialSpawn(w.getDifficultyForLocation(b),null);w.spawnEntity(m);
            }
        }
    }
}
