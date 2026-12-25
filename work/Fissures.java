import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
/** Progressive, nested fracture paths. For 26.3 crumbling, neutral RGB is 0.5. */
class Fissures extends Urgent{
 static String[] styles={"Felsbruch","Runensiegel","Glutadern","Eissplitter","Meißelschlag"};
 static double[] point(double x,double y,double r,double theta){return new double[]{x+r*cos(theta),y+r*sin(theta)};}
 record Crack(double[] p,double[] q,double from,double to,double width,int type){}
 static final ArrayList<Crack> lines=new ArrayList<>();
 static Random random;
 static double rn(){return random.nextDouble()*2-1;}
 static void vein(double[] p,double[] q,double start,double end,double w,int type,int depth,double jitter){
  if(depth==0){lines.add(new Crack(p,q,start,end,w,type));return;}
  double a=rn()*jitter;
  double[] mid={(p[0]+q[0])*.5+(q[1]-p[1])*a,(p[1]+q[1])*.5-(q[0]-p[0])*a};
  vein(p,mid,start,(start+end)/2,w*(1+.11*rn()),type,depth-1,jitter*.9);
  vein(mid,q,(start+end)/2,end,w*(1+.11*rn()),type,depth-1,jitter*.9);
 }
 static void tree(double x,double y,double theta,double len,double start,double end,double w,int type){
  double[] p={x,y};int steps=6;
  for(int j=0;j<steps;j++){
   double a=theta+rn()*(type==3?.2:.48);
   double[] q=point(p[0],p[1],len*(1+.18*rn())/steps,a);
   double t=start+(end-start)*j/steps,u=start+(end-start)*(j+1)/steps;
   vein(p,q,t,u,w*(1-.07*j),type,2,type==3?.051:.20);
   if(j>0&&j<5){
     double b=a+(j%2==0?1:-1)*(.78+.46*rn()),l=len*(.26+rn()*.13);
     double[] b1=point(q[0],q[1],l,b);
     vein(q,b1,u,min(1,u+.17),w*.47,type,3,type==3?.01:.23);
     if(j%2==0)vein(b1,point(b1[0],b1[1],l*.65,b-.72),min(.96,u+.17),min(1,u+.36),w*.31,type,2,.13);
   }
   p=q;
  }
 }
 static void path(double t,double u,double w,int type,double[]... pts){
  for(int i=1;i<pts.length;i++)vein(pts[i-1],pts[i],t+(u-t)*(i-1)/(pts.length-1),t+(u-t)*i/(pts.length-1),w,type,0,0);
 }
 static double[] ray(double r,double theta){return point(256,256,r,theta);}
 static void generate(int style){
  lines.clear();random=new Random(471+style);
  double[] center={256,256};
  for(int i=0;i<8;i++){
   double a=i*pi/4;
   if(style==0){
    double t=i%3*.065+(i>=5?.126:0);
    tree(251,251,a+.19*rn(),320+rn()*58,t,.825+.15*rn(),9.2+rn()*2,0);
   }else if(style==1){
    double q=a+.3927;
    path(0,.39,9,1,center,ray(i%2==0?116:69,a));
    path(.1,.47,7,1,ray(69,a),ray(91,q),ray(69,a+pi/4));
    path(.26,.64,9,1,ray(128,a),ray(139,q),ray(128,a+pi/4));
    path(.49,.85,7,1,ray(151,a-.18),ray(191,a),ray(151,a+.18));
    path(.62,.87,6,1,ray(183,q),ray(225,q),ray(211,q+.109));
    if(i%2==0)path(.52,.84,6,1,ray(165,a),ray(207,a));
    tree(256+133*cos(a),256+133*sin(a),a+.13*rn(),200,.56,.98,6,0);
   }else if(style==2){
    tree(265,246,a-.19+rn()*.14,335,.074*(i%4),.84+rn()*.11,15+rn()*4,2);
    vein(ray(185,a),ray(185,a+pi/4),.54,.99,5,2,4,.27);
   }else if(style==3){
    tree(256,256,a+.19,360,.027*(i%4),.99,7,3);
    path(.03,.52,6,3,center,ray(96,a-.13),ray(154,a+.19));
    path(.33,.86,6,3,ray(146,a+.19),ray(135,a+.61),ray(212,a+.96));
    path(.5,1,4,3,ray(135,a+.61),ray(321,a+.68));
   }else{
    for(int j=0;j<3;j++){
     double r=52+j*84,st=.007+.281*j;
     path(st,st+.25,10,4,ray(r,a),ray(r,a+pi/4));
     path(st,st+.26,12,4,ray(9+j*84,a),ray(r*.82,a),ray(r,a+.13));
     if(j>0)path(st+.062,st+.31,7,4,ray(r,a-.185),ray(r+39,a),ray(r,a+.185));
    }
    vein(ray(220,a),ray(360,a+.11),.78,1,10,4,3,.18);
   }
  }
 }
 static int[][] palette={
 {0x585562,0xcac1ae,0x443c3a,0x241e24},
 {0x45535d,0xcde3e6,0x222234,0x68d4ce},
 {0x592626,0xf47435,0x2a1817,0xf89336},
 {0x4c5a78,0xcbe5fb,0x263552,0x81b8df},
 {0x654646,0xe5cc84,0x30202a,0x613d2c}};
 static BufferedImage draw(int n,int stage){
   var im=img(n,n);var d=ctx(im);box(d,0,0,n,n,0x808080);
   double scale=n/512.,s=(stage+1)/10.;
   for(int layer=0;layer<4;layer++)for(var c:lines){
    if(c.from>=s)continue;
    int type=c.type;double t=sat((s-c.from)/max(.001,c.to-c.from));
    double thickness=max(.96,scale*c.width*(.54+.53*s)*(.91+.15*t));
    double ofs=layer==1?.36*thickness:0;
    double width=thickness*new double[]{1.85,1.31,1.,type==0?.45:.49}[layer];
    int co=palette[type][layer];
    d.setColor(col(co));d.setStroke(new BasicStroke((float)width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
    d.draw(new Line2D.Double(c.p[0]*scale+ofs,c.p[1]*scale+ofs,c.p[0]*scale+ofs+(c.q[0]-c.p[0])*t*scale,c.p[1]*scale+ofs+(c.q[1]-c.p[1])*t*scale));
   }
   d.dispose();
   for(int y=0;y<n;y++)for(int x=0;x<n;x++){
     int p=im.getRGB(x,y);
     if(abs(red(p)-128)+abs(g(p)-128)+abs(b(p)-128)<5)im.setRGB(x,y,0x00808080);
   }return im;
 }
 static BufferedImage proof(BufferedImage bg,BufferedImage mask){
   var o=tile();
   for(int y=0;y<512;y++)for(int x=0;x<512;x++){
    int p=bg.getRGB(x,y),q=mask.getRGB(x,y);
    o.setRGB(x,y,a(q)==0?p:rgb(red(p)*red(q)/127.5,g(p)*g(q)/127.5,b(p)*b(q)/127.5));
   }return o;
 }
 static void label(Graphics2D g,String name,int x,int y,int size,int co){
   g.setFont(new Font("Georgia",Font.BOLD,size));g.setColor(col(co));g.drawString(name,x,y);
 }
 public static void main(String[] args)throws Exception{
   init(args);
   var board=img(1200,1090);var g=ctx(board);
   box(g,0,0,1200,1090,grad(0,1090,0x211920,0x10161e));
   label(g,"World of Minecraft:",20,28,16,0xf5d79a);label(g,"Battle of Steve",20,50,16,0xf5d79a);label(g,"Abbaurisse",20,73,15,0xd1b795);
   int[] stages={1,4,9,7,9};
   var stone=old("block/stone");
   BufferedImage[] samples={stone,stone,stone,old("block/oak_planks"),old("block/deepslate")};
   for(int i=0;i<5;i++){
     label(g,new String[]{"Stein","Stein","Stein","Eichenholz","Tiefenschiefer"}[i],223+195*i,44,19,0xe6d4be);
     label(g,"Stufe "+(stages[i]+1),223+195*i,70,15,0xc0ad99);
   }
   for(int v=0;v<5;v++){
    generate(v);
    int py=90+198*v;label(g,"0"+(v+1),24,py+77,22,0xc6985c);label(g,styles[v],24,py+110,22,0xffe6bc);
    for(int n:new int[]{512,256,128,64})for(int step=0;step<10;step++){
      var mask=draw(n,step);
      write(dest+"/cracks/"+(v+1)+"/"+n+"/destroy_stage_"+step,mask);
      if(n==512)for(int j=0;j<5;j++)if(stages[j]==step){
        int x=220+195*j;
        g.drawImage(resize(proof(samples[j],mask),186,186),x,py,null);
        rim(g,x-2,py-2,190,190,2,0xc6985c);
      }
    }
   }
   g.dispose();write("../outputs/World of Minecraft - Battle of Steve - Abbaurisse",board);
   // The selected seal uses equal RGB channels even on the fracture branches.
   palette[0]=new int[]{0x575757,0xbfbfbf,0x414141,0x232323};
   palette[1]=new int[]{0x515151,0xe5e5e5,0x222222,0xb2b2b2};
   generate(1);
   var stagesView=img(1230,832);g=ctx(stagesView);box(g,0,0,1230,832,0x181a21);
   label(g,"World of Minecraft: Battle of Steve     /     Runensiegel",22,39,23,0xe7d2ab);
   for(int n:new int[]{512,256,128,64})for(int step=0;step<10;step++){
     var mask=draw(n,step);
     write(dest+"/"+n+"/"+prefix+"block/destroy_stage_"+step,mask);
     if(n==512){
       int x=22+239*(step%5),y=58+258*(step/5);
       g.drawImage(resize(proof(stone,mask),229,229),x,y,null);
       label(g,"Stufe "+(step+1),x,y+248,15,0xc0ad99);
       if(step%2==1)g.drawImage(resize(proof(step<5?samples[3]:samples[4],mask),229,229),22+239*(step/2),584,null);
     }
   }
   g.dispose();write("../outputs/World of Minecraft - Battle of Steve - Runensiegel",stagesView);
 }
}
