import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class SignalProof extends Base{
 static String root="rev10/pulse/",src=root+"512/block/";
 static void label(Graphics2D g,String name,int x,int y,int size,int c){
  g.setColor(col(c));g.setFont(new Font("Georgia",Font.PLAIN,size));g.drawString(name,x-g.getFontMetrics().stringWidth(name)/2,y);
 }
 public static void main(String[] args)throws Exception{
  if(args.length>0){
   for(String k:new String[]{"runefall/pulse/metal","comparator","comparator_on","runefall/pulse/compare_minus","runefall/pulse/compare_minus_on","repeater","repeater_on"}){
    var a=load(src+k);
    try(var f=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(root+Path.of(k).getFileName()+".raw")))){
     for(int y=0;y<512;y++)for(int x=0;x<512;x++)f.writeInt(Integer.rotateLeft(a.getRGB(x,y),8));
    }
   }return;
  }
  var scene=img(1120,1054);var g=ctx(scene);
  g.setPaint(new GradientPaint(0,0,col(0x243239),0,1000,col(0x121921)));g.fillRect(0,0,1120,1054);
  String[] names="Vergleich · aus|Vergleich · an|Subtraktion · aus|Subtraktion · an|1 Tick|2 Ticks · an|3 Ticks|4 Ticks · gesperrt|Hebel · aus|Hebel · an|Redstone-Fackel|Stolperdrahthaken".split("\\|");
  for(int i=0;i<12;i++){
   try(var f=new DataInputStream(new BufferedInputStream(new FileInputStream(root+"view"+i+".rgba")))){
    var a=img(600,600);
    for(int q=0;q<360000;q++)a.setRGB(q%600,q/600,Integer.rotateRight(f.readInt(),8));
    int x=i%4*280,y=i/4*285;
    g.drawImage(resize(a,300,300),x+(i>=8?24:6),y+(i>=8?4:-6),i>=8?232:268,i>=8?232:268,null);
    label(g,names[i],x+140,y+259,19,0xf5d298);
    g.setColor(col(0x605245));g.drawLine(x,y+284,x+280,y+284);
   }
  }
  int j=0;
  for(String k:new String[]{"redstone_lamp","redstone_lamp_on","daylight_detector_top","daylight_detector_inverted_top","observer_front","observer_back_on","observer_top"}){
   int x=j*156+17;g.drawImage(load(src+k),x,876,146,146,null);j++;
  }
  g.dispose();write("../outputs/Pre10-Vorschau/Redstone",scene);
 }
}
