package org.sonicraft.backport;
import net.minecraft.command.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.*;
import net.minecraft.world.World;
public final class P55Locate extends CommandBase{
 public String getName(){return "sonitown";}
 public String getUsage(ICommandSender s){return "/sonitown";}
 public int getRequiredPermissionLevel(){return 2;}
 public void execute(MinecraftServer server,ICommandSender sender,String[] args)throws CommandException{
  World w=sender.getEntityWorld();
  if(!P55Town.mobius(w))throw new CommandException("town55.mobius");
  P55Town.Data d=P55Town.data(w);
  BlockPos origin=sender.getPosition(),near=null;double best=Double.POSITIVE_INFINITY;
  for(long k:d.towns.keySet()){
   BlockPos b=BlockPos.fromLong(k);double r=origin.distanceSq(b);
   if(r<best){best=r;near=b;}
  }
  sender.sendMessage(new TextComponentTranslation("town56.stats",d.towns.size(),d.queue.size(),d.rejected));
  BlockPos candidate=null;double dist=Double.POSITIVE_INFINITY;
  for(long k:d.queue){BlockPos c=BlockPos.fromLong(k);double r=origin.distanceSq(c);if(r<dist){dist=r;candidate=c;}}
  if(candidate!=null)sender.sendMessage(new TextComponentTranslation("town56.pending",candidate.getX(),candidate.getZ()));
  if(near==null){sender.sendMessage(new TextComponentTranslation("town55.none",d.queue.size()));return;}
  sender.sendMessage(new TextComponentTranslation("town55.found",near.getX(),near.getY(),near.getZ(),(int)Math.sqrt(best)));
 }
}
