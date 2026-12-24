import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

/** Additional game sprites. Coordinates are on a 256-unit canvas. Every output uses
 * the actual dimensions of the matching pack, including GUI and non-square UVs. */
class Finery10 extends Base {
 static final int ink=0x291e27, bronze=0xad7641, gold=0xe6b864, steel=0x626273;
 static final String prefix="assets/minecraft/textures/", gui="gui/sprites/";
 static final Path folder=Path.of("rev10/finish");
 static final Map<Integer,ZipFile> inputs=new LinkedHashMap<>();
 static final Set<String> keys=new TreeSet<>();
 static BufferedImage old(int n,String k)throws Exception{
  var z=inputs.get(n);var e=Objects.requireNonNull(z.getEntry(prefix+k+".png"),k);
  try(var stream=z.getInputStream(e)){return ImageIO.read(stream);}
 }
 static BufferedImage src(String k)throws Exception{return old(512,k);}
 static BufferedImage blank(){return img(512,512);}
 static Graphics2D brush(BufferedImage b){var d=ctx(b);d.scale(b.getWidth()/256.,b.getHeight()/256.);return d;}
 static BufferedImage scaleTo(BufferedImage b,int w,int h){
  while(b.getWidth()>=w*2&&b.getHeight()>=h*2)b=resize(b,b.getWidth()/2,b.getHeight()/2);
  return b.getWidth()==w&&b.getHeight()==h?b:resize(b,w,h);
 }
 static void save(int n,String k,BufferedImage o)throws Exception{
  write(folder+"/"+n+"/"+k,o);keys.add(k);
 }
 static void sprite(String key,BufferedImage hi)throws Exception{
  for(int n:inputs.keySet()){
   var size=old(n,key);
   var a=scaleTo(hi,size.getWidth(),size.getHeight());
   if(key.startsWith("item/")||key.startsWith("block/")||key.startsWith("entity/conduit/")||key.equals("entity/bee/bee_stinger"))
    a=fn(a,(x,y,p)->a(p)<128?0:p|0xff000000);
   save(n,key,a);
  }
 }
 static int shade(int col,double t){return t<0?mix(col,0x170e25,-t):mix(col,0xffefbf,t);}
 static BufferedImage grain(BufferedImage b,int amount){
  Random rand=new Random(98126L);
  return fn(b,(x,y,p)->{
   double f=(rand.nextDouble()-.5+.28*sin(.039*x+.08*y+sin(y*.17))+.23*sin(x*.13-y*.022))*amount;
   return a(p)==0?0:alpha(rgb(red(p)+f,g(p)+f,b(p)+f),a(p));
  });
 }
 static void panel(Graphics2D d,int x,int y,int w,int h,int co){
  box(d,x,y,w,h,grad(y,h,shade(co,.28),co,shade(co,-.29)));
  rim(d,x,y,w,h,min(7,min(w,h)/3),co);
 }
 static void disk(Graphics2D d,int x,int y,int r,int co){
  d.setPaint(grad(y-r,r*2,shade(co,.52),co,shade(co,-.48)));d.fillOval(x-r,y-r,2*r,2*r);
  d.setColor(col(ink));d.setStroke(new BasicStroke(max(1,r*.07f)));d.drawOval(x-r,y-r,2*r,2*r);
 }
 static void gem(Graphics2D d,int x,int y,int r,int co){
  disk(d,x,y,r+5,bronze);facet(d,x-r,y-r,2*r,2*r,co);
 }
 static void cutout(Graphics2D d,int x,int y,int w,int h){
  d.setComposite(AlphaComposite.Clear);d.fillRect(x,y,w,h);d.setComposite(AlphaComposite.SrcOver);
 }
 static void bar(Graphics2D d,int x,int y,int a,int b,int w,int c){
  line(d,x,y,a,b,w+4,ink);line(d,x,y,a,b,w,c);line(d,x-1,y-2,a-1,b-2,max(1,w/4),shade(c,.52));
 }
 static void mechanism()throws Exception{
  String[] names={"north","north_crafting","south","south_triggered","east","east_triggered","east_crafting","west","west_triggered","west_crafting","bottom"};
  for(String name:names){
   var o=src("block/crafter_east");var d=brush(o);
   boolean active=name.contains("crafting"),on=active||name.contains("triggered");
   int c=active?0xffbe38:on?0xf13921:0x732f31;
   if(name.startsWith("north")){
    panel(d,18,34,220,192,0x565161);
    panel(d,26,54,204,147,bronze);
    box(d,38,66,180,118,grad(66,118,0x0d0e17,0x342837));
    for(int i=0;i<5;i++){
     int x=39+36*i;panel(d,x,65,34,active?19:45,steel);
     panel(d,x,active?165:143,34,active?19:41,steel);
    }
    for(int i=-1;i<=1;i++)gem(d,128+i*43,126,10,c);
    panel(d,51,190,154,22,0x967446);line(d,74,201,182,201,5,c);
   }else if(name.startsWith("south")){
    panel(d,45,46,166,166,0x61545a);disk(d,128,128,70,bronze);disk(d,128,128,57,ink);
    for(int i=0;i<8;i++){bar(d,128,82,128,107,9,bronze);d.rotate(PI/4,128,128);}
    gem(d,128,128,33,c);
   }else if(name.equals("bottom")){
    panel(d,18,18,220,220,steel);
    for(int i=0;i<6;i++)panel(d,48,43+i*29,160,20,0x37313e);
   }else{
    if(name.startsWith("west")){d.translate(256,0);d.scale(-1,1);}
    // East face seen from +X: north (the output) is to the right.
    for(int i=0;i<2;i++){
     int x=158+i*32;
     for(int s:new int[]{-1,1})bar(d,x,130+s*27,x+22,130,9,on?c:gold);
    }
    gem(d,80,119,14,c);
   }
   if(on)halo(d,128,128,103,c,76);
   d.dispose();sprite("block/crafter_"+name,grain(o,7));
  }
  var sensor=src("block/sculk_sensor_side");var d=brush(sensor);
  for(int s:new int[]{-1,1})for(int i=0;i<2;i++){
   int x=128+s*(53+24*i);
   bar(d,x,144,x-s*21,174,9,0x996cad);bar(d,x,203,x-s*21,174,9,0x996cad);
  }
  disk(d,128,174,45,0x382951);gem(d,128,174,32,0xc582fb);halo(d,128,174,52,0xa061ff,60);
  d.dispose();sprite("block/calibrated_sculk_sensor_input_side",sensor);
  for(String state:new String[]{"off","on","off_ominous","on_ominous"}){
   boolean active=state.startsWith("on"),cold=state.contains("ominous");
   var o=blank();d=brush(o);
   int brass=cold?0x687a94:0x98633f;
   for(int x:new int[]{10,63,181,232})panel(d,x,0,14,256,steel);
   for(int y:new int[]{0,225}){
    panel(d,0,y,256,31,brass);
    for(int x:new int[]{17,69,187,239})stud(d,x,y+15,7);
   }
   for(int x:new int[]{0,230})panel(d,x,28,26,200,brass);
   for(int i=-1;i<=1;i++)panel(d,10,117+25*i,236,22,steel);
   disk(d,128,128,49,brass);disk(d,128,128,38,0x302b3e);
   gem(d,128,128,24,active?(cold?0x4af5fd:0xff9f26):0x555162);
   for(int x:new int[]{42,214})stud(d,x,128,7);
   d.dispose();sprite("block/vault_side_"+state,grain(o,13));
  }
 }
 static void bench()throws Exception{
  for(String name:new String[]{"cartography_table_side1","cartography_table_side2","cartography_table_side3","fletching_table_front","fletching_table_side","fletching_table_top","loom_top","loom_side","loom_bottom","composter_top","composter_side","composter_bottom"}){
   boolean comp=name.startsWith("composter"),loom=name.startsWith("loom"),map=name.startsWith("cartography");
   var o=src("block/loom_top");
   o=fn(o,(x,y,p)->mix(p,(comp?0x382622:loom?0x47202c:0x412328),comp?.53:.31));
   var d=brush(o);rim(d,0,0,256,256,9,0x78442b);
   if(name.endsWith("_bottom")){
    for(int y:new int[]{20,210})panel(d,0,y,256,24,0x70412a);
   }else if(comp){
    if(name.endsWith("_top")){
     cutout(d,32,32,192,192);rim(d,25,25,206,206,7,0x66442a);
     for(int x:new int[]{14,241})for(int y:new int[]{14,241})stud(d,x,y,6);
    }else{
     for(int x=0;x<256;x+=32){line(d,x,0,x,255,3,0x29181c);line(d,x+3,0,x+3,255,2,0xa57543);}
     for(int y:new int[]{25,191}){
      panel(d,0,y,256,29,0x635653);
      for(int x=18;x<256;x+=55)stud(d,x,y+14,6);
     }
    }
   }else{
    for(int x:new int[]{5,226})panel(d,x,0,25,256,0x66371e);
    for(int y:new int[]{6,223}){
     panel(d,0,y,256,26,0x744128);for(int x:new int[]{17,239})stud(d,x,y+13,7);
    }
    if(map){
     int i=name.charAt(name.length()-1)-'1';
     for(int j=0;j<3;j++){
      int x=45+(i*19+j*15)%39,y=47+53*j,w=176-(x-45);
      box(d,x,y,w,42,grad(y,42,0x75462f,0xf5dfaa,0xd3a66a,0x5b3824));rim(d,x,y,w,42,3,0xab7247);
      panel(d,x+41+i*18,y-2,14,46,j==i?0xb43e2d:0x71412b);
      disk(d,x,y+21,21,0xc89b63);disk(d,x,y+21,14,0x643a29);disk(d,x,y+21,7,0xe2be82);
     }
     if(i==1){disk(d,149,116,54,bronze);disk(d,149,116,43,0x303744);
      poly(d,0xcf4836,163,78,160,120,138,112);poly(d,0xffe6a4,135,154,160,120,138,112);stud(d,149,116,6);}
    }else if(loom){
     for(int i=0;i<18;i++){
      int x=43+i*10;
      int co=i%5==1?0xcc8846:i%5==2?0xa14842:0xddc694;
      line(d,x,35,x,224,6,0x3e2427);line(d,x-1,35,x-1,222,4,co);
     }
     if(name.endsWith("side")){
      for(int y:new int[]{48,153}){
       panel(d,34,y,188,57,0x653324);
       for(int x=51;x<211;x+=6)box(d,x,y+3,5,50,grad(y,50,0x322033,y==48?0xc8554a:0x567482,0x372334));
      }
     }else{
      d.rotate(-.29,128,128);poly(d,ink,27,128,59,103,197,103,229,128,197,153,59,153);
      panel(d,53,107,150,42,0x8c4c2b);panel(d,69,113,118,30,0x39212c);bar(d,86,128,170,128,13,0xcc6c44);
     }
    }else{
     if(name.endsWith("front")){
      for(int r=88;r>4;r-=20)disk(d,128,128,r,r%40==8?0xb34536:0xe9daab);
      stud(d,128,128,6);
     }else if(name.endsWith("top"))d.drawImage(src("block/fletching_table_top"),24,24,206,206,null);
     else{
      for(int x=58;x<224;x+=35){
       bar(d,x,64,x,204,6,0xdaaa65);
       poly(d,0xbcc4c5,x,40,x+13,79,x,73,x-13,79);
       poly(d,x%2==0?0xbd5548:0xeccf97,x-11,164,x,151,x+11,164,x+11,206,x,194,x-11,206);
      }
      panel(d,29,121,198,23,0x5b3830);
     }
    }
   }
   d.dispose();sprite("block/"+name,grain(o,7));
  }
  for(String name:new String[]{"hopper_outside","hopper_inside","hopper_top","cauldron_inner","cauldron_side","cauldron_top"}){
   boolean pot=name.startsWith("cauldron");
   var o=src("block/cauldron_inner");o=fn(o,(x,y,p)->mix(p,pot?0x393847:0x28272f,.41));
   var d=brush(o);
   if(name.endsWith("top")){
    cutout(d,32,32,192,192);rim(d,0,0,256,256,pot?15:9,pot?0x6a6774:0x797581);rim(d,23,23,210,210,9,0x51474c);
    for(int x:new int[]{16,239})for(int y:new int[]{16,239})stud(d,x,y,pot?6:8);
   }else if(name.endsWith("outside")||name.endsWith("side")){
    for(int y:new int[]{0,pot?180:59})panel(d,0,y,256,20,pot?0x67616a:0x54505b);
    if(pot){
     for(int x:new int[]{34,220}){panel(d,x-11,12,22,188,0x514951);stud(d,x,33,7);stud(d,x,184,6);}
     disk(d,128,85,35,0x40394b);disk(d,128,85,25,bronze);disk(d,128,85,16,ink);
    }else for(int x:new int[]{15,86,169,240})stud(d,x,37,6);
   }else {
    rim(d,30,30,196,196,12,0x46404b);disk(d,128,128,59,0x39333d);
    for(int r=0;r<6;r++){bar(d,128,86,128,108,9,0x5a5258);d.rotate(PI/3,128,128);}
   }
   d.dispose();sprite("block/"+name,grain(o,8));
  }
 }
 static void interfaceArt()throws Exception{
  String crafter=gui+"container/crafter/";
  var dust=src(crafter+"powered_redstone");
  sprite(crafter+"unpowered_redstone",fn(dust,(x,y,p)->mix(p,0x332333,.61)));
  var d=brush(dust);halo(d,137,123,94,0xff842a,160);gem(d,138,126,37,0xff4821);d.dispose();
  sprite(crafter+"powered_redstone",dust);
  var crown=blank();d=brush(crown);
  poly(d,ink,8,66,79,107,128,26,174,107,248,66,216,206,40,206);
  poly(d,gold,23,87,82,124,128,48,174,124,233,87,205,189,49,189);
  panel(d,42,161,172,40,bronze);gem(d,128,131,23,0xa54e43);
  bar(d,38,227,218,30,21,0xed5346);d.dispose();sprite(gui+"player_list/remove_operator",crown);
  var door=blank();d=brush(door);
  panel(d,20,19,141,219,bronze);box(d,47,45,91,173,0x39263a);
  poly(d,0xd3874a,47,45,112,71,112,242,47,220);stud(d,92,145,10);
  bar(d,138,129,231,129,25,0xff6345);bar(d,197,88,239,129,22,0xff754f);bar(d,197,171,239,129,22,0xe95238);d.dispose();
  sprite(gui+"player_list/remove_player",door);
  String maps=gui+"container/cartography_table/";
  var map=src(maps+"map");d=brush(map);
  for(int j=0;j<4;j++){
   bar(d,41,48,92,48,6,0xffdf96);bar(d,41,48,41,95,6,0xffdf96);d.rotate(PI/2,128,128);
  }
  bar(d,150,155,204,209,21,0x724a2c);
  disk(d,126,121,55,bronze);disk(d,126,121,46,0x618f92);
  bar(d,126,95,126,148,8,0xfff4bf);bar(d,99,121,154,121,8,0xfff4bf);d.dispose();
  sprite(maps+"scaled_map",map);
  var xp=src(gui+"container/villager/experience_bar_current");
  sprite(gui+"container/villager/experience_bar_result",fn(xp,(x,y,p)->mix(p,0xfff2ae,(x+y)%18<5?.8:.45)));
  for(String name:new String[]{"friends/accept","friends/reject","pending_invite/accept","pending_invite/reject","recipe_book/filter_enabled","recipe_book/furnace_filter_enabled","world_list/error","world_list/warning","widget/slider_handle"}){
   var a=src(gui+name);int w=a.getWidth(),h=a.getHeight();
   sprite(gui+name+"_highlighted",fn(a,(x,y,p)->{
    if(a(p)<12)return p;
    boolean edge=x<3||x>=w-3||y<3||y>=h-3||a(a.getRGB(x-3,y))<80||a(a.getRGB(x+3,y))<80||a(a.getRGB(x,y-3))<80||a(a.getRGB(x,y+3))<80;
    return mix(p,0xffec9e,edge?.92:.18);
   }));
  }
  for(String k:new String[]{"item_used","item_crafted","item_dropped","item_picked_up","item_broken"}){
   var o=blank();d=brush(o);
   if(k.endsWith("crafted")){
    d.rotate(.75,128,128);bar(d,124,84,124,241,28,0x965324);panel(d,31,45,191,76,steel);
    panel(d,95,36,64,96,bronze);gem(d,127,82,17,0x469fae);
   }else if(k.endsWith("broken")){
    poly(d,ink,13,239,42,156,117,75,126,129,167,134,91,207);
    poly(d,0x9cc3ce,20,231,52,159,111,90,110,142,147,141,82,198);
    poly(d,0xf6e6af,151,84,205,22,246,13,228,66,176,112);
    bar(d,42,109,138,208,15,gold);bar(d,149,50,146,11,8,gold);bar(d,197,119,241,123,9,gold);
   }else if(k.endsWith("used")){
    // A used tool, marked with a check.
    bar(d,44,213,167,90,23,0xa36238);bar(d,116,43,211,137,36,0x8293a8);
    bar(d,105,182,151,224,20,0xaed882);bar(d,151,224,232,133,20,0x88ca65);
   }else{
    panel(d,22,92,98,93,0x8c7160);gem(d,72,137,30,0x4ea4af);
    boolean up=k.endsWith("up");
    if(up){d.translate(0,256);d.scale(1,-1);}
    int color=up?0x9dda8c:0xed985a;
    bar(d,181,37,181,210,22,color);
    for(int s:new int[]{-1,1})bar(d,181+s*52,155,181,211,20,color);
   }
   d.dispose();sprite(gui+"statistics/"+k,o);
  }
  for(String kind:new String[]{"task","goal","challenge"})for(boolean got:new boolean[]{true,false}){
   var o=blank();d=brush(o);
   int bevel=kind.equals("task")?4:kind.equals("goal")?32:47;
   int edge=got?0xc58b42:0x706776;
   int[] x={bevel,256-bevel,253,253,256-bevel,bevel,3,3},y={3,3,bevel,256-bevel,253,253,256-bevel,bevel};
   var plate=new Polygon(x,y,8);
   d.setPaint(grad(1,255,got?0x553435:0x2d2934,got?0x8a523a:0x48424b));d.fill(plate);
   for(int w:new int[]{16,11,4}){
    d.setStroke(new BasicStroke(w));d.setColor(col(w==16?ink:w==11?edge:shade(edge,.55)));d.draw(plate);
   }
   for(int i=0;i<4;i++){
    if(kind.equals("goal"))stud(d,26,26,9);
    if(kind.equals("challenge")){
     poly(d,ink,0,50,0,0,53,0,30,31);facet(d,1,1,39,39,got?0x5bddcf:0x93869b);
     facet(d,101,0,54,24,edge);
    }
    d.rotate(PI/2,128,128);
   }
   d.dispose();sprite(gui+"advancements/"+kind+"_frame_"+(got?"":"un")+"obtained",o);
  }
 }
 static void gear()throws Exception{
  for(String name:new String[]{"llama_body/light_gray","happy_ghast_body/light_gray_harness"}){
   String key="entity/equipment/"+name;
   var o=src(key);
   sprite(key,fn(o,(x,y,p)->a(p)==0?0:mix(p,0xd4dfed,.10+.45*min(1,l(p)/86.))));
  }
  for(String name:new String[]{"seagrass","kelp"}){
   var plant=src("item/"+name);
   sprite("item/"+name,pal(plant,0x173b38,name.equals("kelp")?0x6f9344:0x3e986c,0xe1e68f,1.04));
  }
  for(String name:new String[]{"depth_strider","soul_speed"}){
   String k="item/runefall/"+name;
   var a=src(k);boolean water=name.startsWith("depth");
   var o=fn(a,(x,y,p)->{
    if(a(p)<1||!(b(p)>red(p)*1.24&&g(p)>red(p)*1.21))return p;
    return mix(p,water?rgb(l(p)*.39,l(p)*1.42,l(p)*1.81):rgb(l(p)*1.46,l(p)*.81,l(p)*1.95),.89);
   });
   var d=brush(o);d.rotate(.147,131,112);
   disk(d,131,110,36,water?0x185877:0x613084);
   if(water){
    for(int y:new int[]{102,117})for(int i=0;i<4;i++)
     line(d,108+12*i,y+(i%2)*7,120+12*i,y+7-(i%2)*7,5,0xb7ffff);
   }else{
    poly(d,0xffdf94,122,85,138,86,139,112,151,120,151,127,116,127,116,114,124,109);
    for(int y:new int[]{93,105})line(d,109,y,117,y,4,0xd8b4ff);
   }
   d.dispose();sprite(k,o);
  }
  var o=blank();var d=brush(o);
  poly(d,ink,11,226,56,200,195,200,245,219,245,241,11,248);
  poly(d,0xc0ad99,17,226,57,204,193,204,238,220,192,232);
  panel(d,15,222,226,23,0x776b6a);
  for(int x:new int[]{93,159}){
   panel(d,x-10,134,21,80,0x955327);panel(d,x-14,191,29,25,bronze);stud(d,x,202,5);
   panel(d,x-10,63,21,91,0x91542b);
  }
  panel(d,115,13,26,60,0xa36735);panel(d,110,14,36,16,bronze);
  panel(d,26,46,202,27,0xac6734);panel(d,71,128,113,22,0x804428);
  for(int x:new int[]{34,92,159,218})stud(d,x,59,7);
  for(int x:new int[]{14,217}){panel(d,x,64,24,81,0xa46233);panel(d,x-3,130,30,14,bronze);}
  gem(d,128,59,13,0x52b9bf);d.dispose();sprite("item/armor_stand",grain(o,10));
  // Shulker shells are cutouts. Remove the four residual interpolation pixels
  // on the scaled atlases, retaining each variant's exact UVs.
  for(String path:inputs.get(512).stream().map(ZipEntry::getName).filter(k->k.startsWith(prefix+"entity/shulker/shulker")&&k.endsWith(".png")).toList()){
   String k=path.substring(prefix.length(),path.length()-4);
   for(int n:inputs.keySet())save(n,k,fn(old(n,k),(x,y,p)->a(p)<128?0:p|0xff000000));
  }
 }
 static void fx()throws Exception{
  for(int n:inputs.keySet())for(int i=0;i<10;i++){
   // OIT is alpha-blended. Map the seal's groove and bevel to two opacities.
   var a=old(n,"block/destroy_stage_"+i);
   save(n,"block/destroy_oit_stage_"+i,fn(a,(x,y,p)->a(p)<128?0x01ffffff:l(p)<124?0x7f000000:0x3fffffff));
  }
  for(int i=0;i<12;i++)for(String k:new String[]{"sonic_boom","gust"}){
   boolean sonic=k.startsWith("sonic");
   var o=blank();var d=brush(o);double t=i/11.;
   d.translate(128,128);d.rotate(t*2.7);d.setComposite(AlphaComposite.SrcOver.derive((float)(1-.76*t*t)));
   for(int band=0;band<(sonic?2:3);band++){
    double radius=sonic?26+85*t-17*band:24+band*30+t*21;
    int count=sonic?7:2;
    for(int j=0;j<count;j++){
     double ang=j*2*PI/count+.4*band;
     for(int s=0;s<19;s++){
      double u=s/19.,v=(s+1)/19.,size=(sonic?1.87:1.55)*PI/count;
      double r1=radius+(sonic?6*sin(PI*u):23*(u-.5)),r2=radius+(sonic?6*sin(PI*v):23*(v-.5));
      int co=sonic?(band==0?0x9dfcf1:0x3cacae):0xf0f6ff;
      line(d,(int)(cos(ang+u*size)*r1),(int)(sin(ang+u*size)*r1),(int)(cos(ang+v*size)*r2),(int)(sin(ang+v*size)*r2),
       2+sin(PI*u)*(sonic?10:7)*(1-.55*t),co);
     }
    }
   }
   d.dispose();sprite("particle/"+k+"_"+i,o);
  }
  var stinger=blank();var d=brush(stinger);
  poly(d,0x4d3025,0,0,48,0,64,8,48,16,0,16);poly(d,0xeac88b,0,1,44,2,63,8,0,8);
  d.dispose();sprite("entity/bee/bee_stinger",stinger);
  for(boolean open:new boolean[]{true,false}){
   var eye=blank();d=brush(eye);disk(d,64,64,63,0x2a545d);
   disk(d,64,64,53,open?0xee9a32:0x367184);
   if(open){
    poly(d,0x291734,64,18,80,64,64,110,48,64);disk(d,81,46,7,0xffefbb);
   }else{
    for(int x=20;x<108;x++)line(d,x,(int)(63+19*sin((x-20)*PI/88)),x+1,(int)(63+19*sin((x-19)*PI/88)),8,0x142b36);
   }
   d.dispose();sprite("entity/conduit/"+(open?"open":"closed")+"_eye",eye);
   // Cube net: shell is 6x6 per face, activated cage is 8x8, on a 32x16 sheet.
   var sheet=img(512,256);int side=open?8:6;
   for(int[] at:new int[][]{{1,0},{2,0},{0,1},{1,1},{2,1},{3,1}}){
    d=ctx(sheet);d.translate(at[0]*side*16,at[1]*side*16);d.scale(side/16.,side/16.);
    if(!open){
     panel(d,0,0,256,256,0x326775);
     for(int i=0;i<11;i++){bar(d,118,123,128,32,12,0x65b3ab);d.rotate(2*PI/11,128,128);}
     gem(d,128,128,48,0x5be1cb);
    }else{
     rim(d,0,0,256,256,23,0x418883);
     for(int j=0;j<4;j++){
      bar(d,11,92,92,11,18,bronze);gem(d,34,34,19,0x4ce4cf);
      d.rotate(PI/2,128,128);
     }
    }
    d.dispose();
   }
   sprite("entity/conduit/"+(open?"cage":"base"),grain(sheet,9));
  }
  for(String k:new String[]{"plant","pond","sunflowers"}){
   var picture=ImageIO.read(Path.of("gallery-art",k+".png").toFile());
   sprite("painting/"+k,picture);
  }
 }
 // Flat items that used block sprites with intermediate alpha. Keep the world
 // textures intact, including colored glass and interpolated sculk animation.
 static void inventory()throws Exception{
  String cuts="""
    acacia_sapling activator_rail allium azure_bluet birch_sapling blue_orchid brown_mushroom
    bush cactus_flower cherry_sapling closed_eyeblossom cobweb cornflower crimson_fungus
    crimson_roots dandelion dark_oak_sapling dead_bush detector_rail fern frogspawn glow_lichen
    golden_dandelion hanging_roots jungle_sapling ladder lily_of_the_valley lily_pad oak_sapling
    orange_tulip oxeye_daisy pale_hanging_moss pale_oak_sapling pink_tulip poplar_sapling
    poppy powered_rail rail red_mushroom red_shrub red_tulip sculk_vein short_dry_grass
    short_grass spruce_sapling tall_dry_grass vine warped_fungus warped_roots white_tulip
    wither_rose large_fern_top lilac_top peony_top rose_bush_top sunflower_front tall_grass_top
    twisting_vines_plant weeping_vines_plant glass
    """;
  var source=new TreeSet<>(Arrays.asList(cuts.strip().split("\\s+")));
  inputs.get(512).stream().map(ZipEntry::getName).filter(k->k.startsWith(prefix+"block/")&&k.endsWith("_stained_glass.png"))
   .forEach(k->source.add(k.substring((prefix+"block/").length(),k.length()-4)));
  if(source.size()!=76)throw new IllegalStateException("Inventory cuts: "+source.size());
  for(String k:source){
   boolean glass=k.endsWith("glass");
   String id=glass?k+"_pane":k.replaceFirst("_(top|front|plant)$","");
   for(int n:inputs.keySet()){
    var im=old(n,"block/"+k);
    if(im.getWidth()!=n)throw new IllegalStateException(k);
    var icon=fn(im,(x,y,p)->{
     if(!glass)return a(p)<128?0:p|0xff000000;
     double u=(x+.5)/n,v=(y+.5)/n,dist=min(min(u,v),min(1-u,1-v));
     if(dist<.054)return p|0xff000000;
     if(dist<.076)return 0xff000000|shade(k.equals("glass")?0x8db7bc:p,.38);
     if(dist>.14&&(abs(u+v-.82)<.059||abs(u+v-1.08)<.022))
      return 0xff000000|shade(k.equals("glass")?0xacd4db:p,.55);
     return a(p)>=128?p|0xff000000:0;
    });
    save(n,"item/runefall/cutout/"+id,icon);
   }
  }
 }
 public static void main(String[] args)throws Exception{
  ImageIO.setUseCache(false);
  for(int n:new int[]{64,128,256,512})inputs.put(n,new ZipFile("../outputs/Kiesvorschau/Runefall-Kies-26.3-"+n+"x.zip"));
  try{
   mechanism();bench();interfaceArt();gear();fx();Bloom10.garden();inventory();
   Files.write(folder.resolve("list.txt"),keys);System.out.println(keys.size()+" material and interface corrections per scale");
  }finally{for(var input:inputs.values())input.close();}
 }
}
