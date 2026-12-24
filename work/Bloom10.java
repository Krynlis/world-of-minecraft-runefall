import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.util.Random;
import static java.lang.Math.*;

/** Botanical shapes are drawn from root to tip. Preserve 26.3's local UV rectangles. */
class Bloom10 extends Finery10 {
 static void leaf(Graphics2D parent,double x,double y,double angle,double len,double width,int co,int vein,boolean teeth){
  var d=(Graphics2D)parent.create();d.translate(x,y);d.rotate(angle);d.scale(width/100,len/120);
  var path=new Path2D.Double();path.moveTo(0,0);
  path.curveTo(-45,-14,-77,-67,0,-120);path.curveTo(57,-76,77,-35,0,0);path.closePath();
  d.setPaint(grad(-120,120,shade(co,.28),co,shade(co,-.4)));d.fill(path);
  d.setColor(col(shade(co,-.45)));d.setStroke(new BasicStroke(2));d.draw(path);
  d.clip(path);d.setPaint(grad(-119,119,shade(co,.46),shade(co,.08),shade(co,-.3)));
  d.fillRect(-60,-120,60,120);
  for(int j=0;j<6;j++){
   int h=-12-15*j;
   for(int s:new int[]{-1,1}){
    var p=new Path2D.Double();p.moveTo(0,h);p.quadTo(s*21,h-16,s*52,h-23);
    d.setStroke(new BasicStroke(4));d.setColor(rgba(shade(co,-.45),100));d.draw(p);
    d.translate(0,-2);d.setStroke(new BasicStroke(2));d.setColor(rgba(shade(co,.63),96));d.draw(p);d.translate(0,2);
    if(teeth){
     d.setComposite(AlphaComposite.Clear);poly(d,0,s*50,h-5,s*17,h-2,s*50,h+10);d.setComposite(AlphaComposite.SrcOver);
    }
   }
  }
  line(d,0,0,0,-108,4,vein);d.dispose();
 }
 static void stem(Graphics2D d,int x,int y,int u,int v,int wide,int co){
  line(d,x,y,u,v,wide+2,shade(co,-.43));line(d,x,y,u,v,wide,co);line(d,x-1,y,u-1,v,max(1,wide/3),shade(co,.35));
 }
 static void bulb(Graphics2D d,int x,int y,int w,int h,int co){
  var e=new Ellipse2D.Double(x-w/2.,y-h/2.,w,h);
  d.setPaint(new RadialGradientPaint(x-w*.17f,y-h*.20f,max(w,h)*.79f,new float[]{0,.32f,.78f,1},
    new Color[]{col(shade(co,.44)),col(co),col(shade(co,-.44)),col(shade(co,-.68))}));d.fill(e);
  d.setStroke(new BasicStroke(max(1,w*.023f)));d.setColor(col(shade(co,-.58)));d.draw(e);
 }
 static void garden()throws Exception{
  for(int stage=0;stage<2;stage++)for(int type=0;type<4;type++){
   String name=new String[]{"carrots_stage","potatoes_stage","beetroots_stage","torchflower_crop_stage"}[type];
   int co=new int[]{0x64953d,0x758e3b,0x527841,0x408665}[type],v=type==2?0xc25255:shade(co,.33);
   var o=blank();var d=brush(o);
   int plants=type==3?1:3;
   for(int p=0;p<plants;p++){
    int x=plants==1?128:45+83*p;
    double f=(stage==0?.58:1)*(plants==1?1.95:1)*(p==1?1.12:1);
    stem(d,x,259,x,239,5,v);
    for(int j=-1-stage;j<=1+stage;j++){
     double len=(j==0?75:64)*f;
     leaf(d,x,254,j*(stage==0?.93:.55)+sin(19*p+4*j)*.1,len,f*(type==3?20:type==0?24:38),shade(co,j*.049),v,type==0);
    }
    if(type==3&&stage==1){stem(d,128,251,133,145,7,co);bulb(d,133,134,30,53,0xdb7c32);}
   }
   d.dispose();sprite("block/"+name+stage,grain(o,9));
  }
  for(int stage=0;stage<3;stage++){
   var o=blank();var d=brush(o);var r=new Random(8735);
   for(int row=0;row<3;row++)for(int i=0;i<5;i++){
    int x=26+49*i+r.nextInt(13)-6,h=(int)((38+59*stage)*(1-row*.23)*(.8+r.nextDouble()*.4));
    int y=256-h;
    stem(d,x,262,x,y+14,18+stage*5,0x7d1e30);
    for(int s:new int[]{-1,1}){
     int u=x+s*(10+stage*3),v=y+21+r.nextInt(20);
     bulb(d,u,v,23+stage*6,39+stage*10,0xa82735);
     line(d,u-3,v-8,u-5,v+6,3,0xf2784c);
    }
    bulb(d,x,y+13,29+stage*7,46+stage*12,shade(0xc02e35,-row*.06));
    for(int j=0;j<2;j++)line(d,x-7+j*6,y+10,x-3+j*5,y,3,0xf78552);
   }
   d.dispose();sprite("block/nether_wart_stage"+stage,grain(o,15));
  }
  for(boolean eye:new boolean[]{false,true}){
   var o=blank();var d=brush(o);
   int cy=eye?88:82;
   stem(d,132,260,126,cy,11,eye?0x485152:0x648345);
   for(int i=0;i<6;i++)leaf(d,130,247-13*i,i%2==0?-.92:1.04,116-i*8,43-i*2,eye?0x49625f:0x458548,eye?0x718879:0xaec460,false);
   var mask=blank();var e=brush(mask);
   if(eye){
    for(int i=0;i<9;i++){
     leaf(d,128,cy,2*PI*i/9,77,47,i%2==0?0x5d516a:0x423e53,0x998699,false);
    }
    bulb(d,128,cy,88,64,0x4b2d42);bulb(d,128,cy,68,33,0xff882d);
    for(var a:new Graphics2D[]{d,e}){
     bulb(a,128,cy,54,22,0xffb93c);
     poly(a,0x3c1b2b,128,76,134,88,128,100,122,88);
     line(a,139,82,143,84,3,0xfff6b6);
    }
    halo(d,128,cy,49,0xff932d,103);
   }else{
    for(int i=0;i<3;i++)for(int j=-2;j<=2;j++){
     int co=new int[]{0xe5562d,0xf68b25,0xffc749}[i];
     leaf(d,128,137-i*6,j*(.53-.1*i),129-i*26-14*abs(j),42-6*i,co,shade(co,.52),false);
    }
    bulb(d,128,112,24,51,0xffdc69);halo(d,128,102,45,0xffd040,84);
   }
   d.dispose();e.dispose();
   sprite("block/"+(eye?"open_eyeblossom":"torchflower"),grain(o,10));
   if(eye)sprite("block/open_eyeblossom_emissive",mask);
  }
  for(int j=0;j<3;j++){
   var o=blank();var d=brush(o);
   stem(d,122,260,127,76,14,0x784c32);
   for(int i=0;i<5;i++){
    int x=49+i*39,y=72+(i%2)*30;
    stem(d,125,179+i%2*37,x,y,10,0x765034);
    for(int k=-2;k<=2;k++)
     leaf(d,x,y+46,k*.67,73-(i%2)*9,42,shade(0x5a803b,.08*cos(i*11+k)),0x91aa58,false);
   }
   if(j>0){stem(d,99,221,69,199,7,0x785435);leaf(d,84,202,-1,50,27,0x718542,0xb7bf66,false);}
   if(j==2)for(int x:new int[]{81,159}){
    for(int k=0;k<5;k++)bulb(d,(int)(x+16*cos(1.257*k)),(int)(130+15*sin(1.257*k)),23,26,k%2==0?0xcc639b:0xec97bc);
    bulb(d,x,130,13,14,0xffcb74);
   }
   d.dispose();sprite("block/"+new String[]{"azalea_plant","potted_azalea_bush_plant","potted_flowering_azalea_bush_plant"}[j],grain(o,12));
  }
  for(boolean small:new boolean[]{false,true}){
   var o=blank();var d=brush(o);
   if(small)d.scale(.5,.5);
   // The smaller model samples [0,0,8,8]; the large one takes the entire tile.
   var leaf=new Path2D.Double();leaf.moveTo(128,0);leaf.curveTo(199,7,256,33,256,118);
   leaf.curveTo(258,201,200,246,143,256);leaf.lineTo(128,223);leaf.lineTo(114,256);
   leaf.curveTo(63,246,0,212,0,118);leaf.curveTo(-2,33,65,7,128,0);leaf.closePath();
   d.clip(leaf);
   int green=small?0x619343:0x557c3d;
   box(d,0,0,256,256,grad(0,256,shade(green,.35),green,shade(green,-.3)));
   box(d,0,0,126,256,grad(0,256,shade(green,.44),shade(green,.09),shade(green,-.15)));
   for(int i=0;i<6;i++)for(int s:new int[]{-1,1}){
    int h=60+32*i;var p=new Path2D.Double();p.moveTo(128,h);p.quadTo(128+s*55,h-21,128+s*129,h-95);
    d.setStroke(new BasicStroke(7));d.setColor(rgba(0x1b381e,89));d.draw(p);
    d.translate(0,-3);d.setStroke(new BasicStroke(3));d.setColor(rgba(0xc1db70,135));d.draw(p);d.translate(0,3);
   }
   stem(d,128,236,128,7,7,0x8db54b);d.setColor(col(0x355532));d.setStroke(new BasicStroke(6));d.draw(leaf);
   d.dispose();sprite("block/"+(small?"small":"big")+"_dripleaf_top",grain(o,11));
  }
  pitcher();corals();
 }
 static void pitcher()throws Exception{
  for(int i=1;i<=4;i++){
   var o=blank();var d=brush(o);
   int foot=i<3?256:177;
   stem(d,128,foot,128,i==1?193:i==2?103:-8,8+i*2,0x548263);
   for(int s:new int[]{-1,1}){
    leaf(d,128,foot-4,s*.92,71+16*i,31+i*6,0x4c9465,0xa9d278,false);
    if(i>1)leaf(d,128,foot-51,s*.61,72+i*13,29+i*6,0x4c8372,0xa1c67c,false);
   }
   if(i==2)bulb(d,128,81,44,86,0x60b5ae);
   d.dispose();sprite("block/pitcher_crop_bottom_stage_"+i,grain(o,11));
   if(i>=3){
    o=blank();d=brush(o);int h=i==3?127:84;
    stem(d,128,262,128,h,9+i*2,0x548263);
    for(int s:new int[]{-1,1})leaf(d,128,235,s*.78,93,35,0x467c72,0x84b687,false);
    bulb(d,128,h+47,86,118,0x3a9394);
    if(i==4){
     leaf(d,132,h,-.38,70,78,0x53c7ab,0xc0e5b3,false);
     bulb(d,128,h,121,53,0x6ac4cc);bulb(d,128,h,99,33,0x2c485c);
     for(int j=0;j<5;j++)line(d,98+j*15,h+31,104+j*12,h+72,3,0x92d6bc);
    }else bulb(d,128,h-3,69,69,0x89b79d);
    d.dispose();sprite("block/pitcher_crop_top_stage_"+i,grain(o,12));
   }
  }
  var o=blank();var d=brush(o);
  box(d,48,160,160,96,grad(160,96,0x92a965,0x845341,0x4e3532));
  for(int x=55;x<209;x+=22)stem(d,x,252,x+4,165,5,0x956042);
  d.dispose();sprite("block/pitcher_crop_side",grain(o,16));
  // The tuber is a separate solid on all five stages, including before sprouting.
  for(boolean top:new boolean[]{true,false}){
   o=blank();d=brush(o);
   box(d,46,46,164,164,grad(46,164,top?0x9ca762:0x85563a,top?0x706432:0x523531));
   for(int i=0;i<8;i++){
    leaf(d,128,128,i*PI/4,80,54,top?0x868744:0x78462b,top?0xadb05e:0x94613c,false);
   }
   bulb(d,128,128,47,45,top?0x637b3e:0x573928);
   d.dispose();sprite("block/pitcher_crop_"+(top?"top":"bottom"),grain(o,14));
  }
 }
 static void corals()throws Exception{
  int[] colors={0xca6e9a,0x9460c1,0xdb5842,0xe5b844,0x4a82c7};
  for(int i=0;i<5;i++)for(String suffix:new String[]{"","_fan","_block"}){
   String key=new String[]{"brain","bubble","fire","horn","tube"}[i]+"_coral"+suffix;
   int color=colors[i];
   var o=blank();var d=brush(o);Random r=new Random(245+i);
   if(suffix.equals("_block")){
    // The full blocks keep their material grain and tiling.
    o=src("block/"+key);
   }else{
    if(suffix.equals("_fan")){d.translate(0,81);d.scale(1,.68);}
    for(int j=-3;j<=3;j++){
     int x=128+32*j,y=33+10*abs(j)+r.nextInt(22);
     int m=128+19*j;
     stem(d,128,259,m,160,19,color);stem(d,m,160,x,y,13,color);
     for(int k=0;k<3;k++){
      int a=x+(m-x)*k/3,b=y+(160-y)*k/3;
      int u=max(17,min(239,a+((j+k)%2==0?1:-1)*(11+r.nextInt(26)))),v=b-16;
      stem(d,a,b,u,v,10,color);
      if(i==0){bulb(d,u,v,31,34,color);bulb(d,u,v,16,19,shade(color,-.3));}
      if(i==1){bulb(d,u,v,29,30,color);bulb(d,u-10,v+15,19,19,shade(color,.16));}
      if(i==2){leaf(d,u,v+10,.24*sin(j),29,19,color,shade(color,.24),false);}
      if(i==3){stem(d,u,v,u+3,v-13,6,shade(color,.24));stem(d,u,v,u-10,v-8,5,shade(color,.33));}
      if(i==4){bulb(d,u,v,22,34,color);bulb(d,u,v-13,21,11,shade(color,.48));bulb(d,u,v-13,14,6,shade(color,-.62));}
     }
    }
    o=grain(o,14);sprite("block/"+key,o);
   }
   d.dispose();
   int bone=shade(0x938776,i*.052);
   sprite("block/dead_"+key,pal(o,0x494046,bone,0xe7dcca,.95));
  }
 }
}
