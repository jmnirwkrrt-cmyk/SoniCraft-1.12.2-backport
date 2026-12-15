package org.sonicraft.backport;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.item.*;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.util.text.*;
import net.minecraft.util.math.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.oredict.OreDictionary;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;
import static org.sonicraft.backport.Companions42.*;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P53Friends {
 static Method fire,train;
 static Field damage,delay;
 static {
  try{
   Class<?> gun=Class.forName("techguns.items.guns.GenericGun",false,P53Friends.class.getClassLoader());
   damage=gun.getDeclaredField("damage");damage.setAccessible(true);
   delay=gun.getDeclaredField("minFiretime");delay.setAccessible(true);
   fire=gun.getMethod("fireWeaponFromNPC",EntityLivingBase.class,float.class,float.class);
  }catch(ReflectiveOperationException|LinkageError ignored){}
  try{train=Class.forName("mods.railcraft.common.carts.Train",false,P53Friends.class.getClassLoader()).getMethod("streamCarts",EntityMinecart.class);}
  catch(ReflectiveOperationException|LinkageError ignored){}
 }
 static boolean shy(NBTTagCompound tag,EntityPlayer p){
  if(!tag.getString("entity").equals("sonicraft:shadow")||p.isInvisible())return false;
  for(LegacyCharacter m:p.world.getEntitiesWithinAABB(LegacyCharacter.class,p.getEntityBoundingBox().grow(20)))
   if(mobian(m)&&m.isEntityAlive()&&m.canEntityBeSeen(p))return true;
  return false;
 }
 static boolean gem(ItemStack s){
  if(s.isEmpty())return false;
  if(s.getItem()!=Items.COOKIE&&favorite("rouge",s))return true;
  String id=s.getItem().getRegistryName().toString();
  if(id.matches("sonicraft:(peridot|garnet|topaz|amethyst_shard)"))return true;
  for(int n:OreDictionary.getOreIDs(s))if(OreDictionary.getOreName(n).matches("gem(Diamond|Emerald|Amethyst|Garnet|Peridot|Topaz|Ruby)"))return true;
  return false;
 }
 @SubscribeEvent public static void tossed(ItemTossEvent ev){
  if(!ev.getPlayer().world.isRemote&&gem(ev.getEntityItem().getItem())){
   EntityItem i=ev.getEntityItem();i.getEntityData().setUniqueId("SC53Throw",ev.getPlayer().getUniqueID());
   i.getEntityData().setInteger("SC53Count",i.getItem().getCount());
  }
 }
 static void jewels(LegacyCharacter m){
  for(EntityItem i:m.world.getEntitiesWithinAABB(EntityItem.class,m.getEntityBoundingBox().grow(6,2,6))){
   if(i.isDead||!i.getEntityData().hasUniqueId("SC53Throw")||!gem(i.getItem())||!m.canEntityBeSeen(i))continue;
   EntityPlayer p=m.world.getPlayerEntityByUUID(i.getEntityData().getUniqueId("SC53Throw"));
   if(p==null||p.isSpectator()||p.getDistanceSq(m)>1024||!p.isEntityAlive())continue;
   if(m.getDistanceSq(i)>4){if(P50.mode(m)!=1&&m.getAttackTarget()==null)m.getNavigator().tryMoveToEntityLiving(i,1.1);return;}
   int levels=0,amount=Math.min(i.getEntityData().getInteger("SC53Count"),i.getItem().getCount());
   if(amount<1)continue;
   for(int a=0;a<amount;a++)levels+=5+m.getRNG().nextInt(6);
   if(amount==i.getItem().getCount())i.setDead();
   else{ItemStack left=i.getItem().copy();left.shrink(amount);i.setItem(left);i.getEntityData().removeTag("SC53Count");}
   p.addExperienceLevel(levels);particles(m,EnumParticleTypes.VILLAGER_HAPPY);return;
  }
 }
 static final String[] prizes="chaos_emerald_fake rouge_outfit_leggings chao_egg starpost_adventure wrench red_star_ring minecraft:iron_nugget steel_container badnik_scrap wooden_container switch_classic spring item_capsule_random_rings star_panel spikes neo_palm_fruit chaostone_bricks caution_block gold_ring".split(" ");
 static final int[] weights={5,8,8,8,10,10,10,10,20,20,40,40,40,40,40,40,40,40,40},
 min={1,1,1,1,1,1,10,2,3,5,1,1,1,2,2,2,4,4,6},max={1,1,1,1,1,1,36,4,9,12,1,3,1,4,8,6,12,12,12};
 static void barter(LegacyCharacter m,EntityPlayer p){
  if(p.openContainer!=p.inventoryContainer||p.isSpectator()||!p.isEntityAlive()||!m.isEntityAlive()||p.getDistanceSq(m)>25||!p.canEntityBeSeen(m))return;
  ItemStack held=p.getHeldItemMainhand();
  ItemStack currency=gem(held)?held.copy():new ItemStack(Items.EMERALD);
  currency.setCount(1);
  net.minecraft.village.MerchantRecipeList list=new net.minecraft.village.MerchantRecipeList();
  for(int a=0;a<prizes.length;a++){
   Item it=Item.REGISTRY.getObject(new ResourceLocation(prizes[a].contains(":")?prizes[a]:"sonicraft:"+prizes[a]));
   if(it==null||it==Items.AIR)continue;
   ItemStack price=currency.copy();price.setCount(weights[a]<=8?4:weights[a]<=10?2:1);
   list.add(new net.minecraft.village.MerchantRecipe(price,new ItemStack(it,(min[a]+max[a])/2)));
  }
  if(list.isEmpty())return;
  p.displayVillagerTradeGui(new Shop(m,p,list));
 }
 // The vanilla NpcMerchant class is client-only in Forge 1.12.
 static final class Shop implements IMerchant {
  private final LegacyCharacter seller;
  private EntityPlayer customer;
  private final net.minecraft.village.MerchantRecipeList offers;
  Shop(LegacyCharacter m,EntityPlayer p,net.minecraft.village.MerchantRecipeList list){seller=m;customer=p;offers=list;}
  public EntityPlayer getCustomer(){
   return customer!=null&&seller.isEntityAlive()&&seller.world==customer.world&&customer.getDistanceSq(seller)<=64?customer:null;
  }
  public void setCustomer(EntityPlayer p){customer=p;}
  public BlockPos getPos(){return seller.getPosition();}
  public net.minecraft.world.World getWorld(){return seller.world;}
  public ITextComponent getDisplayName(){return seller.getDisplayName();}
  public net.minecraft.village.MerchantRecipeList getRecipes(EntityPlayer p){return p==getCustomer()?offers:null;}
  public void setRecipes(net.minecraft.village.MerchantRecipeList ignored){}
  public void verifySellingItem(ItemStack stack){}
  public void useRecipe(net.minecraft.village.MerchantRecipe r){
   r.incrementToolUses();particles(seller,EnumParticleTypes.VILLAGER_HAPPY);
  }
 }
 static double score(ItemStack s){
  if(s.isEmpty()||fire==null||!fire.getDeclaringClass().isInstance(s.getItem()))return 0;
  try{return damage.getFloat(s.getItem())/Math.max(1,delay.getInt(s.getItem()));}catch(ReflectiveOperationException e){return 0;}
 }
 static boolean equip(LegacyCharacter m,ItemStack s,EntityPlayer p){
  ItemStack old=m.getHeldItemMainhand();
  if(score(s)<=score(old)||!old.isEmpty()&&score(old)==0)return false;
  m.setHeldItem(EnumHand.MAIN_HAND,s.splitStack(1));m.setDropChance(EntityEquipmentSlot.MAINHAND,2);
  if(!old.isEmpty()){if(p!=null)p.inventory.placeItemBackInInventory(m.world,old);else m.entityDropItem(old,0);}
  if(!m.getEntityData().getBoolean("SC53Gun")){
   m.getEntityData().setBoolean("SC53Gun",true);
   for(EntityPlayer who:m.world.playerEntities)if(who.getDistanceSq(m)<1024)P54Talk.line(who,"shadow",new TextComponentString("Ah, shit, here we go again..."));
  }
  return true;
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void give(PlayerInteractEvent.EntityInteract ev){
  if(ev.getHand()!=EnumHand.MAIN_HAND||!(ev.getTarget() instanceof LegacyCharacter))return;
  LegacyCharacter m=(LegacyCharacter)ev.getTarget();EntityPlayer p=ev.getEntityPlayer();
  ItemStack med=p.getHeldItemMainhand();
  if(mobian(m)&&!med.isEmpty()&&"roughtweaks".equals(med.getItem().getRegistryName().getNamespace())){
   String key=med.getItem().getRegistryName().getPath().replace("_","");
   if(!key.matches("salve|plaster|bandage|medikit|medkit|medikitenchanted|enchantedmedikit|enchantedmedkit"))return;
   ev.setCanceled(true);ev.setCancellationResult(EnumActionResult.SUCCESS);
   if(p.world.isRemote||p.isSpectator()||!m.isEntityAlive()||m.getHealth()>=m.getMaxHealth()||p.getCooldownTracker().hasCooldown(med.getItem()))return;
   Item item=med.getItem();float heal=key.equals("salve")?2:key.equals("plaster")?3:key.equals("bandage")?4:8;
   ItemStack remainder=ItemStack.EMPTY;int rate=20;net.minecraft.potion.PotionEffect effect=null;
   // ItemHeal.onUsingTick changes its user's active hand. Keep the patient's equipment intact.
   try{
    heal=((Number)medicalField(item,"healAmount")).floatValue();
    rate=((Number)medicalField(item,"healRate")).intValue();
    effect=(net.minecraft.potion.PotionEffect)medicalField(item,"effect");
    ItemStack empty=(ItemStack)medicalField(item,"returnStack");if(empty!=null)remainder=empty.copy();
   }catch(ReflectiveOperationException|ClassCastException ignored){}
   float before=m.getHealth();m.heal(heal);
   if(m.getHealth()>before){
    if(effect!=null)m.addPotionEffect(new net.minecraft.potion.PotionEffect(effect));
    if(!p.capabilities.isCreativeMode){
     if(med.isItemStackDamageable())med.damageItem(1,p);else med.shrink(1);
     if(med.isEmpty()||med.isItemStackDamageable()&&med.getItemDamage()>=med.getMaxDamage())p.setHeldItem(EnumHand.MAIN_HAND,remainder);
    }
    p.getCooldownTracker().setCooldown(item,Math.max(1,rate));particles(m,EnumParticleTypes.VILLAGER_HAPPY);
   }
   return;
  }
  if(!(m instanceof LegacyCharacter.Shadow)||score(p.getHeldItemMainhand())==0||!ownedBy(m,p))return;
  ev.setCanceled(true);ev.setCancellationResult(EnumActionResult.SUCCESS);
  if(!p.world.isRemote)equip(m,p.getHeldItemMainhand(),p);
 }
 static Object medicalField(Item item,String name)throws ReflectiveOperationException{
  Field field=item.getClass().getDeclaredField(name);field.setAccessible(true);return field.get(item);
 }
 static boolean want(boolean air,int count,int stuck){return air||count>=3||stuck>=60;}
 static void ranged(LegacyCharacter m,boolean wolf){
  NBTTagCompound d=m.getEntityData();
  if(!wolf&&m.ticksExisted%10==0)for(EntityItem i:m.world.getEntitiesWithinAABB(EntityItem.class,m.getEntityBoundingBox().grow(1.6))){
   if(!i.isDead&&i.getOwner()==null&&m.canEntityBeSeen(i)&&equip(m,i.getItem(),null)){if(i.getItem().isEmpty())i.setDead();else i.setItem(i.getItem().copy());break;}
  }
  EntityLivingBase t=m.getAttackTarget();
  if(t==null||!t.isEntityAlive()||protectedTarget(m,t)||P50.mode(m)==1||!wolf&&score(m.getHeldItemMainhand())<=0){d.removeTag("SC53Wait");return;}
  double r=m.getDistanceSq(t);int wait=d.getInteger("SC53Wait");
  if(t.getEntityId()!=d.getInteger("SC53Target")||r<6||r+2<d.getDouble("SC53Dist"))wait=0;
  d.setInteger("SC53Target",t.getEntityId());d.setInteger("SC53Wait",wait+5);d.setDouble("SC53Dist",r);
  if(r>1600||!m.canEntityBeSeen(t)||d.getLong("SC53Fire")>m.world.getTotalWorldTime())return;
  if(!wolf){
   boolean fly=t instanceof EntityFlying||t.hasNoGravity()||!t.onGround&&t.posY>m.posY+1.5;
   int count=0;
   if(!fly&&wait<60)for(EntityLivingBase a:m.world.getEntitiesWithinAABB(EntityLivingBase.class,m.getEntityBoundingBox().grow(12)))
    if(a.isEntityAlive()&&(a instanceof IMob||a instanceof GroundBadnik||a instanceof SoniBoss)&&!protectedTarget(m,a)&&++count>=3)break;
   if(!want(fly,count,wait))return;
  }else if(r<9||r>900)return;
  Vec3d from=m.getPositionEyes(1),to=t.getPositionEyes(1);
  for(EntityLivingBase a:m.world.getEntitiesWithinAABB(EntityLivingBase.class,new AxisAlignedBB(from,to).grow(1)))
   if(a!=t&&a!=m&&(a instanceof EntityPlayer||a instanceof LegacyCharacter)&&a.getEntityBoundingBox().grow(.32).calculateIntercept(from,to)!=null)return;
  m.faceEntity(t,180,180);m.rotationYawHead=m.rotationYaw;
  long now=m.world.getTotalWorldTime();
  if(wolf&&score(m.getHeldItemMainhand())<=0){
   EntityTippedArrow a=new EntityTippedArrow(m.world,m);a.setDamage(3);a.pickupStatus=net.minecraft.entity.projectile.EntityArrow.PickupStatus.DISALLOWED;
   a.shoot(to.x-from.x,to.y-from.y+Math.sqrt(r)*.08,to.z-from.z,2f,1f);m.world.spawnEntity(a);d.setLong("SC53Fire",now+24);
  }else try{d.setLong("SC53Fire",now+Math.max(5,delay.getInt(m.getHeldItemMainhand().getItem())));fire.invoke(m.getHeldItemMainhand().getItem(),m,1f,1f);}
  catch(ReflectiveOperationException|LinkageError e){d.setLong("SC53Fire",now+200);}
 }
 static void ride(LegacyCharacter m,EntityPlayer p){
  Entity v=p==null?null:p.getRidingEntity();NBTTagCompound d=m.getEntityData();
  if(d.hasUniqueId("SC53Ride")){
   if(v==null||!d.getUniqueId("SC53Ride").equals(v.getUniqueID())||!follows(m)||!m.isRiding()){
    m.dismountRidingEntity();d.removeTag("SC53Ride");
   }
   return;
  }
  if(v==null||!follows(m)||m.isRiding()||m.isBeingRidden()||m.getLeashed()||v instanceof EntityLivingBase||m.getDistanceSq(v)>144)return;
  Entity seat=v;
  if(v instanceof EntityMinecart){
   if(train==null)return;
   try(Stream<?> stream=(Stream<?>)train.invoke(null,v)){
    seat=(Entity)stream.filter(a->a instanceof EntityMinecart&&a!=v&&((EntityMinecart)a).canBeRidden()&&!((Entity)a).isBeingRidden()&&m.getDistanceSq((Entity)a)<256)
     .min(Comparator.comparingDouble(a->m.getDistanceSq((Entity)a))).orElse(null);
   }catch(ReflectiveOperationException|LinkageError e){return;}
  }
  if(seat!=null&&seat.isEntityAlive()&&m.startRiding(seat)){m.getNavigator().clearPath();d.setUniqueId("SC53Ride",v.getUniqueID());}
 }
 static void tick(LegacyCharacter m){
  if(m.ticksExisted%5!=0)return;
  UUID id=owner(m);EntityPlayer p=id==null?null:m.world.getPlayerEntityByUUID(id);
  NBTTagCompound state=m.getEntityData();
  if(state.hasUniqueId("SC54Passenger")){
   if(state.getLong("SC53Hug")>m.world.getTotalWorldTime()&&m.isBeingRidden()){m.getNavigator().clearPath();return;}
   for(Entity rider:m.getPassengers())if(rider.getUniqueID().equals(state.getUniqueId("SC54Passenger")))rider.dismountRidingEntity();
   state.removeTag("SC54Passenger");
  }
  if(m instanceof P53Actors.Whisper){
   if(m.getHeldItemMainhand().isEmpty()&&fire!=null){
    Item gun=Item.REGISTRY.getObject(new ResourceLocation("techguns:teslagun"));
    if(gun!=null&&gun!=Items.AIR){m.setHeldItem(EnumHand.MAIN_HAND,new ItemStack(gun));m.setDropChance(EntityEquipmentSlot.MAINHAND,0);}
   }
   long time=m.world.getWorldTime(),night=time/24000+1;
   if(time%24000>=14500&&time%24000<=20500&&state.getLong("SC54Moon")!=night&&m.ticksExisted%40==0&&
      m.getAttackTarget()==null&&m.world.provider.isSurfaceWorld()&&m.world.canSeeSky(m.getPosition().up())&&!m.world.isRaining()&&
      m.getRNG().nextInt(m.world.getMoonPhase()==0?45:220)==0){
    state.setLong("SC54Moon",night);m.playSound(net.minecraft.init.SoundEvents.ENTITY_WOLF_HOWL,1.25f,1f);
   }
  }
  ride(m,p);
  if(m instanceof LegacyCharacter.Rouge)jewels(m);
  boolean shadow=m instanceof LegacyCharacter.Shadow;
  if(shadow||m instanceof P53Actors.Whisper)ranged(m,!shadow);
  if(p==null||!p.isEntityAlive()||p.isSpectator()||m.isRiding()||m.getAttackTarget()!=null)return;
  NBTTagCompound d=m.getEntityData();long now=m.world.getTotalWorldTime();
  if(!d.hasKey("SC53LastHug"))d.setLong("SC53LastHug",now);
  if(m.getDistanceSq(p)>5||!m.canEntityBeSeen(p))return;
  if(shadow&&now-d.getLong("SC53LastHug")>72000&&m.getRNG().nextInt(240)==0&&p.getHealth()>4&&!p.capabilities.disableDamage&&!p.isBurning()&&p.onGround){
   m.swingArm(EnumHand.MAIN_HAND);p.setHealth(Math.max(1,p.getHealth()-1));d.setLong("SC53LastHug",now);
  }
 }
}
