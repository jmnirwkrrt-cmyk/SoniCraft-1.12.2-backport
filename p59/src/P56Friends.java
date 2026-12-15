package org.sonicraft.backport;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.ai.attributes.*;
import net.minecraft.entity.projectile.*;
import net.minecraft.util.math.*;
import net.minecraft.util.*;
import net.minecraft.nbt.*;
import net.minecraft.world.*;
import net.minecraft.world.storage.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.entity.living.*;
import java.util.*;
import static org.sonicraft.backport.Companions42.*;
@Mod.EventBusSubscriber(modid="sonicraft")
public final class P56Friends {
 public static final class Bonds extends WorldSavedData{
  NBTTagCompound records=new NBTTagCompound(),wild=new NBTTagCompound();
  public Bonds(String name){super(name);}
  public void readFromNBT(NBTTagCompound n){records=n.getCompoundTag("heroes");wild=n.getCompoundTag("wild");}
  public NBTTagCompound writeToNBT(NBTTagCompound n){n.setTag("heroes",records);n.setTag("wild",wild);return n;}
 }
 static Bonds data(World w){
  MapStorage ms=w.getMapStorage();String id="sonicraft_bonds56";
  Bonds b=(Bonds)ms.getOrLoadData(Bonds.class,id);if(b==null){b=new Bonds(id);ms.setData(id,b);}return b;
 }
 static String key(EntityPlayer p,String id){return p.getUniqueID()+"_"+id;}
 static void record(LegacyCharacter m,boolean remove){
  UUID who=owner(m);
  if(!mobian(m))return;
  Bonds book=data(m.world);
  String id=m.definition().id,token=m.getUniqueID().toString();
  NBTTagCompound sightings=book.wild.getCompoundTag(id);
  if(who==null&&!remove){
   NBTTagCompound current=new NBTTagCompound();
   current.setLong("pos",m.getPosition().toLong());current.setInteger("dim",m.dimension);
   current.setLong("time",m.world.getTotalWorldTime());sightings.setTag(token,current);
   book.wild.setTag(id,sightings);book.markDirty();
  }else if(sightings.hasKey(token)){sightings.removeTag(token);book.markDirty();}
  if(who==null)return;
  Bonds b=data(m.world);String k=who+"_"+m.definition().id;
  NBTTagCompound list=b.records.getCompoundTag(k);String uuid=m.getUniqueID().toString();
  if(remove)list.removeTag(uuid);else if(!list.hasKey(uuid))list.setBoolean(uuid,true);else return;
  if(list.isEmpty())b.records.removeTag(k);else b.records.setTag(k,list);b.markDirty();
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void died(LivingDeathEvent e){
  if(e.getEntityLiving() instanceof LegacyCharacter&&!e.getEntityLiving().world.isRemote)record((LegacyCharacter)e.getEntityLiving(),true);
 }
 static final UUID HP=UUID.fromString("26408d35-4b79-439b-82b3-09e7ca112656");
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void joined(EntityJoinWorldEvent e){
  if(e.getWorld().isRemote||!(e.getEntity() instanceof LegacyCharacter))return;
  LegacyCharacter m=(LegacyCharacter)e.getEntity();if(!mobian(m))return;
  IAttributeInstance a=m.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH);
  if(a.getModifier(HP)==null){
   float old=m.getMaxHealth(),health=m.getHealth();
   a.applyModifier(new AttributeModifier(HP,"Mobian health",1,1));
   if(old>0&&health>0)m.setHealth(health*m.getMaxHealth()/old);
  }
  if(m.isEntityAlive())record(m,false);
 }
 static void monitor(LegacyCharacter m,EntityPlayer p){
  if(!data(p.world).records.hasKey(key(p,m.definition().id)))return;
  m.getEntityData().setUniqueId(OWNER,p.getUniqueID());m.getEntityData().setBoolean(FOLLOW,true);
 }
 static boolean allowed(World w,BlockPos b,String id,EntityPlayer p){
  Bonds db=data(w);
  NBTTagCompound list=db.wild.getCompoundTag(id);
  for(String uuid:new ArrayList<>(list.getKeySet())){
   NBTTagCompound entry=list.getCompoundTag(uuid);
   if(entry.getInteger("dim")!=w.provider.getDimension())continue;
   BlockPos seen=BlockPos.fromLong(entry.getLong("pos"));
   if(w.getTotalWorldTime()-entry.getLong("time")>168000L){list.removeTag(uuid);db.markDirty();continue;}
   if(!w.isBlockLoaded(seen)&&seen.distanceSq(b)<=256*256)return false;
  }
  if(p!=null&&db.records.hasKey(key(p,id)))return false;
  for(EntityPlayer player:w.playerEntities)if(player.getDistanceSq(b)<512*512&&db.records.hasKey(key(player,id)))return false;
  for(LegacyCharacter m:w.getEntitiesWithinAABB(LegacyCharacter.class,new AxisAlignedBB(b).grow(256)))
   if(m.isEntityAlive()&&id.equals(m.definition().id))return false;
  return true;
 }
 static String prefer(World w,BlockPos b,String fallback){
  if(w.rand.nextInt(3)!=0)return fallback;
  if(w.getBiome(b)==Content.BIOMES.get("green_hill_zone"))return "sonic";
  if(w.getBiome(b)==Content.BIOMES.get("marble_zone"))return "knuckles";
  if(w.getBiome(b)==Content.BIOMES.get("spring_yard"))return "amy_rose";
  if(w.getBiome(b)==Content.BIOMES.get("night_carnival_zone")||w.getBiome(b)==Content.BIOMES.get("carnival_night_zone"))return "blaze_the_cat";
  return fallback;
 }
 static Vec3d evade(LegacyCharacter m){
  EntityLivingBase t=m.getAttackTarget();
  if(t==null||!t.isEntityAlive())t=m.getRevengeTarget();
  if(m.getEntityData().getLong("SC56EscapeUntil")>m.world.getTotalWorldTime()){
   m.setAttackTarget(null);
   return new Vec3d(m.getEntityData().getDouble("SC56X"),m.getEntityData().getDouble("SC56Y"),m.getEntityData().getDouble("SC56Z"));
  }
  if(m.getHealth()<m.getMaxHealth()*.3f&&t!=null&&t.isEntityAlive()&&m.getDistanceSq(t)<196){
   Vec3d v=net.minecraft.entity.ai.RandomPositionGenerator.findRandomTargetBlockAwayFrom(m,12,5,t.getPositionVector());
   if(v!=null){
    NBTTagCompound d=m.getEntityData();d.setLong("SC56EscapeUntil",m.world.getTotalWorldTime()+42);
    d.setDouble("SC56X",v.x);d.setDouble("SC56Y",v.y);d.setDouble("SC56Z",v.z);m.setAttackTarget(null);return v;
   }
  }
  Vec3d at=m.getPositionVector().add(0,m.height*.5,0);
  for(Entity e:m.world.getEntitiesWithinAABB(Entity.class,m.getEntityBoundingBox().grow(10))){
   if(e instanceof EntityArrow){
    Entity shooter=((EntityArrow)e).shootingEntity;
    if(!(shooter instanceof GroundBadnik||shooter instanceof P53Robots.Unit||shooter instanceof P53More.Foe))continue;
   }else if(!(e instanceof P55Actors.Shot||e instanceof EggPawn46.Bullet))continue;
   if(e.motionX*e.motionX+e.motionZ*e.motionZ<.001)continue;
   Vec3d v=new Vec3d(e.motionX,e.motionY,e.motionZ).normalize(),delta=at.subtract(e.getPositionVector());
   double along=v.dotProduct(delta);
   if(along<=0||delta.subtract(v.scale(along)).lengthSquared()>2.25)continue;
   for(int sign:new int[]{1,-1}){
    Vec3d q=m.getPositionVector().add(-sign*v.z*3,0,sign*v.x*3);
    if(P50Rad.walkable(m.world,new BlockPos(q)))return q;
   }
  }return null;
 }
}
