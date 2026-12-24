import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Insignia extends Timber{
 // A single path vocabulary for matching smithing templates and worn ornaments.
 static String[] marks={"60 16 84 16 57 45 81 45 29 92 43 59 20 59 60 16","12 42 32 22 51 42 70 22 88 42/12 76 32 56 51 76 70 56 88 76","9 80 50 16 91 80 9 80/41 65 50 48 59 65","8 50 29 28 71 28 92 50 71 72 29 72 8 50/50 38 59 50 50 62 41 50 50 38","82 78 35 78 17 58 17 34 36 16 66 16 84 34 73 55 48 55 42 41","20 16 20 80 80 80 80 16/50 38 50 81/40 29 60 29","13 51 50 12 87 51/13 84 50 45 87 84","50 12 50 90/14 27 50 46 86 27/14 54 50 73 86 54","12 16 12 53 50 88 88 53 88 16 12 16/35 40 65 40","11 50 50 11 89 50 50 89 11 50/24 50 76 50","16 17 37 37 37 68 16 86/84 17 63 37 63 68 84 86/50 14 50 89","14 32 86 32 86 70 14 70 14 32/36 45 36 57/64 45 64 57","50 8 68 47 50 91 32 47 50 8/14 36 14 64/86 36 86 64","12 25 12 51 50 71 88 51 88 25/50 13 50 90","10 20 50 42 90 20 65 60 50 90 35 60 10 20","16 18 42 46 16 68/84 18 58 46 84 68/50 63 50 90","12 49 50 13 88 49/50 13 50 89/29 67 50 89 71 67","14 26 41 48 14 81 50 63 86 81 59 48 86 26 50 40 14 26"};
 static void mark(Graphics2D g,int x,int y,int w,int h,int i,int c){
 var d=(Graphics2D)g.create();d.translate(x,y);d.scale(w*.01,h*.01);
 for(String s:marks[i%18].split("/")){int[] p=Arrays.stream(s.split(" ")).mapToInt(Integer::parseInt).toArray();var q=new Path2D.Double();q.moveTo(p[0],p[1]);for(int j=2;j<p.length;j+=2)q.lineTo(p[j],p[j+1]);stroke(d,q,0x393239,18);stroke(d,q,c,10);}d.dispose();
 }
 static void trims()throws Exception{
 int j=0;for(var k:keys("trims/entity/humanoid/")){
 for(boolean legs:new boolean[]{false,true}){
 String n=legs?k.replace("/humanoid/","/humanoid_leggings/"):k;
 var o=old(n);var g=ctx(o);if(!legs){
 g.setComposite(AlphaComposite.Clear);g.fillRect(160,160,64,96);g.setComposite(AlphaComposite.SrcOver);
 mark(g,160,161,64,68,j,0xe1dbcc);mark(g,80,65,32,31,j,0xc4b9b5);
 mark(g,352,164,32,38,j,0xa6979d);
 }else mark(g,162,183,60,55,j,0xc4b9b5);
 mark(g,32,legs?162:211,32,39,j,0xe1dbcc);
 g.dispose();emit(17,n,o);}
 String t=I+k.substring(k.lastIndexOf('/')+1)+"_armor_trim_smithing_template";
 var im=old(t);var d=ctx(im);circle(d,256,256,173,0x242531);hoop(d,256,256,163,10,brass);
 mark(d,105,105,302,302,j++,0xf2da9f);d.dispose();emit(17,t,im);
 }}
 static void heart(Graphics2D g,int x,int y,int size,int co,boolean crack){
 var d=(Graphics2D)g.create();d.translate(x,y);d.scale(size*.01,size*.01);
 var p=new Path2D.Double();p.moveTo(50,94);p.curveTo(-28,39,9,-19,50,18);p.curveTo(91,-19,128,39,50,94);p.closePath();
 var a=new Area(p);if(crack){var z=new Path2D.Double();z.moveTo(54,0);z.lineTo(42,36);z.lineTo(58,51);z.lineTo(43,77);z.lineTo(51,99);
 a.subtract(new Area(new BasicStroke(11).createStrokedShape(z)));}
 fill(d,a,col(co));d.dispose();
 }
 static void wind(Graphics2D g,int x,int y,int s,boolean gust,int co){
 var d=(Graphics2D)g.create();d.translate(x,y);d.scale(s*.01,s*.01);
 if(gust)for(int i=0;i<3;i++){int u=i==1?79:55,v=27+27*i;var p=new Path2D.Double();
 p.moveTo(6+i*5,v);p.lineTo(u,v);p.curveTo(u+24,v,u+7,v-29,u-4,v-14);stroke(d,p,co,8);}
 else{var p=new Path2D.Double();for(int j=0;j<320;j++){double a=j*.044,r=j*.14,x0=50+r*sin(a),y0=50+r*cos(a);if(j==0)p.moveTo(x0,y0);else p.lineTo(x0,y0);}stroke(d,p,co,10);}
 d.dispose();
 }
 static void heraldry()throws Exception{
 for(boolean b:new boolean[]{true,false}){
 String h=b?"heartbreak":"heart",w=b?"guster":"flow";
 var o=img(256,256);var g=ctx(o);heart(g,43,43,170,0x572a20,b);g.dispose();emit(19,E+"decorated_pot/"+h+"_pottery_pattern",o);
 o=old(I+h+"_pottery_sherd");g=ctx(o);circle(g,256,256,165,0xa86140);hoop(g,256,256,155,8,0x753827);heart(g,118,132,276,0x5a281f,b);g.dispose();emit(19,I+h+"_pottery_sherd",o);
 for(int r:new int[]{320,192}){o=img(1024,1024);g=ctx(o);wind(g,16,r==320?176:96,r,b,0xfafafa);g.dispose();emit(19,E+(r==320?"banner/":"shield/")+w,o);}
 o=old(I+w+"_banner_pattern");g=ctx(o);wind(g,134,144,244,b,0xf4ca8b);g.dispose();emit(19,I+w+"_banner_pattern",o);
 }}
 static BufferedImage symbol(String s,int j)throws Exception{
 var o=img(256,256);var g=ctx(o);int c=Color.HSBtoRGB((float)((j*.386)%1),.54f,.92f);
 if(s.startsWith("player")){
 if(s.equals("player_off_limits")){circle(g,128,128,48,ink);circle(g,128,128,31,gleam);}
 else if(s.equals("player_off_map")){circle(g,128,128,82,ink);hoop(g,128,128,57,20,gleam);circle(g,128,128,22,brass);}
 else{poly(g,ink,128,0,234,243,128,188,22,243);poly(g,0xfffcf0,128,31,203,209,128,167,53,209);poly(g,brass,128,31,128,167,53,209);}
 }else if(s.equals("frame")){rim(g,28,28,200,200,51,brass);}
 else if(s.contains("_x")||s.equals("treasure")){
 int v=s.equals("target_x")?gleam:0xdb3c25;
 for(int u:new int[]{54,202}){line(g,u,54,256-u,202,56,ink);}
 for(int u:new int[]{54,202})line(g,u,54,256-u,202,31,v);
 }else{
 circle(g,128,128,121,ink);hoop(g,128,128,104,10,brass);
 if(s.endsWith("_village")||s.equals("woodland_mansion")||s.equals("swamp_hut")){
 box(g,65,119,126,69,c);box(g,109,136,38,53,ink);
 if(s.startsWith("desert")){box(g,57,79,142,40,0xf4c475);box(g,59,57,24,29,gleam);box(g,172,57,24,29,gleam);}
 else{int roof=s.startsWith("snow")?0xf9fcff:s.startsWith("taiga")?0x4ab096:s.startsWith("savanna")?0xee7035:s.startsWith("plains")?0xe9bc6d:0x9c5e40;
 poly(g,roof,43,124,128,45,213,124);if(s.contains("mansion"))for(int x:new int[]{62,167})box(g,x,67,26,62,brass);if(s.contains("hut")){box(g,78,180,16,24,brass);box(g,161,180,16,24,brass);}}
 }else switch(s){
 case "desert_pyramid","jungle_temple"->{poly(g,s.startsWith("j")?0x82bd6c:0xedb460,43,183,128,48,213,183);box(g,110,141,36,43,ink);if(s.startsWith("j"))box(g,97,62,62,29,gleam);}
 case "ocean_monument"->mark(g,33,33,190,190,13,0x48e7de);
 case "mineshaft"->{line(g,84,190,173,77,18,brass);stroke(g,new QuadCurve2D.Double(81,63,171,56,194,163),0xd6d2c8,28);}
 case "abandoned_camp"->{poly(g,gleam,51,181,127,59,204,181,149,181,126,121,100,181);}
 case "warm_ocean_ruins"->wind(g,36,34,185,false,0x5cdfdb);
 case "trial_chambers"->rune(g,128,128,73,0xde8f4c,5);
 default->mark(g,35,34,186,186,15,0x57caba);}
 }g.dispose();return o;
 }

 static void maps()throws Exception{
 int j=0;for(var k:keys("map/decorations/")){
 String s=k.substring(16);if(s.endsWith("_banner")||s.endsWith("_marker")||s.equals("target_point")){
 if(s.equals("light_gray_banner"))emit(16,k,fn(old(k),(x,y,p)->mix(p,0xe2dfd8,.45)));continue;}
 emit(16,k,symbol(s,j++));}
 for(var k:keys(I))if(k.endsWith("_map")&&!k.endsWith("filled_map")){
 String id=k.substring(5,k.length()-4).replace("buried_","").replace("jungle_pyramid","jungle_temple");
 var m=old(I+"filled_map");var g=ctx(m);var icon=id.equals("treasure")?symbol(id,0):current("map/decorations/"+id);
 g.drawImage(icon,162,94,252,252,null);g.dispose();emit(16,k,m);}
 }
 static void records()throws Exception{
 int n=0;for(String k:keys(I+"music_disc_")){
 var o=old(k);var g=ctx(o);int c=Color.HSBtoRGB((float)((n*.618)%1),.57f,.87f);
 circle(g,256,256,116,ink);hoop(g,256,256,103,13,c);
 if(n<18)mark(g,158,158,196,196,n,c);else rune(g,256,256,78,c,n-14);
 circle(g,256,256,18,0x151420);hoop(g,256,256,18,4,gleam);g.dispose();emit(29,k,o);n++;}
 var o=resize(load("waste6"),512,512);var g=ctx(o);rim(g,0,0,512,512,14,bronze);g.dispose();emit(29,"painting/wasteland",o);
 }
 static void letters()throws Exception{
 String missing=Files.readString(Path.of("letters6.txt"));int count=0;
 var fonts=new ArrayList<Font>();for(String s:new String[]{"Segoe UI Historic","Segoe UI Symbol","Gadugi","Ebrima","Segoe UI Emoji","Calibri","Cambria"})fonts.add(new Font(s,0,120));
 fonts.addAll(Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts()));
 for(String s:new String[]{"accented","nonlatin_european"}){
 var o=old("font/"+s);var g=ctx(o);int w=o.getWidth()/16,h=s.equals("accented")?96:64;
 int j=-1;for(String line:Files.readAllLines(Path.of("cells_"+s+".txt"))){j++;
 int i=-1;for(int u:line.codePoints().toArray()){
 i++;if(u==0||missing.indexOf(u)<0)continue;
 int code=u==173?45:u;Shape glyph=null;
 for(Font f:fonts)if(f.canDisplay(code)){
 var v=f.deriveFont(128f).createGlyphVector(g.getFontRenderContext(),new String(Character.toChars(code)));var path=v.getOutline();
 if(!path.getBounds2D().isEmpty()){glyph=path;break;}}
 if(glyph==null)throw new IOException("Missing glyph "+Integer.toHexString(u));
 var b=glyph.getBounds2D();double a=min((w-6)/b.getWidth(),(h*.79)/b.getHeight());var d=(Graphics2D)g.create();d.translate(i*w+3,j*h+h*.91);d.scale(a,a);d.translate(-b.getX(),-b.getMaxY());fill(d,glyph,Color.white);d.dispose();count++;
 }}g.dispose();emit(20,"font/"+s,o);}
 System.out.println("Glyphs "+count);
 }
 public static void main(String[] args)throws Exception{init(args);trims();heraldry();maps();records();letters();finish("insignia");}
}
