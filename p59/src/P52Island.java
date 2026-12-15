package org.sonicraft.backport;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.*;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P52Island {
    static final String[] IDS={"clamer","orbinaut","star_pointer","orbinaut_mk_ii"};
    static final String[] BIOMES={"carnival_night_zone","star_light_zone","ice_cap_zone","launch_base_zone"};
    static final Class<?>[] TYPES={Clamer.class,Orbinaut.class,Star.class,MkII.class};
    static boolean known(String name){
        for(String s:IDS)if(("sonicraft:"+s).equals(name))return true;
        return false;
    }
    @SubscribeEvent public static void register(RegistryEvent.Register<EntityEntry> ev){
        for(int i=0;i<IDS.length;i++){
            ev.getRegistry().register(EntityEntryBuilder.<Entity>create().entity(TYPES[i].asSubclass(Entity.class))
                .id(new ResourceLocation("sonicraft",IDS[i]),760+i).name("sonicraft."+IDS[i]).tracker(80,3,true)
                .egg(new int[]{0xdb394d,0xee4340,0x4673bb,0x8056b4}[i],0xfdd435).build());
        }
        ev.getRegistry().register(EntityEntryBuilder.<Spike>create().entity(Spike.class)
            .id(new ResourceLocation("sonicraft","clamer_spikeball_projectile"),764)
            .name("sonicraft.clamer_spikeball_projectile").tracker(64,2,true).build());
    }
    @SubscribeEvent public static void load(WorldEvent.Load ev){
        if(ev.getWorld().isRemote)return;
        for(int i=0;i<IDS.length;i++){
            Biome b=Content.BIOMES.get(BIOMES[i]);
            if(b==null)continue;
            java.util.List<Biome.SpawnListEntry> entries=b.getSpawnableList(EnumCreatureType.MONSTER);
            Class<? extends EntityLiving> type=TYPES[i].asSubclass(EntityLiving.class);
            boolean found=false;
            for(Biome.SpawnListEntry entry:entries)if(entry.entityClass==type)found=true;
            if(!found)entries.add(new Biome.SpawnListEntry(type,i==1?6:1,1,1));
        }
    }
    public static abstract class Robot extends EntityMob {
        int delay;
        Robot(World w){super(w);setSize(.86f,this instanceof Clamer?.56f:.91f);experienceValue=3;}
        protected void initEntityAI(){
            targetTasks.addTask(1,new EntityAIHurtByTarget(this,false));
            targetTasks.addTask(2,new EntityAINearestAttackableTarget<EntityPlayer>(this,EntityPlayer.class,true));
            targetTasks.addTask(3,new EntityAINearestAttackableTarget<LegacyCharacter>(this,LegacyCharacter.class,10,true,false,
                m->m!=null&&Companions42.mobian(m)));
        }
        protected void applyEntityAttributes(){
            super.applyEntityAttributes();
            getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(8);
            getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(.15);
            getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(16);
            getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(5);
        }
        public void onLivingUpdate(){
            super.onLivingUpdate();
            if(world.isRemote||isAIDisabled()||!isEntityAlive())return;
            if(delay>0)delay--;
            EntityLivingBase t=getAttackTarget();
            if(t!=null&&(!t.isEntityAlive()||!canEntityBeSeen(t)||getDistanceSq(t)>324))t=null;
            if(t!=null)getLookHelper().setLookPositionWithEntity(t,45,40);
            if(this instanceof Clamer){
                if(t!=null&&delay==0){
                    Spike ball=new Spike(world,(Clamer)this);
                    double x=t.posX-posX,z=t.posZ-posZ;
                    ball.shoot(x,t.posY+t.height*.5-ball.posY+Math.sqrt(x*x+z*z)*.13,z,1.15f,3f);
                    world.spawnEntity(ball);delay=42;
                }
                return;
            }
            setNoGravity(true);
            double rise=world.isAirBlock(getPosition().down())?0:.08;
            if(t==null){motionY=rise+Math.sin(ticksExisted*.11)*.018;motionX*=.85;motionZ*=.85;return;}
            Vec3d delta=t.getPositionVector().add(0,t.height*.5,0).subtract(getPositionVector());
            Vec3d v=delta.normalize().scale(this instanceof Star?.19:.125);
            motionX=v.x;motionZ=v.z;motionY=collidedHorizontally?.12:v.y;
            if(delay==0&&getDistanceSq(t)<3.3){attackEntityAsMob(t);delay=20;}
        }
        protected void dropFewItems(boolean hit,int looting){
            if(rand.nextBoolean())dropItem(Badniks.SCRAP,1);
        }
    }
    public static final class Clamer extends Robot {public Clamer(World w){super(w);}}
    public static final class Orbinaut extends Robot {public Orbinaut(World w){super(w);}}
    public static final class Star extends Robot {public Star(World w){super(w);}}
    public static final class MkII extends Robot {public MkII(World w){super(w);}}
    public static final class Spike extends EntityThrowable {
        public Spike(World w){super(w);}
        Spike(World w,Clamer owner){super(w,owner);}
        protected void onImpact(RayTraceResult hit){
            if(world.isRemote||hit.entityHit!=null&&hit.entityHit==getThrower())return;
            if(hit.entityHit!=null)hit.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this,getThrower()),5);
            setDead();
        }
        public void onUpdate(){super.onUpdate();if(ticksExisted>140&&!world.isRemote)setDead();}
    }
}
