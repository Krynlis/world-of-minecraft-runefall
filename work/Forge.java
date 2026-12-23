import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Forge extends Workshop {
 static String[] oreTypes="coal iron copper gold diamond emerald redstone lapis quartz netherite".split(" ");
 static int[] ores={0x242336,0xe3b796,0xdf7745,0xffb521,0x24e1ec,0x19ce72,0xf71f36,0x285cd9,0xffe6d6,0x584261};
 static void crystal(Graphics2D d,int x,int y,int size,int co,double angle){
 AffineTransform t=d.getTransform();d.translate(x,y);d.rotate(angle);d.scale(size/18.,size/18.);
 int dark=light(co,.32),shade=light(co,.59),lit=mix(co,0xfffce6,.48),glint=mix(co,0xffffff,.84);
 poly(d,0x20182a,-17,9,-14,-13,-2,-25,13,-15,17,8,7,18,-7,19);poly(d,dark,-14,8,-11,-12,-2,-21,10,-13,14,7,6,15,-6,16);
 poly(d,shade,-13,8,-11,-12,-3,-9,-5,13);poly(d,co,-3,-9,10,-12,6,9,-5,13);poly(d,light(co,.81),6,9,10,-12,14,6,6,15);
 poly(d,lit,-11,-12,-2,-21,10,-12,-3,-9);poly(d,glint,-11,-12,-2,-21,-4,-12);poly(d,lit,-5,13,6,9,2,13);line(d,-3,-9,-5,10,1.1,lit);d.setTransform(t);}
 static BufferedImage vein(BufferedImage stone,int i){
 BufferedImage o=copy(stone);Graphics2D d=ctx(o);Random ran=new Random(i*157+3);
 for(int[] at:new int[][]{{52,74},{140,42},{171,143},{76,189},{217,216}}){
 int x=at[0]+ran.nextInt(20)-10,y=at[1]+ran.nextInt(20)-10,sz=13+ran.nextInt(10);
 int co=ores[i];halo(d,x,y,sz*2.7,0x11091d,246);
 for(int j=0;j<3;j++){int u=x+(j-1)*sz,v=y+(j==1?-8:7);crystal(d,u,v,j==1?sz:sz*2/3,(i==2&&j==0)?0x43b09a:co,ran.nextDouble()*.64+.32);}
 if(i==4||i==5||i==6)halo(d,x,y-7,sz*2,co,59);}
 d.dispose();return o;}
 static BufferedImage sigil(BufferedImage base,int co,boolean gem){
 BufferedImage o=plate(base,0x675870);Graphics2D d=ctx(o);
 for(int i=0;i<4;i++){poly(d,0x2d2332,10,10,93,10,68,31,53,28,30,51,31,68,10,93);poly(d,0xc79954,15,15,79,15,66,23,48,22,22,48,23,66,15,79);
 stud(d,26,26,8);line(d,72,49,128,26,9,0x281f33);line(d,72,47,128,24,4,0xe9b968);line(d,128,26,184,49,9,0x281f33);line(d,128,24,184,47,4,0xac7041);d.rotate(pi/2,128,128);}
 facet(d,42,42,172,172,0xa67646);facet(d,52,52,152,152,0x2c2641);
 if(gem){halo(d,128,128,93,co,144);crystal(d,128,131,49,co,0);}
 else{facet(d,80,68,96,120,co);facet(d,98,94,60,68,0x282534);facet(d,112,107,32,42,co);}
 d.dispose();return o;}
 static void mining()throws Exception{
 for(int i=0;i<10;i++){String key=oreTypes[i];int co=ores[i];
 if(i<8)for(String pre:new String[]{"","deepslate_"})block(pre+key+"_ore",vein(get(pre.isEmpty()?"stone":"deepslate"),i));
 if(i==3||i==8)block("nether_"+key+"_ore",vein(get("netherrack"),i));if(i==8)continue;
 if(i>0&&i<4)block("raw_"+key+"_block",dye(n[10],co,1.1));
 if(i==1)co=0xc6cbdd;
 BufferedImage base=plate(dye(i==0?n[12]:i>3?n[13]:k[2],co,.8),co);
 if(i>0){Graphics2D d=ctx(base);for(int x:new int[]{21,234})for(int y:new int[]{21,234})stud(d,x,y,8);d.dispose();}
 block(key+"_block",base);}
 block("gilded_blackstone",vein(get("blackstone"),3));block("ancient_debris_top",dye(k[8],0x725349,.98));block("ancient_debris_side",dye(n[11],0x76504a,1.1));
 doors(13,"iron",0xa3a5b2,repeat(get("iron_block"),4,1));
 String[] states={"","exposed_","weathered_","oxidized_"};int[] rust={0xc77143,0xa07853,0x599a77,0x40947f};
 for(int i=0;i<4;i++){String pre=states[i];int co=rust[i];BufferedImage s=i==0?get("copper_block"):block(pre+"copper",plate(dye(k[2],co,.78),co));
 block(pre+"cut_copper",repeat(s,2,2));block(pre+"chiseled_copper",sigil(s,co,false));doors(14,pre+"copper",co,repeat(s,4,1));}
 String[] chisels={"stone_bricks","quartz_block","deepslate","nether_bricks","polished_blackstone","sandstone","red_sandstone","tuff","tuff_bricks","sulfur","cinnabar","resin_bricks"};
 for(String key:chisels){BufferedImage st=get(key+(key.equals("quartz_block")?"_side":""));block("chiseled_"+key,sigil(st,key.contains("nether")?0xf86824:key.contains("sand")?0x29b0b2:0xb9a687,false));}
 block("chiseled_quartz_block_top",sigil(get("quartz_block_top"),0xf3eecc,false));block("chiseled_tuff_top",sigil(get("tuff"),0x7d8c86,true));block("chiseled_tuff_bricks_top",sigil(get("tuff_bricks"),0x8c9186,true));
 block("enchanting_table_bottom",get("obsidian"));block("enchanting_table_top",sigil(get("red_wool"),0x21dfed,true));
 BufferedImage side=copy(get("obsidian"));Graphics2D d=ctx(side);d.drawImage(get("red_wool"),0,64,256,28,null);line(d,0,92,255,92,6,0xe3b952);for(int x:new int[]{25,231})facet(d,x-24,63,48,66,0x27e4ec);d.dispose();block("enchanting_table_side",side);
 block("lodestone_top",sigil(get("smooth_stone"),0x988be1,true));block("lodestone_side",plate(get("stone_bricks"),0xb8a5ae));block("sea_lantern",plate(dye(k[13],0xc2faec,.48),0x6ab6ae));
 for(String key:new String[]{"ochre","verdant","pearlescent"}){int co=key.equals("ochre")?0xf6c764:key.equals("verdant")?0x9fe5a9:0xefbbeb;block(key+"_froglight_side",dye(k[13],co,.63));block(key+"_froglight_top",dye(n[13],co,.64));}
 block("redstone_lamp",plate(dye(k[13],0x653534,.87),0x42303c));block("redstone_lamp_on",plate(k[13],0x633636));block("bone_block_top",dye(k[8],0xe8dfb8,.45));block("bone_block_side",dye(transpose(n[11]),0xe1d7bc,.24));
 block("smithing_table_side",plate(get("dark_oak_planks"),0x403752));block("smithing_table_bottom",get("dark_oak_planks"));block("smithing_table_top",plate(dye(k[2],0x3a3644,.8),0x342b39));block("smithing_table_front",grade(k[7],72,31,.54));
 }
 static void anim(String name,int time)throws Exception{json("assets/minecraft/textures/block/"+name+".png.mcmeta","{\"animation\":{\"frametime\":"+time+",\"interpolate\":true}}");}
 static void magic()throws Exception{
 for(String type:new String[]{"water_still","water_flow","lava_still","lava_flow","nether_portal"}){
 boolean water=type.startsWith("water"),portal=type.startsWith("nether"),flow=type.endsWith("flow");int sz=flow?256:128,frames=16;
 BufferedImage sheet=img(sz,sz*frames);
 for(int j=0;j<frames;j++){double t=pi*2*j/frames;
 for(int y=0;y<sz;y++)for(int x=0;x<sz;x++){
 double u=x*pi/64,v=y*pi/64-(flow?t:0);
 double q=sin(2*u+sin(2*v+t)+t)+.64*cos(v*3-t+sin(u*2))+.28*sin(5*u+3*v+t)+.3*cos(6*v+sin(u+t)*2);
 double p=sin(3*v+sin(2*u+t)+sin(2*v-t)*.5)+.52*cos(4*v+3*u+sin(t-v));
 int color;
 if(water){double mask=pow(sat(1-abs(q-.2)*1.95),3)*sat(.4+.56*p);double z=179+11*p+6*q+63*mask;color=alpha(rgb(z*.88,z,z*1.12),c(142+60*mask+12*p));}
 else if(portal){double a=p+.45*q;int c1=ramp(a,0x270643,0x7824b9,0xf196ff);color=alpha(mix(c1,0xf492ff,.48*pow(sat(1-abs(q+.3)),5)),205);}
 else{int xx=floorMod((int)(u*128/pi+q*7),256),yy=floorMod((int)(v*128/pi+p*9),256);int tex=k[13].getRGB(xx,yy);color=rgb(255,87+35*p+q*15+.41*g(tex),11+max(0,p*28)+.18*b(tex));}
 sheet.setRGB(x,y+j*sz,color);}}
 block(type,sheet);anim(type,flow?2:3);}
 for(String type:new String[]{"magma","prismarine","sea_lantern","furnace_front_on","blast_furnace_front_on","smoker_front_on"}){
 BufferedImage src=get(type);BufferedImage strip=img(256,1024);Graphics2D d=ctx(strip);
 for(int j=0;j<4;j++){double f=sin(j*pi/2);d.drawImage(fn(src,(x,y,p)->type.equals("prismarine")?mix(p,f>0?0x3bc3a2:0xad639c,.17*abs(f)):light(p,1+f*(type.equals("sea_lantern")?.08:.18*sat((red(p)-b(p))/120.)))),0,256*j,null);}
 d.dispose();write(tx+"block/"+type,strip);anim(type,type.equals("prismarine")?110:type.contains("front")?3:9);}
 }
 public static void main(String[] args)throws Exception{init();terrain();woodwork();variants();mining();magic();}
}
