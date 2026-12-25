import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.*;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.client.resources.metadata.gui.GuiMetadataSection;
import net.minecraft.client.renderer.texture.Stitcher;
import net.minecraft.resources.Identifier;
public class Verify{
 record Entry(Identifier name,int width,int height) implements Stitcher.Entry{}
 static void atlas(String key,ArrayList<Entry> entries,int maximum,int mip,int filter) {
 var st=new Stitcher<Entry>(maximum,maximum,mip,filter);
 st.registerSprite(new Entry(Identifier.withDefaultNamespace("missingno"),16,16));for(var part:entries)st.registerSprite(part);
 st.stitch();System.out.print(key+"="+st.getWidth()+"x"+st.getHeight()+" ");}
 public static void main(String[] args)throws Exception{
 net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();
 for(int size:new int[]{64,128,256,512}){
 Path path=Path.of("../outputs/World of Minecraft - Battle of Steve - Basis - "+size+"x.zip");
 if(!Files.exists(path)){System.out.println("Missing archive "+size);continue;}
 PackType type=PackType.CLIENT_RESOURCES;
 Pack pack=Pack.readMetaAndCreate(new PackLocationInfo("file/"+path.getFileName(),Component.literal(path.getFileName().toString()),PackSource.DEFAULT,Optional.empty()),new FilePackResources.FileResourcesSupplier(path),type,new PackSelectionConfig(false,Pack.Position.TOP,false));
 System.out.println(size+" / "+pack.getCompatibility());
 if(!pack.getCompatibility().isCompatible())throw new Error();
 var blocks=new ArrayList<Entry>();var items=new ArrayList<Entry>();
 int[] count={0,0};var all=new HashSet<String>();
 for(var resources:pack.open().toList())try(resources){
 resources.listResources(type,"minecraft","textures",(id,resource)->{
 try(InputStream is=resource.get()){String s=id.getPath();
 if(s.endsWith(".mcmeta")){
 var json=JsonParser.parseString(new String(is.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
 if(json.has("animation"))AnimationMetadataSection.CODEC.parse(JsonOps.INSTANCE,json.get("animation")).getOrThrow();
 if(json.has("texture"))TextureMetadataSection.CODEC.parse(JsonOps.INSTANCE,json.get("texture")).getOrThrow();
 if(json.has("gui"))GuiMetadataSection.CODEC.parse(JsonOps.INSTANCE,json.get("gui")).getOrThrow();
 count[1]++;
 }else if(s.endsWith(".png")){
 var ds=new DataInputStream(is);if(ds.readLong()!=0x89504E470D0A1A0AL)throw new Error(s);ds.skipNBytes(8);int w=ds.readInt(),h=ds.readInt();all.add(s.substring(9,s.length()-4));
 if(s.startsWith("textures/block/")||s.startsWith("textures/item/")){
 if(w!=size||h%size!=0)throw new Error(id+" "+w+" "+h);
 (s.startsWith("textures/block/")?blocks:items).add(new Entry(id,w,w));}
 if(s.startsWith("textures/entity/conduit/")||s.contains("bell_body")||s.contains("enchanting_table_book"))blocks.add(new Entry(id,w,Math.min(w,h)));
 if(s.startsWith("textures/trims/items/"))for(int j=0;j<16;j++)items.add(new Entry(Identifier.withDefaultNamespace(s+j),w,h));
 count[0]++;}}
 catch(Exception e){throw new RuntimeException(id.toString(),e);}});}
 for(String l:Files.readAllLines(Path.of("index.tsv")))if(!all.contains(l.split("\t")[0]))throw new Error(l);
 if(count[0]!=3968)throw new Error(Arrays.toString(count));
 System.out.println(count[0]+" PNGs, "+count[1]+" metadata valid.");
 int lim=size==512?32768:16384;
 atlas("blocks",blocks,lim,4,3);
 atlas("items",items,lim,4,3);System.out.println();
 }
 }
}
