import java.awt.image.*;
import static java.lang.Math.*;
/** Bevels, wraps, rivets and settings baked into face UVs instead of separate boxes. */
class Inlay10 extends Materials{
 public static void main(String[] args)throws Exception{
  for(int t=0;t<tiers.length;t++){
   var im=palette(t);
   for(int y=0;y<512;y++)for(int x=0;x<512;x++){
    int k=x/128+4*(y/128),v=im.getRGB(x,y);
    double u=sat(((x%128+.5)/128-.0525)/.895),w=sat(((y%128+.5)/128-.0525)/.895);
    double a=min(u,1-u),b=min(w,1-w),r=min(a,b);
    double metal=28*cos(w*3.1)+42*roll(u,.19,.12)-29*roll(u,.91,.2);
    int gold=delta(t==1?0x9ca1aa:t==0?0xaf7942:0xc4914a,metal);
    if(k==3){
     if(r<.04)v=0x34202a;
     else if(r<.147)v=delta(gold,-35+55*roll(r,.07,.032));
     else if(r<.205)v=0x49333a;
     else v=delta(v,(u<w?(u+w>1?-24:16):(u+w>1?-8:30))+37*roll(r,.226,.03));
    }else if(k==6){
     double wrap=(11*w+.68*u)%1;
     v=delta(v,15*sin(4*u)-19*roll(wrap,.12,.127)+12*roll(wrap,.31,.141));
     if(b<.088)v=b<.067?delta(gold,-18+33*roll(b,.033,.016)):0x261d24;
    }else if(k==0||k==8){
     v=delta(v,29*roll(r,.064,.03)-18*roll(r,.006,.02)+7*sin(6.28*w));
     if(k==0&&t>1&&abs(u-.5)+abs(w-.5)*.49<.08)v=delta(v,-27);
    }else if(k==4||k==5){
     v=delta(v,metal*.34+22*roll(r,.094,.035)-25*roll(r,.141,.032));
     double dot=hypot(a-.095,b-.095);
     if(dot<.045)v=delta(gold,dot<.031?26:-37);
    }
    im.setRGB(x,y,alpha(v,255));
   }
   for(int n:new int[]{512,256,128,64})write("rev10/tools/"+n+"/"+prefix+"item/runefall/forge/"+tiers[t],reduced(im,n));
  }
 }
}
