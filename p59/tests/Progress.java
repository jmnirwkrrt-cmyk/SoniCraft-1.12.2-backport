import java.util.*;
import java.util.zip.ZipFile;
import java.lang.reflect.Method;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;
import org.sonicraft.backport.P58Grid;
public class Progress extends ClassLoader {
 public static class Item{}
 public static class Block{}
 public static class BlockPos{}
 public static class SoundEvent{}
 public enum SoundCategory{NEUTRAL}
 public enum EnumHand{MAIN_HAND,OFF_HAND}
 public static class ItemStack{
  Item i;int count;
  public ItemStack(Item v,int n){i=v;count=n;}
  public ItemStack(Block b,int n){count=n;}
  public Item func_77973_b(){return i;}
  public void func_190918_g(int n){count-=n;}
 }
 public static class World{
  public boolean field_72995_K;
  public void func_184133_a(EntityPlayer p,BlockPos b,SoundEvent e,SoundCategory c,float f,float g){}
 }
 public static class ITextComponent{}
 public static class TextComponentTranslation extends ITextComponent{public TextComponentTranslation(String k,Object[] a){}}
 public static class NBTBase{}
 public static class NBTTagCompound extends NBTBase{
  Map<String,Object> d=new HashMap<>();
  public NBTTagCompound func_74775_l(String k){return (NBTTagCompound)d.getOrDefault(k,new NBTTagCompound());}
  public boolean func_74767_n(String k){return Boolean.TRUE.equals(d.get(k));}
  public void func_74757_a(String k,boolean v){d.put(k,v);}
  public void func_74782_a(String k,NBTBase v){d.put(k,v);}
 }
 public static class EntityPlayer{
  public int field_70173_aa=100;
  public World field_70170_p=new World();
  public boolean spectator;int stored,inv,shards,rings;
  NBTTagCompound d=new NBTTagCompound();
  ItemStack s=new ItemStack(KEY,8);
  public ItemStack func_184586_b(EnumHand h){return s;}
  public boolean func_175149_v(){return spectator;}
  public boolean func_70089_S(){return true;}
  public NBTTagCompound getEntityData(){return d;}
  public BlockPos func_180425_c(){return new BlockPos();}
  public void func_146105_b(ITextComponent t,boolean b){}
  public void func_145747_a(ITextComponent t){}
 }
 public static class TickEvent{
  public enum Phase{END}
  public static class PlayerTickEvent{public Phase phase=Phase.END;public EntityPlayer player;}
 }
 public static Item KEY=new Item(),SHARD=new Item();
 public static Map BLOCKS=new HashMap<>(),SOUNDS=new HashMap<>();
 public static void giveItemToPlayer(EntityPlayer p,ItemStack s){if(s.i==SHARD)p.shards+=s.count;else p.rings+=s.count;}
 public static int stored(EntityPlayer p){return p.stored;}
 public static int inventory(EntityPlayer p){return p.inv;}
 public static void store(EntityPlayer p,int n){p.stored=n;}
 Class<?> loadMethods(String jar)throws Exception{
  ClassWriter cw=new ClassWriter(0);
  cw.visit(52,Opcodes.ACC_PUBLIC,"Run58",null,"java/lang/Object",null);
  Remapper remap=new Remapper(){
   public String map(String n){
    if(n.startsWith("java/"))return n;
    String simple=n.substring(n.lastIndexOf('/')+1);
    return simple.matches("IslandContent49|Content|FoodContent|ItemHandlerHelper|EmeraldProgression")?"Progress":"Progress$"+simple;
   }
  };
  ClassVisitor cv=new ClassRemapper(cw,remap);
  try(ZipFile z=new ZipFile(jar)){
   for(String n:new String[]{"EmeraldProgression","IslandContent49"}){
    ClassNode c=new ClassNode();
    new ClassReader(z.getInputStream(z.getEntry("org/sonicraft/backport/"+n+".class"))).accept(c,0);
    for(MethodNode m:c.methods)if(m.name.equals("redeem")||m.name.equals("unlock")){
     m.access=Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC;m.accept(cv);
    }
   }
  }
  cw.visitEnd();byte[] b=cw.toByteArray();return defineClass("Run58",b,0,b.length);
 }
 public static void main(String[] args)throws Exception{
  Class<?> c=new Progress().loadMethods(args[0]);
  Method redeem=c.getMethod("redeem",EntityPlayer.class,EnumHand.class),unlock=c.getMethod("unlock",TickEvent.PlayerTickEvent.class);
  for(int mask=0;mask<128;mask++){
   EntityPlayer p=new EntityPlayer();p.inv=mask;
   TickEvent.PlayerTickEvent ev=new TickEvent.PlayerTickEvent();ev.player=p;
   assert !(Boolean)redeem.invoke(null,p,EnumHand.OFF_HAND);
   p.spectator=true;assert !(Boolean)redeem.invoke(null,p,EnumHand.MAIN_HAND);p.spectator=false;
   p.field_70170_p.field_72995_K=true;assert !(Boolean)redeem.invoke(null,p,EnumHand.MAIN_HAND);p.field_70170_p.field_72995_K=false;
   int count=Integer.bitCount(mask);
   while(count<7){
    unlock.invoke(null,ev);assert p.shards==0;
    assert (Boolean)redeem.invoke(null,p,EnumHand.MAIN_HAND);
    count++;assert Integer.bitCount(p.inv|p.stored)==count;
   }
   assert p.s.count==1+Integer.bitCount(mask);
   unlock.invoke(null,ev);unlock.invoke(null,ev);assert p.shards==3;
   assert (Boolean)redeem.invoke(null,p,EnumHand.MAIN_HAND);assert p.rings==50;
  }
  System.out.println("PASS JAR redeem + unlock on test doubles, all 128 initial inventory masks, 7 distinct colors, 3 shards once, extra key 50 rings");
  Random rand=new Random(205246591);
  for(int i=0;i<10000;i++){
   long seed=rand.nextLong();int x=rand.nextInt(60000000)-30000000,z=rand.nextInt(60000000)-30000000;
   int[] p=P58Grid.nearest(seed,x,z);long nearest=Long.MAX_VALUE;
   for(int a=-2;a<=2;a++)for(int b=-2;b<=2;b++){
    int rx=Math.floorDiv(x,512)+a,rz=Math.floorDiv(z,512)+b;
    int[] q=P58Grid.site(seed,rx,rz);assert q[1]>=88&&q[1]<=90;
    assert q[0]-512*rx>=8&&q[0]-512*rx<=152&&q[2]-512*rz>=8&&q[2]-512*rz<=152;
    long dx=x-q[0],dz=z-q[2];nearest=Math.min(nearest,dx*dx+dz*dz);
   }
   long dx=x-p[0],dz=z-p[2];assert nearest==dx*dx+dz*dz;
  }
  System.out.println("PASS 10000 Null Space locator comparisons including negative coordinates");
 }
}
