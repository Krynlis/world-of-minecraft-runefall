import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Base {
 static final int N=256;
 static final double pi=PI;
 static final String root="build/assets/minecraft/", tx=root+"textures/";
 static HashMap<String,BufferedImage> cache=new HashMap<>();
 static Set<String> names;
 static Random rng=new Random(416);
 static int rnd(int n){return rng.nextInt(n);}
 static double r(){return rng.nextDouble();}
 static double sat(double v){return min(1,max(v,0));}
 static int c(double v){return (int)max(0,min(255,v+.5));}
 static int a(int v){return v>>>24;} static int red(int v){return v>>16&255;} static int g(int v){return v>>8&255;} static int b(int v){return v&255;}
 static double l(int v){return red(v)*.28+g(v)*.59+b(v)*.13;}
 static int rgb(double r,double g,double b){return 0xff000000|c(r)<<16|c(g)<<8|c(b);}
 static int alpha(int v,int n){return (c(n)<<24)|(v&0xffffff);}
 static int light(int v,double f){return alpha(rgb(red(v)*f,g(v)*f,b(v)*f),a(v));}
 static int tint(int v,int col){return alpha(rgb(red(v)*red(col)/255.,g(v)*g(col)/255.,b(v)*b(col)/255.),a(v));}
 static int mix(int v,int w,double t){t=sat(t);double u=1-t;return alpha(rgb(red(v)*u+red(w)*t,g(v)*u+g(w)*t,b(v)*u+b(w)*t),a(v));}
 static Color col(int v){return new Color(v);}
 static Color rgba(int v,int alpha){return new Color(alpha(v,alpha),true);}
 static int hex(String h){return Integer.parseInt(h,16);}
 static BufferedImage img(){return img(N,N);}
 static BufferedImage img(int w,int h){return new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);}
 static Graphics2D ctx(BufferedImage o){
 Graphics2D d=o.createGraphics();d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
 d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
 d.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
 d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);return d;}
 static BufferedImage load(String s) throws Exception {return ImageIO.read(new File(s+".png"));}
 static void write(String f,BufferedImage i) throws Exception {File p=new File(f+".png");p.getParentFile().mkdirs();ImageIO.write(i,"png",p);}
 static void json(String path,String val)throws Exception {Path p=Path.of("build/"+path);Files.createDirectories(p.getParent());Files.writeString(p,val);}
 static BufferedImage put(String name,BufferedImage i)throws Exception{
 if(!names.contains("assets/minecraft/textures/"+name+".png"))System.out.println("EXTRA "+name);
 write(tx+name,i);cache.put(name,i);return i;}
 static BufferedImage block(String name,BufferedImage i)throws Exception{return put("block/"+name,i);}
 static BufferedImage item(String name,BufferedImage i)throws Exception{return put("item/"+name,i);}
 static BufferedImage get(String name){return Objects.requireNonNull(cache.get(name.contains("/")?name:"block/"+name),name);}
 static BufferedImage resize(BufferedImage src,int w,int h){
 BufferedImage o=img(w,h);Graphics2D d=ctx(o);d.drawImage(src,0,0,w,h,null);d.dispose();return o;}
 static BufferedImage copy(BufferedImage src){return resize(src,src.getWidth(),src.getHeight());}
 static BufferedImage cut(BufferedImage i,int x,int y,int w,int h){return i.getSubimage(x,y,w,h);}
 static BufferedImage flip(BufferedImage src,boolean hor,boolean ver){
 int w=src.getWidth(),h=src.getHeight();BufferedImage o=img(w,h);Graphics2D d=ctx(o);
 d.drawImage(src,hor?w:0,ver?h:0,hor?-w:w,ver?-h:h,null);d.dispose();return o;}
 interface Pixel {int apply(int x,int y,int p);}
 static BufferedImage fn(BufferedImage im,Pixel fun){int w=im.getWidth(),h=im.getHeight();BufferedImage o=img(w,h);
 for(int y=0;y<h;y++)for(int x=0;x<w;x++)o.setRGB(x,y,fun.apply(x,y,im.getRGB(x,y)));return o;}
 static BufferedImage shift(BufferedImage im,int dx,int dy){int w=im.getWidth(),h=im.getHeight();return fn(im,(x,y,p)->im.getRGB(floorMod(x+dx,w),floorMod(y+dy,h)));}
 static double[] stats(BufferedImage im){double s=0,q=0,t=0;for(int y=0;y<im.getHeight();y++)for(int x=0;x<im.getWidth();x++){
 int p=im.getRGB(x,y);if(a(p)<64)continue;s+=l(p);q+=l(p)*l(p);t++;}s/=t;return new double[]{s,max(4,sqrt(q/t-s*s))};}
 static int ramp(double z,int sh,int mid,int hi){
 return z<0?mix(mid,sh,-z*.47):mix(mid,hi,z*.4);}
 static BufferedImage pal(BufferedImage src,int sh,int mid,int hi,double contrast){
 double[] v=stats(src);return fn(src,(x,y,p)->alpha(ramp((l(p)-v[0])/v[1]*contrast,sh,mid,hi),a(p)));}
 static BufferedImage dye(BufferedImage src,int mid,double contrast){
 return pal(src,mix(light(mid,.31),0x1e132e,.28),mid,mix(mid,0xfff7dc,.68),contrast);}
 static BufferedImage grade(BufferedImage src,double value,double deviation,double color){
 double[] v=stats(src);return fn(src,(x,y,p)->{double q=l(p),m=value+(q-v[0])*deviation/v[1];
 return alpha(rgb(m+(red(p)-q)*color,m+(g(p)-q)*color,m+(b(p)-q)*color),a(p));});}
 static BufferedImage blend(BufferedImage i,BufferedImage j,double t){return fn(i,(x,y,p)->mix(p,j.getRGB(x,y),t));}
 static BufferedImage repeat(BufferedImage i,int nx,int ny){BufferedImage o=img();Graphics2D d=ctx(o);
 for(int x=0;x<nx;x++)for(int y=0;y<ny;y++)d.drawImage(i,x*N/nx,y*N/ny,(x+1)*N/nx,(y+1)*N/ny,0,0,i.getWidth(),i.getHeight(),null);d.dispose();return o;}
 static BufferedImage transpose(BufferedImage i){BufferedImage o=img(i.getHeight(),i.getWidth());for(int y=0;y<i.getHeight();y++)for(int x=0;x<i.getWidth();x++)o.setRGB(y,x,i.getRGB(x,y));return o;}
 // Close a tile along a low-error path through the overlapping border.
 static BufferedImage tileX(BufferedImage i,int ov){
 int w=i.getWidth()-ov,h=i.getHeight();double[][] v=new double[h][ov];int[][] path=new int[h][ov];
 for(int y=0;y<h;y++)for(int x=0;x<ov;x++){
 int p=i.getRGB(x,y),q=i.getRGB(w+x,y);double penalty=abs(l(p)-l(q))+.17*abs(g(p)-g(q))+.16*abs(red(p)-red(q))+6*pow((x-ov*.5)/(ov*.5),4);
 if(x<4||x>=ov-4)penalty+=1000;
 if(y==0||y==h-1)penalty+=abs(x-ov/2)*60;
 int k=x;if(y>0){for(int z=max(0,x-1);z<=min(ov-1,x+1);z++)if(v[y-1][z]<v[y-1][k])k=z;penalty+=v[y-1][k];}
 path[y][x]=k;v[y][x]=penalty;}
 int[] s=new int[h];int k=ov/2;
 for(int y=h-1;y>=0;y--){s[y]=k;k=path[y][k];}
 BufferedImage out=img(w,h);
 for(int y=0;y<h;y++)for(int x=0;x<w;x++){int p=i.getRGB(x,y);
 if(x<ov){double t=sat(.5+(x-s[y])/9.);p=mix(i.getRGB(w+x,y),p,t*t*(3-2*t));}
 out.setRGB((x+w-ov/2)%w,y,p);}return out;}
 static BufferedImage tile(BufferedImage im,boolean x,boolean y){
 if(x)im=tileX(im,im.getWidth()/7);
 if(y)im=transpose(tileX(transpose(im),im.getHeight()/7));return resize(im,N,N);}
 static BufferedImage[] atlas(String name,int[] xs,int[] ys)throws Exception{
 BufferedImage i=load(name);int w=i.getWidth(),h=i.getHeight();System.out.println(name+" "+w+"x"+h);
 if(xs==null)xs=new int[]{0,(int)round(w/4.),w/2,(int)round(w*.75),w};
 if(ys==null)ys=new int[]{0,(int)round(h/4.),h/2,(int)round(h*.75),h};
 BufferedImage[] t=new BufferedImage[16];for(int j=0;j<16;j++){int x=j%4,y=j/4;t[j]=cut(i,xs[x]+3,ys[y]+3,xs[x+1]-xs[x]-6,ys[y+1]-ys[y]-6);}return t;}
 static Paint grad(int y,int h,int...colors){float[] stops=new float[colors.length];Color[] cs=new Color[colors.length];for(int i=0;i<cs.length;i++){cs[i]=col(colors[i]);stops[i]=i/(float)(cs.length-1);}
 return new LinearGradientPaint(0,y,0,y+h,stops,cs);}
 static void box(Graphics2D d,int x,int y,int w,int h,Paint color){d.setPaint(color);d.fillRect(x,y,w,h);}
 static void box(Graphics2D d,int x,int y,int w,int h,int color){box(d,x,y,w,h,col(color));}
 static void line(Graphics2D d,int x,int y,int x2,int y2,double t,int color){d.setColor(col(color));d.setStroke(new BasicStroke((float)t,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));d.drawLine(x,y,x2,y2);}
 static void poly(Graphics2D d,int color,int...p){Path2D q=new Path2D.Double();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);q.closePath();d.setColor(col(color));d.fill(q);}
 static void stud(Graphics2D d,int x,int y,int r){d.setPaint(grad(y-r,r*2,0xffffbf,0xe29a41,0x60321e));d.fillOval(x-r,y-r,2*r,2*r);d.setStroke(new BasicStroke(max(1,r/4)));d.setColor(col(0x352030));d.drawOval(x-r,y-r,2*r,2*r);d.setColor(col(0xfff2ae));d.fillOval(x-r/2,y-r/2,max(1,r/2),max(1,r/2));}
 static void facet(Graphics2D d,int x,int y,int w,int h,int color){int m=x+w/2,n=y+h/2;
 poly(d,0x1c1221,x,n,m,y,x+w,n,m,y+h);poly(d,light(color,1.45),x+2,n,m,y+2,x+w-2,n,m,y+h-2);
 poly(d,light(color,.48),x+2,n,x+w-2,n,m,y+h-2);poly(d,light(color,.75),m,y+2,x+w-2,n,m,n);poly(d,light(color,.88),m,y+h-2,x+w-2,n,m,n);
 poly(d,color,x+w/4,n,m,y+h/4,x+3*w/4,n,m,y+h*3/4);line(d,x+w/4,n,m,y+h/4,max(1,w/18),0xfff5dc);}
 static void rim(Graphics2D d,int x,int y,int w,int h,int size,int base){
 for(int i=0;i<size;i++){int j=i*6/size;double f=new double[]{.24,1.7,1.10,.88,.57,.29}[j];
 box(d,x+i,y+i,w-i*2,1,light(base,f));box(d,x+i,y+i,1,h-2*i,light(base,f*.87));box(d,x+i,y+h-1-i,w-2*i,1,light(base,f*.7));box(d,x+w-1-i,y+i,1,h-i*2,light(base,f*.65));}}
 static void halo(Graphics2D d,double x,double y,double radius,int color,int strength){d.setPaint(new RadialGradientPaint((float)x,(float)y,(float)radius,new float[]{0f,.5f,1f},new Color[]{rgba(color,strength),rgba(color,strength/3),rgba(color,0)}));d.fill(new Ellipse2D.Double(x-radius,y-radius,radius*2,radius*2));}
 static void init()throws Exception {names=new HashSet<>(Files.readAllLines(Path.of("names26.3.txt")));ImageIO.setUseCache(false);}
}
