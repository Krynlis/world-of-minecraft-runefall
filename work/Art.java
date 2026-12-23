import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Art extends Regalia {
 record Info(int w,int h,boolean old,String meta){}
 static TreeMap<String,Info> all=new TreeMap<>();
 static String dest="expanded/assets/minecraft/textures/";
 static BufferedImage[] skins,tech,ff=new BufferedImage[48],paint;
 static String stem(String n){return n.substring(n.lastIndexOf('/')+1);}
 static int id(String s,int n){return Math.floorMod(s.hashCode(),n);}
 static boolean any(String s,String keys){for(String k:keys.split(" "))if(s.contains(k))return true;return false;}
 static boolean one(String s,String keys){return (" "+keys+" ").contains(" "+s+" ");}
 static int num(String s){return Character.isDigit(s.charAt(s.length()-1))?s.charAt(s.length()-1)-48:0;}
 static int color(String s,int def){for(int i:new int[]{8,3,7,0,1,2,4,5,6,9,10,11,12,13,14,15})if(s.contains(dyes[i]))return colors[i];return def;}
 static int jewel(String s){for(int j=0;j<ores.length;j++)if(s.contains(oreTypes[j]))return (j==1?0x9ca6c5:ores[j]);return s.contains("amethyst")?0xb64cde:s.contains("resin")?0xf47323:color(s,0xeca549);}
 static String path(String s){return s.contains("/")?s:"block/"+s;}
 static BufferedImage src(String s){String key=path(s);if(!cache.containsKey(key)){
 try{cache.put(key,load((new File(tx+key+".png").exists()?tx:dest)+key));}catch(Exception e){throw new RuntimeException("read "+s,e);}}
 BufferedImage im=cache.get(key);return im.getHeight()>im.getWidth()?cut(im,0,0,im.getWidth(),im.getWidth()):im;}
 static BufferedImage iconOf(String s){return src("item/"+s);}
 static void add(String s,BufferedImage i)throws Exception{write(dest+s,i);}
 static void sequence(String s,BufferedImage i,int speed)throws Exception{add(s,i);Files.writeString(Path.of(dest+s+".png.mcmeta"),"{\"animation\":{\"frametime\":"+speed+",\"interpolate\":true}}");}
 static void initAll()throws Exception{
 init();for(String z:Files.readAllLines(Path.of("index.tsv"))){String[] p=z.split("\t");all.put(p[0],new Info(Integer.parseInt(p[1]),Integer.parseInt(p[2]),p[3].equals("1"),p[4]));}
 for(int i=0;i<3;i++){BufferedImage[] v=atlas(new String[]{"monsters","animals","wild"}[i],null,null);for(int j=0;j<16;j++)ff[i*16+j]=resize(v[j],256,256);}
 if(Files.exists(Path.of("fabric.png"))){skins=readTiles("fabric","89ae","4","0");tech=readTiles("devices","123789abcdef","04","");paint=readTiles("gallery","0123456789abcdef","","");}
 n=readTiles("nature","","4","5");k=readTiles("castle","01245678bc","a","");}
 static void disc(Graphics2D d,int x,int y,int r,Paint p){d.setPaint(p);d.fillOval(x-r,y-r,2*r,2*r);}
 static void ring(Graphics2D d,int x,int y,int r,int size,int co){d.setStroke(new BasicStroke(size));d.setPaint(grad(y-r,r*2,mix(co,0xffffbf,.76),co,light(co,.45)));d.drawOval(x-r,y-r,2*r,2*r);}
 static void paste(BufferedImage o,BufferedImage s,int x,int y,int w,int h){Graphics2D d=ctx(o);d.drawImage(s,x,y,w,h,null);d.dispose();}
 static BufferedImage place(BufferedImage base,BufferedImage s,int x,int y,int w,int h){BufferedImage o=copy(base);paste(o,s,x,y,w,h);return o;}
 static BufferedImage square(BufferedImage i){return resize(i,256,256);}
 static BufferedImage faded(BufferedImage i,double amt){return fn(i,(x,y,p)->alpha(p,c(a(p)*amt)));}
 static BufferedImage border(BufferedImage i,int co){BufferedImage o=copy(i);Graphics2D d=ctx(o);rim(d,0,0,o.getWidth(),o.getHeight(),max(3,o.getWidth()/18),co);d.dispose();return o;}
 static BufferedImage tone(BufferedImage i,int co,double strength){BufferedImage q=dye(i,co,.94);return blend(i,q,strength);}
 static BufferedImage strip(BufferedImage im,int count,double strength){
 int w=im.getWidth();BufferedImage o=img(w,w*count);
 for(int j=0;j<count;j++){double p=2*pi*j/count;BufferedImage m=fn(im,(x,y,c)->light(c,1+strength*sin((x+y*1.7)*.035+p)*sat(l(c)/160)));paste(o,m,0,j*w,w,w);}return o;}
 static BufferedImage through(BufferedImage i,int threshold){return fn(i,(x,y,p)->l(p)<threshold?0:p);}
 static void crest(Graphics2D d,int x,int y,int z,int co){facet(d,x-z,y-z,z*2,z*2,0xd19340);facet(d,x-z*2/3,y-z*2/3,z*4/3,z*4/3,co);}
}
