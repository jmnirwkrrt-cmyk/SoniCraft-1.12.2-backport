package org.sonicraft.backport;
import java.util.Random;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.*;
import net.minecraft.init.Blocks;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P51Door {
    private static Pulse pulse;
    @SubscribeEvent public static void register(RegistryEvent.Register<Block> e){
        pulse=new Pulse();e.getRegistry().register(pulse);
    }
    static final class Pulse extends Block {
        static final PropertyDirection SIDE=PropertyDirection.create("side");
        Pulse(){
            super(Material.CIRCUITS);setRegistryName("sonicraft","door_signal_51");
            setDefaultState(blockState.getBaseState().withProperty(SIDE,EnumFacing.NORTH));
            setLightOpacity(0);
        }
        protected BlockStateContainer createBlockState(){return new BlockStateContainer(this,SIDE);}
        public IBlockState getStateFromMeta(int i){return getDefaultState().withProperty(SIDE,EnumFacing.byIndex(i));}
        public int getMetaFromState(IBlockState s){return s.getValue(SIDE).getIndex();}
        public boolean isOpaqueCube(IBlockState s){return false;}
        public boolean isFullCube(IBlockState s){return false;}
        public boolean isReplaceable(IBlockAccess w,BlockPos p){return true;}
        public EnumBlockRenderType getRenderType(IBlockState state){return EnumBlockRenderType.INVISIBLE;}
        public AxisAlignedBB getCollisionBoundingBox(IBlockState s,IBlockAccess w,BlockPos p){return NULL_AABB;}
        public boolean canCollideCheck(IBlockState s,boolean liquid){return false;}
        public int quantityDropped(Random rand){return 0;}
        public boolean canProvidePower(IBlockState s){return true;}
        public int getWeakPower(IBlockState s,IBlockAccess w,BlockPos p,EnumFacing side){
            return side==s.getValue(SIDE)&&door(w.getBlockState(p.offset(side.getOpposite())).getBlock())?15:0;
        }
        public void onBlockAdded(World w,BlockPos p,IBlockState s){
            if(!w.isRemote)w.scheduleUpdate(p,this,w.getBlockState(p.offset(s.getValue(SIDE).getOpposite())).getBlock() instanceof BlockDoor?55:180);
        }
        public void updateTick(World w,BlockPos p,IBlockState s,Random rand){
            if(!w.isRemote&&w.getBlockState(p).getBlock()==this)w.setBlockToAir(p);
        }
    }
    static boolean door(Block b){
        if(b==Blocks.IRON_DOOR)return true;
        ResourceLocation id=b.getRegistryName();
        if(id==null||!"hbm".equals(id.getNamespace())||id.getPath().contains("keypad"))return false;
        String c=b.getClass().getSimpleName();
        return c.equals("VaultDoor")||c.equals("BlastDoor")||c.equals("BlockDoorGeneric")||c.equals("BlockSlidingBlastDoor")||c.equals("BlockModDoor");
    }
    static BlockPos between(LegacyCharacter m,Vec3d end,int range){
        Vec3d start=m.getPositionVector(),delta=end.subtract(start);
        double distance=Math.min(range,Math.sqrt(delta.lengthSquared()));
        Vec3d step=delta.normalize();
        for(double i=0;i<=distance;i+=.45){
            BlockPos p=new BlockPos(start.add(step.scale(i)));
            if(!m.world.isBlockLoaded(p))break;
            for(int dy=0;dy<=1;dy++){
                BlockPos q=p.up(dy);
                if(door(m.world.getBlockState(q).getBlock()))return q;
            }
        }
        return null;
    }
    static void pass(LegacyCharacter m,Vec3d dest){
        if(dest==null||pulse==null||m.isRiding())return;
        World w=m.world;
        BlockPos b=between(m,dest,3);
        if(b==null||!net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(w,m))return;
        Block block=w.getBlockState(b).getBlock();
        if(block==Blocks.IRON_DOOR&&w.getBlockState(b).getValue(BlockDoor.HALF)==BlockDoor.EnumDoorHalf.UPPER)b=b.down();
        if(block.getClass().getSimpleName().equals("BlastDoor")){
            for(int i=0;i<=6;i++)if(w.getBlockState(b.down(i)).getBlock()==block&&w.getTileEntity(b.down(i))!=null){b=b.down(i);break;}
        }
        if(w.isBlockPowered(b))return;
        if(block==Blocks.IRON_DOOR&&w.getBlockState(b).getBlock()!=block)return;
        // Use ordinary neighbour power. The door retains its own lock and animation logic.
        for(EnumFacing face:EnumFacing.HORIZONTALS){
            BlockPos air=b.offset(face);
            if(!w.isBlockLoaded(air)||w.getBlockState(air).getBlock()!=Blocks.AIR||!w.getWorldBorder().contains(air))continue;
            if(air.distanceSq(m.getPosition())>b.distanceSq(m.getPosition())+1)continue;
            w.setBlockState(air,pulse.getDefaultState().withProperty(Pulse.SIDE,face),3);
            return;
        }
    }
}
