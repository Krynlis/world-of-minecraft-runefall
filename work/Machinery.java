import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Machinery extends Fields {
 static BufferedImage rail(String s){BufferedImage o=img();Graphics2D d=ctx(o);boolean curve=s.endsWith("corner");if(curve){d.translate(256,256);
 for(int j=0;j<5;j++){d.rotate(-pi/10);box(d,0,-225,26,187,0x844427);rim(d,0,-225,26,187,6,0x944827);}d.setTransform(new AffineTransform());
 for(int r:new int[]{58,198}){d.setColor(col(0x34273a));d.setStroke(new BasicStroke(30));d.drawArc(256-r,256-r,r*2,r*2,90,90);d.setColor(col(0xbaad97));d.setStroke(new BasicStroke(17));d.drawArc(256-r,256-r,r*2,r*2,90,90);}}
 else{for(int j=14;j<256;j+=64){box(d,13,j,229,32,0x874526);rim(d,13,j,229,32,6,0xb97132);}
 for(int x:new int[]{38,193}){int co=s.startsWith("powered")?0xf9bb42:0xa8a5ae;box(d,x,0,26,256,new GradientPaint(x,0,col(light(co,1.7)),x+26,0,col(light(co,.41))));for(int j=29;j<256;j+=64)stud(d,x+13,j,6);}
 if(!s.equals("rail")){if(s.startsWith("detector")){box(d,69,55,119,145,0x776b6a);rim(d,69,55,119,145,10,0x434658);}for(int j=24;j<256;j+=67)facet(d,108,j-14,40,40,s.endsWith("_on")?0xff4728:0x681b29);}}
 d.dispose();return o;}
 static BufferedImage thin(String s){
 if(s.contains("rail"))return rail(s);
 int co=s.contains("copper")?copper(s):0x898699;BufferedImage o=img();Graphics2D d=ctx(o);
 if(s.equals("ladder")||s.contains("scaffolding")){for(int x:new int[]{25,198}){box(d,x,0,30,256,0xae6334);rim(d,x,0,30,256,7,0xba7843);}
 for(int y=16;y<254;y+=64){box(d,12,y,232,28,0xb87133);rim(d,12,y,232,28,6,0xdd914a);for(int x:new int[]{40,211})stud(d,x,y+14,6);}}
 else if(s.contains("bars")||s.contains("grate")){for(int i=25;i<256;i+=64){box(d,i,0,18,256,co);rim(d,i,0,18,256,6,co);}
 for(int i=25;i<256;i+=s.endsWith("bars")?181:64){box(d,0,i,256,18,co);rim(d,0,i,256,18,6,co);for(int j=34;j<256;j+=64)stud(d,j,i+9,5);}}
 else if(s.endsWith("chain")){for(int i=-24;i<262;i+=51){d.setColor(col(0x2a2335));d.setStroke(new BasicStroke(16));d.drawRoundRect(109,i,38,72,37,29);d.setColor(col(co));d.setStroke(new BasicStroke(9));d.drawRoundRect(109,i,38,72,37,29);}}
 else if(s.equals("cobweb")){for(int j=0;j<9;j++){d.rotate(2*pi/9,128,128);line(d,128,128,128,-68,4,0xc8d7e3);for(int i=22;i<173;i+=29)line(d,128,128-i,128+(int)(i*.643),128-(int)(i*.766),3,0xe7dada);}}
 else if(s.startsWith("redstone_dust")){boolean dot=s.endsWith("dot");
 if(s.endsWith("line1"))d.rotate(pi*.5,128,128);
 if(dot||s.endsWith("overlay")){facet(d,76,76,104,104,0xffeee6);if(!dot){d.setComposite(AlphaComposite.Clear);d.fillRect(0,0,256,256);d.setComposite(AlphaComposite.SrcOver);line(d,102,127,116,111,4,0xff9f6b);}}
 else{line(d,128,0,128,256,35,0x777777);line(d,125,0,125,256,18,0xfcefee);for(int y=24;y<257;y+=65)facet(d,106,y-15,44,37,0xfaf9e6);}}
 else if(s.equals("tripwire")){line(d,128,0,128,256,7,0xb9c2c9);line(d,0,128,256,128,6,0xdedbc8);}
 else if(s.equals("stonecutter_saw")){for(int j=0;j<18;j++){d.rotate(pi/9,128,128);poly(d,0xb3bdd7,103,34,132,5,160,40);}disc(d,128,128,102,grad(22,208,0xe6e1d9,0x646079,0x282132));ring(d,128,128,63,7,0xd8b963);stud(d,128,128,22);}
 else return null;d.dispose();return o;}
 static BufferedImage decor(String s){
 int co=color(s,0xb77457);if(s.endsWith("_sign")||s.endsWith("_shelf"))return dye(n[4],woodColor(s),s.endsWith("_shelf")?.87:.5);
 if(s.contains("_bed_")||s.startsWith("bed_")||s.contains("straw_bed")){if(s.contains("straw"))return k[10];
 BufferedImage o=dye(skins[s.contains("up")?8:11],co,.8);
 if(s.contains("head_up")){paste(o,border(dye(skins[1],0xf6e6c6,.4),0xf1be83),17,8,222,109);}
 else if(!s.contains("up"))paste(o,n[4],0,123,256,133);return o;}
 if(s.contains("candle")){BufferedImage o=dye(n[9],s.startsWith("candle")?0xf4cb97:co,.39);Graphics2D d=ctx(o);box(d,112,0,32,93,s.endsWith("lit")?0xffcb43:0x30222b);d.dispose();return o;}
 if(s.contains("shulker_box"))return dye(skins[6],s.equals("shulker_box")?0x924ea7:co,.78);
 if(s.contains("copper_lantern"))return tone(src("copper_lantern"),copper(s),.52);
 if(s.contains("copper_bulb")){BufferedImage o=panel(copper(s));Graphics2D d=ctx(o);d.drawImage(s.contains("lit")?k[13]:dye(k[13],0x592f28,.77),40,40,176,176,null);rim(d,34,34,188,188,14,copper(s));if(s.contains("powered"))crest(d,128,130,38,0xf52922);d.dispose();return o;}
 if(s.contains("lightning_rod"))return dye(skins[14],s.endsWith("_on")?0xff8e43:copper(s),.6);
 if(any(s,"beacon conduit")){BufferedImage o=sigil(tech[14],0x39f6e4,true);return s.equals("beacon")?faded(o,.93):o;}
 if(s.contains("slime_block"))return faded(dye(n[14],0x79ce4c,.55),.71);
 if(s.contains("sculk")){BufferedImage o=copy(skins[12]);if(any(s,"catalyst shrieker"))o=edge(dye(skins[7],0xd0c7a2,.8),o,89,false,false);
 if(any(s,"vein tendril"))return through(s.contains("tendril")?dye(src("short_grass"),s.contains("inactive")?0x205065:0x2ce6bb,1.4):o,79);
 if(any(s,"_top _input"))return sigil(o,s.contains("summon")?0x75eeed:0x196581,true);if(s.endsWith("bottom"))return dye(o,0x162634,.61);return o;}
 if(s.contains("reinforced_deepslate"))return border(src("deepslate"),0xa1a3a2);
 if(s.contains("end_portal_frame")||s.contains("respawn_anchor")){boolean off=s.contains("off")||s.endsWith("0");BufferedImage o=sigil(s.contains("anchor")?n[13]:k[12],off?0x3e214c:s.contains("anchor")?0x9944fe:0x08d5bc,true);
 if(s.contains("side")){Graphics2D d=ctx(o);for(int j=0;j<4;j++)facet(d,38+46*j,196,40,42,j<num(s)?0xffc235:0x49405b);d.dispose();}return o;}
 if(s.startsWith("anvil")||s.contains("anvil_top"))return cracks(panel(0x554f60),s.contains("damaged")?8:s.contains("chipped")?4:0);
 if(any(s,"bell_ end_rod heavy_core"))return panel(s.contains("bell")?0xe9ab41:s.contains("core")?0x474160:0xfff1ba);
 if(any(s,"cauldron hopper brewing_stand grindstone"))return panel(s.contains("grind")?0x898592:s.endsWith("inside")||s.endsWith("inner")?0x302839:0x494455);
 if(s.startsWith("piston"))return s.contains("sticky")?border(dye(tech[5],0x85cb3e,.66),0xa26946):s.endsWith("top")?border(n[4],0x838295):s.endsWith("side")?edge(tech[9],n[4],61,false,false):skins[14];
 if(s.startsWith("observer")){if(s.contains("front"))return sigil(skins[14],0x76aada,true);if(s.contains("back"))return sigil(skins[14],s.endsWith("on")?0xf21823:0x481325,true);
 BufferedImage o=copy(skins[14]);Graphics2D d=ctx(o);arrow(d,88,96);d.dispose();return o;}
 if(any(s,"dispenser dropper"))return s.startsWith("drop")?tone(tech[8],0x8e6e52,.23):tech[8];
 if(any(s,"repeater comparator daylight")){boolean on=s.endsWith("_on");BufferedImage o=panel(s.contains("daylight")?s.contains("inverted")?0x425584:0xd9ab74:0xb6abac);if(s.contains("daylight"))return repeat(o,3,3);
 Graphics2D d=ctx(o);line(d,128,33,128,214,21,on?0xfe3d23:0x832222);for(int x:s.contains("comparator")?new int[]{56,194}:new int[]{128})crest(d,x,184,30,on?0xff4229:0x551b14);d.dispose();return o;}
 if(s.startsWith("tnt"))return s.endsWith("side")?tech[11]:repeat(dye(k[8],s.endsWith("top")?0xd14225:0x77231c,.8),4,4);
 if(s.startsWith("target")){BufferedImage o=copy(k[10]);Graphics2D d=ctx(o);for(int i=5;i>0;i--)disc(d,128,128,21*i,col(i%2==1?0xb82529:0xe9d5a5));d.dispose();return o;}
 if(s.startsWith("crafter")){BufferedImage o=s.contains("top")?src("crafting_table_top"):tech[9];return border(o,s.endsWith("triggered")?0xd82517:s.endsWith("crafting")?0xfbe156:0x764431);}
 if(any(s,"chiseled_bookshelf")){if(s.endsWith("side")||s.endsWith("top"))return n[4];BufferedImage o=copy(n[4]);Graphics2D d=ctx(o);for(int i=0;i<6;i++){int x=i%3*85,y=i/3*128;box(d,x,y,86,128,0x331c23);if(s.endsWith("occupied"))d.drawImage(k[4],x,y,x+85,y+128,18+i*31,27,64+i*31,218,null);rim(d,x,y,85,128,8,0x914729);}d.dispose();return o;}
 if(any(s,"jukebox note_block")){if(s.endsWith("top")){BufferedImage o=copy(n[4]);Graphics2D d=ctx(o);box(d,31,96,194,61,0x1e121b);rim(d,31,96,194,61,12,0xab7740);d.dispose();return o;}return s.contains("note")?tech[10]:tone(tech[10],0xae4336,.43);}
 if(any(s,"spawner vault")){boolean on=any(s,"_active _on _ejecting _reward");BufferedImage o=s.contains("vault")&&s.contains("front")?tech[13]:tech[12];if(s.contains("side")||s.equals("spawner"))o=fn(o,(x,y,p)->l(p)<37||b(p)>red(p)*1.8?0:p);
 if(any(s,"bottom top"))o=tech[9];int c=s.contains("ominous")?0x2884db:0xec7924;return tone(o,on?c:0x595269,on?.36:.52);}
 if(any(s,"jigsaw command_block structure_block test_ debug")){int c=s.contains("chain")?0x3bb7a2:s.contains("repeating")?0x8542b8:s.contains("command")?0xd0794b:colors[id(s,16)];return sigil(dye(tech[9],c,.76),colors[id(s,15)],s.contains("front"));}
 if(any(s,"stonecutter_ cartography_ fletching_ loom_ lectern_ composter_ flower_pot tripwire_hook lever item_frame")){if(s.contains("pot"))return dye(k[2],0x9b442e,.62);
 if(s.contains("compost")&&any(s,"ready _compost"))return src("podzol_top");
 if(s.startsWith("stonecutter"))return s.endsWith("top")?skins[14]:src("stone_bricks");
 if(s.endsWith("frame"))return border(n[4],s.contains("glow")?0xffc14b:0x663121);
 if(s.contains("loom"))return s.endsWith("front")?border(skins[8],0x9c5e2e):n[4];
 if(s.contains("lectern"))return border(n[4],0x8e4730);
 if(s.startsWith("cartography"))return place(n[4],iconOf("filled_map"),21,14,214,214);
 if(s.startsWith("fletching"))return place(n[4],iconOf("arrow"),31,31,191,191);
 return n[4];}
 return null;}
 static void blocks()throws Exception{
 for(var entry:all.entrySet()){String s=entry.getKey();if(!s.startsWith("block/")||entry.getValue().old())continue;String shortKey=stem(s);BufferedImage f=food(shortKey);if(f==null)f=thin(shortKey);if(f==null)f=effects(shortKey);if(f==null)f=decor(shortKey);if(f==null)f=foliage(shortKey);if(f==null){System.out.println("Missing "+s);continue;}
 if(entry.getValue().h()>entry.getValue().w()){if(shortKey.contains("fire")&&!shortKey.contains("log")){
 BufferedImage strip=img(256,256*8);for(int i=0;i<8;i++){double t=pi*i/4;BufferedImage base=f;paste(strip,fn(f,(x,y,p)->base.getRGB((int)max(0,min(255,x+11*sin(t+y*.031)*(1-y/256.))),max(0,min(255,(int)(y+7*sin(t+x*.05)))))),0,i*256,256,256);}sequence(s,strip,2);}
 else sequence(s,strip(f,4,.21),5);}
 else add(s,f);}}
 public static void main(String[] args)throws Exception{initAll();blocks();}
}
