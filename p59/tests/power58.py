"""Compile the packaged super form handler with an in-memory player and clock."""
import zipfile,sys,tempfile,subprocess
from pathlib import Path
src=zipfile.ZipFile(sys.argv[1]).read('META-INF/sonicraft-p59/P58Power.java').decode()
part=src[src.index(' static boolean full'):src.rindex('}')].replace('@SubscribeEvent ','')
part=part[:part.index(' public static void logout')]+part[part.index(' public static void tick'):]
code='''
import java.util.*;
public class Power {
 static final String STATE="SC58Super",GRACE="SC58Landing";
 static int SOUND;
 static class P58Ruby {static void msg(Object... x){}}
 static class Content{static Map<String,Item> BLOCKS=new HashMap<>();}
 static class Item{static Item getItemFromBlock(Item i){return i;}}
 static Item ring=new Item(),emerald=new Item();
 static class ItemStack{
  Item i;int n;ItemStack(Item a,int b){i=a;n=b;}
  int getCount(){return n;}Item getItem(){return i;}boolean isEmpty(){return n==0;}void shrink(int x){n-=x;}
 }
 static class NBTTagCompound extends HashMap<String,Object>{
  boolean hasKey(String k){return containsKey(k);}
  int getInteger(String k){return (Integer)getOrDefault(k,0);}
  boolean getBoolean(String k){return Boolean.TRUE.equals(get(k));}
  void setInteger(String k,int x){put(k,x);}
  void setBoolean(String k,boolean x){put(k,x);}
  void setTag(String k,NBTTagCompound x){put(k,x);}
  NBTTagCompound getCompoundTag(String k){return (NBTTagCompound)get(k);}
  void removeTag(String k){remove(k);}
 }
 static class WorldServer{boolean isRemote;void playSound(Object... x){}void spawnParticle(Object... x){}}
 static class EntityPlayer{
  EntityPlayer inventory=this,capabilities=this;
  List<ItemStack> mainInventory=new ArrayList<>();
  int mask=127,posX,posY,posZ,fallDistance;
  boolean isCreativeMode,isFlying,allowFlying,onGround;
  NBTTagCompound d=new NBTTagCompound();NBTTagCompound getEntityData(){return d;}
  WorldServer world=new WorldServer();boolean isEntityAlive(){return true;}boolean isSpectator(){return false;}
  int getPosition(){return 0;}void addPotionEffect(Object x){}void sendPlayerAbilities(){}void markDirty(){}
 }
 static class EntityPlayerMP extends EntityPlayer{}
 static class EmeraldProgression{static Item emerald(int x){return emerald;}static int stored(EntityPlayer p){return p.mask;}static int inventory(EntityPlayer p){return 0;}}
 enum EnumHand{MAIN_HAND}enum EnumActionResult{SUCCESS}enum SoundCategory{PLAYERS}enum EnumParticleTypes{SPELL_INSTANT,FIREWORKS_SPARK}
 enum MobEffects{SPEED,STRENGTH,RESISTANCE}
 static class PotionEffect{PotionEffect(Object... x){}}
 static class TickEvent{enum Phase{END}static class PlayerTickEvent{EntityPlayerMP player=new EntityPlayerMP();Phase phase=Phase.END;}}
 static class PlayerInteractEvent{static class RightClickItem extends TickEvent.PlayerTickEvent{
  EntityPlayer getEntityPlayer(){return player;}ItemStack getItemStack(){return new ItemStack(emerald,1);}EnumHand getHand(){return EnumHand.MAIN_HAND;}
  void setCanceled(boolean b){}void setCancellationResult(Object o){}
 }}
'''+part+'''
 public static void main(String[] args){
  Content.BLOCKS.put("gold_ring",ring);
  PlayerInteractEvent.RightClickItem e=new PlayerInteractEvent.RightClickItem();EntityPlayer p=e.player;
  p.mainInventory.add(new ItemStack(ring,49));use(e);assert !p.d.hasKey(STATE);
  p.mainInventory.add(new ItemStack(ring,1));p.mask=126;use(e);assert !p.d.hasKey(STATE);
  p.mask=127;use(e);for(int i=0;i<40;i++)tick(e);
  assert !p.allowFlying&&rings(p,false)==50;
  for(int i=0;i<1000;i++){tick(e);assert p.allowFlying&&rings(p,false)==49-i/20;}
  tick(e);assert !p.allowFlying&&!p.d.hasKey(STATE);
  p.allowFlying=true;p.mainInventory.add(new ItemStack(ring,64));use(e);
  for(int i=0;i<41;i++)tick(e);assert rings(p,false)==63;
  use(e);assert p.allowFlying&&!p.d.hasKey(STATE);
  use(e);p.mask=1;tick(e);assert !p.d.hasKey(STATE);
  System.out.println("PASS super form test doubles: 49/50 rings, 6/7 gems, 40 charge ticks, 1000 flight ticks, stop, pre-existing flight, missing gem");
 }
}
'''
with tempfile.TemporaryDirectory() as d:
 p=Path(d)/'Power.java';p.write_text(code)
 subprocess.run(['javac','--release','8','-Xlint:-options',str(p)],check=True)
 subprocess.run(['java','-ea','-cp',d,'Power'],check=True)
