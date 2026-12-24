import java.util.*;
import java.nio.file.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.*;
import java.io.*;
import com.google.gson.Gson;
import traben.entity_model_features.models.EMFModelMappings;

/** Joint names, pivots, and bounding extents for fitting Runefall parts to the installed client. */
class Rig{
 static final Gson gson=new Gson();
 static float[] pose(ModelPart m){return new float[]{m.x,m.y,m.z,m.xRot,m.yRot,m.zRot,m.xScale,m.yScale,m.zScale};}
 public static void main(String[] args)throws Exception{
 net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();
 var paths=new TreeSet<>(Files.readAllLines(Path.of("animals7.txt")));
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
 Files.writeString(Path.of("rev7/rig.json"),gson.toJson(defs));
 var map=EMFModelMappings.OPTIFINE_MODEL_MAP_CACHE;
 System.out.println("Mappings "+map.size());Files.writeString(Path.of("rev7/parts.json"),gson.toJson(map));
 }
}
