import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.nio.file.*;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.*;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.client.resources.metadata.gui.GuiMetadataSection;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
class Check {
 public static void main(String[] args) throws Exception {
 net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();
 Path file=Path.of("../outputs/World of Minecraft - Battle of Steve - Basis.zip");
 PackType type=PackType.CLIENT_RESOURCES;
 Pack pack=Pack.readMetaAndCreate(new PackLocationInfo("file/"+file.getFileName(),Component.literal(file.getFileName().toString()),PackSource.DEFAULT,Optional.empty()),new FilePackResources.FileResourcesSupplier(file),type,new PackSelectionConfig(false,Pack.Position.TOP,false));
 System.out.println("Minecraft Java 26.3: "+pack.getDescription().getString()+" / "+pack.getCompatibility());
 if(!pack.getCompatibility().isCompatible())throw new Error();
 int[] count={0,0,0};
 for(var resources:pack.open().toList())try(resources){
 resources.listResources(type,"minecraft","textures",(identifier,stream)->{
 try(InputStream is=stream.get()){
 if(identifier.getPath().endsWith(".mcmeta")){
 var obj=JsonParser.parseString(new String(is.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
 if(obj.has("animation"))AnimationMetadataSection.CODEC.parse(JsonOps.INSTANCE,obj.get("animation")).getOrThrow();
 if(obj.has("texture"))TextureMetadataSection.CODEC.parse(JsonOps.INSTANCE,obj.get("texture")).getOrThrow();
 if(obj.has("gui"))GuiMetadataSection.CODEC.parse(JsonOps.INSTANCE,obj.get("gui")).getOrThrow();
 count[1]++;
 }else if(identifier.getPath().endsWith(".png")){
 var img=javax.imageio.ImageIO.read(is);if(img==null)throw new Error(identifier.toString());
 boolean visible=false;for(int y=0;y<img.getHeight()&&!visible;y++)for(int x=0;x<img.getWidth();x++)if(img.getRGB(x,y)>>>24>0){visible=true;break;}
 if(!visible)throw new Error("empty "+identifier);count[0]++;}}
 catch(Exception e){throw new RuntimeException(identifier.toString(),e);}});
 resources.listResources(type,"minecraft","models",(id,stream)->count[2]++);}
 System.out.println(Arrays.toString(count)+" texture PNGs, metadata files, item models read via Minecraft FilePackResources.");if(count[0]<800)throw new Error();
 }
}
