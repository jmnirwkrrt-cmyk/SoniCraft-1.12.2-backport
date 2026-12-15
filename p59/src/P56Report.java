package org.sonicraft.backport;
import net.minecraft.command.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.*;
import net.minecraft.nbt.NBTTagCompound;
import java.util.*;
public final class P56Report extends CommandBase{
 public String getName(){return "sonifeatures";}
 public String getUsage(ICommandSender s){return "/sonifeatures [animal_capsule|chao_garden|...]";}
 public int getRequiredPermissionLevel(){return 2;}
 public List<String> getTabCompletions(MinecraftServer server,ICommandSender sender,String[] args,BlockPos p){
  List<String> ids=new ArrayList<>();for(Features45.Def d:Features45.DEFS)ids.add(d.original);
  return getListOfStringsMatchingLastWord(args,ids);
 }
 public void execute(MinecraftServer server,ICommandSender sender,String[] args)throws CommandException{
  String name=args.length==0?"animal_capsule":args[0];
  Features45.Data store=Features45.data(sender.getEntityWorld());
  for(Features45.Def d:Features45.DEFS){
   if(!d.original.equals(name)&&!d.template.equals(name)&&!d.id.equals(name))continue;
   NBTTagCompound c=store.counts;String k=d.id+".";int pending=0;
   for(Features45.Job j:store.pending.values())if(d.id.equals(j.id))pending++;
   String last="—";
   if(c.hasKey(k+"last")){BlockPos b=BlockPos.fromLong(c.getLong(k+"last"));last=b.getX()+" "+b.getY()+" "+b.getZ();}
   sender.sendMessage(new TextComponentTranslation("features56.info",d.original,c.getInteger(k+"ok"),pending,c.getInteger(k+"ground"),c.getInteger(k+"terrain"),c.getInteger(k+"template"),c.getInteger(k+"failed"),c.getInteger(k+"full"),last));return;
  }
  throw new WrongUsageException(getUsage(sender));
 }
}
