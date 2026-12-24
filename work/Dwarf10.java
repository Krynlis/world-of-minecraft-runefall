import java.awt.image.*;
import static java.lang.Math.*;
/** Model-local UV materials. Each patch has a gutter for the smallest 128px entity atlas. */
class Dwarf10 extends Sculpt {
 final boolean child,merchant;
 final int skin,hair;
 Dwarf10(boolean baby,boolean trader){
  child=baby;merchant=trader;
  skin=alpha(child?0xe1a57c:trader?0xc68a67:0xd79770,255);
  hair=alpha(trader?0x5a4a4b:child?0xa2552b:0x81381e,255);
 }
 int lock(double x,double y){
  double a=x+.039*cos(5.2*y+6*x)+.028*sin(3*y+9*x);
  return delta(hair,12-15*y+11*cos(31*a)+6*sin(92*a)+5*sin(58*a+y*9)+7*sin(6.51*x+y*3)+9*roll(y,.24,.13));
 }
 int metal(double x,double y){
  return delta(0xc48b3a,45*roll(x,.27,.12)-29*roll(x,.92,.16)+47*roll(y,.16,.098)-61*roll(y,.91,.1)+17*cos(x*18+2*y));
 }
 int braid(double x,double y){
  double a=abs(x-.5),q=y+(.5-a)*.287;
  int p=lock(x+(x<.5?-1:1)*.233*y,y);
  double wrap=(q*5)%1;
  p=delta(p,26*sin(wrap*5.2)-25*roll(wrap,.92,.16)-45*pow(2*a,3));
  if(y<.3){
   p=delta(lock(x+.086*sin(8*y),y),13-32*roll(y,.18,.094)-9*a);
   if(y>.076&&y<.127&&a<.229-y*.41)p=0x391b1b;
  }
  if(y>.658&&y<.87){
   p=metal(x,(y-.658)/.212);
   double k=abs(y-.76)*3.2+a;
   if(k<.279)p=k<.194?delta(0x288e93,41*sin(11*x+9*y)+37*roll(y,.745,.017)):0x533527;
  }
  return p;
 }
 int nose(double x,double y){
  double a=abs(x-.5);
  int p=mix(skin,0xc35342,.24);
  p=delta(p,28*roll(x,.45,.28)*roll(y,.35,.32)-44*pow(y,3)-21*pow(2*a,3));
  if(pow((a-.287)/.132,2)+pow((y-.955+(.287-a)*.39)/.074,2)<1)p=mix(p,0x54211d,.44);
  return p;
 }
 int ear(double x,double y){
  int p=lock(x,y);
  double d=pow((x-.49)/.202,2)+pow((y-.58)/.229,2);
  if(d<1.2)p=delta(p,-31);
  if(d<1)p=delta(skin,32-78*d);
  if(d<.58)p=mix(p,0x983f2e,.63);
  if(d<.24)p=mix(p,0x573227,.45);
  if(!child){
   double ring=hypot((x-.49)*.784,y-.807);
   if(ring<.088&&ring>.043)p=metal(x,(y-.72)*5.75);
  }
  return p;
 }
 int face(double x,double y,boolean open){
  double a=abs(x-.5),t=a-.245;
  int p=delta(skin,9-32*pow(2*a,4)-24*y+16*roll(y,.21,.23)+1.55*sin(x*71+y*19)+3*cos(27*x-7*y));
  double cheek=roll(t,.056,.152)*roll(y,.584,.097);
  p=mix(p,0xd66a48,cheek*.62);
  if(a>.284&&y>.56&&y<.692&&sin(x*109+2*y)+cos(y*151) >1.43)p=delta(p,-31);
  double fringe=.121+.053*sin(12*x)+.026*sin(31*x)+.044*cos(x*9)+.09*pow(2*a,4);
  if(y<fringe||a>.483-.047*pow(sin(4.4*y),2))p=lock(x+.32*y,y);
  if(merchant&&y<.186){
   p=delta(0x304c78,13*cos(19*x)+7*sin(30*y+11*x));
   if(y>.137)p=metal(x,(y-.137)/.049);
   double k=a+abs(y-.144);
   if(k<.094)p=k<.051?0x49a8ad:0xcf954a;
  }
  double brow=.299-.178*t+.043*pow(t*6,2)-.024*(child?1:0);
  p=delta(p,-37*roll(y,.41,.091)*roll(t,0,.184)-24*roll(y,brow+.044,.052)*roll(t,0,.177));
  if(abs(t)<.175&&abs(y-brow)<(.056-.155*abs(t))*(child?.78:1)){
   p=delta(lock(x*1.6+y*.88,y),-9+13*sin((y-brow)*62));
  }
  double eye=.448-t*.062,dy=y-eye;
  if(open){
   double w=child?.146:.137,h=child?.093:.078;
   double d=pow(abs(t/w),3.7)+pow(abs(dy/h),3);
   if(d<1.53)p=0x361c19;
   if(d<.89){
    p=delta(0xffeac2,-32*roll(dy,-.059,.028)-25*abs(t*5));
    double u=t+.022,v=dy+.001;
    if(abs(u)<.079){
     p=delta(merchant?0x567d86:0x357b7c,27*sin(v*25)-29*abs(u*9));
     if(abs(u)<.041&&abs(v)<.059)p=0x211522;
     if(hypot((u*(x>.5?1:-1)+.022),v+.029)<.019)p=0xfff9d9;
    }
   }
  }else if(abs(t)<.137&&abs(dy+.008-.95*t*t)<.013)p=0x633223;
  if(child){
   if(a<.165&&abs(y-.806+1.23*a*a)<.017)p=0x6a362d;
   if(hypot(a-.155,y-.772)<.023)p=0x723931;
  }else{
   if(y>.771-.198*a||a>.449&&y>.546)p=lock(x,y);
   double path=.638+.459*a+.023*sin(15*a);
   if(a<.36&&abs(y-path)<.082-.064*a)p=delta(lock(x+(y-path)*.49,y),14-341*(y-path));
  }
  return p;
 }
 void patch(BufferedImage im,int x,int y,int w,int h,int kind){
  double f=im.getWidth()/1024.,g=im.getHeight()/1024.;
  int guard=4;
  for(int j=(int)floor((y-guard)*g);j<ceil((y+h+guard)*g);j++)
   for(int i=(int)floor((x-guard)*f);i<ceil((x+w+guard)*f);i++){
    if(i<0||j<0||i>=im.getWidth()||j>=im.getHeight())continue;
    int rr=0,gg=0,bb=0;
    for(int s=0;s<4;s++)for(int t=0;t<4;t++){
     double u=sat(((i+(s+.5)*.25)/f-x)/w),v=sat(((j+(t+.5)*.25)/g-y)/h);
     int p=switch(kind){
      case 0->face(u,v,false);case 1->braid(u,v);
      case 2->face(u,.45+(v-.5)*.192/.878,true);
      case 3->nose(u,v);case 5->ear(u,v);default->lock(u,v);
     };
     rr+=red(p);gg+=g(p);bb+=b(p);
    }
    im.setRGB(i,j,rgb(rr/16.,gg/16.,bb/16.));
   }
 }
 void bake(BufferedImage im){
  int x=child?480:0,u=child?608:896,r=child?736:896,t=child?0:288;
  patch(im,x+5,5,118,118,0);
  if(!child)patch(im,u+5,5,118,118,1);
  patch(im,r+4,t+4,120,40,2);
  patch(im,r+5,t+56,55,67,3);
  patch(im,r+68,t+56,55,67,4);
  if(child)patch(im,868,4,120,120,5);
  else patch(im,516,4,120,56,5);
 }
}
