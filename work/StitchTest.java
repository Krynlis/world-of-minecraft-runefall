import java.util.*;
import net.minecraft.client.renderer.texture.Stitcher;
import net.minecraft.resources.Identifier;
public class StitchTest{
 record Entry(Identifier name,int width,int height) implements Stitcher.Entry{}
 public static void main(String[] args)throws Exception{
 for(int a:new int[]{0,3})for(int count:new int[]{1300,875,770,660,550,450,390,350,325,300,250,200,0})for(int low:new int[]{256,128}){
 if(count>0&&count<250&&low==128)continue;
 Stitcher<Entry> s=new Stitcher<>(16384,16384,4,a);int multi=count>0?count:0;
 for(int i=0;i<1311;i++){int w=i<multi?512:i>=980&&count>0?low:256;
 s.registerSprite(new Entry(Identifier.withDefaultNamespace("piece"+i),w,w));}
 try{s.stitch();System.out.printf("aniso=%d hi=%d lo=%d -> %dx%d%n",a,count,low,s.getWidth(),s.getHeight());}catch(Exception e){if(count==1300||count==0)System.out.println("failed "+count+" "+e.getMessage());}
 }} }
