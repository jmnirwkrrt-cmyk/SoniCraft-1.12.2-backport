package org.sonicraft.backport;
import net.minecraft.block.*;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.init.Blocks;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.*;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P56World{
 static boolean free(World w,BlockPos p){
  return w.isBlockLoaded(p)&&w.getBlockState(p.down()).isTopSolid()&&w.isAirBlock(p)&&w.isAirBlock(p.up());
 }
 static boolean hero(World w,BlockPos at,String id,int width,int depth,int height){
  BlockPos center=at.add(width/2,1,depth/2);
  if(!P56Friends.allowed(w,center,id,null))return false;
  Entity e=P55Actors.make(w,id);if(!(e instanceof LegacyCharacter))return false;
  LegacyCharacter m=(LegacyCharacter)e;
  for(int h=1;h<=height;h++)for(int r=0;r<=Math.max(width,depth)/2;r++)for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
   if(Math.max(Math.abs(x),Math.abs(z))!=r||Math.abs(x)>=width/2||Math.abs(z)>=depth/2)continue;
   BlockPos b=center.add(x,h-1,z);if(!free(w,b))continue;
   m.setLocationAndAngles(b.getX()+.5,b.getY(),b.getZ()+.5,w.rand.nextFloat()*360,0);
   if(m.isNotColliding()){m.enablePersistence();m.onInitialSpawn(w.getDifficultyForLocation(b),null);return w.spawnEntity(m);}
  }return false;
 }
 public static boolean place(World w,BlockPos at,StructurePort.Template t,Rotation rot,boolean foundations){
  if(!StructurePort.place46(w,at,t,rot,foundations))return false;
  int width=StructurePort.rotatedWidth(t,rot),depth=StructurePort.rotatedDepth(t,rot);
  if(t.name.equals("freedomhq")){
   hero(w,at,"sally",width,depth,t.height);
   for(String id:new String[]{"sonic","tails","amy_rose","knuckles","cream","silver","tangle","whisper","lanolin"})
    if(w.rand.nextInt(6)==0)hero(w,at,id,width,depth,t.height);
  }
  if(t.name.equals("tails_lab")&&w.rand.nextBoolean()&&hero(w,at,"tails",width,depth,t.height)&&w.rand.nextInt(4)==0)
    hero(w,at,"sonic",width,depth,t.height);
  if(t.name.contains("popcorn")||t.name.startsWith("studiopolis_city_building_")){
   for(StructurePort.Cell c:t.blocks){
    if(c.block.getBlock()!=Content.BLOCKS.get("studiopolis_popcorn_shop_cannon"))continue;
    BlockPos b=StructurePort.at(t,at,c,rot);
    for(int i=0;i<8;i++)corn(w,b.up(1+i%3));
   }
  }
  return true;
 }
 static void corn(World w,BlockPos b){
  if(!w.isAirBlock(b)||w.getEntitiesWithinAABB(P54Studio.Popcorn.class,new AxisAlignedBB(b).grow(6)).size()>=24)return;
  P54Studio.Popcorn e=new P54Studio.Popcorn(w);e.setPosition(b.getX()+.2+w.rand.nextFloat()*.6,b.getY()+.2,b.getZ()+.2+w.rand.nextFloat()*.6);
  w.spawnEntity(e);
 }
 static void hq(World w,BlockPos b){
  if(w.rand.nextInt(4)==0)return;
  StructurePort.Template t=StructurePort.get("freedomhq");if(t==null||!t.usable())return;
  for(EnumFacing side:EnumFacing.HORIZONTALS){
   BlockPos c=b.offset(side,36);if(!w.isAreaLoaded(c,10)||!P55Town.safe(w,c))continue;
   int h=P55Plan.surface(w,c);if(h<5||h>227)continue;
   BlockPos at=new BlockPos(c.getX()-8,h,c.getZ()-8);
   if(w.getClosestPlayer(c.getX(),h,c.getZ(),16,false)!=null||!StructurePort.canPlace(w,at,t,Rotation.NONE,true))continue;
   boolean good=true;
   for(int x=0;x<16&&good;x++)for(int z=0;z<16;z++){
    int y=P55Plan.surface(w,at.add(x,0,z));if(Math.abs(y-h)>3){good=false;break;}
   }
   if(good&&StructurePort.place(w,at,t,Rotation.NONE,true))return;
  }
 }
 static boolean freeAbove(World w,BlockPos top){return w.isAirBlock(top.up())&&w.isAirBlock(top.up(2));}
 @SubscribeEvent public static void launch(TickEvent.PlayerTickEvent ev){
  EntityPlayer p=ev.player;World w=p.world;
  if(ev.phase!=TickEvent.Phase.END||w.isRemote||p.isSpectator()||p.isRiding()||p.capabilities.isFlying)return;
  long now=w.getTotalWorldTime();if(p.getEntityData().getLong("SC56Launch")>now){
   BlockPos top=p.getPosition().up(2);
   if(w.getBlockState(top).getBlock()!=Content.BLOCKS.get("studiopolis_popcorn_shop_cannon"))top=top.up();
   if(!p.getEntityData().getBoolean("SC56FromSpring")||w.getBlockState(top).getBlock()!=Content.BLOCKS.get("studiopolis_popcorn_shop_cannon")||!freeAbove(w,top))return;
   p.setPositionAndUpdate(top.getX()+.5,top.getY()+1.01,top.getZ()+.5);
  }
  for(int i=0;i<2;i++){
   BlockPos b=new BlockPos(p.posX,p.posY-.05+i*.55,p.posZ);
   Block block=w.getBlockState(b).getBlock();
   boolean cannon=block==Content.BLOCKS.get("studiopolis_popcorn_shop_cannon");
   if(!cannon&&block!=Content.BLOCKS.get("studiopolis_spring_catapult"))continue;
   p.getEntityData().setBoolean("SC56FromSpring",!cannon);p.getEntityData().setLong("SC56Launch",now+16);p.fallDistance=0;p.motionY=Math.max(p.motionY,cannon?2.45:1.85);
   p.velocityChanged=true;p.onGround=false;
   if(cannon)for(int j=0;j<5;j++)corn(w,b.up());
   return;
  }
 }
}
