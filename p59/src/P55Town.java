package org.sonicraft.backport;
import net.minecraft.block.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.*;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.village.*;
import net.minecraft.world.*;
import net.minecraft.world.storage.*;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.*;
import java.util.*;
import java.io.*;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P55Town {
 public static void commands(net.minecraftforge.fml.common.event.FMLServerStartingEvent event){event.registerServerCommand(new P55Locate());event.registerServerCommand(new P56Report());}
 static final String[] FOOD=("chili_dog grapes neo_palm_fruit bucket_of_popcorn chocolate_ice_cream mint_ice_cream "+
  "ice_cream_sundae sonic_ice_cream strawberry_ice_cream mint_candy blue_chao_fruit red_chao_fruit "+
  "green_chao_fruit orange_chao_fruit pink_chao_fruit purple_chao_fruit yellow_chao_fruit soft_serve_ice_cream").split(" ");
 @SubscribeEvent public static void register(RegistryEvent.Register<EntityEntry> ev){
  ev.getRegistry().register(EntityEntryBuilder.<Resident>create().entity(Resident.class)
   .id(new ResourceLocation("sonicraft:mobian_villager"),850).name("sonicraft.mobian_villager").egg(0xd58637,0xf5edbd).tracker(80,3,true).build());
 }
 public static final class Resident extends EntityVillager{
  public Resident(World w){super(w);}
  @Override protected float getSoundPitch(){return super.getSoundPitch()*1.23f;}
  @Override public Resident createChild(EntityAgeable other){
   Resident r=new Resident(world);r.setProfession(rand.nextInt(5));r.finalizeMobSpawn(world.getDifficultyForLocation(getPosition()),null,false);return r;
  }
  private static final java.lang.reflect.Field OFFERS=net.minecraftforge.fml.relauncher.ReflectionHelper.findField(EntityVillager.class,"buyingList","field_70963_i");
  void market(){
   if(world.isRemote||getEntityData().getBoolean("SC55Market"))return;
   // Forge returns a new list for every getRecipes call. Change the original once for persistence and restocking.
   MerchantRecipeList list;
   try{list=(MerchantRecipeList)OFFERS.get(this);}catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
   if(list==null)return;
   int offset=Math.floorMod(getUniqueID().hashCode(),FOOD.length);
   for(int i=6;i>=0;i--){
    ItemStack food=P50World.stack(FOOD[(offset+i)%FOOD.length],i%3+1);
    if(!food.isEmpty())list.add(0,new MerchantRecipe(new ItemStack(Items.EMERALD,1+i/4),food));
   }
   list.add(new MerchantRecipe(new ItemStack(Items.WHEAT,17),new ItemStack(Items.EMERALD)));
   getEntityData().setBoolean("SC55Market",true);
  }
  @Override public IEntityLivingData finalizeMobSpawn(DifficultyInstance diff,IEntityLivingData info,boolean random){
   if(random)setProfession(rand.nextInt(5));
   IEntityLivingData result=super.finalizeMobSpawn(diff,info,false);market();return result;
  }
  @Override public boolean processInteract(EntityPlayer p,EnumHand hand){
   if(!world.isRemote&&!isChild()&&!isTrading()&&!p.isSneaking()){if(!getEntityData().getBoolean("SC55Market")){super.getRecipes(p);market();}}
   return super.processInteract(p,hand);
  }
 }
 public static final class GammaGuard extends LegacyCharacter{
  public GammaGuard(World w){super(w);enablePersistence();}
  @Override protected void initEntityAI(){
   tasks.addTask(0,new EntityAISwimming(this));tasks.addTask(1,new EntityAIAttackMelee(this,1.15,false));
   tasks.addTask(2,new EntityAIMoveTowardsRestriction(this,1.1));tasks.addTask(3,new EntityAIWander(this,.75));
   tasks.addTask(4,new EntityAILookIdle(this));
   targetTasks.addTask(1,new EntityAINearestAttackableTarget<EntityLiving>(this,EntityLiving.class,5,true,false,
     e->P55Combat.hostile(e)&&!(e instanceof EntityCreeper)&&isWithinHomeDistanceFromPosition(e.getPosition())));
  }
  @Override public void setAttackTarget(EntityLivingBase t){super.setAttackTarget(P55Combat.hostile(t)&&!(t instanceof EntityPlayer)?t:null);}
  @Override public boolean attackEntityAsMob(Entity t){return P55Combat.hostile(t)&&!(t instanceof EntityPlayer)&&super.attackEntityAsMob(t);}
  @Override public void onLivingUpdate(){
   if(!world.isRemote&&getEntityData().hasKey("SC55Home")){
    BlockPos home=BlockPos.fromLong(getEntityData().getLong("SC55Home"));
    setHomePosAndDistance(home,32);
    if(getDistanceSq(home)>1296){setAttackTarget(null);if(ticksExisted%20==0)getNavigator().tryMoveToXYZ(home.getX()+5,home.getY()+1,home.getZ(),1.15);}
   }
   super.onLivingUpdate();
  }
 }
 public static final class Data extends WorldSavedData{
  int rejected;
  final Set<Long> queue=new LinkedHashSet<>();
  final Map<Long,Long> towns=new LinkedHashMap<>();
  public Data(String s){super(s);}
  @Override public void readFromNBT(NBTTagCompound n){
   rejected=n.getInteger("rejected56");queue.clear();towns.clear();NBTTagList list=n.getTagList("sites",10);
   for(int i=0;i<list.tagCount();i++){NBTTagCompound c=list.getCompoundTagAt(i);long k=c.getLong("p");
    if(c.hasKey("next"))towns.put(k,c.getLong("next"));else queue.add(k);}
  }
  @Override public NBTTagCompound writeToNBT(NBTTagCompound n){
   NBTTagList list=new NBTTagList();
   for(long k:queue){NBTTagCompound c=new NBTTagCompound();c.setLong("p",k);list.appendTag(c);}
   towns.forEach((k,v)->{NBTTagCompound c=new NBTTagCompound();c.setLong("p",k);c.setLong("next",v);list.appendTag(c);});
   n.setInteger("rejected56",rejected);n.setTag("sites",list);return n;
  }
 }
 static Data data(World w){
  MapStorage ms=w.getPerWorldStorage();String id="sonicraft_towns55";
  Data d=(Data)ms.getOrLoadData(Data.class,id);if(d==null){d=new Data(id);ms.setData(id,d);}return d;
 }
 static boolean mobius(World w){return !w.isRemote&&w.provider.getDimension()==MobiusWorld.dimensionId;}
 static boolean safe(World w,BlockPos p){
  for(String id:SAFE)if(w.getBiome(p)==Content.BIOMES.get(id))return true;return false;
 }
 static final String[] SAFE={"green_hill_zone","emerald_hill_zone","seaside_hill_zone","neo_green_hill","mushroom_hill_zone"};
 static boolean candidate(long seed,int x,int z){
  int size=16;
  Random r=new Random(seed^Math.floorDiv(x,size)*341873128712L^Math.floorDiv(z,size)*132897987541L^67554321L);
  return Math.floorMod(x,size)==3+r.nextInt(10)&&Math.floorMod(z,size)==3+r.nextInt(10);
 }
 @SubscribeEvent public static void populate(PopulateChunkEvent.Post ev){
  World w=ev.getWorld();int x=ev.getChunkX(),z=ev.getChunkZ();
  if(!mobius(w)||!candidate(w.getSeed(),x,z))return;
  BlockPos center=new BlockPos(16*x+8,64,16*z+8);
  if(!safe(w,center))return;
  Data d=data(w);if(d.queue.size()<1024&&d.queue.add(center.toLong()))d.markDirty();
 }
 @SubscribeEvent public static void tick(TickEvent.WorldTickEvent ev){
  World w=ev.world;if(ev.phase!=TickEvent.Phase.END||!mobius(w)||w.getTotalWorldTime()%40!=0||w.playerEntities.isEmpty())return;
  Data d=data(w);
  for(Iterator<Long> it=d.queue.iterator();it.hasNext();){
   BlockPos b=BlockPos.fromLong(it.next());if(!w.isAreaLoaded(b,28)||w.getClosestPlayer(b.getX(),w.getHeight(b).getY(),b.getZ(),36,false)!=null)continue;
   it.remove();d.markDirty();
   BlockPos town=generate(w,b);
   if(town!=null){d.towns.put(town.toLong(),0L);P56World.hq(w,town);}else d.rejected++;
   break;
  }
  for(Map.Entry<Long,Long> entry:d.towns.entrySet()){
   if(entry.getValue()<0||entry.getValue()>w.getTotalWorldTime())continue;
   BlockPos b=BlockPos.fromLong(entry.getKey());if(!w.isAreaLoaded(b,26))continue;
   if(w.getEntitiesWithinAABB(Resident.class,new AxisAlignedBB(b).grow(34)).isEmpty())continue;
   if(!w.getEntitiesWithinAABB(GammaGuard.class,new AxisAlignedBB(b).grow(42)).isEmpty()||guard(w,b)){
    entry.setValue(-1L);d.markDirty();
   }
  }
 }
 static boolean guard(World w,BlockPos b){
  GammaGuard g=new GammaGuard(w);g.getEntityData().setLong("SC55Home",b.toLong());
  for(int x:new int[]{5,-6,6,-5})for(int z=-3;z<=3;z++){
   BlockPos p=b.add(x,1,z);g.setLocationAndAngles(p.getX()+.5,p.getY(),p.getZ()+.5,0,0);
   if(w.getBlockState(p.down()).isTopSolid()&&g.isNotColliding()&&w.spawnEntity(g))return true;
  }return false;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void died(LivingDeathEvent ev){
  Entity e=ev.getEntityLiving();if(!(e instanceof GammaGuard)||!mobius(e.world)||!e.getEntityData().hasKey("SC55Home"))return;
  Data d=data(e.world);long pos=e.getEntityData().getLong("SC55Home");
  if(d.towns.containsKey(pos)){d.towns.put(pos,e.world.getTotalWorldTime()+1200);d.markDirty();}
 }
 @SubscribeEvent public static void golem(EntityJoinWorldEvent ev){
  Entity e=ev.getEntity();
  if(e.getClass()!=EntityIronGolem.class||((EntityIronGolem)e).isPlayerCreated()||!mobius(e.world))return;
  for(long k:data(e.world).towns.keySet())if(e.getDistanceSq(BlockPos.fromLong(k))<1024){ev.setCanceled(true);return;}
 }
 static BlockPos generate(World w,BlockPos center){return P55Plan.place(w,center);}
}
