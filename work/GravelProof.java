import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
class GravelProof{
 static String root="assets/minecraft/textures/block/";
 static String[] ids={"gravel","runefall/gravel_1","runefall/gravel_2","runefall/gravel_3"};
 static BufferedImage get(ZipFile zip,String s)throws Exception{
  try(var f=zip.getInputStream(zip.getEntry(root+s+".png"))){return ImageIO.read(f);}
 }
 static void text(Graphics2D g,String s,int x,int y,int size,boolean title){
  g.setColor(new Color(title?0xf0d4a0:0xc2cec7));
  g.setFont(new Font(title?"Georgia":"SansSerif",title?Font.BOLD:Font.PLAIN,size));g.drawString(s,x,y);
 }
 public static void main(String[] args)throws Exception{
  ImageIO.setUseCache(false);
  try(var old=new ZipFile("github-pre9/Runefall-26.3-256x.zip");var z=new ZipFile("../outputs/Kiesvorschau/World-of-Minecraft-Battle-of-Steve-Kies-26.3-256x.zip")){
   var out=new BufferedImage(1096,898,BufferedImage.TYPE_INT_RGB);
   var g=out.createGraphics();
   g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
   g.setColor(new Color(0x151f23));g.fillRect(0,0,out.getWidth(),out.getHeight());
   text(g,"Kies  ·  pre.9",24,41,23,true);text(g,"Schotter  ·  Vorschau für pre.10",560,41,23,true);
   for(int i=0;i<4;i++){
    int x=i%2*256+24,y=i/2*256+61;
    g.drawImage(get(old,ids[i%3]),x,y,null);
    g.drawImage(get(z,ids[i]),x+536,y,null);
   }
   text(g,"Seltsamer Kies",24,617,23,true);
   text(g,"Vier Stufen beim Bürsten",276,616,17,false);
   for(int i=0;i<4;i++){
    g.drawImage(get(z,"suspicious_gravel_"+i),24+264*i,631,null);
   }
   g.dispose();ImageIO.write(out,"png",Path.of("../outputs/World of Minecraft - Battle of Steve - Schotter.png").toFile());
  }
 }
}
