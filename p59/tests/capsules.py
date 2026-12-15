"""Compile the production handler body against a small in-memory test world."""
import sys,tempfile,subprocess,zipfile,json
from pathlib import Path
from nbt43 import loads,ls,pos
z=zipfile.ZipFile(sys.argv[1])
def cells(n):
 t=loads(z.read('assets/sonicraft/structures_1201/'+n+'.nbt'))
 return {pos(b):ls(t,'palette')[b['state'][1]]['Name'][1].split(':')[1] for b in ls(t,'blocks')}
v=json.loads(z.read('assets/sonicraft/backport/features45.json'))
f,=[f for f in v if f['original']=='animal_capsule']
assert len(set(f['biomes']))==19 and f['chance']==64 and f['offset']==[-1,-1,-1]
src=z.read('META-INF/sonicraft-p59/P56Capsules.java').decode()
src='import java.util.*;\n'+src[src.index('public final class'):].replace('@SubscribeEvent ','')
mock="""
class ResourceLocation{
 String key; ResourceLocation(String n){key=n;}String getPath(){return key;}String getNamespace(){return "sonicraft";}
}
class Block{
 ResourceLocation key;Block(String s){key=new ResourceLocation(s);}ResourceLocation getRegistryName(){return key;}Block getBlock(){return this;}
}
class Content{static Map<String,Block> BLOCKS=new HashMap<>();}
class BlockPos{
 int x,y,z;
 BlockPos(double i,double j,double k){x=(int)Math.floor(i);y=(int)Math.floor(j);z=(int)Math.floor(k);}
 BlockPos down(int n){return add(0,-n,0);}BlockPos down(){return down(1);}
 BlockPos add(int i,int j,int k){return new BlockPos(x+i,y+j,z+k);}
 int getX(){return x;}int getY(){return y;}int getZ(){return z;}
 public int hashCode(){return x+100*y+100000*z;}public boolean equals(Object o){return o instanceof BlockPos&&hashCode()==o.hashCode();}
 static List<BlockPos> getAllInBox(BlockPos a,BlockPos b){
 List<BlockPos> r=new ArrayList<>();for(int i=a.x;i<=b.x;i++)for(int j=a.y;j<=b.y;j++)for(int k=a.z;k<=b.z;k++)r.add(new BlockPos(i,j,k));return r;}
}
class AxisAlignedBB{
 double minX=1.2,maxX=1.8,minZ=1.2,maxZ=1.8,minY;AxisAlignedBB(BlockPos p){minY=p.y+1;}
 AxisAlignedBB grow(int...args){return this;}AxisAlignedBB expand(int...args){return this;}
}
class Entity{double motionX,motionY,motionZ;void setNoGravity(boolean v){}}
class EntityLiving extends Entity{String name;EntityLiving(String id){name=id;}void setNoAI(boolean b){}}
class EntityList{static ResourceLocation getKey(EntityLiving e){return new ResourceLocation(e.name);}}
class EntityPlayer{
 World world;boolean onGround=true;AxisAlignedBB getEntityBoundingBox(){return new AxisAlignedBB(world.button);}
 boolean isSpectator(){return false;}boolean isEntityAlive(){return true;}
}
class P55Actors{static Entity spawn(World w,String id,double x,double y,double z){
 if(!w.released.add(id))throw new AssertionError(id);return new Entity();}}
class P55List{static class CapsuleCoreEntity{void setDead(){}}}
class World{
 boolean isRemote,allowed=true;BlockPos button;
 Map<BlockPos,Block> blocks=new HashMap<>();Set<String> released=new HashSet<>();
 void put(int x,int y,int z,String k){BlockPos p=new BlockPos(x,y,z);blocks.put(p,Content.BLOCKS.computeIfAbsent(k,Block::new));if(k.equals("capsule_button"))button=p;}
 boolean isBlockLoaded(BlockPos p){return true;}boolean isAreaLoaded(BlockPos p,int r){return true;}
 boolean isBlockModifiable(EntityPlayer p,BlockPos b){return allowed;}
 Block getBlockState(BlockPos p){return blocks.getOrDefault(p,new Block("air"));}
 boolean setBlockToAir(BlockPos p){return blocks.remove(p)!=null;}
 void playSound(Object...args){}
 <T>List<T> getEntitiesWithinAABB(Class<T> c,AxisAlignedBB box){List<T> l=new ArrayList<>();if(c==EntityLiving.class)for(String id:released)l.add(c.cast(new EntityLiving(id)));return l;}
}
class WorldServer extends World{void spawnParticle(Object...args){}}
enum EnumParticleTypes{EXPLOSION_NORMAL}enum SoundCategory{BLOCKS}enum SoundEvents{BLOCK_METAL_BREAK}
enum EnumActionResult{SUCCESS}
class TickEvent{enum Phase{END}static class PlayerTickEvent{Phase phase=Phase.END;EntityPlayer player;}}
class PlayerInteractEvent{static class RightClickBlock{
 EntityPlayer p;EntityPlayer getEntityPlayer(){return p;}BlockPos getPos(){return p.world.button;}
 void setCanceled(boolean v){}void setCancellationResult(EnumActionResult r){}
}}
class Tests{
 static void check(World w,boolean click,int floor){
  EntityPlayer p=new EntityPlayer();p.world=w;
  TickEvent.PlayerTickEvent tick=new TickEvent.PlayerTickEvent();tick.player=p;
  PlayerInteractEvent.RightClickBlock use=new PlayerInteractEvent.RightClickBlock();use.p=p;
  w.allowed=false;P56Capsules.press(use);assert w.released.isEmpty();w.allowed=true;
  w.isRemote=true;P56Capsules.touch(tick);assert w.released.isEmpty();w.isRemote=false;
  if(click)w.released.add("pocky");
  if(click)P56Capsules.press(use);else P56Capsules.touch(tick);
  assert w.released.size()==7:w.released;
  assert w.blocks.size()==floor:w.blocks.size();
  for(Block b:w.blocks.values())assert b.key.key.equals("capsule_platform");
  w.released.clear();P56Capsules.press(use);P56Capsules.touch(tick);assert w.released.isEmpty();
 }
 public static void main(String[] args){
"""
for name in ['animal_capsule','animal_capsule_p48',f['template']]:
 grid=cells(name)
 assert grid[1,1 if name==f['template'] else 12,1]=='capsule_core'
 mock+='for(boolean click:new boolean[]{true,false}){World w=new WorldServer();\n'
 for (x,y,a),k in grid.items():
  if k!='air':mock+=f'w.put({x},{y},{a},"{k}");\n'
 mock+='check(w,click,%d);}\n'%sum(k=='capsule_platform' for k in grid.values())
with tempfile.TemporaryDirectory() as d:
 p=Path(d)/'P56Capsules.java';p.write_text(src+mock+'}}')
 subprocess.run(['javac','--release','8','-Xlint:-options',str(p)],check=True)
 subprocess.run(['java','-ea','-cp',d,'Tests'],check=True)
print('PASS capsule handler on test doubles: 3 packaged NBT layouts x click/landing, permissions, client, repeated activation, existing animals and platform preservation')
