import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Books extends Scale {
 static BufferedImage snowball(){
 BufferedImage o=img(512,512);BufferedImage detail=resize(n[9],512,512);
 return fn(o,(x,y,p)->{double dx=x-256,dy=y-257,t=atan2(dy,dx),r=hypot(dx,dy)/(210+3*sin(7*t)+2*cos(11*t)+2*sin(18*t));
 if(r>1)return 0;double z=sqrt(max(0,1-r*r));double q=sat(.30+z*.55-dy*.00135-dx*.00102+.11*(l(detail.getRGB(x,y))-205)/40);
 int color=mix(0x4470a7,0xf5ffff,q);if(r>.964)color=mix(color,0x243b62,(r-.964)*20);return alpha(color,255);});}
 static BufferedImage sulfur()throws Exception{
 BufferedImage o=resize(sprites("loot")[14],458,466);BufferedImage img=img(512,512);paste(img,o,27,34,458,466);
 Graphics2D d=ctx(img);d.setClip(92,30,330,247);
 BufferedImage skin=resize(dye(tech[5],0xdab716,.75),235,186);d.drawImage(skin,144,104,null);
 poly(d,0xf5e750,144,104,197,72,418,72,379,104);poly(d,0x986226,379,104,418,72,418,222,379,254);
 rim(d,143,102,238,172,10,0xc08622);for(int x:new int[]{196,316}){box(d,x,154,36,49,0x442d28);box(d,x+5,158,13,16,0xfffdcc);}
 box(d,232,218,49,11,0x713821);d.setClip(null);d.dispose();return img;}
 static BufferedImage book(BufferedImage template,int co,BufferedImage symbol){
 BufferedImage o=fn(template,(x,y,p)->{
 if(a(p)<60)return 0;int rr=red(p),gg=g(p),bb=b(p);double q=l(p);
 boolean pages=y>327&&q>110&&abs(gg-bb)<65&&rr-gg<65;
 boolean trim=rr>151&&gg>rr*.57&&gg>bb*1.72&&(x<155||x>343||y<72||y>385);
 if(trim||pages||q<18)return p;
 int v=q>128?mix(co,0xfff9ee,(q-128)/151):mix(light(co,.18),co,(q-20)/108);
 return alpha(v,a(p));});
 Graphics2D d=ctx(o);d.rotate(.147,262,224);halo(d,263,220,136,co,125);
 disc(d,263,220,95,col(0x261423));ring(d,263,220,90,9,0xc18a30);disc(d,263,220,80,grad(140,160,light(co,.67),light(co,.25)));ring(d,263,220,77,4,0xffda73);
 for(int j=0;j<4;j++){d.rotate(pi*.5,263,220);crest(d,263,129,20,co);}
 d.drawImage(symbol,200,157,126,126,null);d.dispose();return o;}
 static void single(String name,BufferedImage im,int size)throws Exception{
 BufferedImage o=im;if(size<512){for(int w=256;w>=size;w/=2)o=resize(o,w,w);}write("scaled/"+size+"/item/"+name,o);}
 public static void main(String[] args)throws Exception{initAll();BufferedImage snow=snowball(),cube=sulfur();BufferedImage temp=fit(sprites("loot")[8],512,489,false);
 for(String arg:args){int size=Integer.parseInt(arg);single("snowball",snow,size);single("sulfur_cube_bucket",cube,size);
 for(String row:Files.readAllLines(Path.of("enchants.txt"))){String[] p=row.split("[|]");String t=p[3];BufferedImage icon=t.equals("snowball")?snow:t.equals("anvil")||t.equals("cactus_side")||t.equals("tnt_side")?src(t):iconOf(t);
 single("runefall/"+p[0],book(temp,hex(p[2]),icon),size);}}}
}
