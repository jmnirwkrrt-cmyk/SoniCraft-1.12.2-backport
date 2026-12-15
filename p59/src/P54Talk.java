package org.sonicraft.backport;
import java.util.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid="sonicraft")
public final class P54Talk {
 private static final Map<EntityPlayer,P54Talk> inbox=new WeakHashMap<>();
 private final Deque<ITextComponent> lines=new ArrayDeque<>();
 private long next;
 static void line(EntityPlayer p,String id,ITextComponent text){
  if(p.world.isRemote)return;
  P54Talk q=inbox.computeIfAbsent(p,k->new P54Talk());
  ITextComponent msg=new TextComponentString("<").appendSibling(new TextComponentTranslation("entity.sonicraft."+id+".name")).appendText("> ").appendSibling(text);
  if(q.lines.size()<10&&!q.lines.contains(msg))q.lines.addLast(msg);
 }
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent ev){
  if(ev.phase!=TickEvent.Phase.END||ev.player.world.isRemote)return;
  P54Talk q=inbox.get(ev.player);
  if(q==null||ev.player.ticksExisted<q.next)return;
  if(q.lines.isEmpty()){inbox.remove(ev.player);return;}
  ev.player.sendStatusMessage(q.lines.removeFirst(),true);
  q.next=ev.player.ticksExisted+65;
 }
}
