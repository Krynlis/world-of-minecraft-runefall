import com.mojang.brigadier.StringReader;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.registries.VanillaRegistries;
import java.nio.file.*;
import java.util.*;

class CheckWalls10 {
 public static void main(String[] args) throws Exception {
  net.minecraft.SharedConstants.tryDetectVersion();
  net.minecraft.server.Bootstrap.bootStrap();
  var parser=new ItemParser(VanillaRegistries.createWorldLookup());
  var commands=Files.readAllLines(Path.of("rev10/painting-commands.txt"));
  var variants=new HashSet<>();
  for(String command:commands){
   if(!command.startsWith("/give @s "))throw new IllegalArgumentException(command);
   var sr=new StringReader(command.substring(9));
   var item=parser.parse(sr);
   if(sr.canRead() || item.item().value()!=net.minecraft.world.item.Items.PAINTING ||
       !variants.add(Objects.requireNonNull(item.components().get(
           net.minecraft.core.component.DataComponentMap.EMPTY,DataComponents.PAINTING_VARIANT))))
      throw new IllegalStateException(command);
  }
  if(variants.size()!=51)throw new IllegalStateException("variants: "+variants.size());
  System.out.println("26.3 ItemParser: "+variants.size()+" distinct paintings");
 }
}
