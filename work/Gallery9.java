import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
/** Standalone render targets for the local model catalogue. */
class Gallery9 extends Urgent {
 static void save(BufferedImage im,String name)throws Exception{
    try(var out=new DataOutputStream(new BufferedOutputStream(new FileOutputStream("rev9/"+name+".bin")))){
      out.writeInt(im.getWidth());out.writeInt(im.getHeight());
      for(int y=0;y<im.getHeight();y++)for(int x=0;x<im.getWidth();x++)out.writeInt(Integer.rotateLeft(im.getRGB(x,y),8));
    }
 }
 static BufferedImage loadModel(String k)throws Exception{
    return ImageIO.read(Path.of("rev9/512/"+prefix+k+".png").toFile());
 }
 public static void main(String[] args)throws Exception{
  if(args.length>0){
    var metal=loadModel("block/runefall/forge_cast");
    for(String k:new String[]{"anvil","chipped_anvil","damaged_anvil"}){
     var m=img(512,1024);var d=ctx(m);
     d.drawImage(metal,0,0,null);d.drawImage(loadModel("block/"+k+"_top"),0,512,null);d.dispose();
     write("rev9/"+k,m);save(m,k);
    }
    for(var row:Files.readAllLines(Path.of("rev9/demos.tsv"))){
     var a=row.split("\\s+");save(loadModel(a[1]),a[0]);
    }
    return;
  }
  try(var f=new DataInputStream(new BufferedInputStream(new FileInputStream("rev9/draw.bin")))){
    var im=img(f.readInt(),f.readInt());var d=ctx(im);
    box(d,0,0,im.getWidth(),im.getHeight(),grad(0,im.getHeight(),0x17252b,0x1e1a24));
    for(int y=0;y<im.getHeight();y++)for(int x=0;x<im.getWidth();x++){
     int p=Integer.rotateRight(f.readInt(),8);if(a(p)!=0)im.setRGB(x,y,p);
    }
    String[] titles=Files.readString(Path.of("rev9/labels.txt")).strip().split("\\|");
    int w=im.getWidth()/3,h=im.getHeight()/(titles.length/3);
    for(int i=0;i<titles.length;i++){
     int cx=(i%3)*w+w/2,y=(i/3+1)*h;
     d.setFont(new Font("Georgia",Font.BOLD,22));d.setColor(col(0xe6c48f));
     d.drawString(titles[i],cx-d.getFontMetrics().stringWidth(titles[i])/2,y-26);
     box(d,cx-w/2,y-1,w,1,0x533f34);
    }
    d.dispose();write("../outputs/World of Minecraft - Battle of Steve - Schmiede und Mobs",im);
  }
 }
}
