import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
public class Bytecode {
 public static void main(String[] args)throws Exception{
   ZipFile z=new ZipFile(args[0]);
   int c=0;
   List<String> names=new ArrayList<>(Arrays.asList("LegacyCharacter","P34","StructurePort","Sites43","Placement43","P50","P50Rad","P50World","EmeraldMenu","ClientProxy","P51Life","P51Shop","P51Client","P51Chao","P51Door","P51Shop$Trader","P51Shop$ShopContainer","P51Client$Screen","P51Client$TraderRender","P51Door$Pulse"));
   z.stream().map(ZipEntry::getName).filter(s->s.matches("org/sonicraft/backport/(GroundBadnik|P52|P53|P54|P55|P56|P57|P58|Features45|EggPawn46|CharacterMonitor43|CuddleRender42|MobiusBadnikSpawner|EggroboModel48|SonicraftLegacy|Physics43|CityComplexWorldgen|LegacyCharacter\\$Tails|Companions42|Characters|RegionalBiomes|World48|BossRenderers|BossRoster|IslandPortal49).*\\.class")).forEach(s->names.add(s.substring(s.lastIndexOf('/')+1,s.length()-6)));
   for(String name:names){
     ClassNode cn=new ClassNode();
     new ClassReader(z.getInputStream(z.getEntry("org/sonicraft/backport/"+name+".class"))).accept(cn,0);
     for(MethodNode m:cn.methods)if(m.instructions.size()>0){new Analyzer<BasicValue>(new BasicVerifier()).analyze(cn.name,m);c++;}
   }
   System.out.println("Verified "+c+" methods");
 }
}
