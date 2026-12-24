import java.nio.file.*;
import java.util.*;
import com.google.gson.Gson;
import traben.entity_model_features.EMF;
import traben.entity_model_features.config.EMFConfig;
import traben.entity_model_features.models.jem_objects.*;
import traben.tconfig.TConfigHandler;

/** Isolated mesh check with installed EMF. Never load or change the player's settings. */
class CheckPets {
 static int files,parts,boxes;
 static final Gson gson=new Gson();
 @SuppressWarnings("unchecked")
 static void walk(EMFPartData p) throws Exception {
   if(p.textureSize[0]!=1024||p.textureSize[1]!=1024||p.scale!=1)throw new AssertionError(p.id);
   for(var c:p.boxes){
     if(c.coordinates.length!=6||c.coordinates[3]<=0||c.coordinates[4]<=0||c.coordinates[5]<=0)throw new AssertionError(p.id);
     for(float[] uv:new float[][]{c.uvNorth,c.uvSouth,c.uvUp,c.uvDown,c.uvEast,c.uvWest}){
       if(uv.length!=4||uv[0]==uv[2]||uv[1]==uv[3]) throw new AssertionError(p.id+" uv");
       for(float v:uv)if(!(v>=0&&v<=1024))throw new AssertionError(p.id+" bounds");
     }
     boxes++;
   }
   for(var q:p.submodels)walk(q);
 }
 @SuppressWarnings("unchecked")
 public static void main(String[] args)throws Exception{
    // Empty in-memory config shell, bypassing config file I/O in the Fabric launcher.
    var cfg=(TConfigHandler<EMFConfig>)gson.fromJson("{}",TConfigHandler.class);
    cfg.setConfig(new EMFConfig());
    var cf=EMF.class.getDeclaredField("configHandler");cf.setAccessible(true);cf.set(null,cfg);
    try(var stream=Files.list(Path.of(args.length>0?args[0]:"rev7/cem"))){
     for(var file:stream.filter(f->f.toString().endsWith(".jem")).toList()){
       EMFJemData data=gson.fromJson(Files.readString(file),EMFJemData.class);
       if(data.models.isEmpty())throw new AssertionError(file);
       files++;Set<String> seen=new HashSet<>();
       for(var p:data.models){
         if(!seen.add(p.part))throw new AssertionError(p.part);
         p.prepare(data.textureSize,data);
         walk(p);parts++;
       }
     }
    }
    System.out.println("EMF files "+files+", bones "+parts+", cuboids "+boxes);
 }
}
