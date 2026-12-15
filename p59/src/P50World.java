package org.sonicraft.backport;
import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.*;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.village.*;
import net.minecraft.world.World;
import net.minecraft.init.SoundEvents;

public final class P50World {
    static final String TRADER="sonicraft:black_market_chao";
    public static boolean safe(Set<?> set,Object key){
        return Arrays.asList("sonicraft:flicky","sonicraft:pocky","sonicraft:cucky","sonicraft:pecky","sonicraft:picky","sonicraft:ricky","sonicraft:rocky").contains(key)||P55Actors.allowed(String.valueOf(key))||"sonicraft:hornet_van".equals(key)||"sonicraft:popcorn".equals(key)||P53Boss.known(String.valueOf(key))||TRADER.equals(key)||P52Island.known(String.valueOf(key))||Entities48.safe(set,key);
    }
    static ItemStack stack(String key,int n){
        return new ItemStack(Item.REGISTRY.getObject(new ResourceLocation("sonicraft",key)),n);
    }
    public static Entity create(ResourceLocation key,World w){
        if(!TRADER.equals(key.toString()))return EntityList.createEntityByIDFromName(key,w);
        return new P51Shop.Trader(w);
    }
    static Block block(String id){return Content.BLOCKS.get(id);}
    static void switches(World w){
        Block button=block("switch_night_carnival");
        if(button==null)return;
        for(EntityPlayer p:w.playerEntities){
            if(p.isSpectator()||!p.isEntityAlive()||p.motionY>0)continue;
            AxisAlignedBB box=p.getEntityBoundingBox();
            for(BlockPos b:BlockPos.getAllInBox(new BlockPos(box.minX,box.minY-.15,box.minZ),
                    new BlockPos(box.maxX,box.minY+.05,box.maxZ))){
                if(!w.isBlockLoaded(b)||w.getBlockState(b).getBlock()!=button)continue;
                if(w.getTileEntity(b)==null)w.setTileEntity(b,new ExtendedStructureBlocks.StateTile());
                P34.nightTouch(w,b);
            }
        }
    }
    // P34 updates only the first segment. Traverse the connected component, including vertical runs.
    public static void pulse(World w,BlockPos origin,boolean release){
        String prefix="night_carnival_switch_wireless_connector";
        Block off=block(prefix),on=block(prefix+"_stage_2"),first=block(prefix+"_stage_1"),last=block(prefix+"_stage_3");
        Block platform=block("night_carnival_switch_platform"),lit=block("night_carnival_switch_platform_on");
        if(off==null||on==null||lit==null||platform==null)return;
        Queue<BlockPos> queue=new ArrayDeque<>();Set<BlockPos> seen=new HashSet<>();
        queue.add(origin);seen.add(origin);
        while(!queue.isEmpty()&&seen.size()<=4096){
            BlockPos b=queue.remove();
            for(EnumFacing side:EnumFacing.values()){
                BlockPos q=b.offset(side);
                if(!seen.add(q)||!w.isBlockLoaded(q))continue;
                IBlockState s=w.getBlockState(q);
                Block a=s.getBlock();
                if(a==off||a==on||a==first||a==last){
                    queue.add(q);
                    w.setBlockState(q,(release?off:on).getDefaultState(),3);
                }else if(a==(release?lit:platform)){
                    Block dest=release?platform:lit;
                    w.setBlockState(q,dest.getStateFromMeta(a.getMetaFromState(s)),3);
                }
            }
        }
        w.playSound(null,origin,SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON,SoundCategory.BLOCKS,.6f,release?.6f:1f);
    }

    public static String variant(String key,World w,BlockPos pos){
        return choose(key,w.getSeed(),pos.getX()>>4,pos.getZ()>>4);
    }
    static String choose(String key,long worldSeed,int x,int z){
        String stu="studiobuilding",scrap="district48_scrap_brain_factory_building_";
        boolean studio=key.startsWith(stu);
        if(!studio&&!key.startsWith(scrap))return key;
        long seed=CityComplexWorldgen.mix(worldSeed,x,z);
        return (studio?stu:scrap)+(1+new Random(seed).nextInt(studio?4:3));
    }
    // Called only after bedrock, block entities and liquid checks, at the final natural terrain veto.
    public static boolean ore(StructurePort.Template t,BlockPos pos,IBlockState state){
        Block terrain=state.getBlock();
        if(terrain.getRegistryName()!=null&&"sonicraft".equals(terrain.getRegistryName().getNamespace())){
            String id=terrain.getRegistryName().getPath();
            if(id.endsWith("_leaves")||id.endsWith("_log")||id.contains("_flower")||id.equals("gold_ring")||id.endsWith("_ore"))return true;
        }
        if(pos.getY()>=100||!(t.name.startsWith("scrap_brain_factory_building_")||
            t.name.startsWith("studiopolis_city_building_")||t.name.equals("chao_garden")))return false;
        Block b=state.getBlock();
        if(b.hasTileEntity(state)||!state.isFullCube()||b.getRegistryName()==null)return false;
        ItemStack item=new ItemStack(b,1,b.getMetaFromState(state));
        if(item.isEmpty())return false;
        for(int id:net.minecraftforge.oredict.OreDictionary.getOreIDs(item)){
            String ore=net.minecraftforge.oredict.OreDictionary.getOreName(id);
            if(ore.startsWith("ore")&&ore.length()>3&&Character.isUpperCase(ore.charAt(3)))return true;
        }
        return false;
    }
}
