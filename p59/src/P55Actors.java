package org.sonicraft.backport;
import net.minecraft.block.*;
import net.minecraft.network.datasync.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.registry.*;
import java.util.*;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P55Actors{
 static final Map<String,Class<? extends Entity>> TYPES=new LinkedHashMap<>();
 static final Map<String,String[]> MODELS=new HashMap<>();
 static final Map<String,Item> ITEMS=new LinkedHashMap<>();
 static {P55List.install();add("egg_pawn_pick",P56Siege.Miner.class,"pick56","pick56");}
 static void add(String id,Class<? extends Entity> type,String model,String skin){
  TYPES.put(id,type);MODELS.put(id,new String[]{model,skin});
 }
 static Entity make(World w,String id){return EntityList.createEntityByIDFromName(new ResourceLocation("sonicraft",id),w);}
 static Entity spawn(World w,String id,double x,double y,double z){
  Entity e=make(w,id);if(e==null)return null;e.setPosition(x,y,z);return w.spawnEntity(e)?e:null;
 }
 static boolean allowed(String key){
  if(!key.startsWith("sonicraft:"))return false;
  Class<?> c=TYPES.get(key.substring(10));
  return c!=null&&!Call.class.isAssignableFrom(c)&&!Fuse.class.isAssignableFrom(c);
 }
 @SubscribeEvent public static void register(RegistryEvent.Register<EntityEntry> ev){
  int i=1100;
  for(Map.Entry<String,Class<? extends Entity>> t:TYPES.entrySet()){
   String id=t.getKey();Class<? extends Entity> c=t.getValue();
   EntityEntryBuilder<Entity> b=EntityEntryBuilder.<Entity>create().entity(c)
     .id(new ResourceLocation("sonicraft",id),i++).name("sonicraft."+id).tracker(80,2,true);
   if(EntityLiving.class.isAssignableFrom(c)&&!Ride.class.isAssignableFrom(c))b.egg(0x24386f,0xeca33b);
   ev.getRegistry().register(b.build());
  }
 }
 @SubscribeEvent public static void items(RegistryEvent.Register<Item> ev){
  for(String id:"speed_star blank_race_car royal_chariot whirlwind_sport dark_reaper pink_cabriolet lip_spyder land_breaker bobsled_entity cyclone".split(" ")){
   String name=id.equals("blank_race_car")?"stock_race_car":id+"_item";
   Item it=new Item(){
    @Override public EnumActionResult onItemUse(EntityPlayer p,World w,BlockPos b,EnumHand h,EnumFacing face,float ax,float ay,float az){
     BlockPos at=b.offset(face);if(!p.canPlayerEdit(at,face,p.getHeldItem(h)))return EnumActionResult.FAIL;
     if(w.isRemote)return EnumActionResult.SUCCESS;
     Entity e=make(w,id);if(e==null)return EnumActionResult.FAIL;
     e.setLocationAndAngles(at.getX()+.5,at.getY(),at.getZ()+.5,p.rotationYaw,0);
     if(!w.getCollisionBoxes(e,e.getEntityBoundingBox()).isEmpty()||!w.checkNoEntityCollision(e.getEntityBoundingBox())||!w.spawnEntity(e))return EnumActionResult.FAIL;
     if(!p.capabilities.isCreativeMode)p.getHeldItem(h).shrink(1);return EnumActionResult.SUCCESS;
    }
   }.setRegistryName("sonicraft",name).setMaxStackSize(1).setTranslationKey("sonicraft."+name).setCreativeTab(CreativeTabs.TRANSPORTATION);
   ev.getRegistry().register(it);ITEMS.put(id,it);
  }
 }
 @SubscribeEvent public static void hatch(PlayerInteractEvent.RightClickBlock ev){
  World w=ev.getWorld();BlockPos b=ev.getPos();EntityPlayer p=ev.getEntityPlayer();
  if(p.isSpectator()||ev.getHand()!=EnumHand.MAIN_HAND||w.getBlockState(b).getBlock()!=Content.BLOCKS.get("chao_egg")||
    !p.canPlayerEdit(b,EnumFacing.UP,ev.getItemStack())||!w.isBlockModifiable(p,b)||!w.isAirBlock(b.up()))return;
  ev.setCanceled(true);ev.setCancellationResult(EnumActionResult.SUCCESS);
  if(!w.isRemote&&spawn(w,"chao",b.getX()+.5,b.getY()+1,b.getZ()+.5)!=null)w.setBlockToAir(b);
 }
 public static class Ride extends EntityCreature{
  final String id;
  Ride(World w,String id){super(w);this.id=id;setNoAI(true);enablePersistence();
   setSize(id.endsWith("seat")?.4f:id.startsWith("bobsled")?.94f:1.55f,id.endsWith("seat")?.3f:1.05f);
   getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(50);setHealth(50);stepHeight=1;
  }
  @Override public boolean processInteract(EntityPlayer p,EnumHand hand){
   if(p.isSneaking()&&!isBeingRidden()&&ITEMS.containsKey(id)&&p.getHeldItem(hand).isEmpty()){
    if(!world.isRemote){if(!p.capabilities.isCreativeMode)entityDropItem(new ItemStack(ITEMS.get(id)),0);setDead();}return true;
   }
   return !isBeingRidden()&&(world.isRemote||p.startRiding(this));
  }
  private int thrustUntil,nextShot;
  void pilot(EntityPlayer p,int action){
   if(!id.endsWith("cyclone")||!p.isEntityAlive()||p.isSpectator()||getPassengers().isEmpty()||getPassengers().get(0)!=p)return;
   if(action==-58){thrustUntil=ticksExisted+5;return;}
   if(action!=-59||ticksExisted<nextShot)return;
   Vec3d look=p.getLookVec();
   if(!Double.isFinite(look.x+look.y+look.z))return;
   Shot s=shot(world,"cyclone_turret_projectile");if(s==null)return;
   s.source(p);s.ignoreEntity=this;
   s.setPosition(posX,posY+height+.14,posZ);
   s.shoot(look.x,look.y,look.z,1.35f,.2f);
   nextShot=ticksExisted+9;
   if(world.spawnEntity(s))playSound(P57Combat.SOUND,.6f,1.2f);
  }
  // NoAI disables EntityLiving.isServerWorld(), which otherwise prevents travel entirely.
  @Override public boolean canPassengerSteer(){return !world.isRemote;}
  @Override public double getMountedYOffset(){return id.endsWith("seat")?.32:id.startsWith("bobsled")?.3:.62;}
  @Override public void onLivingUpdate(){
   super.onLivingUpdate();
   if(id.endsWith("seat")){setNoGravity(true);motionX=motionY=motionZ=0;return;}
   if(!world.isRemote&&id.endsWith("cyclone")){
    if(!getPassengers().isEmpty()&&ticksExisted<thrustUntil&&posY<world.getActualHeight()-4){
     motionY=Math.min(.38,Math.max(0,motionY)+.16);
     if(ticksExisted%3==0)((WorldServer)world).spawnParticle(EnumParticleTypes.CLOUD,posX,posY,posZ,3,.32,.05,.32,.02);
    }else if(!onGround)motionY=Math.max(-.18,motionY);
    fallDistance=0;
   }
   if(world.isRemote||getPassengers().isEmpty()||!(getPassengers().get(0)instanceof EntityPlayer))return;
   EntityPlayer p=(EntityPlayer)getPassengers().get(0);if(!Float.isFinite(p.rotationYaw))return;
   rotationYaw=renderYawOffset=p.rotationYaw;
   double v=MathHelper.clamp(p.moveForward,-.45f,1f)*(id.contains("cyclone")?.29:id.startsWith("bobsled")?.68:id.equals("speed_star")?.64:.52);
   if(id.startsWith("bobsled")){
    net.minecraft.block.Block panel=Content.BLOCKS.get("bobsled_launch_panel");
    if((world.getBlockState(getPosition().down()).getBlock()==panel||world.getBlockState(getPosition()).getBlock()==panel)&&v>0)
     getEntityData().setLong("SC56Boost",world.getTotalWorldTime()+28);
    if(getEntityData().getLong("SC56Boost")>world.getTotalWorldTime()&&v>=0)v=.9;
   }
   if(!Double.isFinite(v))return;
   motionX=.35*motionX-.65*Math.sin(Math.toRadians(rotationYaw))*v;
   motionZ=.35*motionZ+.65*Math.cos(Math.toRadians(rotationYaw))*v;
   if(isInWater())motionY+=.055;
  }
 }
 public static class Friend extends EntityCreature{
  final String id;
  Friend(World w,String name){super(w);id=name;enablePersistence();setSize(.65f,1.48f);
   getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(9);
   tasks.addTask(0,new EntityAISwimming(this));tasks.addTask(1,new EntityAIAttackMelee(this,1.18,true));
   tasks.addTask(3,new EntityAIWander(this,.85));tasks.addTask(4,new EntityAIWatchClosest(this,EntityPlayer.class,10));
   targetTasks.addTask(1,new EntityAINearestAttackableTarget<EntityLiving>(this,EntityLiving.class,8,true,false,e->P55Combat.hostile(e)));
  }
  @Override public boolean attackEntityAsMob(Entity t){return P55Combat.hostile(t)&&t.attackEntityFrom(DamageSource.causeMobDamage(this),9);}
  @Override public void onLivingUpdate(){
   super.onLivingUpdate();
   if(id.equals("tails_flying")){setNoGravity(true);motionY=Math.sin(ticksExisted*.09)*.04+(world.isAirBlock(getPosition().down(3))?-.09:.02);}
   if(!world.isRemote&&ticksExisted%30==0&&getAttackTarget()!=null){
    EntityLivingBase t=getAttackTarget();
    if(t.isEntityAlive()&&canEntityBeSeen(t)&&getDistanceSq(t)<400){
     if(id.equals("super_tails"))fire(this,t,"super_flicky_projectile");
     else if(id.equals("burning_blaze"))fire(this,t,"booster_engine_projectile");
     else if(id.equals("super_knuckles")&&getDistanceSq(t)<16){
      for(EntityLiving a:world.getEntitiesWithinAABB(EntityLiving.class,getEntityBoundingBox().grow(4)))
       if(P55Combat.hostile(a)&&canEntityBeSeen(a)){a.attackEntityFrom(DamageSource.causeMobDamage(this),6);a.motionY=.45;a.velocityChanged=true;}
     }else if(id.equals("super_sonic")||id.equals("hyper_sonic")||id.equals("super_shadow")){
      Vec3d dir=t.getPositionVector().subtract(getPositionVector()).normalize();
      motionX=dir.x*1.1;motionZ=dir.z*1.1;motionY=MathHelper.clamp(dir.y,-.35,.45);velocityChanged=true;
      ((WorldServer)world).spawnParticle(EnumParticleTypes.SPELL_INSTANT,posX,posY+.75,posZ,10,.4,.4,.4,.03);
     }
    }
   }
   if(!world.isRemote&&ticksExisted%12==0&&getAttackTarget()==null){
    EntityPlayer p=world.getClosestPlayerToEntity(this,20);if(p!=null&&getDistanceSq(p)>20)getNavigator().tryMoveToEntityLiving(p,1.12);
   }
  }
 }
 public static class Pet extends EntityCreature{
  final String id;
  static final DataParameter<String> COLOR=EntityDataManager.createKey(Pet.class,DataSerializers.STRING);
  @Override protected void entityInit(){super.entityInit();dataManager.register(COLOR,"");}
  @Override public void writeEntityToNBT(NBTTagCompound n){super.writeEntityToNBT(n);n.setString("Color57",dataManager.get(COLOR));}
  @Override public void readEntityFromNBT(NBTTagCompound n){
   super.readEntityFromNBT(n);String k=n.getString("Color57");
   if(k.matches("black|blue|brown|cyan|gray|green|light_gray|lime|magenta|orange|pink|purple|red|white|yellow"))dataManager.set(COLOR,k);
  }
  Pet(World w,String name){super(w);id=name;enablePersistence();setSize(.48f,.78f);
   tasks.addTask(1,new EntityAIWander(this,.85));tasks.addTask(2,new EntityAIWatchClosest(this,EntityPlayer.class,8));}
  @Override public boolean canBreatheUnderwater(){return true;}
  @Override public boolean processInteract(EntityPlayer p,EnumHand h){
   ItemStack s=p.getHeldItem(h);
   if(id.equals("chao"))return P57Chao.interact(this,p,s);
   if(s.isEmpty()||!s.getItem().getRegistryName().getPath().endsWith("chao_fruit"))return false;
   if(!world.isRemote){
    getEntityData().setUniqueId("Companion",p.getUniqueID());heal(6);if(!p.capabilities.isCreativeMode)s.shrink(1);
    ((WorldServer)world).spawnParticle(EnumParticleTypes.HEART,posX,posY+1,posZ,4,.2,.2,.2,.02);
   }return true;
  }
  @Override public void onLivingUpdate(){
   super.onLivingUpdate();if(world.isRemote)return;
   if(id.equals("escher_fish")){
    if(isInWater()){
     motionY=world.getBlockState(getPosition().up()).getMaterial()==net.minecraft.block.material.Material.WATER?.035:-.035;
     motionX=.065*Math.sin(ticksExisted*.04);motionZ=.065*Math.cos(ticksExisted*.04);
    }else if(onGround&&ticksExisted%12==0)motionY=.24;
    return;
   }
   if(id.equals("cheese")||id.equals("escher_bird")){setNoGravity(true);motionY=world.isAirBlock(getPosition().down(2))?-.075:.08;}
   if(isInWater())motionY=.04;
   if(getEntityData().getBoolean("Stay57")){getNavigator().clearPath();moveForward=moveStrafing=0;return;}
   if(ticksExisted%12==0&&getEntityData().hasUniqueId("Companion")){
    EntityPlayer p=world.getPlayerEntityByUUID(getEntityData().getUniqueId("Companion"));
    if(p!=null&&getDistanceSq(p)>6)getNavigator().tryMoveToEntityLiving(p,1.18);
   }
  }
 }
 public static class Foe extends EntityMob{
  final String id;
  Foe(World w,String name){super(w);id=name;setSize(.82f,.9f);
   tasks.addTask(1,new EntityAIAttackMelee(this,1.1,false));tasks.addTask(3,new EntityAIWander(this,.75));
   targetTasks.addTask(1,new EntityAINearestAttackableTarget<EntityPlayer>(this,EntityPlayer.class,true));
   getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(.25);
  }
  @Override public boolean canBreatheUnderwater(){return true;}
  @Override public void onLivingUpdate(){
   super.onLivingUpdate();if(world.isRemote)return;
   EntityLivingBase t=getAttackTarget();
   if(id.equals("chopper")){
    if(isInWater()){
     fallDistance=0;motionY=ticksExisted%40==0?.69:.06;
     if(t!=null&&getDistanceSq(t)<100){
      Vec3d dir=t.getPositionVector().subtract(getPositionVector()).normalize();motionX=.18*dir.x;motionZ=.18*dir.z;
     }
    }else if(onGround&&ticksExisted%14==0)motionY=.32;
   }
   if(id.equals("blue_blobs")&&onGround&&ticksExisted%18==0)motionY=.48;
   if(id.equals("orbinaut_unidasu")||id.equals("blue_booster")){setNoGravity(true);motionY=world.isAirBlock(getPosition().down(2))?-.06:.08;}
   if(id.equals("rexon_head")||id.equals("orbinaut_unidasu")){
    if(t!=null&&ticksExisted%48==0&&canEntityBeSeen(t))fire(this,t,id.startsWith("rexon")?"rexon_bullet_projectile":"unidasu_spikeball_projectile");
   }
   if(id.equals("caterkiller_head")&&!getEntityData().getBoolean("segments")){
    getEntityData().setBoolean("segments",true);Entity prev=this;
    for(int j=0;j<3;j++){Entity s=spawn(world,"caterkiller_body",posX,posY,posZ);if(s==null)break;s.getEntityData().setUniqueId("prev",prev.getUniqueID());prev=s;}
   }
   if(getEntityData().hasUniqueId("prev")){
    Entity prev=((WorldServer)world).getEntityFromUuid(getEntityData().getUniqueId("prev"));
    if(prev!=null&&getDistanceSq(prev)>.75)getNavigator().tryMoveToEntityLiving(prev,1.23);
    else if(prev==null&&ticksExisted>80)setDead();
   }
  }
 }
 static Shot shot(World w,String id){
  if("egg_gun_projectile".equals(id))return new P55List.EggGunProjectile(w);
  Entity e=make(w,id);return e instanceof Shot&&((Shot)e).id.equals(id)?(Shot)e:null;
 }
 static void fire(Entity src,EntityLivingBase t,String id){
  Shot s=shot(src.world,id);if(s==null)return;
  s.setPosition(src.posX,src.posY+src.height*.68,src.posZ);
  s.source(src);s.shoot(t.posX-s.posX,t.posY+t.height*.55-s.posY,t.posZ-s.posZ,1.12f,1);
  if(src.world.spawnEntity(s)&&id.equals("egg_gun_projectile"))src.world.playSound(null,src.getPosition(),P57Combat.SOUND,SoundCategory.HOSTILE,.65f,1);
 }
 public static class Shot extends EntityThrowable{
  final String id;
  Shot(World w,String name){super(w);id=name;setSize(.25f,.25f);}
  void source(Entity e){
   getEntityData().setUniqueId("owner",e.getUniqueID());
   if(e instanceof EntityLivingBase)thrower=(EntityLivingBase)e;
  }
  @Override public EntityLivingBase getThrower(){
   if(thrower==null&&world instanceof WorldServer&&getEntityData().hasUniqueId("owner")){
    Entity e=((WorldServer)world).getEntityFromUuid(getEntityData().getUniqueId("owner"));
    if(e instanceof EntityLivingBase)thrower=(EntityLivingBase)e;
   }
   return super.getThrower();
  }
  @Override protected float getGravityVelocity(){return id.contains("bomb")||id.contains("crate")||id.contains("coconut")?.04f:.002f;}
  @Override protected void onImpact(RayTraceResult hit){if(!world.isRemote&&!isDead)P57Combat.impact(this,hit);}
  @Override public void onUpdate(){super.onUpdate();if(ticksExisted>120)setDead();}
 }
 public static abstract class Marker extends Entity{
  final String id;
  Marker(World w,String name){super(w);id=name;setSize(.45f,.45f);setNoGravity(true);}
  protected void entityInit(){}
  protected void readEntityFromNBT(NBTTagCompound n){ticksExisted=n.getInteger("age55");}
  protected void writeEntityToNBT(NBTTagCompound n){n.setInteger("age55",ticksExisted);}
  @Override public void onUpdate(){super.onUpdate();if(!world.isRemote)tick();}
  abstract void tick();
  void particles(EnumParticleTypes type){((WorldServer)world).spawnParticle(type,posX,posY+.25,posZ,3,.18,.16,.18,.025);}
 }
 public static class Fuse extends Marker{
  Fuse(World w,String id){super(w,id);}
  void tick(){particles(EnumParticleTypes.SMOKE_NORMAL);if(ticksExisted>=50){world.createExplosion(this,posX,posY,posZ,2,false);setDead();}else{motionY=Math.max(-.55,motionY-.05);move(MoverType.SELF,motionX,motionY,motionZ);}}
 }
 public static class Call extends Marker{
  Call(World w,String id){super(w,id);}
  void tick(){
   if(ticksExisted%10!=1)return;
   if(id.endsWith("spawnpoint")&&world.getClosestPlayerToEntity(this,14)==null)return;
   String target=id.replace("_spawnpoint","").replace("_boss","");
   if(target.equals("metal_sonic"))target="metal_sonic_boss";
   if(id.equals("hero_character_spawner")){
    EntityPlayer p=world.getClosestPlayerToEntity(this,18);if(p==null)return;
    String[] pool={"sonic","tails","knuckles","amy_rose","cream","silver","blaze_the_cat","shadow"};
    int start=rand.nextInt(pool.length);target=null;
    for(int i=0;i<pool.length;i++){
     String k=pool[(start+i)%pool.length];
     if(P56Friends.allowed(world,getPosition(),k,p)){target=k;break;}
    }
    if(target==null){setDead();return;}
   }
   if(id.equals("neo_metal_sonic_transform"))target="metal_overlord";
   
   if(spawn(world,target,posX,posY,posZ)!=null||ticksExisted>1200)setDead();
  }
 }
 public static class Device extends Marker{
  Device(World w,String id){super(w,id);}
  void tick(){P55Devices.device(this);}
 }
 public static class Effect extends Marker{
  Effect(World w,String id){super(w,id);}
  void tick(){P55Devices.effect(this);}
 }
}
