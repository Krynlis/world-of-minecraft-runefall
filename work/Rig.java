import java.util.*;
import java.nio.file.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.*;
import java.io.*;
import com.google.gson.Gson;
import traben.entity_model_features.models.EMFModelMappings;

/** Joint names, pivots, and bounding extents for fitting World of Minecraft: Battle of Steve parts to the installed client. */
class Rig{
 static final Gson gson=new Gson();
 static float[] pose(ModelPart m){return new float[]{m.x,m.y,m.z,m.xRot,m.yRot,m.zRot,m.xScale,m.yScale,m.zScale};}
 public static void main(String[] args)throws Exception{
 net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();
 Path output=Path.of(args.length>0?args[0]:"rev7");Files.createDirectories(output);
 var paths=new TreeSet<>(Files.readAllLines(Path.of(args.length>1?args[1]:"animals7.txt")));
 if(args.length>0){
    var mobs=new TreeSet<String>();
    for(var f:net.minecraft.world.entity.EntityTypes.class.getFields()){
      if(f.getGenericType() instanceof java.lang.reflect.ParameterizedType t && t.getRawType()==net.minecraft.world.entity.EntityType.class
         && t.getActualTypeArguments()[0] instanceof Class<?> c && net.minecraft.world.entity.Mob.class.isAssignableFrom(c)){
        var type=(net.minecraft.world.entity.EntityType<?>)f.get(null);
        mobs.add(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath());
      }
    }
    Files.write(output.resolve("mobs.txt"),mobs);
 }
 var defs=new TreeMap<String,Object>();
 LayerDefinitions.createRoots().forEach((id,layer)->{
 String name=id.model().getPath()+(id.layer().equals("main")?"":"#"+id.layer());
 if(!paths.contains(name))return;
 var root=layer.bakeRoot();var skel=new TreeMap<String,Object>();var ext=new TreeMap<String,ArrayList<float[]>>();
 skel.put("",pose(root));
 root.visit(new PoseStack(),(pose,part,i,cube)->{
 String path="";var m=root;
 for(var c:part.split("/"))if(!c.isEmpty()){path+="/"+c;m=m.getChild(c);skel.put(path,pose(m));}
 float[] b={1000,1000,1000,-1000,-1000,-1000};
 for(var p:cube.polygons)for(var v:p.vertices()){
 float[] a={v.x(),v.y(),v.z()};
 for(int j=0;j<3;j++){b[j]=Math.min(b[j],a[j]);b[j+3]=Math.max(b[j+3],a[j]);}}
 ext.computeIfAbsent(part,k->new ArrayList<>()).add(b);
 });defs.put(name,Map.of("joints",skel,"bounds",ext));});
 paths.removeAll(defs.keySet());System.out.println("Rigs "+defs.size()+" unavailable "+paths);
 Files.writeString(output.resolve("rig.json"),gson.toJson(defs));
 var map=EMFModelMappings.OPTIFINE_MODEL_MAP_CACHE;
 System.out.println("Mappings "+map.size());Files.writeString(output.resolve("parts.json"),gson.toJson(map));
 }
}
