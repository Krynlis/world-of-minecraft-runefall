import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Layers extends Faces{
 static BufferedImage current(String k)throws Exception{return Files.isRegularFile(Path.of(dest,prefix+k+".png"))?load(dest+"/"+prefix+k):old(k);}
 static void patch()throws Exception{
 var data=new TreeMap<String,ArrayList<String[]>>();
 for(String line:Files.readAllLines(Path.of("rev6/holes.txt"))){String[] row=line.split("\t");data.computeIfAbsent(row[0],x->new ArrayList<>()).add(row);}
 Set<String> faces=new HashSet<>();for(String row:Files.readAllLines(Path.of("rev6/faces.tsv")))faces.add(row.split("\t")[1]);
 for(var e:data.entrySet()){
 String k=e.getKey();if(k.contains("warden"))continue;
 var o=faces.contains(k)?current(k):old(k);int co=mean(o);if(k.contains("witch"))co=0x493053;if(k.contains("illusioner"))co=0x404068;
 if(k.contains("/farmer"))co=0xbd873d;if(k.contains("bogged"))co=0x4d7041;
 if(k.contains("sheep"))co=0xc7c7c7;
 var g=ctx(o);
 for(var r:e.getValue()){
 boolean front=r[3].equals("front"),hat=r[2].contains("hat");
 int w=o.getWidth(),h=o.getHeight(),x=(int)round(w*Double.parseDouble(r[4])),y=(int)round(h*Double.parseDouble(r[5]));
 int a=(int)round(w*Double.parseDouble(r[6]))-x,b=(int)round(h*Double.parseDouble(r[7]))-y;
 if(a<=0||b<=0)continue;
 var d=(Graphics2D)g.create();d.translate(x,y);d.clipRect(0,0,a,b);d.scale(a/128.,b/128.);
 if(k.contains("/sheep/")){
 if(front){for(int j=0;j<7;j++)circle(d,9+19*j,-4,12+(j%3)*2,0xd4d4d4);}
 else{box(d,0,0,128,128,grad(0,128,0xcacaca,0xaeaeae));}
 }else if(k.endsWith("dragon_exploding")){
 if(a<32||b<32||r[2].startsWith("/head"))box(d,0,0,128,128,rgba(0xb986e5,104));
 for(int j=0;j<6;j++){int z=rnd(125);poly(d,j%2==0?0xe0b1ff:0x9d50e6,z,0,z+7,51,z-8,127,z+16,50);}
 }else if(k.contains("pufferfish")){
 box(d,0,0,128,128,grad(0,128,0x855b21,0xf5bd43,0xffdb95,0xfff0cc));
 if(r[2].contains("eye"))eye(d,64,64,53,0x754116,false);
 else if(front&&r[2].equals("/body")){if(r[1].endsWith("medium"))for(int i:new int[]{28,100})eye(d,i,58,19,0x7d4425,false);hoop(d,64,86,10,8,0x9f4827);}
 else for(int i=0;i<5;i++)poly(d,0x764421,20+i*20,0,28+i*20,46,34+i*20,0);
 }else{
 boolean cap=(hat||r[2].equals("/head"))&&front&&!k.contains("witch")&&!r[2].endsWith("rim");
 int hi=cap?18:128;
 box(d,0,0,128,hi,grad(0,hi,delta(co,12),co,delta(co,-19)));
 if(k.contains("witch")||k.contains("equipment")||k.contains("farmer")||k.contains("piglin")||k.contains("trader")){
 box(d,0,hi-19,128,10,k.contains("leather")?0xbababa:mix(co,brass,.6));box(d,0,hi-9,128,4,light(co,.56));}
 }
 d.dispose();
 }
 g.dispose();emit(37,k,o);
 }
 }
 static void jobs()throws Exception{
 int[] cs={0x455b70,0xb45642,0x437a75,0x80558d,0xaf893c,0x346782,0x3e734f,0x93492e,0x9b3441,0x737880,0x6a873e,0xa47457,0x384551,0x524356};
 String[] icons="iron_chestplate beef compass_00 amethyst_shard wheat fishing_rod arrow leather book brick poisonous_potato shears iron_pickaxe iron_sword".split(" ");
 int n=0;for(String k:keys(E+"zombie_villager/profession/")){
 var o=current(k);int co=cs[n],avg=mean(o);
 var j=fn(o,(x,y,p)->a(p)==0?0:alpha(delta(co,(l(p)-l(avg))*.74),a(p)));
 var g=ctx(j);
 for(int[] r:new int[][]{{96,704,128,320},{352,416,128,192}}){
 var d=(Graphics2D)g.create();d.translate(r[0],r[1]);d.clipRect(0,0,128,r[3]);box(d,0,0,128,r[3],grad(0,r[3],light(co,1.22),co,light(co,.62)));
 poly(d,light(co,.53),0,0,34,0,128,147,128,186);line(d,0,0,128,181,4,brass);rail(d,-3,144,135,24,0x71412d);stud(d,64,156,9);
 circle(d,64,70,44,0x34212a);hoop(d,64,70,43,5,brass);d.drawImage(old(I+icons[n]),30,36,68,68,null);
 rail(d,0,r[3]-15,128,12,co);d.dispose();}
 g.dispose();emit(21,k,j);n++;
 }}
 static void cracks()throws Exception{
 var src=current(E+"equipment/wolf_body/armadillo_scute");int i=0;
 for(var id:"low medium high".split(" ")){
 ++i;var o=img(src.getWidth(),src.getHeight());var g=ctx(o);Random rand=new Random(31);
 for(int j=0;j<i*12;j++){
 int x,y;do{x=rand.nextInt(o.getWidth());y=rand.nextInt(o.getHeight());}while(a(src.getRGB(x,y))<128);
 int sign=rand.nextBoolean()?1:-1;for(int u=0;u<6;u++){int X=x+rand.nextInt(29)-14,Y=y+sign*(4+rand.nextInt(13));
 line(g,x+3,y+1,X+3,Y+1,3+i,0xddb585);line(g,x,y,X,Y,2+i,0x251617);if(u==2)line(g,x,y,x-13,y+1,3,ink);x=X;y=Y;}}
 g.dispose();emit(14,E+"wolf/wolf_armor_crackiness_"+id,fn(o,(x,y,p)->a(src.getRGB(x,y))>126?p:0));}
 }
 public static void main(String[] args)throws Exception{init(args);patch();jobs();cracks();finish("layers");}
}
