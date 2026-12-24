import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Faces extends Fauna {
 static int mean(BufferedImage o){
 long r=0,v=0,b=0,t=0;
 for(int y=0;y<o.getHeight();y+=2)for(int x=0;x<o.getWidth();x+=2){int p=o.getRGB(x,y);if(a(p)<24)continue;r+=red(p);v+=g(p);b+=b(p);t++;}
 return t==0?0:rgb(r/t,v/t,b/t);
 }
 static void eye(Graphics2D g,int x,int y,int r,int iris,boolean oval){
 Graphics2D d=(Graphics2D)g.create();d.translate(x,y);d.scale(r/32.,r/32.);
 if(oval)d.scale(1.09,.86);
 halo(d,0,1,55,0x331a1b,202);circle(d,0,3,33,0xcd9866);circle(d,0,0,33,0x281b20);
 fill(d,new Ellipse2D.Double(-26,-26,52,52),grad(-26,52,light(iris,.36),iris,delta(iris,55)));
 int ry=oval?11:21;fill(d,new Ellipse2D.Double(-22,-ry-4,44,2*ry),col(0x1d1417));
 circle(d,-12,-14,6,0xfffaeb);circle(d,-4,-19,2,0xffffff);d.dispose();
 }
 static BufferedImage lamb(boolean baby,boolean front){
 var im=fn(tile(),(x,y,p)->{
 double z=abs(x-255.5),s=roll(z,0,125)*roll(y,346,180),e=roll(z,152,80)*roll(y,196,64);
 double noise=1.8*sin(x*.13+y*.066)+2.4*sin(y*.037+x*.056)+1.4*cos(y*.24+x*.32)+1.2*sin(x*1.1+y*.3);
 int v=delta(baby?0xc99c77:0xb78c6a,noise-9*cos(y*pi/256)+4*sin(.024*y));
 if(!front)return v;
 v=mix(v,0xf1d3ac,.67*s);v=mix(v,0x562f25,.69*e);
 double edge=sat(min(min(x,511-x),min(y,511-y))/32.);
 return delta(v,edge*(8*sin(.055*z+.04*y)*s-14*roll(z,207,69)*roll(y,355,140)+19*roll(z,0,36)*roll(y,222,130)));
 });
 if(!front)return im;
 Graphics2D g=ctx(im);
 for(int i:new int[]{-1,1}){
 int x=256+i*152,y=baby?206:194;eye(g,x,y,baby?48:41,0x996039,true);
 stroke(g,new QuadCurve2D.Double(x-i*50,y-26,x,y-70,x+i*54,y-33),0x6d4029,10);
 stroke(g,new QuadCurve2D.Double(x-i*38,y-42,x,y-76,x+i*45,y-49),0xd6ac86,8);
 halo(g,256+i*48,385,94,0xffdfc5,162);
 stroke(g,new QuadCurve2D.Double(256,409,256+i*37,436,256+i*83,398),0x573025,10);
 }
 line(g,256,370,256,409,10,0x563128);
 Path2D n=new Path2D.Double();n.moveTo(256,382);n.curveTo(238,366,173,340,197,320);n.curveTo(224,307,288,307,315,320);n.curveTo(339,340,274,366,256,382);
 fill(g,n,grad(310,70,0xf0af93,0xbd6f5b,0x854237));stroke(g,n,0x975a48,5);
 for(int i:new int[]{-1,1})stroke(g,new QuadCurve2D.Double(256+i*45,333,256+i*20,344,256+i*11,362),0x582e2c,11);
 g.dispose();return im;
 }
 static void sheep(String k,String m,BufferedImage o)throws Exception{
 boolean baby=m.contains("baby");var coat=lamb(baby,false);var face=lamb(baby,true);
 Graphics2D g=ctx(o);
 for(var p:parts(m)){
 var r=rect(o,p);if(r.isEmpty())continue;
 boolean h=p.name().endsWith("head");
 if(h&&k.contains("wool")){
 if(p.side().equals("front")||k.contains("undercoat")){g.setComposite(AlphaComposite.Clear);g.fill(r);g.setComposite(AlphaComposite.SrcOver);}
 }else if(!k.contains("wool")){
 if(h)g.drawImage(p.side().equals("front")?face:coat,r.x,r.y,r.width,r.height,null);
 else if(p.name().contains("leg")&&!p.side().equals("base")){
 int y=r.y+r.height*4/5;
 g.drawImage(coat,r.x,r.y,r.width,y-r.y,null);
 box(g,r.x,y,r.width,r.height+r.y-y,grad(y,max(1,r.height/5),0x5c483e,0x382d2a));}
 }
 }
 g.dispose();if(m.contains("#"))o=fn(o,(x,y,p)->alpha(delta(0xdcdcdc,(l(p)-215)*.7),a(p)));
 emit(37,k,o);
 }
 static void sulfur(String k,String m,BufferedImage src)throws Exception{
 boolean glow=k.endsWith("_e"),inner=k.contains("inner");var o=img(src.getWidth(),src.getHeight());var d=ctx(o);
 for(var q:parts(m)){
 var r=rect(o,q);boolean front=q.side().equals("front");if(glow&&!front)continue;
 var t=fn(img(192,192),(x,y,p)->{
 double edge=min(min(x,y),min(191-y,191-x)),h=sin(x*.09+cos(y*.078))+cos(y*.083+x*.041);
 return glow?0:inner?delta(0xe6b633,12*h+24*cos(x*.021)*sin(y*.047)):alpha(delta(0xffde68,10*h),c(40+140*exp(-edge*.16)+11*h));});
 if(inner&&front){var g=ctx(t);for(int x:new int[]{54,138}){if(!glow)eye(g,x,85,21,0xc16416,false);else halo(g,x-7,77,8,0xffe988,227);}
 if(!glow)stroke(g,new QuadCurve2D.Double(79,125,96,132,113,125),0x743c1f,6);g.dispose();}
 d.drawImage(t,r.x,r.y,r.width,r.height,null);
 }d.dispose();emit(37,k,o);
 }
 static boolean muzzle(String m,Beasts.Part p){
 String v=p.name();int i=p.i();if(v.endsWith("/nose")&&!m.startsWith("goat")||v.endsWith("/upper_mouth")||v.contains("/beak")||v.endsWith("/lower_beak"))return true;
 if(!v.endsWith("head"))return false;
 if(m.matches("(zombie_villager|zombie_villager_baby|pig|cold_pig|panda|iron_golem|piglin|piglin_brute|zombified_piglin|fox_baby|wolf_baby|pig_baby|panda_baby|cat|ocelot|cow|cold_cow|warm_cow|mooshroom|llama_baby)"))return i==1;
 if(m.matches("llama|piglin_baby|zombified_piglin_baby"))return i==0;
 return i==3&&m.matches("wolf|cat_baby|ocelot_baby|cow_baby|cold_cow_baby|warm_cow_baby|mooshroom_baby");
 }
 static BufferedImage integrated(String m,String key,BufferedImage f,BufferedImage side){
 boolean water=m.matches("(glow_)?squid.*|.*nautilus.*|tadpole|shulker"),flat=m.matches("cod|salmon|tropical_fish.*|frog");
 int co=mean(side);if(co==0)co=mean(f);int c=co,avg=mean(f);
 var mat=resize(side,256,256);
 var im=fn(resize(f,256,256),(x,y,p)->{
 int q=mat.getRGB(x,y);if(a(q)<120)q=c;int u=min(x,255-x),v=min(y,255-y);
 double fade=sat(min(u/(m.contains("camel")?17.:36.),v/40.));fade=fade*fade*(3-2*fade);
 int back=delta(c,(l(q)-l(c))*.63+3*cos(x*.029+y*.04));
 double amount=water?0:flat?.33:.92;
 int mid=mix(p,delta(c,l(p)-l(avg)),.22);
 return mix(back,mid,amount*fade);
 });
 if(water||flat){
 Graphics2D g=ctx(im);
 if(m.equals("shulker")){eye(g,128,121,68,0x93d36d,false);hoop(g,128,121,75,7,0xdac499);}
 else if(m.equals("frog")){g.drawImage(f,10,42,236,227,0,(int)(f.getHeight()*.49),f.getWidth(),f.getHeight(),null);}
 else{
 boolean aquatic=m.contains("squid");
 for(int x:new int[]{56,200}){eye(g,x,aquatic?161:104,aquatic?31:37,m.contains("zombie")?0xf08c48:m.equals("tadpole")?0xa57e44:0x42c8cf,false);
 if(m.contains("glow"))halo(g,x,160,63,0x62ffff,115);}
 if(m.equals("tadpole")||flat)stroke(g,new QuadCurve2D.Double(95,164,128,flat?149:178,161,164),ink,9);
 if(aquatic)for(int j=0;j<5;j++)circle(g,64+32*j,112-8*(j%2),6,m.contains("glow")?0x9ffff8:delta(c,49));
 }
 g.dispose();
 }
 return im;
 }
 static void build(String key,String m,BufferedImage o)throws Exception{
 if(m.startsWith("sheep")){sheep(key,m,o);return;}
 if(m.contains("sulfur_cube")){sulfur(key,m,o);return;}
 if(layer(key)||m.equals("magma_cube"))return;
 var visited=new HashSet<Rectangle>();var list=parts(m);Graphics2D g=ctx(o);boolean changed=false;
 for(var p:list)if(head(m,p)&&p.side().equals("front")&&!rect(o,p).isEmpty()){
 var r=rect(o,p);if(!visited.add(r))continue;var side=list.stream().filter(z->z.name().equals(p.name())&&z.i()==p.i()&&z.side().equals("back")&&!rect(o,z).isEmpty()).findFirst().orElse(p);
 var f=copy(sub(o,p));var mat=sub(o,side);if(mean(f)==0||mean(mat)==0)continue;
 var art=integrated(m,key,f,mat);int h=r.height;
 if(m.equals("llama")){h=min(r.height,r.width*3/2);art=integrated(m,key,cut(f,0,0,r.width,h),mat);}
 if(m.equals("llama_baby")){h=min(r.height,r.width*3/2);art=integrated(m,key,old(key.replace("_baby","")).getSubimage(48,160,64,96),mat);}
 g.drawImage(art,r.x,r.y,r.width,h,null);changed=true;
 int co=mean(mat);
 for(var a:list)if(muzzle(m,a)){
 var t=rect(o,a);if(t.isEmpty()||t.intersects(r))continue;
 boolean bill=m.startsWith("chicken")||m.equals("parrot"),human=m.contains("villager")||m.matches("witch|wandering_trader|iron_golem");
 int c=bill?(m.equals("parrot")?0x4c4658:0xe69d31):human?mix(co,mean(f),.57):m.contains("pig")?mix(co,0xca745f,.46):mix(co,0xd2a67f,.24);
 var muzzle=fn(img(128,128),(x,y,v)->delta(c,12*cos(x*.028-1.6)+17*cos(y*.027)+2*sin(y*.24+x*.32)));
 if(a.side().equals("front")&&!bill&&!human){
 var d=ctx(muzzle);
 if(m.matches(".*(wolf|fox|cat|ocelot|panda).*")){
 poly(d,m.startsWith("cat")?0x8c5142:0x302529,26,26,102,26,93,57,64,75,35,57);
 line(d,64,69,64,88,5,ink);stroke(d,new QuadCurve2D.Double(26,86,42,104,64,88),ink,5);stroke(d,new QuadCurve2D.Double(64,88,90,104,102,86),ink,5);
 line(d,42,33,67,33,4,0xab9390);
 }else if(!m.matches("dolphin.*|sniffer.*")){
 for(int x:new int[]{31,97})fill(d,new Ellipse2D.Double(x-11,44,22,32),col(light(c,.35)));}
 d.dispose();}
 g.drawImage(muzzle,t.x,t.y,t.width,t.height,null);
 }
 }
 g.dispose();if(changed)emit(37,key,o);
 }
 static String mapUV(String s){
 if(s.endsWith("trader_llama_baby"))return "llama_baby#decor";if(s.contains("/equipment/")){String kind=s.split("/")[2];return switch(kind){
 case "horse_body"->"horse_armor";case "llama_body"->"llama#decor";case "wolf_body"->"wolf_armor";case "nautilus_body"->"nautilus_armor";case "happy_ghast_body"->"happy_ghast_harness";case "wings"->"elytra";case "humanoid"->"player#chestplate";case "humanoid_baby"->"zombie_baby#chestplate";case "humanoid_leggings"->"player#leggings";default->kind.replace("_saddle","#saddle");};}
 if(s.contains("wolf_armor"))return "wolf_armor";
 if(s.contains("happy_ghast_ropes"))return "happy_ghast_ropes";
 if(s.contains("breeze_wind"))return "breeze#wind";
 if(s.contains("breeze_eyes"))return "breeze#eyes";
 if(s.contains("creeper_armor"))return "creeper#armor";
 if(s.contains("wither_armor"))return "wither#armor";
 if(s.contains("cat_collar"))return model6(s)+"#collar";
 return model6(s);
 }
 public static void main(String[] args)throws Exception{
 init(args);setup();try(var p=Files.newBufferedWriter(Path.of(dest,"..","mobmap.txt"))){
 for(var k:keys(E))if(mob(k)){String m=mapUV(k);if(parts(m).isEmpty())System.out.println("Missing UV "+m+" "+k);
 p.write(k+"\t"+m+"\t"+(layer(k)?"layer":"base")+"\n");
 if(!layer(k)||m.startsWith("sheep")||m.contains("sulfur_cube"))build(k,m,old(k));}
 }finish("faces");
 }
}
