import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.zip.*;
import java.nio.file.*;
import static org.objectweb.asm.Opcodes.*;
public class Patch {
 static String pkg="org/sonicraft/backport/",mob=pkg+"LegacyCharacter";
 static MethodInsnNode call(String c,String name,String desc){return new MethodInsnNode(INVOKESTATIC,pkg+c,name,desc,false);}
 static void check(int actual,int expected){if(actual!=expected)throw new IllegalStateException("patch count "+actual+" / "+expected);}
 public static void main(String[] args)throws Exception{
  ZipFile z=new ZipFile(args[0]);
  for(String c:new String[]{"LegacyCharacter$Tails","LegacyCharacter","StructurePort","P34","Placement43","Sites43","ClientProxy","EmeraldMenu","Characters","BossRoster","BossRenderers","RegionalBiomes","World48","GroundBadnik","CityComplexWorldgen","SonicraftLegacy"}){
   String file=pkg+c+".class";
   ClassNode cn=new ClassNode();
   new ClassReader(z.getInputStream(z.getEntry(file))).accept(cn,0);
   int hits=0;
   if(c.equals("LegacyCharacter")){
     MethodNode init=new MethodNode(ACC_STATIC,"<clinit>","()V",null,null);
     init.instructions.add(call("P51Life","reserve","()V"));init.instructions.add(new InsnNode(RETURN));cn.methods.add(init);
   }
   if(c.equals("LegacyCharacter$Tails")){
     MethodNode seat=new MethodNode(ACC_PUBLIC,"func_184232_k","(Lnet/minecraft/entity/Entity;)V",null,null);
     seat.instructions.add(new VarInsnNode(ALOAD,0));seat.instructions.add(new VarInsnNode(ALOAD,1));
     seat.instructions.add(call("P52Lift","seat","(L"+pkg+c+";Lnet/minecraft/entity/Entity;)V"));
     seat.instructions.add(new InsnNode(RETURN));cn.methods.add(seat);hits++;
   }
   for(MethodNode m:cn.methods){
    InsnList body=m.instructions;
    if(c.equals("StructurePort")||c.equals("Placement43"))for(AbstractInsnNode t:body.toArray())if(t instanceof LdcInsnNode){LdcInsnNode l=(LdcInsnNode)t;if("chemical".equals(l.cst)||"cpz".equals(l.cst))l.cst="__no_liquid_conversion__";if("seaside_hill_lake".equals(l.cst))l.cst="seaside_";}
    for(AbstractInsnNode i:body.toArray()){
     if(c.equals("SonicraftLegacy")&&m.name.equals("init")&&i instanceof MethodInsnNode&&((MethodInsnNode)i).owner.equals(pkg+"Island49")&&((MethodInsnNode)i).name.equals("register")){body.insert(i,call("P58Null","register","()V"));hits++;}
     if(c.equals("SonicraftLegacy")&&m.name.equals("serverStarting")&&i.getOpcode()==RETURN){InsnList hook=new InsnList();hook.add(new VarInsnNode(ALOAD,1));hook.add(call("P55Town","commands","(Lnet/minecraftforge/fml/common/event/FMLServerStartingEvent;)V"));body.insertBefore(i,hook);hits++;}
     if(c.equals("GroundBadnik")&&m.name.equals("releaseContents")&&i.getOpcode()==ASTORE&&((VarInsnNode)i).var==1){body.insertBefore(i,call("P53Rescue","pick","(Lnet/minecraft/entity/EntityCreature;)Lnet/minecraft/entity/EntityCreature;"));hits++;}
     if(c.equals("World48")&&m.name.equals("<clinit>")&&i.getOpcode()==RETURN){body.insertBefore(i,call("P53Zones","exclude","()V"));hits++;}
     if(c.equals("BossRoster")&&m.name.equals("<clinit>")&&i.getOpcode()==RETURN){body.insertBefore(i,call("P53Boss","add","()V"));hits++;}
     if(c.equals("RegionalBiomes")&&m.name.equals("group")&&i instanceof MethodInsnNode&&((MethodInsnNode)i).owner.equals(pkg+"Island49")){body.set(i,call("P53Zones","group","(Ljava/lang/String;)I"));hits++;continue;}
     if(c.equals("BossRenderers")&&m.name.equals("register")&&i instanceof LdcInsnNode&&((LdcInsnNode)i).cst.equals(Type.getObjectType(pkg+"SoniBoss$Infinite"))){
       for(String key:new String[]{"Drill","Mecha","Super","Dark","Neo","Overlord","Doctor"}){
        body.insertBefore(i,new LdcInsnNode(Type.getObjectType(pkg+"P53Boss$"+key)));body.insertBefore(i,i.getNext().clone(null));body.insertBefore(i,i.getNext().getNext().clone(null));
       }hits++;}
     if(c.equals("ClientProxy")&&m.name.equals("preInit")&&i.getOpcode()==RETURN){
      body.insertBefore(i,call("P51Client","install","()V"));hits++;
     }
     if(c.equals("EmeraldMenu")&&m.name.equals("register")){
      if(i.getOpcode()==RETURN)body.insertBefore(i,call("P52Lift","register","()V"));
      if(i.getOpcode()==NEW&&((TypeInsnNode)i).desc.equals(pkg+c)){((TypeInsnNode)i).desc=pkg+"P51Shop";hits++;}
      if(i.getOpcode()==INVOKESPECIAL&&((MethodInsnNode)i).owner.equals(pkg+c))((MethodInsnNode)i).owner=pkg+"P51Shop";
     }
     if(c.equals("LegacyCharacter")&&m.name.equals("func_70636_d")&&i.getOpcode()==RETURN){
      body.insertBefore(i,new VarInsnNode(ALOAD,0));
      body.insertBefore(i,call("P50","after","(L"+mob+";)V"));hits++;
     }
     if(c.equals("P34")&&m.name.equals("pressNight")&&i.getOpcode()==IRETURN&&i.getPrevious().getOpcode()==ICONST_1){
      InsnList a=new InsnList();
      a.add(new VarInsnNode(ALOAD,0));a.add(new VarInsnNode(ALOAD,1));a.add(new VarInsnNode(ILOAD,2));
      a.add(call("P50World","pulse",m.desc.replace(")Z",")V")));body.insertBefore(i.getPrevious(),a);hits++;
     }
     
     if(c.equals("Sites43")&&m.name.equals("resolve")&&i.getOpcode()==ARETURN&&i.getPrevious() instanceof FieldInsnNode){
      body.insertBefore(i,new VarInsnNode(ALOAD,1));body.insertBefore(i,new VarInsnNode(ALOAD,2));
      body.insertBefore(i,call("P50World","variant",m.desc));hits++;
     }
     if(c.equals("Placement43")&&m.name.equals("canPlace")&&i.getOpcode()==ICONST_0&&
       i.getNext().getOpcode()==IRETURN){
      AbstractInsnNode prev=i.getPrevious();
      while(prev.getOpcode()<0)prev=prev.getPrevious();
      if(prev.getOpcode()==GOTO){
       InsnList a=new InsnList();a.add(new VarInsnNode(ALOAD,2));a.add(new VarInsnNode(ALOAD,7));a.add(new VarInsnNode(ALOAD,8));
       a.add(call("P50World","ore","(L"+pkg+"StructurePort$Template;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)Z"));
       a.add(new JumpInsnNode(IFNE,((JumpInsnNode)prev).label));body.insertBefore(i,a);hits++;
      }
     }
     if(!(i instanceof MethodInsnNode))continue;
     MethodInsnNode f=(MethodInsnNode)i;
     if(c.equals("StructurePort")&&f.name.equals("place46")){body.set(f,call("P56World","place",f.desc));hits++;}
     if(c.equals("LegacyCharacter")&&f.name.equals("addAnimation")&&f.owner.endsWith("/AnimationBuilder")){
       AbstractInsnNode load=i.getPrevious().getPrevious().getPrevious();
       if(load.getOpcode()!=ALOAD)throw new IllegalStateException("pose");
       InsnList change=new InsnList();change.add(new VarInsnNode(ALOAD,0));change.add(call("P53Actors","pose","(Ljava/lang/String;L"+mob+";)Ljava/lang/String;"));body.insert(load,change);hits++;
     }
     if(c.equals("CityComplexWorldgen")&&f.name.equals("cityTerrain")){body.insertBefore(i,new VarInsnNode(ALOAD,10));f.desc=f.desc.replace("Z)I","ZLjava/lang/String;)I");hits++;}
     if(c.equals("CityComplexWorldgen")&&m.name.equals("cityTerrain")&&f.name.equals("median")){body.insertBefore(i,new VarInsnNode(ALOAD,4));body.set(i,call("P54Studio","ground","([ILjava/lang/String;)I"));m.desc=m.desc.replace("Z)I","ZLjava/lang/String;)I");}
     if(c.equals("Characters")&&m.name.equals("entityClass")&&f.name.equals("forName")){body.set(f,call("P53Actors","resolve",f.desc));hits++;}
     if(c.equals("LegacyCharacter")&&f.owner.equals(pkg+"Companions42")&&f.name.equals("init")){
      InsnList a=new InsnList();a.add(new VarInsnNode(ALOAD,0));a.add(new VarInsnNode(ALOAD,0));
      a.add(new FieldInsnNode(GETFIELD,mob,"field_70714_bg","Lnet/minecraft/entity/ai/EntityAITasks;"));
      a.add(new VarInsnNode(ALOAD,0));a.add(new FieldInsnNode(GETFIELD,mob,"field_70715_bh","Lnet/minecraft/entity/ai/EntityAITasks;"));
      a.add(call("P50","install","(L"+mob+";Lnet/minecraft/entity/ai/EntityAITasks;Lnet/minecraft/entity/ai/EntityAITasks;)V"));body.insert(i,a);hits++;
     }
     if(c.equals("StructurePort")&&((f.owner.equals(pkg+"Entities48")&&f.name.equals("safe"))||
        (f.owner.equals("net/minecraft/entity/EntityList")&&f.name.equals("func_188429_b")))){
      body.set(i,call("P50World",f.name.equals("safe")?"safe":"create",f.desc));hits++;
     }
    }
   }
   check(hits,c.equals("SonicraftLegacy")?2:c.equals("LegacyCharacter")?3:c.equals("StructurePort")?3:1);
   ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(cw);
   Files.write(Paths.get("dist",file),cw.toByteArray());
  }
 }
}
