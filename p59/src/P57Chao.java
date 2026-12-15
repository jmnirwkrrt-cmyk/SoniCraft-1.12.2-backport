package org.sonicraft.backport;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.world.WorldServer;
import static net.minecraft.inventory.EntityEquipmentSlot.*;
import org.sonicraft.backport.P55Actors.Pet;

final class P57Chao {
 static String accessory(ItemStack s){
  if(s.isEmpty())return "";
  ResourceLocation key=s.getItem().getRegistryName();
  if(key==null||!(key.getNamespace().equals("minecraft")||key.getNamespace().equals("sonicraft")))return "";
  String n=key.getPath();
  switch(n){
   case "log":return "log_"+new String[]{"oak","spruce","birch","jungle"}[s.getMetadata()&3];
   case "log2":return (s.getMetadata()&1)==0?"log_acacia":"log_dark_oak";
   case "green_hill_palm_log":case "green_hill_palm_log_scorched":case "beachpalm_log":return "log_beachpalm";
   case "hillpine_log":case "chilly_blossom_log":case "genesis_oak_log":case "neo_palm_log":return "log_"+n.substring(0,n.length()-4);
   case "apple":case "golden_apple":case "pumpkin":case "flower_pot":case "bucket":case "journalist_hat":return n;
   case "melon_block":return "melon";
   case "skull":return s.getMetadata()==0?n:"";
   case "amethyst_shard":return "amethyst";
   case "diamond":case "ruby":case "emerald":case "peridot":case "topaz":case "garnet":case "sapphire":return n;
   default:return "";
  }
 }
 static boolean interact(Pet c,EntityPlayer p,ItemStack s){
  boolean owned=c.getEntityData().hasUniqueId("Companion");
  if(!c.world.isRemote&&owned&&!c.getEntityData().getUniqueId("Companion").equals(p.getUniqueID()))return false;
  if(s.isEmpty()){
   if(!p.isSneaking()||!owned)return false;
   if(!c.world.isRemote){c.getEntityData().setBoolean("Stay57",!c.getEntityData().getBoolean("Stay57"));c.getNavigator().clearPath();}
   return true;
  }
  String n=s.getItem().getRegistryName().getPath();
  boolean fruit=n.endsWith("chao_fruit")||n.equals("neo_palm_fruit");
  if(!fruit&&!owned&&!c.world.isRemote)return false;
  if(s.getItem()==Items.SHEARS){
   if(!c.world.isRemote){
    EntityEquipmentSlot slot=c.getItemStackFromSlot(HEAD).isEmpty()?CHEST:HEAD;
    ItemStack prev=c.getItemStackFromSlot(slot);
    if(!prev.isEmpty()){
     c.setItemStackToSlot(slot,ItemStack.EMPTY);c.entityDropItem(prev,.4f);
    }else if(!c.getDataManager().get(Pet.COLOR).isEmpty())c.getDataManager().set(Pet.COLOR,"");
    else return true;
    if(!p.capabilities.isCreativeMode)s.damageItem(1,p);
    c.playSound(net.minecraft.init.SoundEvents.ENTITY_SHEEP_SHEAR,1,1);
   }return true;
  }
  String a=accessory(s);
  if(!fruit&&s.getItem()!=Items.DYE&&a.isEmpty())return false;
  if(c.world.isRemote)return true;
  if(fruit){
   c.getEntityData().setUniqueId("Companion",p.getUniqueID());c.heal(6);
   ((WorldServer)c.world).spawnParticle(EnumParticleTypes.HEART,c.posX,c.posY+1,c.posZ,4,.2,.2,.2,.02);
  }else if(s.getItem()==Items.DYE){
   String color=EnumDyeColor.byDyeDamage(s.getMetadata()).getName();
   if(color.equals("silver"))color="light_gray";
   if(color.equals("light_blue"))color="";
   if(c.getDataManager().get(Pet.COLOR).equals(color))return true;
   c.getDataManager().set(Pet.COLOR,color);
  }else{
   EntityEquipmentSlot slot=a.matches("amethyst|diamond|ruby|emerald|peridot|topaz|garnet|sapphire")?CHEST:HEAD;
   if(!c.getItemStackFromSlot(slot).isEmpty())return true;
   ItemStack one=s.copy();one.setCount(1);c.setItemStackToSlot(slot,one);c.setDropChance(slot,2);
  }
  if(!p.capabilities.isCreativeMode)s.shrink(1);return true;
 }
}
