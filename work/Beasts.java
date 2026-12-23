import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Beasts extends Art {
 record Part(String name,int i,String side,double l,double t,double r,double b){}
 static HashMap<String,ArrayList<Part>> layout=new HashMap<>();
 static String model(String s){
 String p=s.split("/")[1],v=stem(s),b=v.contains("baby")||s.contains("/baby/")?"_baby":"";
 v=v.replace("_baby","");String k=switch(p){
 case "cow" -> v.startsWith("mooshroom")?"mooshroom":v.contains("warm")?"warm_cow":v.contains("cold")?"cold_cow":"cow";
 case "chicken","pig" -> v.contains("cold")&&b.isEmpty()?"cold_"+p:p;
 case "bear" -> "polar_bear";
 case "frog","axolotl","bee","rabbit","llama","wolf","panda","fox","copper_golem","iron_golem","warden","parrot","cat","strider","shulker","villager","zombie_villager","creaking","breeze","enderman","phantom","creeper" -> p;
 case "sheep"->"sheep"; case "camel" -> "camel";
 case "spider" -> v.contains("cave")?"cave_spider":"spider";
 case "fish" -> v.startsWith("tropical")?(v.startsWith("tropical_a")?"tropical_fish_small":"tropical_fish_large"):v.equals("pufferfish")?"pufferfish_big":v;
 case "guardian" -> v.contains("elder")?"elder_guardian":"guardian";
 case "sulfur_cube" -> v.contains("small")?"sulfur_cube_small":"sulfur_cube";
 case "enderdragon" -> "ender_dragon";
 case "sniffer" -> v.equals("snifflet")?"sniffer_baby":"sniffer";
 case "wither" -> "wither";
 case "horse" -> one(v,"donkey mule")?v:v.contains("skeleton")?"skeleton_horse":v.contains("zombie")?"zombie_horse":"horse";
 case "slime" -> v.contains("magma")?"magma_cube":"slime";
 case "ghast" -> v.contains("happy")?"happy_ghast":"ghast";
 case "player" -> s.contains("slim")?"player_slim":"player";
 case "zombie" -> v.startsWith("drowned")?"drowned":v;
 case "illager" -> v.startsWith("vex")?"vex":v;
 case "skeleton" -> v.replace("_overlay","");
 default -> v;};
 return layout.containsKey(k+b)?k+b:k;
 }
 static int face(String key){
 String m=key.replace("_baby","");return switch(m){
 case "zombie","zombie_villager","drowned","husk"->0;case "skeleton","stray","parched","bogged"->1;case "creeper"->2;case "enderman","endermite"->3;
 case "ghast"->4;case "blaze","magma_cube"->6;case "iron_golem"->7;
 case "villager","wandering_trader","player","player_slim"->8;case "pillager","evoker","vindicator","illusioner"->9;case "witch"->10;case "piglin","piglin_brute","zombified_piglin"->11;
 case "ender_dragon","phantom"->12;case "wither","wither_skeleton"->13;case "warden"->14;case "creaking"->15;
 case "cow","warm_cow","cold_cow","mooshroom"->16;case "pig","cold_pig"->17;case "sheep"->18;case "chicken","cold_chicken"->19;
 case "wolf"->20;case "cat"->21;case "fox"->22;case "horse","donkey","mule","zombie_horse","skeleton_horse"->23;case "rabbit"->24;case "polar_bear"->25;case "panda"->26;case "goat"->27;
 case "llama"->28;case "camel"->29;case "armadillo"->30;case "sniffer"->31;
 case "frog","tadpole"->32;case "bee"->33;case "allay","vex"->34;case "axolotl","happy_ghast"->35;case "spider","cave_spider","silverfish"->36;case "turtle"->37;
 case "dolphin","cod","salmon","tropical_fish_small","tropical_fish_large","pufferfish_big"->38;case "parrot"->39;
 case "ravager"->40;case "hoglin","zoglin","strider"->41;case "slime","sulfur_cube","sulfur_cube_small"->42;case "guardian","elder_guardian","shulker","nautilus","zombie_nautilus","zombie_nautilus_coral","squid","glow_squid"->43;
 case "snow_golem"->44;case "copper_golem"->45;case "bat"->46;case "breeze"->47;default->-1;};}
 static int[] shades={0x4f896c,0xcfbfa1,0x53752e,0x261834,0xcacadc,0xb6b8bf,0xa43f20,0xa0adbf,0xa26034,0x625766,0x6a377a,0xb26353,0x392340,0x434456,0x154253,0x72482c,0x884022,0xef9280,0xe6ddb9,0xf6e2ce,0x847575,0xc57637,0xdf692a,0x88472d,0xbd8668,0xe4e1dd,0xe3e0d9,0xdecfa9,0xe2c495,0xd18d4e,0xb67c53,0x9c3829,0x74aa31,0xec992d,0x58acf5,0xf593b2,0x321f40,0x548130,0x6199c5,0xd73019,0x624f53,0x994034,0x80e239,0x3e776c,0xd5e9f8,0xc57437,0x483249,0x79b6e1};
 static int fur(String s,int j){int co=shades[j];
 if(s.contains("shulker"))return color(stem(s),0x926395);
 if(s.contains("sulfur"))return 0xf3cb43;
 if(s.contains("wolf")){String[] types={"ashen","rusty","woods","chestnut","snowy","striped","black","spotted"};for(int u=0;u<8;u++)if(s.contains(types[u]))return new int[]{0x525a6b,0xb85125,0x946142,0x642e23,0xe1e0e1,0xc49b61,0x2a2331,0xb99974}[u];}
 if(s.contains("cold")||s.contains("snow_")||s.endsWith("_snow"))return mix(co,0xcae8ff,.58);
 if(s.contains("warm"))return mix(co,0xea9030,.43);
 if(s.contains("cat/")){if(any(s,"persian white ragdoll"))return 0xf0e1c4;if(any(s,"british jellie tabby"))return 0x918a8b;if(s.contains("siamese"))return 0xb48c6a;}
 if(any(s,"black white gray blue yellow red brown gold cyan creamy darkbrown chestnut"))return s.contains("darkbrown")?0x472520:s.contains("creamy")?0xebcb90:s.contains("chestnut")?0xbb542e:s.contains("gold")?0xeeb137:color(stem(s),co);
 if(any(s,"husk parched wild"))return 0xb99563;if(any(s,"drowned oxidized glow_squid"))return 0x2a9f98;if(s.contains("weathered"))return 0x899456;if(s.contains("exposed"))return 0xa5794d;
 if(any(s,"zoglin zombie_horse zombie_nautilus zombified"))return 0x8e934c;if(any(s,"skeleton_horse elder"))return 0xc3b99f;
 if(s.contains("angry")||s.contains("charging"))return 0xc0341b;if(s.contains("stray"))return 0x84a8be;if(any(s,"invulnerable happy_ghast"))return 0xcfdefa;
 if(s.contains("bogged"))return 0x77954f;if(s.contains("witch"))return 0x824494;
 if(s.contains("panda")&&s.contains("lazy"))return 0xbababf;
 if(s.contains("squid"))return 0x254979;if(s.contains("fish/"))return s.contains("salmon")?0xca5547:s.contains("tropical")?0xefedf3:s.contains("puffer")?0xffbe48:0x92805c;
 return co;}
 static boolean isHead(String model,Part q){String z=stem(q.name);if(model.equals("chicken_baby"))return z.equals("body")&&q.i==0;
 if(model.equals("piglin_baby")||model.equals("zombified_piglin_baby")||model.equals("frog"))return z.equals("head")&&q.i==1;
 if(z.equals("head_r1"))return true;if(model.equals("ender_dragon"))return z.equals("head")&&q.i==1;
 if(model.equals("goat"))return z.equals("nose");if(model.equals("goat_baby"))return z.equals("HeadMain");
 if(model.startsWith("llama"))return z.equals("head")&&q.i==1;
 if(q.i!=0)return false;
 if(one(z,"head real_head head_cube left_head right_head center_head"))return true;
 if(any(model,"sulfur_cube")||model.equals("slime"))return z.equals("cube");
 if(any(model,"silverfish endermite"))return z.equals("segment0");
 return any(model,"ghast bee squid strider tropical nautilus tadpole pufferfish")&&z.equals("body");}
 static BufferedImage portrait(int j,int co,String s){BufferedImage v=copy(ff[j]);if(shades[j]!=co)v=tone(v,co,any(s,"white black")?.82:.61);
 if(any(s,"sleep lazy")){Graphics2D d=ctx(v);for(int x:new int[]{65,190}){disc(d,x,94,35,col(co));line(d,x-21,94,x,100,6,0x251827);line(d,x,100,x+21,94,6,0x251827);}d.dispose();}
 if(any(s,"angry aggressive charging")){Graphics2D d=ctx(v);for(int x:new int[]{65,191})halo(d,x,91,42,0xff2404,255);d.dispose();}
 return v;}
 static BufferedImage material(int j,int co){
 BufferedImage s=switch(j){case 2,15->n[5];case 0,11,17,29,35,38,40,41->skins[5];case 1,44->skins[7];case 3,12,13,46->skins[6];case 4,5,34,47->n[9];case 6->k[14];case 7,45->skins[9];case 14,36->skins[12];case 19,39->skins[4];case 18,25,26,27,28->skins[1];case 16,23,24,30,31,33->skins[2];case 32,37,43->skins[3];case 42->n[14];default->skins[0];};
 return dye(s,co,j==6||j==14?1.18:.68);}
 static int faces=0;
 static void drawMob(String s,Info info,String model,int j)throws Exception{
 int co=fur(s,j),v=id(s,17);if(s.contains("shooting"))j=5;
 int scale=info.w()>=128?8:16;int W=info.w()*scale,H=info.h()*scale;
 boolean person=j<=1||j==8||j==9||j==10||j==11;
 BufferedImage base=material(j,co),portrait=portrait(j,co,s);int cloth=new int[]{0xa92e26,0x2f6654,0x416296,0x773b5b,0x88492e,0x294351,0x316568}[id(s.replace("_baby",""),7)];
 if(j==0)cloth=0x304c6c;if(j==1)cloth=0x5d4934;
 boolean profession=s.contains("profession/"),badge=s.contains("profession_level"),type=any(s,"/type/ /baby/"),glow=any(s,"_eyes _heart _bioluminescent _pulsating"),overlay=any(s,"_overlay _outer_layer collar markings _wool crackiness _pattern_ _armor _ropes")||profession||badge||type||glow;
 BufferedImage vest=dye(skins[person?8:9],cloth,1.03),leather=dye(skins[10],0x723e2a,.9),wool=grade(skins[1],215,30,0);
 BufferedImage skin=img(W,H);Graphics2D d=ctx(skin);boolean drew=false;
 boolean hit=false;
 String uv=model;
 if(s.contains("_wool"))uv=model+(s.contains("undercoat")?"#wool_undercoat":"#wool");
 if(model.equals("slime")){var outside=layout.get("slime#outer");if(outside!=null)for(var q:outside){int a1=(int)(q.l*W),a2=(int)(q.t*H);d.drawImage(faded(base,.25),a1,a2,(int)(q.r*W)-a1,(int)(q.b*H)-a2,null);}}
 var parts=layout.getOrDefault(uv,layout.get(model));
 for(int pass=0;pass<2;pass++)for(Part q:parts){
 String z=stem(q.name);int x=(int)round(q.l*W),y=(int)round(q.t*H),w=(int)round(q.r*W)-x,h=(int)round(q.b*H)-y;
 if(w==0||h==0||x>=W||y>=H)continue;boolean head=isHead(model,q),front=q.side.equals("front"),side=one(q.side,"east west");
 boolean body=one(z,"body upper_body chest cube shell bone robe jacket right_chest left_chest"),leg=z.contains("leg"),arm=z.contains("arm"),eye=z.endsWith("eye");
 if((head&&front)!=(pass==1))continue;
 if(any(z,"hat jacket pants sleeve cloak")&&!type&&!profession)continue;
 if(overlay){
 if(glow){if(head&&front&&s.contains("eyes")){for(double r:new double[]{.275,.725}){int u=x+(int)(r*w),t=y+(int)(h*.35);halo(d,u,t,w*.125,j==3||j==12?0xe642ff:j==36?0xff290a:0x6defff,234);}drew=true;}
 else if(body&&front&&!s.contains("eyes")){int off=s.contains("_1")?-1:s.contains("_2")?1:0;halo(d,x+w*(.5+.28*off),y+h*.43,w*.34,0x35feef,239);drew=true;}continue;}
 if(badge){if(z.equals("body")&&front){crest(d,x+w*3/4,y+h*2/3,max(5,w/8),jewel(s));drew=true;}continue;}
 if(profession||type){if((body||arm||leg)&&!z.equals("jacket")&&(!profession||!leg)){d.drawImage(profession?leather:vest,x,y,w,h,null);
 if(front&&body){crest(d,x+w/2,y+h/3,max(5,w/6),cloth);if(profession)d.drawImage(iconOf(new String[]{"book","iron_sword","carrot","bread","emerald","diamond_pickaxe","iron_axe","wheat","leather","iron_ingot","shears","iron_helmet","arrow","apple","water_bucket"}[id(stem(s),15)]),x+w/4,y+h/3,w/2,w/2,null);}drew=true;}continue;}
 if(s.contains("collar")){if(body||head&&q.side.equals("base")){box(d,x,y,w,h/4,0xfffafa);if(front)facet(d,x+w/3,y,w/3,h/3,0xfbfbfb);drew=true;}continue;}
 if(s.contains("_wool")){if(head&&front)continue;d.drawImage(wool,x,y,w,h,null);drew=true;continue;}
 if(any(s,"_armor _ropes")){if(!head||!front){d.setColor(rgba(0x56befd,140));d.setStroke(new BasicStroke(max(1,w/24)));d.drawRect(x+3,y+3,max(2,w-6),max(2,h-6));drew=true;}continue;}
 if(any(s,"overlay outer_layer")){if((body||leg||arm)&&!z.equals("hat")){d.drawImage(faded(vest,.8),x,y,w,h,null);drew=true;}continue;}
 if(s.contains("crackiness")){if(body||arm||leg){for(int i=1;i<=(s.contains("high")?4:s.contains("low")?1:2);i++){line(d,x+w*i/6,y,x+w*i/5,y+h/2,w*.025,0x21182b);line(d,x+w*i/5,y+h/2,x+w*i/8,y+h,w*.025,0x271f29);}drew=true;}continue;}
 if(body||leg||head&&!front){d.setClip(x,y,w,h);int color=s.contains("black")?0x271524:0xfff9ea;for(int i=0;i<6+v;i++){d.setColor(rgba(color,216));d.fillOval(x+rnd(w)-w/9,y+rnd(h)-h/9,w/4+1,h/5+1);}d.setClip(null);drew=true;}continue;}
 if(head&&front){int hh=model.startsWith("llama")?min(h,w*3/2):h;
 d.drawImage(base,x,y,w,h,null);d.drawImage(portrait,x,y,w,hh,null);hit=true;drew=true;continue;}
 BufferedImage mat=base;
 if(person&&body)mat=vest;if(person&&leg)mat=j==1?base:leather;if(person&&arm&&j!=1)mat=vest;
 if(z.contains("horn")||z.contains("tusk")||z.contains("tooth"))mat=skins[7];
 if(z.contains("ear"))mat=tone(base,0xc77565,.47);
 if(s.contains("bee")&&body&& !front)mat=fn(base,(xx,yy,p)->yy/50%2==1?light(p,.26):p);
 if(j==26&&(leg||arm))mat=grade(base,40,12,.21);
 if(j==16&&!head)mat=fn(base,(xx,yy,p)->sin(xx*.04+sin(yy*.06))+cos(yy*.029+xx*.035)>1?mix(p,0xfddfb8,.81):p);
 if(any(z,"wing fin gills feather")&&j!=12)mat=faded(dye(skins[4],co,.8),.8);
 if(j==42&&s.contains("outer"))mat=faded(base,.34);
 if(model.equals("magma_cube")&&front&&z.matches("cube[0-7]")){int row=num(z);mat=cut(portrait,0,row*32,256,32);hit=true;}
 if(any(z,"nose mouth beak")||stem(q.name).equals("head")&&q.i==1&&one(""+j,"11 16 17 21 26")||z.equals("real_head")&&q.i==3){mat=cut(portrait,65,112,126,102);}
 if(eye)mat=cut(portrait,35,53,64,65);
 d.drawImage(mat,x,y,w,h,null);drew=true;
 if(person&&body&&front&&w>=40){int r=w/8;box(d,x,y+(int)(h*.72),w,max(2,h/9),0x543020);crest(d,x+w/2,y+h*3/4,r,0xf4af41);crest(d,x+w/2,y+h/4,r,0x48ceeb);}
 if(leg&&h>38&&!person&&j!=36){box(d,x,y+h*4/5,w,h-h*4/5,grad(y+h*4/5,h/5,light(co,.6),light(co,.36)));}
 if(head&&side&&!person&&j!=2&&j!=3&&j!=36&&j!=14&&j!=15&&j!=7&&j!=34&&j!=13){
 int sz=min(w,h)/4;int pos=q.side.equals("west")?x+w-sz-1:x+1;if(sz>0&&one(""+j,"23 38 39 29 28 31 43 37"))d.drawImage(cut(portrait,36,55,64,68),pos,y+h/5,sz,sz,null);}
 }
 d.dispose();if(!drew)System.out.println("empty "+s+" "+model);if(!hit&&!overlay&&!s.contains("magmacube"))System.out.println("NO FACE "+s+" "+model);
 if(hit)faces++;
 add(s,skin);}
 static void creatures()throws Exception{
 for(String line:Files.readAllLines(Path.of("layout.tsv"))){String[] p=line.split("\t");String name=p[0].replace("#main","");layout.computeIfAbsent(name,e->new ArrayList<>()).add(new Part(p[1],Integer.parseInt(p[2]),p[3],Double.parseDouble(p[4]),Double.parseDouble(p[5]),Double.parseDouble(p[6]),Double.parseDouble(p[7])));}
 for(var e:all.entrySet()){String s=e.getKey();if(!s.startsWith("entity/")||e.getValue().old()||any(s,"_beam fireball _wind _stinger /llama_spit /shulker_bullet dragon_exploding /evoker_fangs"))continue;String m=model(s);int j=face(m);if(j>=0&&layout.containsKey(m)&&!any(s,"entity/shield/ entity/banner/ entity/equipment/"))drawMob(s,e.getValue(),m,j);}
 System.out.println("Face layouts "+faces);}
 public static void main(String[] args)throws Exception{initAll();creatures();}
}
