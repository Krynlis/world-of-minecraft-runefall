import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.*;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.client.resources.metadata.gui.GuiMetadataSection;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
public class ParsePreview10{
public static void main(String[] args)throws Exception{
 net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();net.minecraft.client.ClientBootstrap.bootstrap();
 var ops=net.minecraft.resources.RegistryOps.create(JsonOps.INSTANCE,net.minecraft.data.registries.VanillaRegistries.createWorldLookup());
 Path folder=Path.of("../outputs/Pre10-Vorschau");
 var names=Files.readAllLines(folder.resolve("SHA256SUMS")).stream().map(s->s.split("  ",2)[1]).toList();
 if(names.size()!=4)throw new AssertionError(names);
 for(int n:new int[]{512,256,128,64}){
 Path path=folder.resolve(names.stream().filter(s->s.contains("-"+n+"x-")).findFirst().orElseThrow());
 var pk=Pack.readMetaAndCreate(new PackLocationInfo("file/"+path.getFileName(),Component.literal(path.getFileName().toString()),PackSource.DEFAULT,Optional.empty()),new FilePackResources.FileResourcesSupplier(path),PackType.CLIENT_RESOURCES,new PackSelectionConfig(false,Pack.Position.TOP,false));
 System.out.println(n+" "+pk.getCompatibility());
 var colors=new ArrayList<String>();
 pk.getDescription().visit((style,text)->{
  if(!text.isEmpty())colors.add(String.format("#%06x",style.getColor().getValue()&0xffffff)+text);
  return Optional.empty();
 },Style.EMPTY);
 if(!colors.equals(List.of("#ff646426.3","#ffffff - ","#ffcb61World of Minecraft:","#95b9ac\nBattle of Steve","#ffffff - ","#ff94ceBy Krynlis")))throw new AssertionError(colors);
 System.out.println("Pack description OK: "+colors);
 int[] count=new int[5];
 try(var zip=new ZipFile(path.toFile())){
  for(var f:zip.stream().filter(e->e.getName().endsWith(".json")||e.getName().endsWith(".png.mcmeta")).toList()){
   String p=f.getName();
   try(Reader r=new InputStreamReader(zip.getInputStream(f),java.nio.charset.StandardCharsets.UTF_8)){
     if(p.contains("/models/")){CuboidModel.fromStream(r);count[0]++;continue;}
     var json=JsonParser.parseReader(r).getAsJsonObject();
     if(p.contains("/items/")){ClientItem.CODEC.parse(ops,json).getOrThrow();count[1]++;}
     else if(p.contains("/blockstates/")){
      var rule=BlockStateModelDispatcher.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow();
      var key=Identifier.withDefaultNamespace(p.substring(p.lastIndexOf('/')+1,p.length()-5));
      var definition=BuiltInRegistries.BLOCK.getValue(key).getStateDefinition();
      var result=rule.instantiate(definition,()->p);
      if(!result.keySet().containsAll(definition.getPossibleStates()))throw new Exception("incomplete state");
      count[2]++;
     }else{
      if(json.has("animation"))AnimationMetadataSection.CODEC.parse(JsonOps.INSTANCE,json.get("animation")).getOrThrow();
      if(json.has("texture"))TextureMetadataSection.CODEC.parse(JsonOps.INSTANCE,json.get("texture")).getOrThrow();
      if(json.has("gui"))GuiMetadataSection.CODEC.parse(JsonOps.INSTANCE,json.get("gui")).getOrThrow();
      count[3]++;
     }
    }catch(Exception e){String msg=e.getMessage();System.out.println("FAIL "+p+" "+msg.substring(0,Math.min(msg.length(),220)));count[4]++;}
  }
 }
 System.out.println(Arrays.toString(count));
 if(count[4]!=0||!pk.getCompatibility().isCompatible())throw new AssertionError(path);
 }
}
}
