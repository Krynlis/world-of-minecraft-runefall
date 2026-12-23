import java.util.*;
import java.nio.file.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.*;
import java.io.*;
class Layouts {
 public static void main(String[] args) throws Exception {
 net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();
 try(var w=new PrintWriter("layout.tsv")){
 LayerDefinitions.createRoots().forEach((id,layer)->{
 String name=id.model().getPath()+"#"+id.layer();
 layer.bakeRoot().visit(new PoseStack(),(pose,part,i,cube)->{
 for(var p:cube.polygons){float x=9,y=9,u=-9,v=-9;for(var q:p.vertices()){x=Math.min(x,q.u());u=Math.max(u,q.u());y=Math.min(y,q.v());v=Math.max(v,q.v());}
 var n=p.normal();String f=n.z()<0?"front":n.z()>0?"back":n.y()<0?"top":n.y()>0?"base":n.x()<0?"west":"east";
 w.println(name+"\t"+(part.length()>0?part:"/root")+"\t"+i+"\t"+f+"\t"+x+"\t"+y+"\t"+u+"\t"+v);}});});}}
}
