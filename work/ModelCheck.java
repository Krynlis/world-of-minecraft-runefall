import java.nio.file.*;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.renderer.item.ClientItem;

public class ModelCheck{
 public static void main(String[] args)throws Exception{
    net.minecraft.SharedConstants.tryDetectVersion();
    net.minecraft.server.Bootstrap.bootStrap();
    net.minecraft.client.ClientBootstrap.bootstrap();
    int items=0,models=0;
    for(String k:new String[]{"models/item","items"}){
        try(var files=Files.walk(Path.of(args[0],"assets/minecraft",k))){
            for(Path p:files.filter(x->x.toString().endsWith(".json")).toList()){
                try(var r=Files.newBufferedReader(p)){
                    if(k.equals("items")){
                        ClientItem.CODEC.parse(JsonOps.INSTANCE,JsonParser.parseReader(r)).getOrThrow();items++;
                    }else{
                        if(CuboidModel.fromStream(r).geometry()==null)throw new IllegalArgumentException("geometry");models++;
                    }
                }catch(Exception e){throw new RuntimeException("model "+p,e);}
            }
        }
    }
    System.out.println("26.3: "+items+" items, "+models+" meshes loaded");
 }
}
