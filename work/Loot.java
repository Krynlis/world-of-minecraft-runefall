import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Loot extends Machinery {
 static void text(Graphics2D d,String s,int x,int y,int size,int co){d.setFont(new Font("Georgia",Font.BOLD,size));d.setColor(col(co));d.drawString(s,x-d.getFontMetrics().stringWidth(s)/2,y);}
 static BufferedImage rotate(BufferedImage s,double t,double z){BufferedImage o=img();Graphics2D d=ctx(o);d.rotate(t,128,128);int v=(int)(z*128);d.drawImage(s,128-v,128-v,2*v,2*v,null);d.dispose();return o;}
 static BufferedImage emblem(BufferedImage t,int co,int form){
 BufferedImage o=img();Graphics2D d=ctx(o);Shape shape=switch(form){case 0->new Ellipse2D.Double(10,10,236,236);case 1->new Ellipse2D.Double(27,4,202,248);default->new RoundRectangle2D.Double(10,10,236,236,55,55);};
 d.setClip(shape);d.drawImage(t,5,4,246,248,null);d.setClip(null);d.setStroke(new BasicStroke(12));d.setColor(col(0x261723));d.draw(shape);d.setStroke(new BasicStroke(7));d.setPaint(grad(0,256,0xffffbd,co,light(co,.47)));d.draw(shape);d.dispose();return o;}
 static BufferedImage[] prize,fish;
 static BufferedImage compass(String s){
 BufferedImage o=img();Graphics2D d=ctx(o);int val=Integer.parseInt(s.substring(s.length()-2));boolean clock=s.startsWith("clock");int co=s.contains("recovery")?0x24add4:0xd08e34;
 disc(d,128,128,121,col(0x241527));ring(d,128,128,108,16,co);ring(d,128,128,91,5,co);
 if(clock){d.rotate(2*pi*val/64,128,128);d.setClip(new Ellipse2D.Double(40,40,176,176));box(d,35,34,186,197,grad(36,190,0x1c2049,0x45478e,0xffc257,0x48ceff));disc(d,128,71,22,col(0xdff4fd));disc(d,118,63,18,col(0x353363));halo(d,128,181,50,0xffe680,255);disc(d,128,181,21,col(0xffec6b));d.setClip(null);}
 else{for(int j=0;j<16;j++){d.rotate(pi/8,128,128);poly(d,0xf5c580,123,48,133,48,128,j%4==0?76:60);}
 d.rotate(2*pi*val/32,128,128);poly(d,0xd4eafa,128,44,154,128,102,128);poly(d,0xe93123,128,211,154,128,102,128);poly(d,0x981532,128,211,154,128,128,128);}
 stud(d,128,128,14);d.dispose();return o;}
 static BufferedImage loot(String s){
 int co=color(s,0xb87b36),u=id(s,16);if(s.contains("spawn_egg")){String kind=s.replace("_spawn_egg","");int i=Beasts.face(switch(kind){case "pufferfish"->"pufferfish_big";case "tropical_fish"->"tropical_fish_small";case "trader_llama"->"llama";case "camel_husk"->"camel";case "ocelot"->"cat";default->kind;});if(i<0){System.out.println("egg "+kind);i=6;}
 BufferedImage egg=emblem(dye(skins[3],Beasts.shades[i],.78),0xe89844,1);paste(egg,emblem(ff[i],colors[u],0),41,52,174,174);return egg;}
 if(s.startsWith("clock_")||s.contains("compass_"))return compass(s);
 if(s.matches("light_[0-9]+")){BufferedImage o=img();Graphics2D d=ctx(o);halo(d,128,128,120,0xfff567,243);ring(d,128,128,101,12,0xffdb52);text(d,""+Integer.parseInt(s.substring(6)),128,168,108,0x652817);d.dispose();return o;}
 if(s.contains("boat")||s.endsWith("raft")){BufferedImage o=tone(prize[10],woodColor(s),.7);if(s.contains("chest"))paste(o,prize[8],83,5,117,127);return o;}
 if(s.contains("minecart")){BufferedImage o=img();if(!s.equals("minecart"))paste(o,s.contains("chest")?prize[8]:src(s.startsWith("tnt")?"tnt_side":s.startsWith("furnace")?"furnace_front":s.startsWith("command")?"command_block_front":"hopper_outside"),55,0,143,120);paste(o,prize[9],0,46,256,200);return o;}
 if(s.endsWith("_bed"))return warm(prize[11],co);
 if(s.endsWith("dye"))return dye(iconOf("redstone"),co,1);
 if(s.endsWith("sign")){BufferedImage o=img();paste(o,dye(n[4],woodColor(s),.6),13,42,230,129);Graphics2D d=ctx(o);rim(d,13,42,230,129,9,0x79502d);if(s.contains("hanging")){for(int x:new int[]{50,206})ring(d,x,40,27,9,0x867278);}else box(d,115,171,29,76,0x653623);d.dispose();return o;}
 if(s.contains("bundle")||s.endsWith("cushion")){BufferedImage o=emblem(dye(skins[s.contains("cushion")?11:10],co,1),co,s.contains("bundle")?1:2);
 if(s.contains("_open")){Graphics2D d=ctx(o);if(s.endsWith("back"))disc(d,128,75,64,col(0x261527));else{d.setComposite(AlphaComposite.Clear);d.fillRect(0,0,256,126);}d.dispose();}return o;}
 if(s.endsWith("harness")||s.endsWith("saddle"))return warm(prize[7],co);
 if(s.contains("_spear_in_hand"))return square(iconOf(s.replace("_in_hand","")));
 if(s.contains("armor")&&!s.contains("stand")&&!s.contains("template")||s.startsWith("leather_")||s.equals("turtle_helmet")){String piece=any(s,"boots leggings helmet")?s.replace("_overlay","").split("_")[1]:"chestplate";BufferedImage base=iconOf("iron_"+piece);
 boolean tinted=any(s,"leather wolf");int q=s.contains("turtle")?0x37804a:jewel(s);
 if(s.contains("overlay"))return fn(base,(x,y,p)->red(p)>g(p)+18||b(p)>g(p)+41?p:0);return tinted?grade(base,181,51,0):metal(base,q);}
 if(s.endsWith("_candle"))return dye(loot("candle"),co,.9);
 if(s.equals("dried_kelp"))return dye(src("fern"),0x495331,.65);if(s.contains("sherd")||s.endsWith("template")||s.contains("banner_pattern")){BufferedImage o=s.contains("pattern")?square(iconOf("paper")):emblem(dye(k[2],s.contains("sherd")?0xbc663f:s.contains("upgrade")?0x95222b:0x5d697d,.59),0xc47a37,2);
 Graphics2D d=ctx(o);text(d,new String[]{"✦","Ω","✧","Ψ","♣","♠","♜","♦","♟","✤","◆","✸","☼","✵","★","◈"}[u],128,164,99,s.contains("template")?0x71edfa:0x462030);d.dispose();return o;}
 if(s.endsWith("_map")){BufferedImage o=copy(square(iconOf("filled_map")));Graphics2D d=ctx(o);crest(d,153,132,34,colors[u]);d.dispose();return o;}
 if(s.contains("disc_")){BufferedImage o=img();Graphics2D d=ctx(o);disc(d,128,128,116,grad(12,232,0x595873,0x151221,0x282737));for(int i=56;i<=112;i+=10)ring(d,128,128,i,2,0x2d233a);disc(d,128,128,49,col(colors[u]));crest(d,128,128,31,colors[(u+5)%16]);if(s.endsWith("_11")||s.contains("fragment")){d.setComposite(AlphaComposite.Clear);d.fillRect(169,0,78,100);}d.dispose();return o;}
 if(s.endsWith("_bucket")){BufferedImage o=square(iconOf("water_bucket"));paste(o,s.contains("axolotl")?emblem(ff[35],0x258cb4,0):s.contains("snow")?square(iconOf("egg")):s.contains("salmon")?fish[1]:s.contains("tropical")?fish[2]:s.contains("puffer")?fish[3]:s.contains("sulfur")?dye(fish[14],0xffce2f,.81):fish[0],60,9,133,129);return o;}
 if(s.contains("crossbow")){BufferedImage o=copy(prize[1]);if(s.contains("pulling"))o=rotate(o,0,.91+num(s)*.04);if(any(s,"arrow firework"))paste(o,s.contains("arrow")?iconOf("arrow"):src("item/firework_rocket"),67,5,169,168);return o;}
 if(s.endsWith("chain"))return src(s);if(s.contains("copper_lantern"))return tone(iconOf("lantern"),copper(s),.66);
 if(s.contains("on_a_stick"))return place(square(iconOf("fishing_rod")),s.startsWith("carrot")?iconOf("carrot"):src("warped_fungus"),177,139,68,88);
 if(s.contains("frame"))return border(dye(k[2],0x863e26,.67),s.startsWith("glow")?0xffba39:0xcf7f41);
 if(s.endsWith("campfire")){BufferedImage o=img();paste(o,src("fire_0"),17,0,222,215);paste(o,iconOf("stick"),5,130,243,120);return s.startsWith("soul")?warm(o,0x24c4ea):o;}
 if(s.startsWith("tipped_arrow"))return fn(iconOf("arrow"),(x,y,p)->s.endsWith("base")==(x-y<48)?p:0);
 if(s.startsWith("firework_star"))return s.endsWith("overlay")?grade(iconOf("redstone"),208,32,0):iconOf("gunpowder");
 if(one(s,"pointed_dripstone sulfur_spike"))return src(s+"_up_tip");
 if(one(s,"candle armor_stand firework_rocket trident brewing_stand barrier structure_void")){BufferedImage o=img();Graphics2D d=ctx(o);if(any(s,"barrier void")){ring(d,128,128,105,24,0xf32e12);if(s.equals("barrier"))line(d,54,55,201,200,25,0xf12821);}
 else if(s.equals("candle")){box(d,82,62,92,180,grad(62,180,0xfff8d4,0xc68741));line(d,128,40,128,65,11,0x3e241e);halo(d,128,34,34,0xffad31,255);}
 else if(s.equals("trident")){d.rotate(pi/4,128,128);line(d,128,-12,128,277,19,0x318187);for(int x:new int[]{92,128,164}){line(d,x,10,x,76,15,0x6ab8bb);facet(d,x-13,1,26,54,0x5ec6e1);}line(d,92,76,164,76,11,0xcda757);}
 else if(s.contains("firework")){d.rotate(pi/4,128,128);line(d,128,127,128,274,11,0x71442d);box(d,93,43,70,126,0xffeac8);for(int j=0;j<3;j++)line(d,97,74+j*38,159,49+j*38,18,0xc62229);poly(d,0xea1c22,74,45,128,-23,182,45);}
 else{line(d,128,21,128,215,22,0x936138);line(d,34,85,222,85,19,0xc47b39);box(d,19,213,218,28,0x726777);for(int x:new int[]{58,203})if(s.contains("brewing"))d.drawImage(iconOf("experience_bottle"),x-52,109,105,105,null);else line(d,128,150,x,207,16,0x633221);}
 d.dispose();return o;}
 if(one(s,"seagrass kelp torchflower_seeds dried_kelp nether_sprouts mangrove_propagule bamboo firefly_bush wildflowers pink_petals leaf_litter pitcher_plant"))return src(s.equals("bamboo")?"bamboo_stage0":s.contains("pitcher")?"pitcher_crop_top":s.contains("seeds")?"torchflower":s.equals("kelp")?"fern":s);
 return switch(s){
 case "bell"->prize[14];case "mace"->prize[0];case "elytra"->prize[2];case "elytra_broken"->grade(prize[2],103,42,.35);case "spyglass","spyglass_model"->prize[3];case "goat_horn"->prize[6];case "brush"->prize[12];
 case "trial_key"->prize[15];case "ominous_trial_key"->warm(prize[15],0x2f99a9);
 case "mutton"->fish[4];case "cooked_mutton"->warm(fish[4],0x934626);case "rabbit"->fish[5];case "cooked_rabbit"->warm(fish[5],0x97411c);case "rabbit_foot"->fish[7];case "rabbit_hide"->dye(iconOf("leather"),0xb58561,.91);case "rabbit_stew"->warm(iconOf("mushroom_stew"),0xcd7043);case "rotten_flesh"->fish[6];
 case "cod"->fish[0];case "salmon"->fish[1];case "tropical_fish"->fish[2];case "pufferfish"->fish[3];case "cooked_cod"->dye(fish[0],0xb3794b,.93);case "cooked_salmon"->dye(fish[1],0xcb6044,.97);
 case "ink_sac"->fish[8];case "glow_ink_sac"->dye(fish[8],0x1be0dd,1);case "spider_eye"->fish[9];case "fermented_spider_eye"->dye(fish[9],0x902124,.89);case "bowl","cauldron","hopper","flower_pot"->dye(fish[10],s.equals("bowl")?0x935221:s.contains("pot")?0xac4920:s.contains("hopper")?0x453e52:0x67637b,.93);
 case "turtle_scute"->fish[11];case "armadillo_scute"->dye(fish[11],0xab6751,.96);case "nautilus_shell"->fish[12];case "shulker_shell"->dye(fish[13],0x9363bc,.95);case "ghast_tear"->fish[14];case "prismarine_shard"->fish[15];case "prismarine_crystals"->dye(iconOf("quartz"),0x9de8d9,.9);
 case "glistering_melon_slice"->warm(iconOf("melon_slice"),0xffca26);case "snowball"->emblem(n[9],0xb3ceff,0);case "heart_of_the_sea","end_crystal","fire_charge","wind_charge","clay_ball","nether_star"->emblem(s.equals("clay_ball")?src("clay"):s.contains("fire")?tech[15]:s.contains("end")?n[13]:s.contains("wind")?n[9]:tech[14],0xf3da99,s.equals("end_crystal")?2:0);
 case "torchflower_seeds","cocoa_beans"->dye(iconOf("wheat_seeds"),0x773618,.9);
 case "dragon_breath"->dye(iconOf("experience_bottle"),0xd26ade,1);case "echo_shard"->dye(iconOf("amethyst_shard"),0x135e68,1.05);case "phantom_membrane"->dye(iconOf("leather"),0xbdd1e0,.67);case "writable_book"->place(square(iconOf("book")),iconOf("feather"),111,3,142,163);case "written_book"->warm(iconOf("book"),0xce2939);case "knowledge_book"->warm(iconOf("book"),0x25a046);
 case "sniffer_egg","turtle_egg"->emblem(src(s.equals("sniffer_egg")?"sniffer_egg_not_cracked_north":"turtle_egg"),0x836742,1);
 case "brick","nether_brick","resin_brick"->dye(iconOf("iron_ingot"),s.equals("brick")?0xa64b33:s.startsWith("resin")?0xfa6919:0x4d2536,.82);
 case "cake","honeycomb","painting","repeater","comparator"->emblem(s.equals("cake")?tech[7]:s.equals("painting")?paint[0]:s.equals("honeycomb")?tech[4]:src(s),0xce8a41,2);
 case "name_tag"->rotate(iconOf("paper"),.7,.76);case "chorus_fruit","popped_chorus_fruit","pitcher_pod"->dye(iconOf("apple"),s.startsWith("popped")?0xd4a9d2:0x793879,.81);
 case "resin_clump","nether_wart","netherite_scrap","sea_pickle"->dye(iconOf("coal"),s.equals("sea_pickle")?0x91ac37:s.endsWith("wart")?0x9c1830:s.contains("scrap")?0x653e31:0xf6721c,.89);
 default->null;};}
 static void items()throws Exception{
 prize=sprites("trophies");fish=sprites("seafood");for(int i=0;i<16;i++){fish[i]=fit(fish[i],256,241,false);prize[i]=fit(prize[i],256,240,false);}
 add("item/firework_rocket",loot("firework_rocket"));
 for(var e:all.entrySet()){String s=e.getKey();if(!s.startsWith("item/")||e.getValue().old())continue;BufferedImage o=loot(stem(s));if(o==null)System.out.println("missing "+s);else add(s,square(o));}}
 public static void main(String[] args)throws Exception{initAll();items();}
}
