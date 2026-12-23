import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Fields extends Art {
 static int woodColor(String s){for(int i=wood.length-1;i>=0;i--)if(s.startsWith(wood[i]+"_")||s.equals(wood[i]))return planks[i];return 0xb7763b;}
 static int copper(String s){return s.contains("oxidized")?0x359682:s.contains("weathered")?0x658764:s.contains("exposed")?0x9a7045:0xb46742;}
 static BufferedImage panel(int co){return border(dye(skins[14],co,.8),light(co,.9));}
 static BufferedImage food(String s){
 if(s.equals("carved_pumpkin"))return tech[1];if(s.equals("jack_o_lantern"))return tech[2];if(s.equals("pumpkin_side"))return tech[0];if(s.equals("melon_side"))return tech[3];
 if(one(s,"pumpkin_top melon_top")){BufferedImage o=copy(tech[s.startsWith("pumpkin")?0:3]);paste(o,dye(k[8],0x526427,.87),108,106,38,38);return o;}
 if(s.equals("honeycomb_block"))return tech[4];if(s.startsWith("honey_block"))return faded(shift(tech[4],id(s,184),0),.82);
 if(any(s,"beehive bee_nest")){BufferedImage pl=s.contains("nest")?blend(k[10],tech[4],.24):dye(n[4],0xe9a64a,.86);BufferedImage o=copy(pl);Graphics2D d=ctx(o);
 if(s.contains("front")){box(d,67,86,122,34,0x2a1819);rim(d,67,86,122,34,7,0x8c4f1b);if(s.endsWith("honey"))for(int i=0;i<8;i++){int x=72+rnd(106);line(d,x,118,x,128+rnd(77),10,0xf9a214);line(d,x-1,123,x-1,133,2,0xffff5d);}}d.dispose();return o;}
 if(s.endsWith("sponge"))return s.startsWith("wet")?dye(tech[5],0x88792c,.75):tech[5];
 if(s.contains("mushroom_block"))return s.startsWith("red")?tech[6]:dye(tech[6],0x9d6f54,.54);if(s.contains("mushroom_stem"))return dye(n[5],0xe5ccad,.35);
 if(s.startsWith("cake")){if(s.endsWith("bottom"))return dye(tech[5],0xcf8c47,.64);
 if(s.endsWith("top")){BufferedImage o=dye(n[9],0xfde5db,.42);for(int y=50;y<246;y+=74)for(int x=46;x<240;x+=73)paste(o,iconOf("sweet_berries"),x-20,y-20,44,44);return o;}
 return repeat(s.contains("inner")?dye(tech[7],0xeab66c,.57):tech[7],1,2);}
 return null;}
 static BufferedImage petals(String s){BufferedImage o=img();Graphics2D d=ctx(o);
 int co=s.contains("sun")?0xffbe24:s.contains("pink")?0xffa4d1:s.contains("wild")?0xfffae1:0xdd6d38;
 int count=s.contains("sun")?1:13;for(int z=0;z<count;z++){
 int x=count==1?128:20+rnd(216),y=count==1?128:20+rnd(216),sz=count==1?105:10+rnd(12);int num=count==1?18:6;
 for(int i=0;i<num;i++){d.rotate(2*pi/num,x,y);d.setPaint(grad(y-sz,sz,mix(co,0xffffee,.48),co,light(co,.43)));d.fillOval(x-sz/5,y-sz,sz*2/5,sz);}
 disc(d,x,y,sz/3,grad(y-sz/3,sz,0x4c2816,0xc86d25));}d.dispose();return o;}
 static BufferedImage cropPlant(String s){int stage=num(s);BufferedImage o=img();Graphics2D d=ctx(o);
 int h=(s.contains("stem")?184:57+stage*56);boolean wart=s.contains("nether_wart");int co=wart?0xd03237:s.contains("crimson")?0xb32952:s.contains("warped")?0x2faca9:0x67a43b;
 BufferedImage leaves=dye(src(wart?"red_mushroom":"short_grass"),co,.93);
 for(int i=0;i<4;i++){int x=3+i*56;d.drawImage(leaves,x-30,256-h,117,h,null);
 if(stage>1&&!wart)d.drawImage(iconOf(s.contains("potato")?"potato":s.contains("beetroot")?"beetroot":s.contains("berries")?"sweet_berries":s.contains("torchflower")?"torch":"carrot"),x+7,213,45,56,null);}
 d.dispose();return s.endsWith("_stem")?grade(o,186,35,.07):o;}
 static BufferedImage foliage(String s){
 if(any(s,"carrots_stage potatoes_stage beetroots_stage nether_wart_stage torchflower_crop melon_stem pumpkin_stem nether_sprouts crimson_roots warped_roots"))return cropPlant(s);
 if(s.startsWith("sweet_berry")){int st=num(s);BufferedImage o=fit(src("fern"),256,100+st*48,true);o=dye(o,0x457229,.8);if(st>=2)for(int i=0;i<2+st;i++)paste(o,iconOf("sweet_berries"),20+rnd(163),236-st*43+rnd(66),39,41);return o;}
 if(any(s,"peony rose_bush lilac pitcher_crop")){int co=any(s,"peony")?0xffb6c3:s.contains("lilac")?0xc571ed:s.contains("rose")?0xd0213a:0x4fb5b7;
 BufferedImage o=img(256,512);paste(o,src("oak_sapling"),-20,45,295,475);
 for(int j=0;j<7;j++)paste(o,dye(src("allium"),co,1),12+(j*57)%132,5+(j*71)%238,104,144);
 return cut(o,0,s.contains("top")?0:256,256,256);}
 if(s.startsWith("sunflower")){if(s.endsWith("front"))return petals(s);if(s.endsWith("back"))return dye(petals(s),0x6da428,.86);
 BufferedImage o=img();Graphics2D d=ctx(o);box(d,118,0,20,256,0x486439);poly(d,0x70b529,119,189,34,141,25,85,110,136);poly(d,0x507e36,127,116,209,34,231,51,150,106);d.dispose();return o;}
 if(any(s,"pink_petals wildflowers leaf_litter"))return s.endsWith("stem")?grade(petals(s),165,33,0):petals(s);
 if(any(s,"coral")){int co=s.contains("dead")?0x77777b:s.contains("horn")?0xfac648:s.contains("brain")?0xe975a9:s.contains("bubble")?0x9924b4:s.contains("fire")?0xf54830:0x326bd9;
 if(s.endsWith("block"))return dye(tech[5],co,.91);return dye(src(s.contains("fan")?"fern":"dead_bush"),co,.99);}
 if(any(s,"crimson_fungus warped_fungus shelf_mushroom"))return dye(src("red_mushroom"),s.contains("crimson")?0xb82930:s.contains("warped")?0x26decc:0xc57132,.88);
 if(any(s,"lily_pad dripleaf_top")){BufferedImage o=dye(skins[13],0x54883b,.84);return fn(o,(x,y,p)->hypot(x-128,y-128)>122||y<128&&abs(x-128)<(128-y)*.21?0:p);}
 if(any(s,"seagrass kelp dried_kelp")){if(s.contains("dried"))return dye(skins[13],0x2c4537,.61);
 BufferedImage o=grade(src("short_grass"),153,43,.13);if(s.contains("kelp"))o=dye(src("fern"),0x609130,.86);if(s.contains("bottom")||s.contains("plant"))o=square(cut(o,0,84,256,170));return o;}
 if(any(s,"cave_vines twisting_vines weeping_vines hanging_roots hanging_moss glow_lichen resin_clump mangrove_roots")){int co=s.contains("twist")?0x13b7a8:s.contains("weep")?0xe6382e:s.contains("moss")?0xb4b3ad:s.contains("lichen")?0x9ce4d9:s.contains("resin")?0xe37025:s.contains("roots")?0x805241:0x5b942c;
 BufferedImage o=dye(through(skins[13],s.contains("resin")?123:s.contains("lichen")?104:54),co,.82);
 if(s.contains("muddy"))o=place(src("mud"),o,0,0,256,256);
 if(s.endsWith("_lit"))for(int j=0;j<5;j++)paste(o,iconOf("glow_berries"),rnd(208),rnd(208),46,46);
 if(s.endsWith("_tip")||s.endsWith("roots"))return flip(dye(src("short_grass"),co,.67),false,true);return o;}
 if(any(s,"azalea")){if(s.contains("plant"))return src("oak_sapling");return s.contains("flower")?src("flowering_azalea_leaves"):src("azalea_leaves");}
 if(any(s,"firefly_bush")){if(s.endsWith("emissive")){BufferedImage o=img();Graphics2D d=ctx(o);for(int j=0;j<18;j++)halo(d,rnd(256),rnd(256),7,0xf8ff77,255);d.dispose();return o;}return dye(src("fern"),0x479849,.9);}
 if(any(s,"eyeblossom torchflower spore_blossom cactus_flower")){BufferedImage f=src("poppy");return s.endsWith("emissive")?fn(f,(x,y,p)->red(p)>180&&g(p)<126?0xffffa43a:0):warm(f,s.startsWith("closed")?0x868295:s.contains("spore")||s.contains("cactus")?0xef64ad:0xfe8a14);}
 if(s.startsWith("cactus"))return dye(s.contains("side")?tech[3]:k[8],0x508231,.82);
 if(s.contains("sugar_cane")){BufferedImage o=img();for(int x=0;x<5;x++)paste(o,dye(n[5],0x89bf4c,.89),x*54,0,30,256);return o;}
 if(any(s,"bamboo")){if(any(s,"small_leaves large_leaves singleleaf stage0"))return fit(dye(src("fern"),0x58a730,.84),256,s.contains("small")?144:246,true);return dye(n[5],0x829c38,.64);}
 if(any(s,"cocoa_stage"))return dye(k[8],new int[]{0x6e962d,0xc28439,0x974422}[num(s)],.8);
 if(any(s,"propagule sea_pickle dripleaf_"))return dye(n[5],0x77aa4f,.7);
 if(any(s,"pale_moss"))return s.endsWith("carpet")?src("pale_moss_block"):flip(dye(src("short_grass"),0xadb7b4,.4),false,true);
 if(s.contains("chorus"))return s.contains("flower")?dye(tech[6],s.endsWith("dead")?0x806076:0xc19dcf,.74):dye(n[5],0x703475,.69);
 if(s.contains("creaking_heart")){BufferedImage o=src(s.contains("top")?"pale_oak_log_top":"pale_oak_log");return sigil(o,s.endsWith("awake")?0xff9412:s.contains("dormant")?0x814423:0xe6781d,true);}
 return null;}
 static BufferedImage effects(String s){
 if(s.contains("dripstone_")||s.contains("sulfur_spike")){int h=s.contains("tip")&&!s.endsWith("merge")?1:0;double r=s.endsWith("base")?117:s.endsWith("middle")?88:s.endsWith("frustum")?65:s.endsWith("merge")?37:30;
 BufferedImage o=fn(dye(transpose(n[11]),s.startsWith("sulfur")?0xe2c24b:0x98725d,.92),(x,y,p)->abs(x-128)>r-(h==1?r:22)*y/255.+sin(y*.1)*3?0:p);return s.contains("_up")?flip(o,false,true):o;}
 if(s.startsWith("suspicious")){BufferedImage o=copy(src(s.contains("sand")?"sand":"gravel"));Graphics2D d=ctx(o);for(int i=0;i<12+num(s)*19;i++){int x=rnd(253),y=rnd(246);line(d,x,y,x+8,y+5,4,s.contains("sand")?0xbe9264:0x50403a);}d.dispose();return o;}
 if(s.startsWith("frosted_ice"))return faded(cracks(n[14],2+num(s)*5),.8);
 if(s.contains("egg")){int co=s.contains("sniffer")?0x963c37:s.contains("dragon")?0x2b123e:0xf8ecda;BufferedImage o=dye(tech[6],co,.51);
 if(s.contains("sniffer"))o=fn(o,(x,y,p)->y>134+16*sin(x/25.)||s.endsWith("bottom")?tint(light(p,2),0x29dbbe):p);
 return s.contains("cracked")&&!s.contains("not_")?cracks(o,s.contains("very")?8:3):o;}
 if(s.contains("frogspawn")){BufferedImage o=img();Graphics2D d=ctx(o);for(int i=0;i<63;i++){int x=rnd(239),y=rnd(239);disc(d,x,y,15,rgba(0xffddb4,154));disc(d,x,y,8,col(0x46342e));}d.dispose();return o;}
 if(s.startsWith("destroy")){BufferedImage o=img();Graphics2D d=ctx(o);Random ran=new Random(5821);for(int i=0;i<2+num(s);i++){int x=128,y=128;double t=ran.nextDouble()*pi*2;for(int j=0;j<11;j++){int u=x+(int)(cos(t)*16)+ran.nextInt(19)-9,v=y+(int)(sin(t)*16)+ran.nextInt(19)-9;line(d,x,y,u,v,3+.35*num(s),0x2d2330);if(j%3==2)line(d,x,y,x+ran.nextInt(57)-28,y+ran.nextInt(71)-35,2,0x393042);x=u;y=v;}}d.dispose();return o;}
 if(s.equals("water_overlay"))return faded(grade(n[14],140,20,.37),.42);
 if(any(s,"campfire_fire fire_0 fire_1")){BufferedImage f=s.contains("soul")?dye(tech[15],0x20ceea,1):tech[15];return fn(f,(x,y,p)->red(tech[15].getRGB(x,y))<102?0:alpha(p,min(255,255-y/5)));}
 if(s.contains("campfire_log"))return s.endsWith("lit")?blend(n[5],k[14],.7):n[5];
 if(s.startsWith("dried_ghast")){int j=s.charAt(22)-48;int stage=Integer.parseInt(s.split("_")[3]);return s.endsWith("north")?tone(ff[4],0xa8dcef,.23*stage):dye(n[9],mix(0x938993,0xddf1fc,stage/3.),.37);}
 return null;}
}
