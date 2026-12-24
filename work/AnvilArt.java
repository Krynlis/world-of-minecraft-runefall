import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
/** Colour tiles for the forged anvil and wear split across the three striking plates. */
class AnvilArt extends Urgent {
 static int[] colours={0x36333b,0x514f57,0x24212c,0x676978,0x96704b,0xb98c51,0x604637,0xe3b572,
   0x7d818b,0x41444f,0x797674,0x342c2e,0x274251,0x4ab7b0,0x7b3534,0xc45c35};
 static int alloy(int k,double x,double y){
  double edge=min(min(x,1-x),min(y,1-y));
  double grit=1.6*sin(281*x-96*y)+1.2*sin(220*y+51*x)+sin(170*x+314*y)+1.62*sin(x*41+y*29)+1.66*sin(x*39-y*41);
  double v=4*sin(8*x-6*y)+5*cos(17*x+12*y)+grit+13*(.5-y)+10*roll(x-.42*y,.15,.166);
  v+=roll(y,.074,.042)*15+roll(x,.056,.043)*9-24*roll(y,.948,.082)-13*roll(x,.957,.061);
  if(k>=4&&k<=7||k==13)v+=25*roll(x+.52*y,.725,.176)-18*roll(x-.12*y,.72,.126);
  if(k==2||k==11)v*=.49;
  if(k==13||k==15)v+=42*(1-2*hypot(x-.36,y-.31));
  if(edge<.021)v-=7;
  return delta(colours[k],v);
 }
 static BufferedImage cast(){
  var img=tile();
  for(int j=0;j<512;j++)for(int i=0;i<512;i++){
   double x=sat((i%128-8)/111.),y=sat((j%128-8)/111.);
   img.setRGB(i,j,alloy(i/128+j/128*4,x,y));
  }
  return img;
 }
 static void split(Graphics2D g,int width,int...xy){
   Path2D q=new Path2D.Double();q.moveTo(xy[0],xy[1]);
   for(int i=2;i<xy.length;i+=2)q.lineTo(xy[i],xy[i+1]);
   g.translate(5,5);stroke(g,q,0xb9a893,width+3);g.translate(-5,-5);
   stroke(g,q,0x312c36,width+6);stroke(g,q,0x171621,width);
 }
 static BufferedImage face(int stage){
   var im=tile();
   for(int j=0;j<512;j++)for(int i=0;i<512;i++){
    double x=i/511.,y=j/511.;
    double v=12*roll(x,.5,.323)*roll(y,.437,.461)+3*sin(y*134+.4*cos(x*14))+1.2*sin(541*y);
    im.setRGB(i,j,delta(alloy(3,x,y),v));
   }
   var g=ctx(im);
   Random rng=new Random(409);
   for(int i=0;i<60+stage*19;i++){
    int x=13+rng.nextInt(481),y=13+rng.nextInt(481),len=4+rng.nextInt(43),dy=rng.nextInt(25)-10;
    g.setColor(rgba(0xc9cbc5,74));g.drawLine(x,y+1,x+len,y+dy+1);
    g.setColor(rgba(0x231e21,89));g.drawLine(x,y,x+len,y+dy);
   }
   // The hardy hole and the smaller round pritchel hole sit at the heel.
   box(g,59,46,74,57,0xada99d);box(g,56,41,74,57,0x302a31);box(g,68,54,60,42,0x171720);
   circle(g,402,76,23,0xb2aba4);circle(g,399,73,23,0x262534);circle(g,401,77,18,0x181721);
   if(stage>=1){
    split(g,8,521,302,444,311,403,284,387,301,325,286,278,313);
    split(g,4,409,286,423,257,392,218);
    poly(g,0x3e3740,512,263,470,293,432,305,512,346);
   }
   if(stage>=2){
    split(g,11,-4,128,104,143,131,171,185,159,230,212,210,239,283,317,239,359,236,415,156,474);
    split(g,5,210,239,151,257,138,293,59,316,-4,291);
    split(g,5,239,359,304,371,355,434,342,488);
    split(g,4,188,162,183,124,218,101);
    poly(g,0x37323c,0,85,80,138,0,184);
   }
   g.dispose();return im;
 }
 public static void main(String[] args)throws Exception{
    String[] names={"anvil_top","chipped_anvil_top","damaged_anvil_top","runefall/forge_cast"};
    for(int i=0;i<4;i++){
     var img=i==3?cast():face(i);
     for(int size:new int[]{512,256,128,64})write("rev9/"+size+"/"+prefix+"block/"+names[i],size==512?img:resize(img,size,size));
    }
 }
}
