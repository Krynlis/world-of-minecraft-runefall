import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class World extends Base {
 static BufferedImage[] n,k;
 static BufferedImage[] readTiles(String name,String plain,String hor,String vert)throws Exception{
 BufferedImage[] tiles=atlas(name,null,null);
 for(int j=0;j<16;j++){String s=""+Integer.toHexString(j);tiles[j]=tile(tiles[j],!plain.contains(s)&&!vert.contains(s),!plain.contains(s)&&!hor.contains(s));}return tiles;}
 static BufferedImage tintMap(int dry,int moist,int cold){
 return fn(img(),(x,y,p)->{double temp=1-x/255.,rain=1-y/255.;return alpha(mix(mix(dry,moist,pow(rain,.76)),cold,1-temp),255);});}
 static BufferedImage edge(BufferedImage ground,BufferedImage top,int depth,boolean grass,boolean overlay){
 BufferedImage o=img();for(int x=0;x<N;x++){double t=x*pi/128;
 double h=depth+9*sin(2*t+.45)+4*sin(5*t)+3*sin(7*t+2.1);
 if(grass)h+=15*(1-abs(sin(t*6+sin(t*3)*1.8)))+8*(1-abs(sin(t*13+1.6*sin(t*4))));
 for(int y=0;y<N;y++){
 double h2=y-h;int p=top.getRGB(x,(y+133)%N);
 if(grass)p=top.getRGB(x,(int)max(0,221-y*1.14));
 if(h2<0){if(grass)p=light(p,1.18-.46*y/h);else p=light(p,1-.28*exp(h2/4));if(!overlay&&grass)p=tint(p,0x83b947);}
 else p=overlay?0:light(ground.getRGB(x,y),1-.58*exp(-h2/13));o.setRGB(x,y,p);}}
 return o;}
 static BufferedImage mossy(BufferedImage src){return fn(src,(x,y,p)->{double u=x*pi/128,v=y*pi/128;
 double m=.22*sin(2*u+sin(2*v))+.22*cos(v*3+u)+.14*sin(6*u-2*v)+.14*sin(7*v-4*u)+.1*cos(u*21+v*5)+.1*(l(p)<61?1:0);
 return mix(p,light(k[15].getRGB(x,y),.51+l(p)/285),sat((m-.17)*5));});}
 static BufferedImage plate(BufferedImage src,int base){BufferedImage o=copy(src);Graphics2D d=ctx(o);rim(d,0,0,N,N,12,base);d.dispose();return o;}
 static BufferedImage cracks(BufferedImage src,int num){BufferedImage o=copy(src);Graphics2D d=ctx(o);
 for(int i=0;i<num;i++){int x=rnd(N),y=rnd(N),dx=rnd(13)-6;
 for(int j=0;j<8;j++){int u=x+dx+rnd(21)-10,v=y+rnd(12)+4;line(d,x+2,y,u+2,v,3,0x766e75);line(d,x,y,u,v,3-j*.26,0x201c2b);x=u;y=v;}}
 d.dispose();return o;}
 static void terrain()throws Exception{
 n=readTiles("nature","","4","5");k=readTiles("castle","01245678bc","a",""); 
 put("colormap/grass",tintMap(0xdac062,0x77d747,0x8ac4a2));
 put("colormap/foliage",tintMap(0xd8b84b,0x63d94b,0x74bca4));
 put("colormap/dry_foliage",tintMap(0xf4974d,0xc0ad62,0xd18d67));
 BufferedImage dirt=block("dirt",grade(blend(n[1],n[8],.31),102,20,.78)),top=block("grass_block_top",grade(n[0],185,36,.12));
 block("grass_block_side",edge(dirt,top,55,true,false));block("grass_block_side_overlay",edge(dirt,top,55,true,true));
 BufferedImage snow=block("snow",grade(n[9],219,16,.68));block("grass_block_snow",edge(dirt,snow,62,false,false));
 block("powder_snow",grade(flip(n[9],true,false),228,19,.48));block("sand",grade(n[8],206,16,.85));block("red_sand",pal(n[8],0x92351e,0xd07337,0xffcb74,1));
 BufferedImage path=block("dirt_path_top",grade(n[15],153,20,.78));block("dirt_path_side",edge(dirt,path,49,false,false));
 block("gravel",grade(n[10],126,30,.83));block("coarse_dirt",blend(dirt,dye(n[10],0x935839,.95),.39));
 block("rooted_dirt",blend(dirt,grade(n[5],100,30,.77),.43));block("mud",dye(n[1],0x453e4a,.56));block("packed_mud",dye(n[15],0x976c49,.45));
 block("clay",dye(n[9],0xa7afc7,.3));block("moss_block",k[15]);block("pale_moss_block",dye(k[15],0xb0b7ad,.51));
 String[] grounds={"podzol","mycelium","crimson_nylium","warped_nylium"};int[] colors={0x884a25,0x897492,0xa31c3a,0x209892};
 for(int i=0;i<4;i++){String key=grounds[i];BufferedImage s=dye(i==0?n[6]:k[15],colors[i],.8);
 block(key+(i<2?"_top":""),s);block(key+"_side",edge(i<2?dirt:n[12],s,63,false,false));}
 BufferedImage farm=fn(dirt,(x,y,p)->light(p,.87+.19*sin(x*pi/32)+.06*cos(x*pi/16)));
 block("farmland",farm);block("farmland_moist",grade(farm,62,18,.61));
 BufferedImage stone=block("stone",grade(n[2],124,19,.69));
 block("cobblestone",grade(n[3],110,32,.88));block("stone_bricks",grade(k[0],116,33,1));
 for(String type:new String[]{"cobblestone","stone_bricks"})block("mossy_"+type,mossy(get(type)));
 block("bricks",grade(k[1],109,27,.88));block("cracked_stone_bricks",cracks(get("stone_bricks"),6));
 block("andesite",grade(blend(n[2],n[10],.24),137,19,.38));
 block("diorite",pal(blend(n[10],n[2],.55),0x726f84,0xc7c5c6,0xfff8ea,.85));
 block("granite",pal(blend(n[12],n[10],.37),0x71322c,0xa56755,0xe5b68f,.89));
 String[] rocks={"andesite","diorite","granite","deepslate","blackstone","tuff","sulfur","cinnabar"};
 int[] shades={0x93949c,0xe0dcd2,0xab6956,0x414257,0x393348,0x68706e,0xd4bf52,0xac4037};
 block("deepslate",grade(n[11],68,19,.72));block("deepslate_top",grade(n[2],67,19,.54));block("cobbled_deepslate",dye(n[3],0x494356,1));
 block("blackstone",dye(n[12],0x352e40,.8));block("blackstone_top",dye(n[3],0x3e344a,.75));
 block("tuff",dye(blend(n[11],n[10],.36),0x66716a,.61));block("sulfur",dye(k[3],0xd4bd53,.65));block("cinnabar",dye(n[12],0xb2412c,.84));block("potent_sulfur",blend(get("sulfur"),k[13],.4));
 for(int i=0;i<rocks.length;i++){int co=shades[i];String key=rocks[i];block("polished_"+key,blend(dye(k[2],co,.56),get(key),.22));if(i>=3)block((i==4?"polished_":"")+key+"_bricks",dye(k[0],co,1.12));}
 block("deepslate_tiles",dye(k[1],0x363449,.85));block("bedrock",dye(blend(n[10],n[12],.67),0x363545,1.3));
 block("calcite",dye(n[2],0xe8e5de,.44));block("dripstone_block",dye(n[11],0x99765d,.6));block("basalt_side",dye(transpose(n[11]),0x505266,.96));
 block("basalt_top",dye(k[8],0x55556b,.74));block("polished_basalt_side",dye(transpose(get("stone")),0x555767,.64));block("polished_basalt_top",dye(k[2],0x666574,.65));block("smooth_basalt",dye(n[2],0x4c4958,.42));
 block("smooth_stone",dye(k[2],0xb3b6bc,.4));block("smooth_stone_slab_side",repeat(get("smooth_stone"),1,2));
 for(String pre:new String[]{"","red_"}){int co=pre.isEmpty()?0xedd197:0xc46637;
 block(pre+"sandstone",dye(k[3],co,.54));block(pre+"sandstone_bottom",dye(n[2],co,.57));block(pre+"sandstone_top",dye(n[8],co,.42));block("cut_"+pre+"sandstone",dye(k[2],co,.52));}
 block("end_stone",dye(blend(n[12],n[10],.45),0xe0e0ab,.45));block("end_stone_bricks",dye(k[0],0xe9e6b5,.64));
 block("ice",fn(n[14],(x,y,p)->alpha(p,173)));block("packed_ice",grade(n[14],177,26,.88));block("blue_ice",grade(n[14],136,36,1.21));
 block("netherrack",grade(n[12],74,23,.78));block("obsidian",grade(n[13],34,16,.64));block("crying_obsidian",grade(n[13],56,40,1.4));
 block("soul_sand",dye(n[12],0x574034,.86));block("soul_soil",dye(n[1],0x55403b,.84));
 block("nether_wart_block",dye(k[15],0x961522,.89));block("warped_wart_block",dye(k[15],0x167272,.85));
 block("nether_bricks",dye(k[1],0x432437,1));block("red_nether_bricks",dye(k[1],0x771b20,1));block("mud_bricks",dye(k[1],0x966d4e,.79));block("resin_bricks",dye(k[1],0xe47529,1.09));
 for(String type:new String[]{"deepslate_tiles","deepslate_bricks","nether_bricks","polished_blackstone_bricks"})block("cracked_"+type,cracks(get(type),7));
 block("glowstone",k[13]);block("shroomlight",dye(k[13],0xff9140,1.1));block("resin_block",dye(n[10],0xe46c20,.94));
 block("prismarine",dye(n[3],0x62a59e,.78));block("prismarine_bricks",k[12]);block("dark_prismarine",dye(k[12],0x224c52,.68));
 block("magma",k[14]);block("amethyst_block",dye(n[13],0x9567ce,1.16));block("budding_amethyst",cracks(get("amethyst_block"),5));
 block("quartz_bricks",dye(k[0],0xebe4da,.5));block("quartz_block_side",grade(k[2],230,15,.36));block("quartz_block_top",grade(k[2],239,11,.33));block("quartz_block_bottom",grade(k[2],218,14,.32));
 block("purpur_block",repeat(dye(k[2],0xa773ab,.6),2,2));
 for(String key:new String[]{"quartz","purpur"}){BufferedImage s=get(key+"_block"+(key.equals("quartz")?"_side":""));block(key+"_pillar_top",plate(s,key.equals("quartz")?0xf9eee1:0xb180b3));block(key+"_pillar_side",repeat(s,4,1));}
 }
 public static void main(String[] args)throws Exception{init();terrain();}
}
