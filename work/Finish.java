import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Finish extends Scale {
 static BufferedImage[] more,powers;
 static String[] effects2="absorption bad_omen blindness breath_of_the_nautilus fire_resistance night_vision poison instant_health speed trial_omen strength nausea glowing slow_falling wither water_breathing".split(" ");
 static HashSet<String> changed=new HashSet<>();
 static void replace(String s,BufferedImage o)throws Exception {add(s,o);changed.add(s);}
 static void mark(BufferedImage o,String key,boolean reverse){
 Graphics2D d=ctx(o);int q=id(key,10001),n=3+q%7;
 for(int k=0;k<n;k++){d.rotate(2*pi/n,128,128);int v=60+(q/11)%38;poly(d,reverse?0xefe9bc:0x381f29,128,49,143,v+10,128,130,113,v+10);}
 ring(d,128,128,63,6,reverse?0xffdb94:0x431e16);facet(d,102,97,52,62,reverse?0x51e9fa:0xb26f43);d.dispose();}
 static void update()throws Exception{
 for(int i=0;i<16;i++)replace("mob_effect/"+effects2[i],border(powers[i],brass));
 for(var e:all.entrySet()){String s=e.getKey(),t=s.split("/")[0],key=stem(s);if(e.getValue().old())continue;
 if(t.equals("item")){
 if(any(key,"sherd template banner_pattern")){boolean up=key.contains("template");BufferedImage o=key.contains("pattern")?square(iconOf("paper")):emblem(dye(k[2],!up?0xb5643f:key.contains("upgrade")?0x942141:0x37475a,.57),0xac7339,2);
 String symbol=key.split("_")[0];String icon=switch(symbol){case "angler"->"fishing_rod";case "archer"->"bow";case "blade"->"iron_sword";case "brewer"->"glass_bottle";case "danger"->"spider_eye";case "explorer"->"filled_map";case "friend"->"emerald";case "heart","heartbreak"->"apple";case "howl"->"wolf_spawn_egg";case "miner"->"iron_pickaxe";case "plenty"->"bread";case "prize"->"diamond";case "sheaf"->"wheat";case "skull"->"skeleton_spawn_egg";case "snort"->"pig_spawn_egg";case "arms"->"iron_chestplate";case "flow"->"wind_charge";case "scrape"->"brush";case "shelter"->"oak_door";case "guster"->"breeze_rod";case "burn"->"blaze_powder";case "mourner"->"ghast_tear";default->"";};
 if(icon.isEmpty())mark(o,key,up);else{BufferedImage glyph=iconOf(icon);paste(o,up?dye(glyph,0x24cffd,.82):pal(glyph,0x2d0c0a,0x60271c,0x8c4d2a,.61),59,57,138,138);}
 replace(s,o);if(key.contains("sherd"))replace("entity/decorated_pot/"+key.replace("sherd","pattern"),fn(o,(x,y,p)->x>47&&x<210&&y>51&&y<205&&l(p)<86?p:0));}
 if(key.contains("music_disc")){BufferedImage o=copy(read(s));Graphics2D d=ctx(o);ring(d,128,128,47,9,Color.HSBtoRGB(id(key,48)/48f,.9f,.93f));d.dispose();replace(s,o);}
 if(key.equals("nether_star")){BufferedImage o=img();Graphics2D d=ctx(o);halo(d,128,128,119,0x95c1fe,160);for(int j=0;j<4;j++){d.rotate(pi*.5,128,128);poly(d,0xfef5ff,128,4,162,94,128,129,94,94);poly(d,0x70bfe3,128,4,128,129,95,95);}crest(d,128,128,52,0xc189fe);d.dispose();replace(s,o);}
 if(key.endsWith("spawn_egg")){int v=switch(key.replace("_spawn_egg","")){case "happy_ghast"->9;case "armadillo"->13;case "silverfish"->14;case "piglin_brute"->10;case "strider"->15;case "cod","salmon","tropical_fish"->12;default->-1;};
 BufferedImage o=copy(read(s));if(v!=-1)paste(o,emblem(more[v],0xe8a454,0),41,52,174,174);
 Graphics2D d=ctx(o);crest(d,128,221,24,Color.HSBtoRGB(id(key,83)/83f,.83f,.99f));d.dispose();replace(s,o);}
 if(key.startsWith("light_gray"))replace(s,dye(read(s),0xbfb8c5,.74));}
 if(t.equals("entity")&&s.startsWith("entity/cushion/light_gray"))replace(s,dye(read(s),0xbfb8c5,.74));
 if(t.equals("block")&&key.startsWith("light_gray"))replace(s,dye(read(s),0xb9b2b4,.65));
 if(t.equals("entity")&&any(s,"/bee/ /horse/ /cat/ /panda/ /parrot/ /wolf/ /piglin/ /armadillo/ /player/ /chicken/ /ghast/ /silverfish/ /fish/ /rabbit/ /spider/ /strider/ /warden/ /zombie_villager/ /villager/")&&!any(s,"armor markings pattern collar stinger _eyes _heart _bioluminescent profession_level")){
 String model=Beasts.model(s);var parts=Beasts.layout.get(model);if(parts==null)continue;BufferedImage o=read(s);
 if(s.contains("/player/")||s.contains("happy_ghast")||s.contains("armadillo")||s.contains("/silverfish/")||s.contains("/fish/")||key.contains("chicken")&&key.contains("baby")||s.contains("piglin_brute")||s.contains("strider")){
 int i=s.contains("/player/")?Arrays.asList("alex ari efe kai makena noor steve sunny zuri".split(" ")).indexOf(key):s.contains("happy_ghast")?9:s.contains("piglin")?10:s.contains("chicken")?11:s.contains("/fish/")?12:s.contains("armadillo")?13:s.contains("silverfish")?14:15;
 for(var p:parts)if(Beasts.isHead(model,p)&&p.side().equals("front")){int w=o.getWidth(),h=o.getHeight();paste(o,more[i],(int)(p.l()*w),(int)(p.t()*h),(int)((p.r()-p.l())*w),(int)((p.b()-p.t())*h));}}
 if(s.contains("/cow/"))continue;
 if(any(s,"cat_ panda rabbit_ parrot_ donkey mule _horse horse_")&&!s.contains("spawn")){int c=key.contains("skeleton")?0xe1ccb6:key.contains("zombie")?0x51a690:key.contains("calico")?0xec8637:key.contains("all_black")?0x1d1922:key.contains("grey")?0x7f828f:colors[id(key.replace("_baby",""),16)];
 o=tone(o,c,key.contains("horse_")&&any(key,"zombie skeleton")?.82:key.contains("panda")?.09:.21);}
 if(s.contains("nectar")){o=fn(o,(x,y,p)->x>oWidth(p)&&y%60<16&&red(p)>g(p)?mix(p,0xffc635,.5):p);}
 if(s.contains("tame"))o=tone(o,0x886231,.12);
 if(s.contains("cave_spider"))o=tone(o,0x17455d,.72);
 if(s.contains("pulsating_spots")){final int pick=key.endsWith("1")?0x2ce3e6:0x85e2ca;o=fn(o,(x,y,p)->alpha(pick,c(a(p)*(.64+.36*sin((x+y)*.12)))));}
 if(s.contains("/type/")||s.contains("/baby/"))o=tone(o,new int[]{0xc29542,0x378032,0x5c79a0,0xd95622,0xc4ebe7,0x6c4186,0x357058}[Arrays.asList("desert jungle plains savanna snow swamp taiga".split(" ")).indexOf(key)],.66);
 replace(s,o);}
 }
 }
 static int oWidth(int p){return 6;}
 public static void main(String[] args)throws Exception{
 initAll();more=readTiles("heroes2","0123456789abcdef","","");powers=readTiles("powers","0123456789abcdef","","");
 for(String line:Files.readAllLines(Path.of("layout.tsv"))){String[] p=line.split("\t");String name=p[0].replace("#main","");Beasts.layout.computeIfAbsent(name,e->new ArrayList<>()).add(new Beasts.Part(p[1],Integer.parseInt(p[2]),p[3],Double.parseDouble(p[4]),Double.parseDouble(p[5]),Double.parseDouble(p[6]),Double.parseDouble(p[7])));}
 update();System.out.println("Updated "+changed.size());for(String s:all.keySet())if(s.startsWith("item/")||s.startsWith("trims/items/"))changed.add(s);
 for(String s:new String[]{"torch","soul_torch","redstone_torch","copper_torch"})changed.add("item/"+s);
 changed.parallelStream().forEach(name->{try{process(name);}catch(Exception e){throw new RuntimeException(name,e);}});System.out.println("done "+changed.size());}
}
