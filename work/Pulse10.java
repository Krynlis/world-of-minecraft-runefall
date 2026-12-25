import java.awt.*;
import java.awt.image.*;
import java.awt.geom.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
/** World of Minecraft: Battle of Steve signal plates. All paths use block coordinates, +v towards the input. */
class Pulse10 extends Base {
 static final int ink=0x251d21,iron=0x48515d,brass=0xb17b43,glint=0xf2c681,coal=0x30333e,
 maroon=0x69232a,ruby=0xec3926;
 static String dir="rev10/pulse/";
 static BufferedImage sheet;
 static Graphics2D g;
 static LinkedHashMap<String,BufferedImage> art=new LinkedHashMap<>();
 static int shade(int c,double v){return rgb(red(c)+v,g(c)+v,b(c)+v);}
 static double spot(double v,double m,double s){double f=(v-m)/s;return exp(-f*f);}
 static void start(int tone){
  sheet=img(512,512);g=ctx(sheet);g.scale(32,32);
  if(tone!=0)for(int y=0;y<512;y++)for(int x=0;x<512;x++){
   double a=(x+.42*y)/512,t=8*sin(9*a+2*cos(y*.026))+3*sin(38*a+.8*cos(y*.063))+1.57*cos(x*1.67-y*.78)+1.4*cos(y*1.17);
   sheet.setRGB(x,y,shade(tone,.51*t+8-14*y/512.));
  }
 }
 static void end(String key){g.dispose();art.put(key,sheet);}
 static Shape rect(double x,double y,double w,double h,double r){return new RoundRectangle2D.Double(x,y,w,h,r,r);}
 static Shape oval(double x,double y,double r){return new Ellipse2D.Double(x-r,y-r,r*2,r*2);}
 static Shape path(double... a){
  var p=new Path2D.Double();p.moveTo(a[0],a[1]);for(int i=2;i<a.length;i+=2)p.lineTo(a[i],a[i+1]);return p;
 }
 static void fill(Shape p,int c){g.setColor(col(c));g.fill(p);}
 static void pen(Shape p,double w,int c){
  g.setColor(col(c));g.setStroke(new BasicStroke((float)w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(p);
 }
 static void bevel(Shape p,double w,int c){
  g.translate(0,.085);pen(p,w+.18,ink);g.translate(0,-.085);
  pen(p,w,c);g.translate(0,-w*.22);pen(p,w*.24,shade(c,58));g.translate(0,w*.22);
 }
 static void bolt(double x,double y,double r){
  fill(oval(x,y,r),ink);fill(oval(x,y-.04,r*.76),brass);
  fill(oval(x-.065,y-.09,r*.42),glint);
 }
 static void rail(Shape p,boolean on){
  pen(p,.99,ink);pen(p,.79,brass);pen(p,.55,on?ruby:maroon);
  if(on)pen(p,.195,0xffb05a);
 }
 static void socket(double x,double y,boolean on){
  fill(oval(x,y,1.52),ink);fill(oval(x,y,1.32),brass);fill(oval(x,y,1.13),iron);
  pen(oval(x,y,.99),.2,on?ruby:maroon);
 }
 static void edge(){
  pen(rect(.12,.12,15.76,15.76,.17),.54,ink);
  bevel(rect(.502,.502,14.996,14.996,.28),.24,brass);
  for(double x:new double[]{1.31,14.69})for(double y:new double[]{1.31,14.69})bolt(x,y,.342);
 }
 static void board(boolean cmp,boolean power,boolean subtract){
  start(cmp?0xb7afa2:0xb0b1b2);edge();
  rail(path(8,0,8,7.88),power);
  if(cmp){
   for(int s:new int[]{-1,1}){
    rail(path(8,7.9,8+3*s,10.5,8+3*s,12.42,8+s*1.02,14.48,8,14.48),power);
    rail(path(8+s*8,8,8+s*5.96,8,8+s*4.12,9.82,8+s*3,9.82),false);
    double x=8+s*4.65;
    fill(rect(x-1.784,3.012,3.568,3.046,.66),coal);
    bevel(rect(x-1.78,3.012,3.56,3.046,.66),.182,brass);
    for(double y:subtract?new double[]{4.54}:new double[]{4.06,5.02})
     pen(path(x-1.05,y,x+1.05,y),.427,subtract?0xff9061:0xffe6ae);
    socket(8+3*s,12,power);
   }
   rail(path(8,14.48,8,16),power);
   socket(8,3,subtract);
  }else{
   rail(path(8,5.3,8,16),power);
   for(int s:new int[]{-1,1}){
    bevel(path(8+s*2.52,6.42,8+s*2.52,13.67),.293,iron);
    for(int j=0;j<4;j++){
     double y=7+2*j;
     pen(path(8+s*1.86,y,8+s*3.4,y),.428,coal);
     pen(path(8+s*2.22,y,8+s*3.28,y),.173,glint);
     double x=8+s*4.638;
     for(int q=0;q<=j;q++)pen(path(x+s*q*.51,y+.292,x+s*q*.51,y-.292),.242,ink);
    }
    bevel(path(8+s*5.76,5.06,8+s*3.97,3.24,8+s*2.24,5.06),.381,brass);
   }
   socket(8,3,power);
  }
  var tip=path(6.346,6.808,8,5.272,9.654,6.808,8,6.363,6.346,6.808);
  pen(tip,.278,ink);fill(tip,power?0xff993d:0x9a4842);
  end((subtract?"runefall/pulse/compare_minus":cmp?"comparator":"repeater")+(power?"_on":""));
 }
 static void material(){
  // Guttered 4x4 atlas. Facet shading, engraving and ferrules are surface features.
  start(0);
  int[] colors={iron,brass,0x864221,0x472426,0x70182b,0xdf3022,0x454451,0x986237,0xb4a897,0x747e88,0x6d4332,0x373642,0x473135,0x614741,0x58525a,0x6d503b};
  for(int y=0;y<512;y++)for(int x=0;x<512;x++){
   int id=x/128+4*(y/128);
   double u=sat(((x%128)-5.5)/116),v=sat(((y%128)-5.5)/116),du=min(u,1-u),dv=min(v,1-v),r=min(du,dv);
   double edge=23*spot(r,.061,.031)-36*spot(r,0,.03);
   double light=20-36*v+17*spot(u,.19,.146)-19*spot(u,.94,.13)+2.4*sin(u*37+v*19)+3*cos(18*u-9*v)+edge;
   int c=colors[id];
   if(id==1||id==9)light+=43*spot(u+.28*v,.38,.177)-17*spot(u+.17*v,.84,.13);
   if(id==2||id==3||id==10)light+=6*sin(42*u+cos(v*9))+3*sin(82*u+v*10);
   if(id==3){
    light+=9*sin(37*v+4*u)-12*spot((v*6+.51*u)%1,.74,.12);
    if(dv<.107)c=brass;
   }
   if(id==4||id==5){
    boolean lit=id==5;
    c=lit?0xea3320:0x792434;
    double facet=abs(u-.5)+abs(v-.5);
    light=light*.46+((u>v?1:-1)*10+(u+v>1?-24:28))*(lit?1:.62);
    if(facet>.55)light-=lit?43:27;
    if(facet<.365)light+=lit?30:6;
    if(lit)c=mix(alpha(c,255),0xffc15b,.91*spot(facet,.062,.211));
    light+=78*spot(u,.249,.036)*spot(v,.227,.162);
   }
   if(id==6||id==8){
    if(dv<.13)c=ink;else if(dv<.24)c=id==6?brass:0x777071;
    if(du<.085&&dv>.09)c=iron;
    light=light*.5+edge*.5;
   }
   if(id==7){
    double p=abs(u-.5)+.48*abs(v-.5);
    c=p<.095?0xffb054:p<.16?0x9c2026:p<.221?brass:0x372c34;
    if(du<.077)c=brass;
   }
   if(id==11){
    if(dv<.155)c=brass;
    else if(du<.197)c=0x514246;
    else if(abs(u-.5)<.065)c=0x161415;
   }
   if(id==12||id==13){
    double a=abs(u-.5)+abs(v-.5);
    c=a<.26?(id==13?ruby:maroon):a<.32?brass:iron;
   }
   if(id==14){
    c=dv<.105?brass:coal;
    if(du<.101||du>.143&&du<.163)c=brass;
   }
   sheet.setRGB(x,y,shade(c,light));
  }
  // The crossbar on a locked repeater carries a brass padlock.
  g.translate(8,12);g.scale(.25,.25);
  pen(oval(8,6,2.1),1.26,glint);fill(rect(5.3,6.36,5.4,6.25,.618),brass);
  pen(rect(5.3,6.36,5.4,6.25,.618),.43,glint);fill(oval(8,8.78,.818),ink);pen(path(8,8.8,8,10.91),.73,ink);
  end("runefall/pulse/metal");
 }
 static void wire(){
  // Both dust halves use the north-south UV orientation, even on the east-west model.
  for(int j=0;j<2;j++){
   start(0);
   for(int x=0;x<512;x++)for(int y=0;y<512;y++){
    double u=abs(x-255.5)/32.,v=y/512.;
    double t=u/(1+.066*sin(6*pi*v)*sin(2*pi*v)*(j>0?1:-1));
    if(t>1.17)continue;
    int a=(int)(t>1?84:t>.743?158:t>.599?238:t>.32?190:251);
    sheet.setRGB(x,y,rgb(a,a,a));
   }
   end("redstone_dust_line"+j);
  }
  start(0);
  for(double r:new double[]{3.13,2.67,1.94,1.25}){
   var d=path(8,8-r,8+r,8,8,8+r,8-r,8);
   fill(d,r>3?0x515151:r>2?0xdddddd:r>1.5?0x969696:0xffffff);
  }
  end("redstone_dust_dot");
  // No white untinted highlights. Signal strength remains legible even at level one.
  start(0);end("redstone_dust_overlay");
 }
 static void panel(){
  for(boolean on:new boolean[]{false,true}){
   start(iron);edge();
   for(int x=0;x<2;x++)for(int y=0;y<2;y++){
    double xx=1.98+6.32*x,yy=1.98+6.32*y;
    var pane=rect(xx,yy,5.72,5.72,.67);
    g.setPaint(new GradientPaint((float)xx,(float)yy,col(on?0xfff4a0:0x986045),(float)xx+1,(float)yy+6,col(on?0xd6672b:0x472833)));g.fill(pane);
    bevel(pane,.27,brass);
    pen(path(xx+.45,yy+.42,xx+5.25,yy+5.27),.15,on?0xffcd6e:0x744532);
    pen(path(xx+5.25,yy+.42,xx+.45,yy+5.27),.15,on?0xffcd6e:0x744532);
   }
   var star=path(8,2.12,9.63,6.37,13.88,8,9.63,9.63,8,13.88,6.37,9.63,2.12,8,6.37,6.37,8,2.12);
   fill(star,on?0xffde81:0x8e5732);bevel(star,.28,brass);
   fill(oval(8,8,1.37),on?0xfff5bb:0x512c2c);end("redstone_lamp"+(on?"_on":""));
   start(0x5c514b);edge();
   for(int x=0;x<3;x++)for(int y=0;y<3;y++){
    double u=1.94+4.14*x,v=1.94+4.14*y;
    var sq=rect(u,v,3.85,3.85,.204);
    g.setPaint(new GradientPaint((float)u,(float)v,col(on?0x9bc4e1:0xffedbe),(float)u+1,(float)v+4,col(on?0x414868:0xb47c48)));g.fill(sq);bevel(sq,.142,ink);
    pen(path(u+.58,v+2.35,u+2.3,v+.51),.149,on?0xb4cbd7:0xffeabd);
   }
   fill(oval(8,8,1.81),ink);fill(oval(8,8,1.583),on?0x404276:0xa96528);
   for(int i=0;i<8&&!on;i++)pen(path(8+cos(i*pi/4)*1,8+sin(i*pi/4)*1,8+cos(i*pi/4)*1.32,8+sin(i*pi/4)*1.32),.157,glint);
   fill(oval(8,8,on?1.12:.73),on?0xe0f3ff:0xffdd81);if(on)fill(oval(8.42,7.55,.986),0x404276);
   end("daylight_detector"+(on?"_inverted":"")+"_top");
   start(0x606372);edge();bevel(rect(3.21,3.21,9.58,9.58,1.1),.43,iron);
   fill(oval(8,8,3.49),ink);bevel(oval(8,8,3.26),.391,brass);
   fill(oval(8,8,2.72),on?ruby:maroon);fill(oval(8,8,1.6),on?0xff9b4c:0x4b2031);
   fill(oval(7.31,7,.55),on?0xffedaf:0xc9715e);
   end("observer_back"+(on?"_on":""));
  }
  start(0x69462e);for(int y=0;y<16;y+=2)pen(path(0,y,16,y),.136,ink);
  for(double v:new double[]{10.51,15.48})bevel(path(0,v,16,v),.52,iron);
  for(double u:new double[]{1.56,14.44}){bevel(path(u,10.36,u,15.57),.496,brass);bolt(u,13,.291);}
  end("daylight_detector_side");
  start(0x656877);edge();fill(rect(2.38,4.27,11.24,5.33,1.12),coal);bevel(rect(2.38,4.27,11.24,5.33,1.12),.34,brass);
  for(double x:new double[]{5.12,10.88}){
   fill(oval(x,6.94,1.89),ink);fill(oval(x,6.94,1.55),0x39657b);fill(oval(x,6.94,1.078),0x1a2336);fill(oval(x-.457,6.49,.47),0xa7e3dc);
  }
  for(int i=-2;i<=2;i++)pen(path(8+i*1.08,11.55,8+i*1.08,12.85),.564,coal);
  end("observer_front");
  for(int j=0;j<2;j++){
   start(0x606474);edge();
   if(j==0){g.translate(0,16);g.rotate(-pi/2);}
   bevel(path(8,13.44,8,3.08),1.23,coal);
   var a=path(3.76,7.21,8,2.75,12.24,7.21,8,5.92,3.76,7.21);
   fill(a,0xc58245);bevel(a,.342,brass);pen(path(8,6.37,8,13.05),.47,maroon);
   end("observer_"+(j==0?"side":"top"));
  }
 }
 static BufferedImage mip(BufferedImage a,int n,boolean cut){
  while(a.getWidth()>n){
   int s=a.getWidth()/2;BufferedImage m=img(s,s);
   for(int i=0;i<s;i++)for(int j=0;j<s;j++){
    int r=0,y=0,z=0,c=0;
    for(int k=0;k<4;k++){
     int p=a.getRGB(i*2+k%2,j*2+k/2);if(a(p)<128)continue;
     r+=red(p);y+=g(p);z+=b(p);c++;
    }
    if(c>=2)m.setRGB(i,j,rgb(r/(double)c,y/(double)c,z/(double)c));
   }
   a=m;
  }
  return a;
 }
 static void emit(String key,BufferedImage a)throws Exception{
  for(int n:new int[]{512,256,128,64})write(dir+n+"/"+key,mip(a,n,true));
 }
 public static void main(String[] args)throws Exception{
  ImageIO.setUseCache(false);
  if(args.length>0){
   for(String k:Files.readAllLines(Path.of(dir+"icons.txt"))){
    try(var f=new DataInputStream(new BufferedInputStream(new FileInputStream(dir+k+".rgba")))){
     var im=img(1024,1024);
     for(int i=0;i<1024*1024;i++)im.setRGB(i%1024,i/1024,Integer.rotateRight(f.readInt(),8));
     if(!k.equals("redstone_torch_off"))emit("item/"+k,im);
     if(k.equals("lever")||k.equals("tripwire_hook")||k.startsWith("redstone_torch"))emit("block/"+k,im);
    }
   }
   return;
  }
  for(boolean power:new boolean[]{false,true}){
   board(true,power,false);board(true,power,true);board(false,power,false);
  }
  material();wire();panel();
  for(String k:art.keySet())emit("block/"+k,art.get(k));
  System.out.println("Signal materials "+art.size());
 }
}
