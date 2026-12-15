package org.sonicraft.backport;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.*;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
@Mod.EventBusSubscriber(modid="sonicraft")
public final class P58Ruby extends Item {
 static final String ORIGIN="SC58Origin",BACK="SC58Back",EXILE="SC58Exile";
 static final Item RUBY=item(new P58Ruby(),"phantom_ruby"),PROTO=item(new Item(),"phantom_ruby_prototype");
 static Item item(Item i,String key){return i.setRegistryName("sonicraft",key).setTranslationKey("sonicraft."+key).setMaxStackSize(1).setCreativeTab(SonicraftLegacy.TAB);}
 static final SoundEvent SWIRL=sound("phantomruby.activate"),MUSIC=sound("nullspace.music");
 static SoundEvent sound(String k){return new SoundEvent(new ResourceLocation("sonicraft",k)).setRegistryName("sonicraft",k);}
 @SubscribeEvent public static void items(RegistryEvent.Register<Item> ev){ev.getRegistry().registerAll(RUBY,PROTO);}
 @SubscribeEvent public static void sounds(RegistryEvent.Register<SoundEvent> ev){ev.getRegistry().registerAll(SWIRL,MUSIC);}
 @SubscribeEvent public static void rules(WorldEvent.Load e){
  GameRules rules=e.getWorld().getGameRules();
  if(!e.getWorld().isRemote&&!rules.hasRule("nullSpaceAccess"))rules.addGameRule("nullSpaceAccess","true",GameRules.ValueType.BOOLEAN_VALUE);
 }
 @SubscribeEvent public static void drops(LivingDropsEvent e){
  if(e.getEntityLiving() instanceof SoniBoss.Infinite&&!e.getEntityLiving().world.isRemote&&e.getEntityLiving().world.getGameRules().getBoolean("doMobLoot")){
   EntityLivingBase b=e.getEntityLiving();
   e.getDrops().add(new net.minecraft.entity.item.EntityItem(b.world,b.posX,b.posY,b.posZ,new ItemStack(PROTO)));
  }
 }
 @Override public ActionResult<ItemStack> onItemRightClick(World w,EntityPlayer p,EnumHand h){
  ItemStack stack=p.getHeldItem(h);
  if(w.isRemote)return new ActionResult<>(EnumActionResult.SUCCESS,stack);
  if(p.isSneaking())use(p,p);
  else if(p.dimension==P58Null.id)guide(p);
  else msg(p,"hint");
  return new ActionResult<>(EnumActionResult.SUCCESS,stack);
 }
 static void guide(EntityPlayer p){
  int[] s=P58Grid.nearest(p.world.getSeed(),p.getPosition().getX(),p.getPosition().getZ());
  msg(p,"guide",s[0],s[2]);
 }
 static void msg(EntityPlayer p,String k,Object... args){p.sendStatusMessage(new TextComponentTranslation("sonicraft.null58."+k,args),true);}
 @SubscribeEvent public static void block(PlayerInteractEvent.RightClickBlock e){
  EntityPlayer p=e.getEntityPlayer();
  if(p.isSneaking()&&e.getItemStack().getItem()==RUBY){
   e.setCanceled(true);e.setCancellationResult(EnumActionResult.SUCCESS);
   if(!p.world.isRemote)use(p,p);
  }
 }
 @SubscribeEvent public static void mob(PlayerInteractEvent.EntityInteract e){
  EntityPlayer p=e.getEntityPlayer();Entity t=e.getTarget();
  if(e.getItemStack().getItem()!=RUBY)return;
  e.setCanceled(true);e.setCancellationResult(EnumActionResult.SUCCESS);
  if(p.world.isRemote)return;
  if(p.isSneaking()){use(p,p);return;}
  if(!(t instanceof EntityLiving)||!t.isNonBoss()||t instanceof SoniBoss||
     t instanceof P55Actors.Ride||p.getDistanceSq(t)>36||!p.canEntityBeSeen(t)){msg(p,"blocked");return;}
  use(p,(EntityLiving)t);
 }
 static void use(EntityPlayer p,EntityLivingBase t){
  if(p.isSpectator()||p.getCooldownTracker().hasCooldown(RUBY))return;
  if(!move(t,false)){msg(p,"blocked");return;}
  p.getCooldownTracker().setCooldown(RUBY,60);
 }
 static BlockPos safe(WorldServer w,EntityLivingBase e,BlockPos start){
  for(int r=0;r<=6;r++)for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
   if(Math.max(Math.abs(x),Math.abs(z))!=r)continue;
   BlockPos col=start.add(x,0,z);
   if(!w.getWorldBorder().contains(col))continue;
   w.getChunk(col);
   for(int i=0;i<13;i++){
    BlockPos b=col.up((i%2==0?1:-1)*((i+1)/2));
    if(b.getY()<1||b.getY()+e.height>=w.getActualHeight()||!w.getBlockState(b.down()).isSideSolid(w,b.down(),EnumFacing.UP))continue;
    AxisAlignedBB box=e.getEntityBoundingBox().offset(b.getX()+.5-e.posX,b.getY()-e.posY,b.getZ()+.5-e.posZ);
    if(w.getCollisionBoxes(null,box).isEmpty()&&!w.containsAnyLiquid(box)&&w.checkNoEntityCollision(box))return b;
   }
  }
  return null;
 }
 static boolean move(EntityLivingBase e,boolean forced){
  if(e.world.isRemote||!e.isEntityAlive()||e.isRiding()||e.isBeingRidden()||e.getServer()==null||P58Null.type==null)return false;
  boolean back=e.dimension==P58Null.id;
  if(!back&&(!e.world.getGameRules().getBoolean("nullSpaceAccess")||
     e.dimension!=0&&e.dimension!=MobiusWorld.dimensionId&&e.dimension!=Island49.dimensionId))return false;
  NBTTagCompound d=e.getEntityData(),o=d.getCompoundTag(ORIGIN);
  int dim=back?o.getInteger("dim"):P58Null.id;
  if(dim==e.dimension||!DimensionManager.isDimensionRegistered(dim))return false;
  WorldServer w=e.getServer().getWorld(dim);
  if(w==null||w.provider.getDimension()!=dim)return false;
  BlockPos src=e.getPosition(),start=back?(o.hasKey("pos")?BlockPos.fromLong(o.getLong("pos")):w.getSpawnPoint()):new BlockPos(src.getX(),88,src.getZ());
  BlockPos dest=safe(w,e,start);
  if(dest==null&&back){
   w.getChunk(start);dest=safe(w,e,w.getHeight(start));
   if(dest==null)dest=safe(w,e,w.getSpawnPoint());
  }
  if(dest==null)return false;
  final BlockPos at=dest;int old=e.dimension;
  Entity moved=e.changeDimension(dim,(world,a,yaw)->{
   a.motionX=a.motionY=a.motionZ=0;a.fallDistance=0;
   a.setLocationAndAngles(at.getX()+.5,at.getY(),at.getZ()+.5,yaw,a.rotationPitch);
  });
  if(moved==null||moved.dimension!=dim)return false;
  NBTTagCompound data=moved.getEntityData();data.removeTag(EXILE);data.removeTag(BACK);
  if(back)data.removeTag(ORIGIN);
  else{
   NBTTagCompound home=new NBTTagCompound();home.setInteger("dim",old);home.setLong("pos",src.toLong());data.setTag(ORIGIN,home);
   if(forced)data.setInteger(BACK,240);
   if(moved instanceof EntityPlayer)guide((EntityPlayer)moved);
  }
  moved.fallDistance=0;moved.motionX=moved.motionY=moved.motionZ=0;moved.velocityChanged=true;
  w.playSound(null,at,SWIRL,SoundCategory.PLAYERS,.65f,1);
  w.spawnParticle(EnumParticleTypes.PORTAL,at.getX()+.5,at.getY()+1,at.getZ()+.5,42,.35,.55,.35,.3);
  return true;
 }
 @SubscribeEvent(priority=net.minecraftforge.fml.common.eventhandler.EventPriority.LOWEST)
 public static void damage(net.minecraftforge.event.entity.living.LivingDamageEvent event){
  if(event.getAmount()<=0)return;
  Entity victim=event.getEntityLiving(),shooter=event.getSource().getTrueSource();
  if(!(victim instanceof EntityPlayerMP)||!(shooter instanceof SoniBoss.Infinite||shooter instanceof LegacyCharacter.Infinite&&Companions42.owner((LegacyCharacter)shooter)==null)||victim.dimension==P58Null.id)return;
  EntityPlayerMP p=(EntityPlayerMP)victim;
  if(p.capabilities.disableDamage||p.isSpectator()||p.getEntityData().getLong("SC58Immune")>p.world.getTotalWorldTime())return;
  p.getEntityData().setBoolean(EXILE,true);
 }
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event){
  if(event.phase!=TickEvent.Phase.END||!(event.player instanceof EntityPlayerMP)||!event.player.isEntityAlive())return;
  EntityPlayerMP p=(EntityPlayerMP)event.player;NBTTagCompound d=p.getEntityData();
  if(d.getBoolean(EXILE)){
   d.removeTag(EXILE);
   if(p.dimension!=P58Null.id&&move(p,true))msg(p,"exile");
   return;
  }
  if(p.dimension!=P58Null.id)return;
  if(d.hasKey(BACK)){
   int ticks=d.getInteger(BACK)-1;
   if(ticks>0)d.setInteger(BACK,ticks);
   else if(move(p,false))d.setLong("SC58Immune",p.world.getTotalWorldTime()+600);
   else d.setInteger(BACK,20);
   return;
  }
  if(p.isSneaking()&&p.getHeldItemMainhand().isEmpty()&&p.getHeldItemOffhand().isEmpty()){
   int t=d.getInteger("SC58Exit")+1;d.setInteger("SC58Exit",t);if(t%20==0||t==1)msg(p,"exit",Math.max(0,(119-t)/20));
   if(t>=100){d.removeTag("SC58Exit");move(p,false);}
  }else if(!p.isSneaking()||!p.getHeldItemMainhand().isEmpty()||!p.getHeldItemOffhand().isEmpty())d.removeTag("SC58Exit");
 }
}
