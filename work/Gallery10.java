import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Gallery10 extends Base{
 static String out="../outputs/Pre10-Vorschau/",folder="rev10/show/";
 static void caption(Graphics2D g,String s,int x,int y,int size,int color){
  g.setColor(col(color));g.setFont(new Font("Georgia",Font.PLAIN,size));
  g.drawString(s,x-g.getFontMetrics().stringWidth(s)/2,y);
 }
 static void grid(String key,String title,String labels,int width,int display,int columns)throws Exception{
  String[] names=labels.split("\\|");
  int dx=display+5,dy=display+37;
  var im=img(dx*columns,dy*names.length/columns);var g=ctx(im);
  for(int i=0;i<names.length;i++){
   int x=i%columns*dx,y=i/columns*dy;
   g.setPaint(new GradientPaint(x,y,col(0x243139),x,y+dy,col(0x131b23)));
   g.fillRect(x,y,dx,dy);
   try(var f=new DataInputStream(new BufferedInputStream(new FileInputStream(folder+key+i+".rgba")))){
    var a=img(width,width);
    for(int q=0;q<width*width;q++)a.setRGB(q%width,q/width,Integer.rotateRight(f.readInt(),8));
    g.drawImage(a,x+2,y,display,display,null);
   }
   caption(g,names[i],x+dx/2,y+dy-23,18,0xedc993);
   g.setColor(col(0x4b4842));g.drawLine(x,y+dy-1,x+dx-1,y+dy-1);
  }
  g.dispose();write(out+title,im);
 }
 static void rocks()throws Exception{
  var pic=img(1116,989);var g=ctx(pic);
  g.setColor(col(0x142229));g.fillRect(0,0,pic.getWidth(),pic.getHeight());
  String[] rows="stone deepslate deepslate_top granite diorite andesite tuff calcite cobblestone stone_bricks chiseled_stone_bricks deepslate_tiles diamond_ore deepslate_diamond_ore basalt_side".split(" ");
  String[] names="Stein|Tiefenschiefer|Tiefenschiefer · oben|Granit|Diorit|Andesit|Tuff|Kalzit|Bruchstein|Steinziegel|Gemeißelt|Schieferfliesen|Diamanterz|Tiefendiamanterz|Basalt".split("\\|");
  for(int i=0;i<rows.length;i++){
   int n=i<3?2:1,step=177,x=18+(i<3?i*363:(i-3)%6*181),y=i<3?20:450+(i-3)/6*228;
   for(int j=0;j<n*n;j++){
    String key=j==0?rows[i]:"runefall/"+rows[i]+"_"+j;
    var a=load("rev10/stone/256/"+key);
    g.drawImage(a,x+j%n*step,y+j/n*step,step,step,null);
   }
   caption(g,names[i],x+n*step/2,y+n*step+30,i<3?23:17,0xecc88e);
  }
  g.dispose();write(out+"Gestein",pic);
  var sheet=img(770,1330);g=ctx(sheet);
  int index=0;
  for(String key:Files.readAllLines(Path.of("rev10/stone/list.txt"))){
   g.drawImage(load("rev10/stone/128/"+key),index%11*70,index/11*70,index%11*70+69,index/11*70+69,0,0,128,128,null);index++;
  }
  g.dispose();write(folder+"materials",sheet);
 }
 public static void main(String[] args)throws Exception{
  if(args.length>0){
   for(String k:Files.readAllLines(Path.of(folder+"files.txt"))){
    var a=load(folder+k);
    try(var f=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(folder+k+".bin")))){
     f.writeInt(a.getWidth());f.writeInt(a.getHeight());
     for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)f.writeInt(Integer.rotateLeft(a.getRGB(x,y),8));
    }
   }return;
  }
  grid("dwarf","Zwerge","Dorfbewohner|Bart und Brauen|Zwergenkind|Fahrender Händler",480,304,4);
  grid("clan","Gegner","Zombie · Ork|Ertrunkener · Untoter|Wüstenzombie · Mag’har|Plünderer · Goblin|Diener · Tauren|Magier · Blutelf|Skelett · Troll|Piglin · Pandaren|Barbar · Hochbergtauren|Hexe · Vulpera|Plagegeist · Dracthyr|Illusionist · Nachtgeborener|Sumpfskelett · Haranir|Witherskelett · Irdene|Wüstenskelett · Zandalari",320,294,3);
  grid("tool","Ausrüstung","Spitzhacke|Schwert|Axt|Schaufel|Hacke|Speer|Bogen|Armbrust|Pinsel|Streitkolben|Schere|Angel",340,227,4);
  rocks();
 }
}
