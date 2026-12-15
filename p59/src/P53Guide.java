package org.sonicraft.backport;
import net.minecraft.world.*;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.registry.*;
import java.util.*;
@Mod.EventBusSubscriber(modid="sonicraft")
public final class P53Guide{
 public static final Item TOTEM=new Item(){
  @Override public ActionResult<ItemStack> onItemRightClick(World w,EntityPlayer p,EnumHand h){
   ItemStack s=p.getHeldItem(h);
   if(!w.isRemote){
    Orb orb=new Orb(w,p);orb.shoot(p,p.rotationPitch,p.rotationYaw,0,1.25f,0);
    if(w.spawnEntity(orb)){p.getCooldownTracker().setCooldown(this,40);s.damageItem(1,p);}
   }
   return new ActionResult<>(EnumActionResult.SUCCESS,s);
  }
 }.setMaxDamage(32).setMaxStackSize(1).setCreativeTab(CreativeTabs.TOOLS).setTranslationKey("sonicraft.totem_of_guidance").setRegistryName("sonicraft","totem_of_guidance");
 @SubscribeEvent public static void items(RegistryEvent.Register<Item> ev){ev.getRegistry().register(TOTEM);}
 @SubscribeEvent public static void entities(RegistryEvent.Register<EntityEntry> ev){
  ev.getRegistry().register(EntityEntryBuilder.<Orb>create().entity(Orb.class).id(new ResourceLocation("sonicraft","totem_of_guidance_projectile"),791)
   .name("sonicraft.totem_of_guidance_projectile").tracker(64,2,true).build());
 }
 public static final class Orb extends EntityThrowable{
  public Orb(World w){super(w);}
  Orb(World w,EntityPlayer p){super(w,p);}
  protected void onImpact(RayTraceResult hit){
   if(world.isRemote||hit.entityHit!=null&&hit.entityHit==getThrower())return;
   BlockPos b=hit.typeOfHit==RayTraceResult.Type.BLOCK?hit.getBlockPos().offset(hit.sideHit):getPosition();
   Tikal t=new Tikal(world);t.setPosition(b.getX()+.5,b.getY(),b.getZ()+.5);
   if(getThrower()!=null)t.getEntityData().setUniqueId("SC53Guide",getThrower().getUniqueID());
   if(t.isNotColliding()&&world.getEntitiesWithinAABB(Tikal.class,new AxisAlignedBB(b).grow(16)).isEmpty())world.spawnEntity(t);
   setDead();
  }
  public void onUpdate(){super.onUpdate();if(!world.isRemote&&ticksExisted>120)setDead();}
 }
 public static abstract class Pet extends P53More.Wild{
  Pet(World w){super(w);}
 }
 public static final class MotobugPet extends Pet{public MotobugPet(World w){super(w);}}
 public static final class BuzzBomberPet extends Pet{public BuzzBomberPet(World w){super(w);}}
 public static final class CrabmeatPet extends Pet{public CrabmeatPet(World w){super(w);}}
 public static final class NewtronPet extends Pet{public NewtronPet(World w){super(w);}}
 public static final class SplatsPet extends Pet{public SplatsPet(World w){super(w);}}
 public static final class CaterkillerPet extends Pet{public CaterkillerPet(World w){super(w);}}
 public static final class Tikal extends P53More.Wild{public Tikal(World w){super(w);}}
 public static final class OmochaoEntity extends Pet{public OmochaoEntity(World w){super(w);}}
 public static final class MephilesDisguise extends P53More.Foe{public MephilesDisguise(World w){super(w);}}
 public static final class ReplicaShadow extends P53More.Foe{public ReplicaShadow(World w){super(w);}}
 public static final class ReplicaMetalSonic extends P53More.Foe{public ReplicaMetalSonic(World w){super(w);}}
 public static final class ReplicaChaos extends P53More.Foe{public ReplicaChaos(World w){super(w);}}
 public static final class ChaosZero extends P53More.Foe{public ChaosZero(World w){super(w);}}
 // TYPES
 static final Set<String> kinds=new HashSet<>(Arrays.asList("motobug","buzz_bomber","crabmeat","caterkiller","newtron","splats"));
 @SubscribeEvent public static void repair(PlayerInteractEvent.EntityInteract ev){
  if(ev.getHand()!=EnumHand.MAIN_HAND)return;
  Entity raw=ev.getTarget();EntityPlayer p=ev.getEntityPlayer();ItemStack s=ev.getItemStack();
  if(raw instanceof Pet){
   Pet m=(Pet)raw;
   if(!s.isEmpty()&&s.getItem()!=Badniks.SCRAP)return;
   if(Companions42.owner(m)!=null&&!Companions42.ownedBy(m,p))return;
   ev.setCanceled(true);ev.setCancellationResult(EnumActionResult.SUCCESS);
   if(m.world.isRemote)return;
   if(Companions42.owner(m)==null){m.getEntityData().setUniqueId(Companions42.OWNER,p.getUniqueID());m.enablePersistence();}
   if(!s.isEmpty()){if(m.getHealth()<m.getMaxHealth()){m.heal(5);if(!p.capabilities.isCreativeMode)s.shrink(1);}}
   else m.getEntityData().setBoolean("SC53Stay",!m.getEntityData().getBoolean("SC53Stay"));
   Companions42.particles(m,EnumParticleTypes.HEART);return;
  }
  if(!(raw instanceof GroundBadnik||raw instanceof P53More.NewtronBlue||raw instanceof P53More.NewtronGreen||raw instanceof P53More.SplatsClassic)||!p.isSneaking()||s.getItem()!=Badniks.SCRAP||s.getCount()<4)return;
  EntityLivingBase bot=(EntityLivingBase)raw;
  String k=raw instanceof GroundBadnik?((GroundBadnik)raw).definition().id:raw instanceof P53More.SplatsClassic?"splats":"newtron";
  if(!kinds.contains(k)||bot.getHealth()>bot.getMaxHealth()*.5f||!bot.isEntityAlive())return;
  ev.setCanceled(true);ev.setCancellationResult(EnumActionResult.SUCCESS);
  if(p.world.isRemote)return;
  Entity pet=EntityList.createEntityByIDFromName(new ResourceLocation("sonicraft",k+"_pet"),p.world);
  if(!(pet instanceof Pet))return;
  pet.copyLocationAndAnglesFrom(bot);pet.getEntityData().setUniqueId(Companions42.OWNER,p.getUniqueID());
  ((Pet)pet).enablePersistence();
  if(p.world.spawnEntity(pet)){bot.setDead();if(!p.capabilities.isCreativeMode)s.shrink(4);Companions42.particles((Pet)pet,EnumParticleTypes.HEART);}
 }
 @SubscribeEvent public static void act(LivingEvent.LivingUpdateEvent ev){
  EntityLivingBase a=ev.getEntityLiving();if(a.world.isRemote)return;
  if(a instanceof Pet){
   Pet pet=(Pet)a;UUID id=Companions42.owner(pet);if(id==null)return;
   if(pet.getEntityData().getBoolean("SC53Stay")){pet.getNavigator().clearPath();return;}
   if(a.ticksExisted%10!=0)return;
   EntityPlayer p=a.world.getPlayerEntityByUUID(id);
   if(p!=null&&pet.getDistanceSq(p)>12)pet.getNavigator().tryMoveToEntityLiving(p,1.2);
  }else if(a instanceof Tikal){
   Tikal t=(Tikal)a;NBTTagCompound tag=t.getEntityData();int age=tag.getInteger("SC53Age")+1;tag.setInteger("SC53Age",age);
   if(age>600){t.setDead();return;}
   if(age%20!=0)return;
   for(EntityLivingBase e:t.world.getEntitiesWithinAABB(EntityLivingBase.class,t.getEntityBoundingBox().grow(12)))
    if(e instanceof GroundBadnik||e instanceof SoniBoss||e instanceof P53Robots.Unit||e instanceof P53More.Foe)e.addPotionEffect(new net.minecraft.potion.PotionEffect(net.minecraft.init.MobEffects.GLOWING,50,0,false,false));
   if(tag.hasUniqueId("SC53Guide")){
    EntityPlayer p=t.world.getPlayerEntityByUUID(tag.getUniqueId("SC53Guide"));
    if(p!=null&&t.getDistanceSq(p)>16)t.getNavigator().tryMoveToEntityLiving(p,1.25);
   }
   Companions42.particles(t,EnumParticleTypes.END_ROD);
  }
 }
}
