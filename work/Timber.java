import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Timber extends Treasures {
 static void pole(Graphics2D g,int x,int y,int w,int h,boolean vertical,int c){
 var d=(Graphics2D)g.create();d.translate(x,y);if(vertical){d.translate(w,0);d.rotate(pi/2);int t=w;w=h;h=t;}
 box(d,0,0,w,h,grad(0,h,0x623620,light(c,1.1),light(c,1.17),c,light(c,.76),0x583726));
 for(int i=1;i<=5;i++)box(d,0,h*i/6,w,2,rgba(0x623212,40));
 for(int u:new int[]{w/4,3*w/4}){box(d,u,0,12,h,rgba(ink,74));box(d,u+3,0,5,h,rgba(gleam,133));}
 d.dispose();
 }
 static void tie(Graphics2D g,int x,int y){
 for(int i=0;i<3;i++){int v=y+i*16;line(g,x+4,v+5,x+60,v,14,0x522f1e);line(g,x+4,v+4,x+60,v,9,0xc1894e);line(g,x+5,v+1,x+46,v-2,3,gleam);}
 }
 static void scaffold()throws Exception{
 int bamboo=0xc19047;var side=tile();var g=ctx(side);
 for(int y:new int[]{0,64,448})pole(g,64,y,384,64,false,bamboo);
 for(int x:new int[]{0,448}){pole(g,x,0,64,512,true,bamboo);tie(g,x,13);tie(g,x,448);}
 g.dispose();emit(25,B+"scaffolding_side",side);
 for(int j=0;j<2;j++){var o=tile();g=ctx(o);int c=j==0?bamboo:0x96602e;
 for(int y:new int[]{0,448})pole(g,0,y,512,64,false,c);
 for(int x:new int[]{0,448})pole(g,x,0,64,512,true,c);
 for(int y:new int[]{100,243,386})pole(g,64,y,384,26,false,light(c,.87));
 if(j==0)for(int x=79;x<448;x+=74){pole(g,x,42,50,428,true,light(c,1.1));for(int y:new int[]{50,460})stud(g,x+25,y,6);}
 for(int x:new int[]{0,448})for(int y:new int[]{0,448}){
 circle(g,x+32,y+32,30,0x6a4624);circle(g,x+32,y+32,24,0xe5bd73);circle(g,x+32,y+32,13,0x835627);}
 g.dispose();emit(25,B+"scaffolding_"+(j==0?"top":"bottom"),o);}
 }
 static void tools()throws Exception{
 for(var s:"front base sides top".split(" ")){
 var im=wood(512,512,0x84502f,false);var g=ctx(im);
 if(s.equals("top")){rim(g,0,32,512,416,24,brass);box(g,26,56,460,368,grad(56,368,0x59212b,0x8b3134,0x58212b));rune(g,256,236,132,brass,6);rail(g,0,418,512,40,bronze);}
 else if(s.equals("front"))for(int i=0;i<2;i++){int y=i*96,x=i*256;rim(g,x,y,256,416,21,brass);rail(g,x+42,y+32,172,350,0x6a3821);rune(g,x+128,y+144,70,brass,4);facet(g,x+98,y+96,60,96,0x29ada8);}
 else if(s.equals("base")){rim(g,0,0,512,512,25,bronze);for(int y:new int[]{192,448}){rail(g,0,y,512,64,bronze);for(int x:new int[]{38,474})stud(g,x,y+32,13);}}
 else{for(int y:new int[]{0,128}){rail(g,0,y,512,128,0x834724);rail(g,0,y+90,512,24,brass);}rim(g,64,256,416,256,16,bronze);}
 g.dispose();emit(25,B+"lectern_"+s,im);}
 var side=grade(old(B+"stone"),123,13,.4);
 var g=ctx(side);for(int i:new int[]{180,140,109,91})hoop(g,192,192,i,5,0x696b75);
 circle(g,192,192,80,ink);hoop(g,192,192,66,21,brass);facet(g,145,145,94,94,iron);
 for(int i=0;i<6;i++){stud(g,192,38,10);g.rotate(pi/3,192,192);}g.dispose();emit(25,B+"grindstone_side",side);
 var round=fn(grade(old(B+"stone"),147,13,.24),(x,y,p)->delta(p,6*sin(.4*x)+4*sin(.091*x+y*.006)-22*roll(x,0,27)-22*roll(x,256,27)));
 emit(25,B+"grindstone_round",round);
 var pin=wood(512,512,steel,true);g=ctx(pin);rim(g,0,0,192,192,13,iron);hoop(g,96,96,72,18,bronze);stud(g,96,96,47);rail(g,192,0,128,192,steel);g.dispose();emit(25,B+"grindstone_pivot",pin);
 }
 static void signs()throws Exception{
 for(var key:keys("gui/signs/")){
 String k=B+key.substring(10)+"_hanging_sign";var planks=old(k);
 var im=tile();var g=ctx(im);g.drawImage(planks,0,224,512,224,null);
 g.drawImage(planks,0,0,320,208,null);
 rail(g,0,224,512,32,light(mean(planks),.7));rail(g,0,416,512,32,light(mean(planks),.7));
 for(int x:new int[]{12,244,268,500})for(int y:new int[]{269,400})stud(g,x,y,7);
 for(int i=0;i<2;i++){
 var d=(Graphics2D)g.create();d.translate(416,6);d.rotate(i==0?.79:-.79);for(int j=0;j<3;j++)link(d,-22,32*j-9,44,55,iron);d.dispose();}
 for(int i=0;i<3;i++){link(g,352,108+i*31,48,44,iron);link(g,448,118+23*i,48,37,iron);}
 g.dispose();emit(22,k,im);
 var ed=img(240,260);g=ctx(ed);rail(g,109,119,22,141,mean(planks));g.drawImage(planks,0,0,240,120,null);rim(g,0,0,240,120,5,mean(planks));g.dispose();emit(22,key,ed);
 }}

 static void openwork()throws Exception{
 var o=tile();var g=ctx(o);for(int i:new int[]{1,-1,0}){
 int x=256+i*116,y=130+abs(i)*106,b=x-i*53;
 poly(g,0x38264b,b-62,512,x-58,y+93,x,y,x+62,y+90,b+62,512);
 poly(g,0xa173d9,b-53,512,x-51,y+92,x,y+12,x+53,y+90,b+51,512);
 poly(g,0x684196,x,y+12,x+53,y+90,b+51,512,b,512);
 poly(g,0xf5c1ff,x,y+12,x-49,y+94,x,y+129,x+53,y+90);
 line(g,x-47,y+96,b-48,504,6,0xc0adff);line(g,x,y+129,b,504,6,0xd18dff);}
 g.dispose();emit(23,B+"calibrated_sculk_sensor_amethyst",o);
 emit(23,B+"sculk_shrieker_top",fn(old(B+"sculk_shrieker_top"),(x,y,p)->{
 double u=abs(x-256),v=abs(y-256);return u+v<280||min(u,v)<92?0:p;}));
 emit(23,B+"sculk_shrieker_side",fn(old(B+"sculk_shrieker_side"),(x,y,p)->y<256&&abs(x-256)<136-(y-30)*.39?0:p));
 emit(23,B+"straw_bed",fn(old(B+"straw_bed"),(x,y,p)->{
 if(y>=168&&y<200&&(x>=64&&x<192||x>=256&&x<384))return 0;
 if((x<32||x>=320&&x<352)&&(y<64||y>=104&&y<144)||x<64&&y>=200&&y<304)return abs(x%16-8+2*sin(.08*y))>4?0:p;
 if(x>=384&&x<480&&y>=136&&y<328)return abs(x%24-12+6*sin(.09*y+x/24))>4?0:p;
 if(x<128&&y>=360&&y<408)return abs((y-360)%24-12+5*sin(.074*x))>4?0:p;
 return p;}));
 var socket=old(B+"end_portal_frame_top");g=ctx(socket);circle(g,256,256,173,0x19282b);hoop(g,256,256,157,18,0xa9945d);hoop(g,256,256,135,17,0x386661);
 circle(g,256,256,119,0x0d1822);hoop(g,256,256,101,6,0x243b3c);for(int i=0;i<8;i++){stud(g,256,101,8);g.rotate(pi/4,256,256);}g.dispose();emit(24,B+"end_portal_frame_top",socket);
 var pupil=tile();g=ctx(pupil);rail(g,128,0,256,96,0x194743);box(g,128,128,256,256,0x123330);circle(g,256,256,125,0x4ab589);
 for(int j=0;j<90;j++){line(g,256,146,256,205,5,0x59d68a+rnd(22)*65536);g.rotate(pi/45,256,256);}
 halo(g,256,256,112,0xa7fb55,192);fill(g,new Ellipse2D.Double(223,149,66,214),col(0x152132));circle(g,218,190,17,0xeafffb);g.dispose();emit(24,B+"end_portal_frame_eye",pupil);
 }
 static void stations()throws Exception{
 for(int i=0;i<2;i++){
 var o=grade(old(B+"composter_compost"),i==0?81:69,20,.89);var g=ctx(o);Random rand=new Random(71);
 for(int j=0;j<65;j++){int x=33+rand.nextInt(434),y=45+rand.nextInt(400);
 leaf(g,x,y,x+rand.nextInt(100)-50,y+rand.nextInt(90)-45,9+rand.nextInt(16),new int[]{0x697234,0x976331,0xc49958,0x453123}[j%4]);}
 if(i==1)for(int j=0;j<55;j++){int x=rnd(400)+56,y=rnd(400)+56,r=4+rnd(12);poly(g,0x9a8569,x-r,y+6,x+1,y-r,x+r,y+5,x-3,y+r);poly(g,0xe9d5a5,x-r,y,x,y-r,x+r,y,x-5,y+r/2);}
 g.dispose();emit(13,B+(i==0?"composter_compost":"composter_ready"),o);}
 for(var k:keys(B))if(k.startsWith(B+"vault_")||k.startsWith(B+"trial_spawner_")){
 boolean omin=k.endsWith("ominous"),eject=k.contains("eject"),active=eject||k.contains("_on")||k.contains("_active");int c=omin?0x39e6ed:0xff9a27;
 var o=old(k);if(omin)o=fn(o,(x,y,p)->mix(p,delta(0x365364,l(p)-84),.57));var g=ctx(o);
 if(eject){
 rail(g,54,139,404,232,omin?0x497284:bronze);box(g,78,162,356,178,0x231824);
 for(int x:new int[]{106,389}){rail(g,x,155,22,200,brass);for(int y:new int[]{174,323})stud(g,x+11,y,7);}
 halo(g,256,263,140,c,149);facet(g,193,168,126,161,c);rail(g,136,331,240,26,brass);
 }else if(active&&k.contains("top")){circle(g,256,256,104,ink);rune(g,256,256,94,c,5);facet(g,223,209,66,94,c);}
 for(int x:new int[]{52,460})for(int y:new int[]{52,460}){
 circle(g,x,y,23,ink);circle(g,x,y,16,active?c:steel);if(active){halo(g,x,y,50,c,175);circle(g,x-4,y-4,5,gleam);}}
 g.dispose();emit(15,k,o);
 }
 for(String k:new String[]{"crimson_stem","warped_stem"}){
 var stem=old(B+k);int c=k.startsWith("c")?0xf64f74:0x47f5ef;
 movie(27,B+k,8,7,true,f->fn(stem,(x,y,p)->{
 double u=pi*x/256,v=pi*y/256,field=sin(u*6+sin(v*3)+.53*cos(2*u+5*v))+.31*cos(u*9-v*2);
 return mix(p,c,roll(field,0,.135)*(.155+.108*cos(2*v+u+f*pi/4)));}));}
 }
 public static void main(String[] args)throws Exception{init(args);scaffold();tools();signs();openwork();stations();finish("timber");}
}
