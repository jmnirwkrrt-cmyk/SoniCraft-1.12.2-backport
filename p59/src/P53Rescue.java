package org.sonicraft.backport;
import net.minecraft.world.World;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.registry.*;
@Mod.EventBusSubscriber(modid="sonicraft")
public final class P53Rescue{
 public static final class Cucky extends FreedAnimal{public Cucky(World w){super(w);}}
 public static final class Pecky extends FreedAnimal{public Pecky(World w){super(w);}}
 public static final class Picky extends FreedAnimal{public Picky(World w){super(w);}}
 public static final class Ricky extends FreedAnimal{public Ricky(World w){super(w);}}
 public static final class Rocky extends FreedAnimal{public Rocky(World w){super(w);}}
 static final String[] ids={"cucky","pecky","picky","ricky","rocky"};
 static final Class<?>[] classes={Cucky.class,Pecky.class,Picky.class,Ricky.class,Rocky.class};
 @SubscribeEvent public static void register(RegistryEvent.Register<EntityEntry> ev){
  for(int j=0;j<ids.length;j++)
   ev.getRegistry().register(EntityEntryBuilder.<Entity>create().entity(classes[j].asSubclass(Entity.class))
    .id(new ResourceLocation("sonicraft",ids[j]),780+j).name("sonicraft."+ids[j]).tracker(64,3,true).egg(0xaccfc9,0xeeeeee).build());
 }
 public static EntityCreature pick(EntityCreature old){
  World w=old.world;
  switch(w.rand.nextInt(7)){
   case 0:return new Cucky(w);case 1:return new Pecky(w);case 2:return new Picky(w);case 3:return new Ricky(w);case 4:return new Rocky(w);
   default:return old;
  }
 }
}
