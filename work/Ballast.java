import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
/** World of Minecraft: Battle of Steve gravel. Synthesize a periodic material with matching samples at every block boundary.
 *  Coordinates refer to the material field, independent of the selected atlas resolution. */
public class Ballast {
 static final int N=1024,R=61,A=80,B=512,C=N-A;
 static final int[] cuts={-A,A,B,C,N+A};
 static BufferedImage source;
 static int red(int a){return a>>16&255;}
 static int green(int a){return a>>8&255;}
 static int blue(int a){return a&255;}
 static int clamp(double a){return min(255,max(0,(int)round(a)));}
 static int rgb(double r,double g,double b){return clamp(r)<<16|clamp(g)<<8|clamp(b);}
 static double sat(double v){return min(1,max(0,v));}
 static double smooth(double v){v=sat(v);return v*v*(3-2*v);}
 static int mix(int a,int b,double t){
  return rgb(red(a)+(red(b)-red(a))*t,green(a)+(green(b)-green(a))*t,blue(a)+(blue(b)-blue(a))*t);
 }
 static int offset(int a,double d){return rgb(red(a)+d,green(a)+d,blue(a)+d);}
 static int lum(int p){return (red(p)*5+green(p)*9+blue(p)*2)/16;}
 static BufferedImage patch(int v,int i,int j){
  int w=cuts[i+1]-cuts[i]+2*R,h=cuts[j+1]-cuts[j]+2*R;
  if(i==3)i=0;if(j==3)j=0;
  if(i==0||j==0)v=0;
  Random rand=new Random(25173+1009*i+51031*j+2111*v);
  int D=source.getWidth();
  double a=(rand.nextDouble()-.5)*.51;
  double s=(1.61+rand.nextDouble()*.35),c=s*cos(a),r=s*sin(a);
  double dx=w*abs(c)+h*abs(r),dy=h*abs(c)+w*abs(r);
  double x0=dx/2+rand.nextDouble()*(D-dx),y0=dy/2+rand.nextDouble()*(D-dy);
  int sign=rand.nextBoolean()?1:-1;
  double chroma=.66+.24*rand.nextDouble();
  var pic=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
  for(int y=0;y<h;y++)for(int x=0;x<w;x++){
   double X=(x+.5-w/2.)*sign,Y=y+.5-h/2.;
   int u=(int)(x0+c*X-r*Y),t=(int)(y0+r*X+c*Y);
   int pixel=source.getRGB(u,t);
   int L=lum(pixel);
   double k=136+(L-132)*.89;
   double warm=smooth((red(pixel)-green(pixel)-13)/17.);
   double cool=warm*smooth(.28+.56*cos(.018*X+v*1.1+i)+.46*sin(.021*Y+j*2.7));
   double shade=cos(.028*X-.013*Y)*3.2;
   pic.setRGB(x,y,rgb(k+(red(pixel)-L)*chroma-2-cool*26+shade,k+(green(pixel)-L)*chroma+cool*4+shade,k+(blue(pixel)-L)*chroma+3+cool*17+shade));
  }
  return pic;
 }
 static int px(BufferedImage a,int u,int v,boolean swap){return swap?a.getRGB(v,u):a.getRGB(u,v);}
 // Put irregular joins through similarly coloured facets in the overlapping material samples.
 static BufferedImage join(BufferedImage a,BufferedImage b,boolean swap){
  int h=swap?a.getWidth():a.getHeight(),m=swap?a.getHeight():a.getWidth(),n=swap?b.getHeight():b.getWidth(),w=2*R;
  int L=m+n-w;
  var dst=new BufferedImage(swap?h:L,swap?L:h,BufferedImage.TYPE_INT_RGB);
  int[] last=new int[w];int[][] prev=new int[h][w];
  for(int y=0;y<h;y++){
   int[] scores=new int[w];
   for(int x=0;x<w;x++){
    int p=px(a,m-w+x,y,swap),q=px(b,x,y,swap);
    int val=abs(lum(p)-lum(q))*4+abs(red(p)-red(q))+abs(blue(p)-blue(q));
    int best=x;
    for(int u=max(0,x-1);u<=min(w-1,x+1);u++)if(last[u]<last[best])best=u;
    scores[x]=last[best]+val+max(0,6-min(x,w-1-x))*40+max(0,(lum(p)+lum(q)-220)/5);
    prev[y][x]=best;
   }
   last=scores;
  }
  int j=0;
  for(int x=0;x<w;x++)if(last[x]<last[j])j=x;
  for(int y=h-1;y>=0;y--){
   for(int x=0;x<L;x++){
    int u=x-(m-w);
    int col=u<j-3?px(a,x,y,swap):u>j+3?px(b,u,y,swap):
     mix(px(a,x,y,swap),px(b,u,y,swap),smooth(.5+(u-j)/7.));
    if(swap)dst.setRGB(y,x,col);else dst.setRGB(x,y,col);
   }
   j=prev[y][j];
  }
  return dst;
 }
 static BufferedImage material(int v){
  BufferedImage result=null;
  for(int j=0;j<4;j++){
   var row=patch(v,0,j);
   for(int i=1;i<4;i++)row=join(row,patch(v,i,j),false);
   result=j==0?row:join(result,row,true);
  }
  // Wrap the two common edge strips back to their centre lines.
  return result.getSubimage(A+R,A+R,N,N);
 }
 static BufferedImage shared(BufferedImage img,BufferedImage common){
  var out=new BufferedImage(N,N,BufferedImage.TYPE_INT_RGB);
  for(int y=0;y<N;y++)for(int x=0;x<N;x++){
   int t=min(min(x,N-1-x),min(y,N-1-y));
   out.setRGB(x,y,t>=24?img.getRGB(x,y):mix(common.getRGB(x,y),img.getRGB(x,y),smooth((t-16)/8.)));
  }
  return out;
 }
 // Unearthed fines between coarse stones, with short, curved marks left by the brush.
 static BufferedImage dust(BufferedImage top,BufferedImage grit,int stage){
  var q=new BufferedImage(N,N,BufferedImage.TYPE_INT_RGB);
  double[][] spots={{.48,.5,.116,.084,-.34},{.698,.354,.085,.045,-.73},{.308,.604,.060,.038,-.32},{.324,.399,.051,.041,.42},{.625,.611,.054,.037,.85}};
  for(int y=0;y<N;y++)for(int x=0;x<N;x++){
   double X=(x+.5)/N,Y=(y+.5)/N;
   int p=top.getRGB(x,y),g=grit.getRGB(2*x%N,2*y%N);
   for(int i=0;i<spots.length;i++){
    var s=spots[i];double dx=X-s[0],dy=Y-s[1],a=s[4];
    double k=1+stage*(i==0?.49:.27);
    double u=(dx*cos(a)+dy*sin(a))/(s[2]*k),v=(dy*cos(a)-dx*sin(a))/(s[3]*k);
    if(abs(u)>1.5||abs(v)>1.5)continue;
    double phi=atan2(v,u);
    double rad=hypot(u,v)+.072*sin(5*phi+.24)+.045*cos(9*phi+1)+.10*sin(x*.084+y*.02)*cos(y*.099)+.0018*(lum(g)-130);
    if(rad>1.3)continue;
    double ridge=exp(-pow((rad-1.024)*9,2))*(v*8+u*3);
    double t=smooth((1.05-rad+.004*(lum(g)-130)-.006*(lum(p)-131))*3.6);
    int dirt=mix(g,0xbb976a,.31);
    double bed=sin((v-.142*u*u)*25)*2+sin((v-.142*u*u)*52)*2-6;
    bed-=13*exp(-pow((rad-.84)*7,2));
    bed+=5*cos(14*u+12*v);
    if(i==0){
     double valley=(v-.17*u*u+.13*u+.05*sin(6*u));
     double brush=smooth((.79-abs(u+.04))*5);
     bed+=brush*(16*exp(-pow((valley-.23)*11,2))-(42+stage*5)*exp(-pow(valley*4.8,2)));
     bed-=stage*3*exp(-pow(rad*1.5,2));
    }
    p=offset(mix(p,offset(dirt,bed),t),ridge);
   }
   q.setRGB(x,y,p);
  }
  return q;
 }
 static BufferedImage mip(BufferedImage src){
  int n=src.getWidth()/2;
  var dst=new BufferedImage(n,n,BufferedImage.TYPE_INT_RGB);
  for(int y=0;y<n;y++)for(int x=0;x<n;x++){
   int r=0,g=0,b=0;
   for(int j=0;j<2;j++)for(int i=0;i<2;i++){
    int c=src.getRGB(x*2+i,y*2+j);
    r+=red(c);g+=green(c);b+=blue(c);
   }
   dst.setRGB(x,y,rgb(r/4.,g/4.,b/4.));
  }
  return dst;
 }
 static void atlas(BufferedImage pic,String name)throws Exception{
  for(int n:new int[]{512,256,128,64}){
   pic=mip(pic);
   Path f=Path.of("rev10",Integer.toString(n),"assets/minecraft/textures/block",name+".png");
   Files.createDirectories(f.getParent());ImageIO.write(pic,"png",f.toFile());
  }
 }
 public static void main(String[] args)throws Exception{
  ImageIO.setUseCache(false);
  source=ImageIO.read(Path.of("ballast10.png").toFile());
  var first=material(0);
  atlas(first,"gravel");
  for(int i=1;i<=3;i++)atlas(shared(material(i),first),"runefall/gravel_"+i);
  var dust=shared(material(4),first);
  for(int i=0;i<4;i++)atlas(dust(dust,first,i),"suspicious_gravel_"+i);
 }
}
