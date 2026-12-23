import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Regalia extends Ui {
 static void relics()throws Exception{
 BufferedImage[] arr=sprites("relics");String[] names="glass_bottle honey_bottle experience_bottle totem_of_undying flint_and_steel fishing_rod filled_map paper bone string wheat_seeds mushroom_stew pumpkin_pie cookie sugar_cane beetroot".split(" ");
 for(int i=0;i<16;i++){arr[i]=icon(arr[i]);item(names[i],arr[i]);}
 item("map",dye(arr[7],0xdbb87f,.9));item("fishing_rod_cast",fn(arr[5],(x,y,p)->(x>54&&y>125-x+17)?0:p));
 item("pumpkin_seeds",dye(arr[10],0xe8c486,.79));item("beetroot_seeds",dye(arr[10],0x77372f,.9));item("melon_seeds",dye(arr[10],0x453544,.85));
 item("beetroot_soup",warm(arr[11],0x981641));item("suspicious_stew",warm(arr[11],0x669831));item("ominous_bottle",colorize(arr[2],0x6439ae,(x,y,p)->g(p)>red(p)+10?1:0));
 BufferedImage bottle=arr[0];BufferedImage p=fn(bottle,(x,y,q)->pow((x-64)/38.,2)+pow((y-81)/36.,2)<1&&y>66?0:q);
 item("potion_overlay",fn(bottle,(x,y,q)->{
 double d=pow((x-64)/39.,2)+pow((y-81)/37.,2);if(y<65||d>1.02)return 0;double e=exp(-pow((x-42)/6.,2)-pow((y-76)/12.,2));
 return light(0xffffffff,.96-.38*d+.36*e+(y<=68?.2:0));}));
 item("potion",p);for(int i=0;i<2;i++){BufferedImage o=copy(p);Graphics2D d=ctx(o);box(d,41,35,46,9,grad(35,9,0xffe6a2,0xab7420,0x542a24));if(i==1){facet(d,49,21,30,31,0xb43eb1);box(d,35,84,59,11,grad(84,11,0xfbe679,0xa66023,0x562b23));}else{line(d,46,15,24,12,8,0x452332);line(d,46,15,24,12,4,0xd3874e);line(d,24,12,18,28,5,0xe1984d);}d.dispose();item(i==1?"lingering_potion":"splash_potion",o);}
 }
 static void chest(String key,int co,int metal,int part)throws Exception{
 BufferedImage o=img(512,512);Graphics2D d=ctx(o);BufferedImage plank=dye(n[4],co,.8);
 int width=part==0?14:15;
 for(int y:new int[]{0,19}){int h=y==0?5:10;
 for(int x:new int[]{14,14+width}){d.drawImage(plank,x*8,y*8,width*8,112,null);rim(d,x*8,y*8,width*8,112,8,metal);}
 int x=0;for(int w:new int[]{14,width,14,width}){int u=x*8,v=(y+14)*8;d.drawImage(plank,u,v,w*8,h*8,null);rim(d,u,v,w*8,h*8,7,metal);
 for(int j:new int[]{10,w*8-22}){box(d,u+j,v,13,h*8,metal);rim(d,u+j,v,13,h*8,4,metal);stud(d,u+j+6,v+11,4);stud(d,u+j+6,v+h*8-11,4);}if(h==10&&key.equals("ender"))facet(d,u+w*4-19,v+14,38,53,0x30efce);x+=w;}}
 box(d,0,0,72,48,grad(0,48,0xffdb73,0xbd6e23,0xffcf4f,0x6a3728));for(int x=0;x<72;x+=16)facet(d,x,8,16,30,key.equals("trapped")?0xf42721:0x432334);d.dispose();put("entity/chest/"+key+(part==0?"":part==1?"_left":"_right"),o);}
 static BufferedImage metalPanel(int w,int h,int co,int trim,boolean jewel,boolean chain){
 BufferedImage s=resize(dye(chain?n[10]:k[2],co,chain?1.12:.9),w,h);s=fn(s,(x,y,p)->light(p,.86+.18*cos(x*2*pi/w-2.3)+.19*pow(max(0,cos((x+y*.6)*2*pi/w-2)),6)));
 Graphics2D d=ctx(s);rim(d,0,0,w,h,min(w,h)>50?8:5,trim);
 if(jewel){int u=w/2,v=h/2;for(int j:new int[]{-1,1}){line(d,u,v,u+j*(w/2-5),h/4,w*.1,0x3c2b36);line(d,u,v-2,u+j*(w/2-5),h/4-2,w*.059,trim);}
 facet(d,u-w/4,v-h/4,w/2,h/2,trim);facet(d,u-w/6,v-h/6,w/3,h/3,co==0x45334f?0xc440ff:0x14cfeb);}
 d.dispose();return s;}
 static void armor(String key,int co,int trim,boolean legs)throws Exception{
 BufferedImage o=img(512,256);Graphics2D d=ctx(o);boolean chain=key.equals("chainmail");
 for(int[] s:new int[][]{{0,0,8,8,8},{16,16,8,4,12},{40,16,4,4,12},{0,16,4,4,12}}){
 int x=s[0],y=s[1],w=s[2],dep=s[3],h=s[4];boolean head=y==0,arm=x==40,boot=x==0&&!head,body=x==16;
 if(legs&&(head||arm))continue;
 for(int px:new int[]{x+dep,x+dep+w}){if(!boot||legs)d.drawImage(metalPanel(w*8,dep*8,co,trim,false,chain),px*8,y*8,null);else if(px==x+dep+w)d.drawImage(metalPanel(w*8,dep*8,co,trim,false,chain),px*8,y*8,null);}
 int px=x;for(int j=0;j<4;j++){int ww=(j%2==0?dep:w)*8,xx=px*8,yy=(y+dep)*8;px+=ww/8;
 if(boot&&!legs)yy+=47;
 int hh=head?64:boot?(legs?65:49):legs?31:arm?65:88;
 if(legs&&body)yy+=65;
 BufferedImage base=metalPanel(ww,hh,co,trim,body&&!legs&&j==1,chain);d.drawImage(base,xx,yy,null);
 if(head&&j==1){d.setComposite(AlphaComposite.Clear);d.fillRect(xx+8,yy+27,48,37);d.setComposite(AlphaComposite.SrcOver);
 poly(d,trim,xx+5,yy+22,xx+32,yy+27,xx+59,yy+22,xx+57,yy+29,xx+36,yy+33,xx+32,yy+48,xx+28,yy+33,xx+7,yy+28);facet(d,xx+22,yy+6,20,23,co==0x45334f?0xb938f2:0x42c8ee);}
 if(arm||boot||body){int off=yy+hh-12;box(d,xx,off,ww,8,grad(off,8,light(trim,1.48),trim,light(trim,.44)));if(j==1)stud(d,xx+ww/2,off+4,4);}
 if(arm&&!legs){d.drawImage(metalPanel(ww,29,co,trim,false,chain),xx,yy,null);facet(d,xx+6,yy+5,20,26,trim);}
 }}
 d.dispose();put("entity/equipment/humanoid"+(legs?"_leggings":"")+"/"+key,o);}
 static void outfits()throws Exception{
 String[] keys={"iron","copper","gold","diamond","netherite","chainmail"};int[] body={0xa2a7c3,0xba5634,0xeaab2a,0x10c6d3,0x45334f,0x767888};int[] trims={0xd1ad7f,0x663535,0xffde80,0xe4a43d,0x9357b7,0x815137};
 for(int j=0;j<6;j++)for(boolean b:new boolean[]{false,true})armor(keys[j],body[j],trims[j],b);
 for(int j=0;j<3;j++){chest("normal",0x9a5321,0x534050,j);chest("trapped",0x9a5321,0x853032,j);}
 chest("ender",0x233541,0x467077,0);
 }
 static void lanterns()throws Exception{
 for(int i=0;i<3;i++){String key=new String[]{"lantern","soul_lantern","copper_lantern"}[i];
 int co=new int[]{0xffa820,0x22dff7,0x43f890}[i],trim=i==2?0xb86637:0x49405b;
 BufferedImage o=img();Graphics2D d=ctx(o);
 box(d,16,0,64,32,grad(0,32,0xc3b892,trim,0x231522));rim(d,16,0,64,32,8,trim);
 d.drawImage(dye(k[13],co,.82),0,32,96,112,null);halo(d,48,86,52,0xfffecd,199);rim(d,0,32,96,112,14,trim);facet(d,32,29,32,33,0xe7a941);
 d.drawImage(dye(k[2],trim,.92),0,144,96,96,null);rim(d,0,144,96,96,10,trim);d.setStroke(new BasicStroke(11));d.setColor(col(trim));d.drawRoundRect(183,22,34,52,22,22);d.drawRoundRect(135,15,34,53,22,22);d.dispose();block(key,o);}
 }
 static Font serif(int size)throws Exception{return Font.createFont(Font.TRUETYPE_FONT,new File("C:/Windows/Fonts/BOOKOSB.TTF")).deriveFont((float)size);}
 static void center(Graphics2D d,String s,Font font,int x,int y,int width,Paint p){d.setFont(font);int w=d.getFontMetrics().stringWidth(s);
 AffineTransform t=d.getTransform();d.translate(x,y);d.scale((double)width/w,1);d.setPaint(p);d.drawString(s,-w/2,0);d.setTransform(t);}
 static void identity()throws Exception{
 write("build/pack",resize(load("crest"),512,512));BufferedImage l=load("logo");int t=0,b=0;for(int y=0;y<l.getHeight();y++){int score=0;for(int x=0;x<l.getWidth();x++)if(a(l.getRGB(x,y))>120)score++;if(score>10){if(t==0)t=y;b=y;}}
 l=cut(l,0,t-3,l.getWidth(),b-t+7);cache.put("brand/main",l);BufferedImage main=img(1024,256);Graphics2D d=ctx(main);
 d.drawImage(l,10,0,1004,151,null);d.dispose();put("gui/title/minecraft",main);put("gui/title/minceraft",main);
 BufferedImage sub=img(512,64);d=ctx(sub);
 box(d,0,0,512,54,grad(0,54,0x19233b,0x1e3d63,0x091124));rim(d,0,0,512,54,6,0xc88836);for(int x:new int[]{4,480})facet(d,x,13,28,28,0x38d3ed);
 center(d,"ECHOES OF THE OVERWORLD",serif(33),256,39,437,col(0xffe18a));d.dispose();put("gui/title/edition",sub);}
 public static void main(String[] args)throws Exception{init();n=readTiles("nature","","4","5");k=readTiles("castle","01245678bc","a","");relics();outfits();lanterns();identity();}
}
