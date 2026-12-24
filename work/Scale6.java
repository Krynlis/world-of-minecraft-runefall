import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Scale6 extends Focus{
 static int[] pal=new int[8];
 static int snap(int p){if(a(p)<100)return 0;int q=pal[0];for(int c:pal)if(abs(l(p)-l(c))<abs(l(p)-l(q)))q=c;return q;}
 static BufferedImage scale(BufferedImage o,int w,int h){
 if(o.getWidth()==w&&o.getHeight()==h)return o;
 while(o.getWidth()>=2*w&&o.getHeight()>=2*h)o=resize(o,o.getWidth()/2,o.getHeight()/2);
 return o.getWidth()==w&&o.getHeight()==h?o:resize(o,w,h);
 }
 static void entry(Path src,Path dir,Path out,int n)throws Exception{
 String path=dir.relativize(src).toString().replace('\\','/');
 String key=path.substring(prefix.length(),path.length()-4);
 int w,h;
 try(var f=new DataInputStream(base.getInputStream(base.getEntry(path)))){f.skipNBytes(16);w=f.readInt();h=f.readInt();}
 BufferedImage o=ImageIO.read(src.toFile());
 if(key.startsWith(B)||key.startsWith(I)){w=n;h=n*(o.getHeight()/o.getWidth());}
 if(key.startsWith("gui/signs/")){w=240;h=260;}
 boolean trim=key.startsWith("trims/entity/");
 boolean binary=key.startsWith(I)||key.startsWith(B)||key.startsWith("entity/end_crystal/");
 Path to=out.resolve(path);Files.createDirectories(to.getParent());
 if(!trim&&!binary&&w==o.getWidth()&&h==o.getHeight())Files.copy(src,to,StandardCopyOption.REPLACE_EXISTING);
 else{
 BufferedImage dst;
 if(key.startsWith(B)&&h>w){
 dst=img(w,h);var g=ctx(dst);int side=o.getWidth();for(int i=0;i<h/w;i++)g.drawImage(scale(cut(o,0,i*side,side,side),w,w),0,i*w,null);g.dispose();
 }else dst=scale(o,w,h);
 if(binary)cutouts(dst);if(trim)dst=fn(dst,(x,y,p)->snap(p));
 ImageIO.write(dst,"png",to.toFile());
 }
 }
 public static void main(String[] args)throws Exception{
 init(args);Path master=Path.of(dest),out=Path.of(args[2]);int n=Integer.parseInt(args[3]);var palette=old("palettes/trim_base");
 for(int i=0;i<8;i++)pal[i]=palette.getRGB(i,0);
 try(var s=Files.walk(master)){s.filter(Files::isRegularFile).parallel().forEach(src->{
 try{if(src.toString().endsWith(".png"))entry(src,master,out,n);
 else{Path p=out.resolve(master.relativize(src));Files.createDirectories(p.getParent());Files.copy(src,p,StandardCopyOption.REPLACE_EXISTING);}}
 catch(Exception e){throw new RuntimeException(src.toString(),e);}
 });}
 base.close();System.out.println(n+" scaled");
 }
}
