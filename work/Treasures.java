import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Treasures extends Layers{
 static BufferedImage sprite(BufferedImage o,int n,int id){
 int x=id%n*o.getWidth()/n,u=(id%n+1)*o.getWidth()/n,y=id/n*o.getHeight()/n,v=(id/n+1)*o.getHeight()/n;
 if(n==2){if(id<2)v=o.getHeight()*456/1000;else y=o.getHeight()*456/1000;}
 int l=u,t=v,b=0,r=0;
 for(int i=y;i<v;i++)for(int j=x;j<u;j++)if(a(o.getRGB(j,i))>110){l=min(l,j);t=min(t,i);b=max(b,i);r=max(r,j);}
 int w=r-l+1,h=b-t+1;double s=470./max(w,h);
 var out=tile();var g=ctx(out);int W=(int)round(w*s),H=(int)round(h*s);
 g.drawImage(cut(o,l,t,w,h),(512-W)/2,(512-H)/2,W,H,null);g.dispose();cutouts(out);return out;
 }
 static void items6()throws Exception{
 var loot=load("loot6");var art=load("relic6");
 String[] k="powder_snow_bucket tadpole_bucket mangrove_propagule pitcher_pod chorus_fruit popped_chorus_fruit".split(" ");
 for(int j=0;j<6;j++)emit(new int[]{10,11,8,12,12,12}[j],I+k[j],sprite(loot,3,j));
 emit(33,I+"cake",sprite(art,2,0));emit(35,I+"end_crystal",sprite(art,2,1));emit(6,I+"brewing_stand",sprite(art,2,3));
 int[] dyes={0xc16637,0xa0adbf,0xe3ab39,0x3cd8d7,0x493950};
 for(int j=0;j<3;j++){
 var fig=sprite(loot,3,j+6);String suffix=new String[]{"horse_armor","nautilus_armor","wolf_armor"}[j];
 if(j<2)for(int z=0;z<5;z++){
 int color=dyes[z];String name="copper iron golden diamond netherite".split(" ")[z];
 emit(18,I+name+"_"+suffix,fn(fig,(x,y,p)->{
 if(a(p)==0||red(p)>b(p)+16)return p;
 double q=l(p);return mix(light(opaque(color),.24+q*.0072),0xfff8ec,sat((q-136)/111));}));}
 if(j==1)continue;
 String key=I+(j==0?"leather_":"")+suffix;
 emit(18,key,fn(fig,(x,y,p)->a(p)==0?0:delta(0x555555,1.14*l(p))));
 emit(18,key+"_overlay",fn(fig,(x,y,p)->red(p)>b(p)+12?p:0));
 }
 }
 static void star(Graphics2D g,int x,int y,int r,int n,int co){
 var p=new Path2D.Double();for(int j=0;j<2*n;j++){double a=pi*j/n,d=j%2==0?r:r*.35;if(j==0)p.moveTo(x,y-r);else p.lineTo(x+d*sin(a),y-d*cos(a));}p.closePath();fill(g,p,col(co));
 }
 static void rune(Graphics2D g,int x,int y,int r,int co,int n){
 Graphics2D d=(Graphics2D)g.create();d.translate(x,y);d.scale(r/100.,r/100.);
 hoop(d,0,0,93,4,co);hoop(d,0,0,79,2,co);star(d,0,0,82,n,co);circle(d,0,0,23,0xffedb5);
 for(int i=0;i<8;i++){circle(d,0,-94,6,co);d.rotate(pi/4);}d.dispose();
 }
 static void page(Graphics2D d,int x,int y,int id){
 Graphics2D g=(Graphics2D)d.create();g.translate(x,y);g.clipRect(0,0,80,128);
 box(g,0,0,80,128,new GradientPaint(0,0,col(0xd0a76e),44,0,col(0xffedbd),true));
 for(int i=0;i<900;i++)box(g,rnd(80),rnd(128),2,2,rgba(0x874624,12));
 int c=id%2==0?0x8c362a:0x17606a;
 stroke(g,new Rectangle2D.Double(4,4,72,120),0xa97a49,1);
 for(int i=0;i<16;i++){
 int v=12+i*7;if(id%2==0?v<69:v>57)continue;
 for(int j=10;j<67;){int u=min(70,j+3+rnd(16));line(g,j,v,u,v,2,i%5==1?c:0x704128);j=u+4;}}
 int cy=id%2==0?36:89;
 rune(g,40,cy,26,c,4+id%3);
 circle(g,40,cy,5,0x3ddcc9);circle(g,39,cy-1,2,0xffffff);g.dispose();
 }
 static void book()throws Exception{
 var o=img(1024,512);var g=ctx(o);
 for(int x:new int[]{0,96,256,352}){
 box(g,x,0,96,160,grad(0,160,0x4b1628,0x9f2932,0x571421));
 rim(g,x,0,96,160,5,brass);stroke(g,new Rectangle2D.Double(x+11,12,74,136),brass,2);
 for(int i:new int[]{12,84})for(int y:new int[]{12,148})stud(g,x+i,y,7);rune(g,x+48,80,32,brass,4);facet(g,x+37,62,22,36,0x27b4aa);
 }
 for(int x:new int[]{192,224}){rail(g,x,0,32,160,0x78262a);for(int y:new int[]{8,36,112,140})rail(g,x,y,32,10,brass);}
 for(int x:new int[]{0,192}){
 box(g,x,160,192,144,0xcc9c64);
 for(int j=0;j<5;j++){box(g,x,160+3*j,192,2,0xf5dfaa);for(int u:new int[]{0,96})box(g,x+u+3*j,176,2,128,0xf5dfaa);}
 }
 int id=0;for(int x:new int[]{16,112,208,304,384,464})page(g,x,x>=384?160:176,id++);
 g.dispose();emit(34,E+"enchantment/enchanting_table_book",o);
 }
 static BufferedImage crystal(boolean glass){
 var o=img(256,256);var g=ctx(o);
 if(!glass){
 for(int i=0;i<4;i++){poly(g,0x471083,0,0,256,0,128,128);poly(g,0x9429d1,0,0,127,23,128,128);poly(g,0xe780ff,256,0,127,23,128,128);
 poly(g,0x8f36df,128,128,86,57,127,23);poly(g,0xf29dff,128,128,127,23,170,59);
 line(g,0,0,128,128,3,0xffc7fe);g.rotate(pi/2,128,128);}
 halo(g,128,128,119,0xf680ff,230);halo(g,128,128,78,0xffe6ff,252);star(g,128,128,109,4,0xffedff);star(g,128,128,47,8,0xffffff);
 }else for(int i=0;i<4;i++){
 box(g,0,0,256,12,grad(0,12,0x230f36,0x9463c9,0x512674,0x1d0d39));box(g,0,1,256,2,0xd7b8f5);
 poly(g,ink,0,0,87,0,42,18,0,87);poly(g,brass,0,0,76,0,34,13,0,76);
 poly(g,gleam,0,1,66,2,18,7,0,48);poly(g,bronze,0,0,36,0,0,35);
 poly(g,ink,100,5,128,1,156,5,128,30);poly(g,brass,105,6,128,2,151,6,128,26);facet(g,118,4,20,16,0x26dcea);
 facet(g,6,6,24,24,0x42c7e7);g.rotate(pi/2,128,128);}
 g.dispose();return o;
 }

 static void jewels()throws Exception{
 var o=img(1024,512);var g=ctx(o);var frame=crystal(true);var gem=crystal(false);
 for(var q:parts("end_crystal")){
 var r=rect(o,q);if(q.name().equals("/base")){rail(g,r.x,r.y,r.width,r.height,0x332640);continue;}
 g.drawImage(q.name().endsWith("cube")?gem:frame,r.x,r.y,r.width,r.height,null);}
 g.dispose();cutouts(o);emit(35,E+"end_crystal/end_crystal",o);
 }
 static void bells()throws Exception{
 var a=fn(tile(),(x,y,p)->delta(0xb27b34,32*cos((x-177)*pi/197)+25*roll(x,141,40)+7*cos(y*.027)+1.4*sin(y*.18+x*.12)));
 var g=ctx(a);for(int y:new int[]{0,402,478})rail(g,0,y,512,34,brass);
 for(int i=0;i<5;i++){int x=4+i*126;poly(g,0x7b451e,x-63,71,x,134,x+63,71,x,104);poly(g,gleam,x-56,66,x,120,x+56,66,x,90);}
 hoop(g,256,256,104,16,0x724321);hoop(g,256,253,103,7,gleam);
 rune(g,256,257,91,0x75401b,4);facet(g,225,209,62,96,0x2a8793);g.dispose();
 emit(36,B+"bell_side",a);
 var o=tile();g=ctx(o);
 for(var p:parts("bell")){
 var r=rect(o,p);boolean base=p.name().endsWith("base");
 if(p.side().equals("top")||p.side().equals("base")){
 var b=fn(tile(),(x,y,v)->delta(0xbd8736,22*cos(hypot(x-256,y-256)*.042)+16*sin(x/114.)));
 var d=ctx(b);rim(d,0,0,512,512,20,brass);
 if(p.side().equals("base")){circle(d,256,256,206,0x38212a);hoop(d,256,256,190,13,0x835122);stud(d,256,256,79);}
 else{hoop(d,256,256,180,25,0x815021);hoop(d,256,250,180,9,gleam);if(!base)rail(d,155,122,202,268,bronze);}
 d.dispose();g.drawImage(b,r.x,r.y,r.width,r.height,null);if(base)emit(36,B+"bell_"+(p.side().equals("top")?"top":"bottom"),b);
 }else if(base){rail(g,r.x,r.y,r.width,r.height,brass);for(int j=0;j<4;j++)stud(g,r.x+16+j*32,r.y+16,4);}
 else g.drawImage(a,r.x,r.y,r.width,r.height,null);
 }g.dispose();emit(36,E+"bell/bell_body",o);
 }
 public static void main(String[] args)throws Exception{init(args);setup();items6();book();jewels();bells();finish("treasures");}
}
