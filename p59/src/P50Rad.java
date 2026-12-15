package org.sonicraft.backport;
import java.lang.reflect.Method;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.*;
import net.minecraft.potion.*;
import net.minecraft.tileentity.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import net.minecraft.pathfinding.Path;

final class P50Rad {
    private static Method dose,data,level,ambient;
    private static Class<?> items,potions;
    static {
        try{
            items=Class.forName("com.hbm.items.ModItems",false,P50Rad.class.getClassLoader());
            potions=Class.forName("com.hbm.potion.HbmPotion",false,P50Rad.class.getClassLoader());
            Class<?> save=Class.forName("com.hbm.saveddata.RadiationSavedData");
            data=save.getMethod("getData",World.class);
            level=save.getMethod("getRadNumFromCoord",BlockPos.class);
            try{ambient=Class.forName("com.hbm.capability.HbmLivingProps").getMethod("getRadBuf",EntityLivingBase.class);}
            catch(ReflectiveOperationException ignored){}
            dose=Class.forName("com.hbm.util.ContaminationUtil").getMethod("getRads",Entity.class);
        }catch(ReflectiveOperationException|LinkageError ignored){dose=null;}
    }
    Vec3d goal;
    BlockPos refuge;
    int check,search;
    boolean danger,sick,reported,urgent;
    float previous=-1;
    int safeAfter;
    static boolean leavePost(float dose,float rate,int remaining,boolean exposed,boolean ill){
        return ill||exposed&&(remaining<=200||dose+60*Math.max(0,rate)>=200);
    }
    static boolean walkable(World w,BlockPos b){
        return w.isBlockLoaded(b)&&w.getBlockState(b.down()).isSideSolid(w,b.down(),EnumFacing.UP)
            &&w.isAirBlock(b)&&w.isAirBlock(b.up());
    }
    static boolean reachable(LegacyCharacter m,BlockPos p){
        if(m.getDistanceSqToCenter(p)<2)return true;
        Path path=m.getNavigator().getPathToPos(p);
        return path!=null&&path.getFinalPathPoint()!=null&&
            p.distanceSq(path.getFinalPathPoint().x,path.getFinalPathPoint().y,path.getFinalPathPoint().z)<=2;
    }
    boolean medicine(LegacyCharacter m,boolean hold,String key,int duration,int amplifier)throws ReflectiveOperationException{
        Potion potion=(Potion)potions.getField(key).get(null);
        Item item=(Item)items.getField(key).get(null);
        if(potion==null||item==null||m.isPotionActive(potion))return false;
        PotionEffect effect=new PotionEffect(potion,duration,amplifier);
        if(!m.isPotionApplicable(effect))return false;
        World w=m.world;
        List<TileEntityChest> nearby=new ArrayList<>();
        BlockPos center=m.getPosition();
        for(int x=(center.getX()-10)>>4;x<=(center.getX()+10)>>4;x++)
        for(int z=(center.getZ()-10)>>4;z<=(center.getZ()+10)>>4;z++){
            if(!w.isBlockLoaded(new BlockPos(x*16,64,z*16)))continue;
            for(TileEntity te:w.getChunk(x,z).getTileEntityMap().values()){
                if(!(te instanceof TileEntityChest)||te.isInvalid()||m.getDistanceSqToCenter(te.getPos())>100)continue;
                TileEntityChest c=(TileEntityChest)te;
                if(!c.isLocked()&&c.getLootTable()==null&&c.numPlayersUsing==0)nearby.add(c);
            }
        }
        nearby.sort(Comparator.comparingDouble(c->m.getDistanceSqToCenter(c.getPos())));
        for(TileEntityChest c:nearby){
            for(int i=0;i<c.getSizeInventory();i++){
                if(c.getStackInSlot(i).getItem()!=item)continue;
                BlockPos b=c.getPos();
                if(m.getDistanceSqToCenter(b)<=6.25){
                    RayTraceResult hit=w.rayTraceBlocks(m.getPositionEyes(1),new Vec3d(b).add(.5,.5,.5));
                    if(hit!=null&&!b.equals(hit.getBlockPos()))break;
                    if(c.decrStackSize(i,1).isEmpty())break;
                    c.markDirty();m.addPotionEffect(effect);
                    if(key.equals("radaway"))m.entityDropItem(new ItemStack((Item)items.getField("iv_empty").get(null)),0);
                    return true;
                }
                if(!hold)for(EnumFacing side:EnumFacing.HORIZONTALS){
                    BlockPos stand=b.offset(side);
                    if(walkable(w,stand)&&reachable(m,stand)){goal=new Vec3d(stand).add(.5,0,.5);return true;}
                }
                break;
            }
        }
        return false;
    }
    static boolean shield(World w,BlockPos b){
        ResourceLocation id=w.getBlockState(b).getBlock().getRegistryName();
        return id!=null&&"hbm".equals(id.getNamespace())&&
            id.getPath().matches(".*(reinforced|concrete|lead|bunker|shield|rad_resistant).*");
    }
    static int cover(World w,BlockPos p){
        if(!walkable(w,p)||w.canSeeSky(p))return 0;
        int walls=0,blocks=0;
        for(int i=2;i<=6;i++){
            BlockPos roof=p.up(i);
            if(w.getBlockState(roof).isFullCube()){
                if(shield(w,roof))blocks++;
                break;
            }
            if(i==6)return 0;
        }
        for(EnumFacing side:EnumFacing.HORIZONTALS)for(int i=1;i<=5;i++){
            BlockPos b=p.up().offset(side,i);
            if(!w.isBlockLoaded(b))break;
            if(w.getBlockState(b).isFullCube()){
                walls++;if(shield(w,b))blocks++;break;
            }
        }
        if(walls<2)return 0;
        return blocks>=2||shield(w,p.down())?2:1;
    }
    void findCover(LegacyCharacter m)throws ReflectiveOperationException{
        World w=m.world;
        BlockPos center=m.getPosition();
        List<BlockPos> bunkers=new ArrayList<>(),houses=new ArrayList<>();
        for(int dx=-12;dx<=12;dx+=2)for(int dz=-12;dz<=12;dz+=2)
        for(int dy:new int[]{0,-1,1,-2,2,-3}){
            BlockPos p=center.add(dx,dy,dz);
            int type=cover(w,p);
            if(type>0){(type==2?bunkers:houses).add(p);break;}
        }
        refuge=null;
        for(List<BlockPos> list:Arrays.asList(bunkers,houses)){
            list.sort(Comparator.comparingDouble(p->center.distanceSq(p)));
            for(int i=0;i<Math.min(list.size(),6);i++)if(reachable(m,list.get(i))||P51Door.between(m,new Vec3d(list.get(i)).add(.5,0,.5),17)!=null){refuge=list.get(i);return;}
        }
        // If there is no accessible building, prefer reachable ground with a lower ambient dose.
        Object map=data.invoke(null,w);
        if(map==null)return;
        float best=((Number)level.invoke(map,center)).floatValue();
        for(int r:new int[]{6,12})for(EnumFacing dir:EnumFacing.HORIZONTALS){
            BlockPos b=center.offset(dir,r);
            if(!w.isBlockLoaded(b))continue;
            float background=((Number)level.invoke(map,b)).floatValue();
            if(background>=best)continue;
            for(int dy:new int[]{0,1,-1,2,-2}){
                BlockPos q=b.up(dy);
                if(walkable(w,q)&&reachable(m,q)){refuge=q;best=background;break;}
            }
        }
    }
    boolean respond(LegacyCharacter m,boolean bonded,EntityPlayer p,boolean hold){
        goal=null;
        if(dose==null)return false;
        try{
            if(m.ticksExisted>=check){
                check=m.ticksExisted+20;
                float amount=((Number)dose.invoke(null,m)).floatValue();
                Object map=data.invoke(null,m.world);
                danger=map!=null&&((Number)level.invoke(map,m.getPosition())).floatValue()>.01f;
                if(ambient!=null&&((Number)ambient.invoke(null,m)).floatValue()>.01f)danger=true;
                sick=amount>=200&&!m.isPotionActive((Potion)potions.getField("radaway").get(null));
                PotionEffect rx=m.getActivePotionEffect((Potion)potions.getField("radx").get(null));
                float rate=previous<0?0:amount-previous;
                previous=amount;
                if(rate>.05f)danger=true;
                if(hold&&m.getEntityData().getBoolean(P51Life.AWAY)&&map!=null){
                    net.minecraft.nbt.NBTTagCompound d=m.getEntityData();
                    BlockPos post=new BlockPos(d.getDouble(P50.X),d.getDouble(P50.Y),d.getDouble(P50.Z));
                    if(m.world.isBlockLoaded(post)&&((Number)level.invoke(map,post)).floatValue()>.01f&&
                        (rx==null||rx.getDuration()<=200))danger=true;
                }
                urgent=leavePost(amount,rate,rx==null?0:rx.getDuration(),danger,sick);
                if(urgent)safeAfter=m.ticksExisted+40;
                if(!danger&&!sick){refuge=null;chest=null;search=0;return false;}
            }
            if(!danger&&!sick)return false;
            if(hold&&!urgent)return false;
            if(urgent)hold=false;
            if(bonded&&m.ticksExisted>=nextChest){
                nextChest=m.ticksExisted+20;
                if((sick&&medicine(m,hold,"radaway",200,24))||(danger&&medicine(m,hold,"radx",3600,3))){
                    chest=goal;return true;
                }
                chest=null;
            }else if(bonded&&chest!=null&&!hold){goal=chest;return true;}
            if(hold)return false;
            if(sick&&p!=null&&p.isEntityAlive()&&!p.isSpectator()){
                if(m.getDistanceSq(p)>6)goal=p.getPositionVector();
                else m.getLookHelper().setLookPositionWithEntity(p,30,30);
                return true;
            }
            if(danger){
                if(m.ticksExisted>=search){search=m.ticksExisted+120;findCover(m);}
                if(refuge!=null){
                    if(m.getDistanceSqToCenter(refuge)>2)goal=new Vec3d(refuge).add(.5,0,.5);
                    return true;
                }
                if(urgent&&p!=null&&p.isEntityAlive()&&!p.isSpectator()){
                    if(m.getDistanceSq(p)>6)goal=p.getPositionVector();
                    return true;
                }
            }
        }catch(ReflectiveOperationException|LinkageError ex){
            if(!reported){reported=true;System.err.println("[SoniCraft] HBM: "+ex);}
        }
        return false;
    }
    int nextChest;
    Vec3d chest;
}
