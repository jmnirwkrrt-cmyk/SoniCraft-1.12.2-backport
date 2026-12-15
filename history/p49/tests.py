from pathlib import Path
import subprocess,tempfile
src=(Path(__file__).parent/'src/org/sonicraft/backport/IslandPortal49.java').read_text();code=src[src.index(' static boolean empty('):src.index(' @Override public boolean trySpawnPortal')]
# Exercise production frame detection against a tiny deterministic block world.
java='''import java.util.*;
public class PortalTest {
 static class Block {} static class Blocks {static Block AIR=new Block(),FIRE=new Block();} static Block BLOCK=new Block();
 static class Content {static Map<String,Block> BLOCKS=new HashMap<>();static{BLOCKS.put("super_gold_block",new Block());}}
 static class State {Block b;State(Block b){this.b=b;}Block getBlock(){return b;}State withProperty(Object a,Object b){return this;}}
 static class IBlockState extends State {IBlockState(Block b){super(b);}IBlockState withProperty(Object a,Object b){return this;}}
 static class PortalBlock extends Block {IBlockState getDefaultState(){return new IBlockState(this);}}
 static Object AXIS=new Object();
 static class World {Map<BlockPos,Block> cells=new HashMap<>();State getBlockState(BlockPos p){return new State(cells.getOrDefault(p,Blocks.AIR));}void setBlockState(BlockPos p,State s,int f){cells.put(p,s.b);}}
 enum EnumFacing {EAST(1,0),WEST(-1,0),SOUTH(0,1),NORTH(0,-1);enum Axis{X,Y,Z;}int x,z;EnumFacing(int x,int z){this.x=x;this.z=z;}EnumFacing getOpposite(){return values()[ordinal()^1];}Axis getAxis(){return x!=0?Axis.X:Axis.Z;}}
 static class BlockPos {int x,y,z;BlockPos(int x,int y,int z){this.x=x;this.y=y;this.z=z;}int getY(){return y;}BlockPos down(){return new BlockPos(x,y-1,z);}BlockPos up(int n){return new BlockPos(x,y+n,z);}BlockPos offset(EnumFacing d){return offset(d,1);}BlockPos offset(EnumFacing d,int n){return new BlockPos(x+d.x*n,y,z+d.z*n);}public boolean equals(Object o){if(!(o instanceof BlockPos))return false;BlockPos p=(BlockPos)o;return x==p.x&&y==p.y&&z==p.z;}public int hashCode(){return Objects.hash(x,y,z);}}
'''
java=java.replace('static Block BLOCK=new Block();','static PortalBlock BLOCK=new PortalBlock();')+code+'''
 static void check(boolean b){if(!b)throw new AssertionError();}
 static World rectangle(int w,int h,EnumFacing d){World a=new World();BlockPos base=new BlockPos(0,64,0);Block gold=Content.BLOCKS.get("super_gold_block");for(int x=0;x<w;x++){a.cells.put(base.offset(d,x).down(),gold);a.cells.put(base.offset(d,x).up(h),gold);}for(int y=0;y<h;y++){a.cells.put(base.offset(d,-1).up(y),gold);a.cells.put(base.offset(d,w).up(y),gold);}return a;}
 public static void main(String[] args){for(EnumFacing d:new EnumFacing[]{EnumFacing.EAST,EnumFacing.SOUTH}){BlockPos p=new BlockPos(0,64,0);World a=rectangle(2,3,d);Frame f=frame(a,p,d.getAxis());check(f!=null&&f.width==2&&f.height==3);f.fill(a);check(f.complete(a));check(frame(a,p.up(2),d.getAxis())!=null);a.cells.remove(p.down());check(frame(a,p,d.getAxis())==null);check(frame(rectangle(1,3,d),p,d.getAxis())==null);check(frame(rectangle(2,2,d),p,d.getAxis())==null);check(frame(rectangle(21,21,d),p,d.getAxis())!=null);check(frame(rectangle(22,3,d),p,d.getAxis())==null);a=rectangle(2,3,d);a.cells.put(p.up(1),new Block());check(frame(a,p,d.getAxis())==null);check(frame(a,p,EnumFacing.Axis.Y)==null);}System.out.println("PASS original frame algorithm: axes, min/max size, fill, broken base, blocked interior");}
}'''
with tempfile.TemporaryDirectory() as tmp:
 p=Path(tmp)/'PortalTest.java';p.write_text(java);subprocess.run(['javac','-source','8','-target','8',str(p)],check=True);subprocess.run(['java','-cp',tmp,'PortalTest'],check=True)
