import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
import java.util.List;
class Fauna extends Renew {
 static List<String> keys(String start){return base.stream().map(ZipEntry::getName).filter(x->x.startsWith(prefix+start)&&x.endsWith(".png")).map(x->x.substring(prefix.length(),x.length()-4)).sorted().toList();}
 static void setup()throws Exception{
 for(String line:Files.readAllLines(Path.of("layout.tsv"))){String[] p=line.split("\t");String name=p[0].replace("#main","");Beasts.layout.computeIfAbsent(name,e->new ArrayList<>()).add(new Beasts.Part(p[1],Integer.parseInt(p[2]),p[3],Double.parseDouble(p[4]),Double.parseDouble(p[5]),Double.parseDouble(p[6]),Double.parseDouble(p[7])));}
 }
 static boolean mob(String s){return !s.matches("entity/(armorstand|banner|beacon|bell|boat|chest|chest_boat|conduit|cushion|decorated_pot|enchantment|end_crystal|end_portal|experience|fishing|lead_knot|minecart|player|projectiles|shield|trident)/.*")&&!s.matches(".*/(guardian_beam|dragon_fireball|llama_spit|evoker_fangs|spark|bee_stinger)");}
 static boolean layer(String s){return s.matches(".*(_e$|_eyes|_wool|_collar|ropes|wind$|_outer|_armor|_crackiness|_pattern_|_overlay|_markings|_heart|_pulsating|_bioluminescent|exploding|/type/|/profession|/baby/|/equipment/).*");}
 static String model6(String s){
 String m=Beasts.model(s.replaceFirst("_e$",""));
 if(s.contains("/zombie_villager/baby/"))m="zombie_villager_baby";
 else if(s.contains("/villager/baby/"))m="villager_baby";
 else if(s.contains("/ocelot"))m=m.replace("cat","ocelot");
 else if(s.contains("sulfur_cube_inner"))m+="#inner";
 else if(s.contains("_wool"))m+=s.contains("undercoat")?"#wool_undercoat":"#wool";
 else if(s.contains("/hoglin/zoglin"))m=m.replace("hoglin","zoglin");
 else if(s.contains("camel_husk"))m="camel";
 else if(s.contains("markings"))m=s.endsWith("_baby")?"horse_baby":"horse";
 else if(s.contains("/breeze/"))m="breeze";
 else if(s.contains("drowned_outer_layer")||s.contains("stray_overlay")||s.contains("bogged_overlay"))m+="#outer";
 return m;
 }
 static Rectangle rect(BufferedImage o,Beasts.Part p){
 int w=o.getWidth(),h=o.getHeight(),x=(int)round(w*p.l()),y=(int)round(h*p.t());
 return new Rectangle(x,y,(int)round(w*p.r())-x,(int)round(h*p.b())-y).intersection(new Rectangle(w,h));
 }
 static BufferedImage sub(BufferedImage o,Beasts.Part p){Rectangle r=rect(o,p);return cut(o,r.x,r.y,r.width,r.height);}
 static java.util.List<Beasts.Part> parts(String m){return Beasts.layout.getOrDefault(m,new ArrayList<>());}
 static boolean head(String m,Beasts.Part p){return Beasts.isHead(m.split("#")[0],p);}
 static void inspect()throws Exception{
 var found=new TreeSet<String>();var issues=new TreeSet<String>();var sheet=img(1320,1740);Graphics2D g=ctx(sheet);int pos=0;
 for(var key:keys(E))if(mob(key)&&!layer(key)){
 String m=model6(key);if(!found.add(m))continue;var o=old(key);
 var q=parts(m).stream().filter(p->head(m,p)&&p.side().equals("front")&&!rect(o,p).isEmpty()).findFirst();
 if(q.isEmpty()){issues.add(key+" "+m+" "+parts(m).size());continue;}
 int x=pos%12*110,y=pos/12*120;pos++;g.drawImage(sub(o,q.get()),x,y,84,86,null);g.setColor(Color.white);g.setFont(new Font("Arial",0,11));g.drawString(m,x,y+100);
 }
 System.out.println(pos+" "+issues);g.dispose();write("rev6/before",cut(sheet,0,0,1320,((pos+11)/12)*120));
 for(String k:new String[]{"loot6","relic6"})write("rev6/"+k,resize(load(k),486,486));
 }
 public static void main(String[] args)throws Exception{init(args);setup();inspect();}
}
