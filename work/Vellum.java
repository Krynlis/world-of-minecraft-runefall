import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
/** World of Minecraft: Battle of Steve pre.8. The recipe book is the shared paper and border material. */
class Vellum extends Urgent {
 static BufferedImage vellum;
 static final int deep=0x291e26, gilt=0xc99c59, bark=0x62402c, wine=0x692f37;
 static final String P="gui/", S="gui/sprites/";
 static TreeMap<String,String> changed=new TreeMap<>();
 static String section;
 static void put8(String k,BufferedImage im)throws Exception{
    if(!base.getEntry(prefix+k+".png").isDirectory()){
     var src=old(k);
     if(src.getWidth()!=im.getWidth()||src.getHeight()!=im.getHeight())throw new AssertionError(k+" dimensions");
     write(dest+"/"+prefix+k,im);changed.put(k,section);
    }
 }
 // The outer three GUI units are preserved at native scale on all full panels.
 static void sheet(Graphics2D g,int x,int y,int w,int h,int e){
    int[] xx={x,x+e,x+w-e,x+w},yy={y,y+e,y+h-e,y+h};
    int[] u={0,12,576,588},v={0,12,652,664};
    for(int i=0;i<3;i++)for(int j=0;j<3;j++){
      if(i==1&&j==1&&w>2*h)fibers(g,x+e,y+e,w-2*e,h-2*e);
      else g.drawImage(vellum,xx[i],yy[j],xx[i+1],yy[j+1],u[i],v[j],u[i+1],v[j+1],null);
    }
 }
 static void fibers(Graphics2D d,int x,int y,int w,int h){
    int dw=min(560,w),dh=min(636,h);
    int sx=14+(560-dw)/2,sy=14+(636-dh)/2;
    d.drawImage(vellum,x,y,x+w,y+h,sx,sy,sx+dw,sy+dh,null);
 }
 static void leather(Graphics2D d,int x,int y,int w,int h,int depth,int co,int edge){
    fibers(d,x,y,w,h);
    int top=mix(co,0x0e0e1c,.29),bt=mix(co,0xb98268,.11);
    Paint tone=new GradientPaint(x,y,rgba(top,239),x,y+h,rgba(bt,233));
    box(d,x,y,w,h,tone);
    if(depth>0)rim(d,x,y,w,h,depth,edge);
 }
 static void well(Graphics2D d,int x,int y,int w,int h){
    leather(d,x*4,y*4,w*4,h*4,5,0x332333,0xab7948);
 }
 static void cell(Graphics2D d,int x,int y){well(d,x-1,y-1,18,18);}
 static void reward(Graphics2D d,int x,int y){
    leather(d,4*x-20,4*y-20,104,104,7,0x312332,gilt);
    rim(d,4*x-11,4*y-11,86,86,3,0x896544);
 }
 static void grid(Graphics2D d,int x,int y,int w,int h){
    for(int j=0;j<h;j++)for(int i=0;i<w;i++)cell(d,x+18*i,y+18*j);
 }
 static void rule(Graphics2D d,int x,int y,int w){
    int c=x+w/2;
    box(d,x,y,w,2,rgba(0x875831,128));box(d,x,y+2,w,1,rgba(0xffedb5,207));
    poly(d,bark,c-7,y+1,c,y-4,c+7,y+1,c,y+6);
    poly(d,0xf4c879,c-4,y,c,y-3,c+4,y,c,y+3);
 }
 static BufferedImage arrow8(boolean on){
   var o=img(96,64);var d=ctx(o);
   int light=on?0xffef99:0xc79551,mid=on?0xf9aa38:0x895632,lo=on?0xaa3e18:0x5e3b2b;
   Path2D q=new Path2D.Double();q.moveTo(6,16);q.lineTo(22,16);q.lineTo(35,25);
   q.lineTo(58,25);q.lineTo(51,9);q.lineTo(90,32);q.lineTo(51,55);q.lineTo(58,39);
   q.lineTo(35,39);q.lineTo(22,48);q.lineTo(6,48);q.lineTo(16,32);q.closePath();
   fill(d,q,grad(10,44,light,mid,lo));stroke(d,q,0x41232a,4);
   poly(d,light,55,14,85,32,63,31);
   poly(d,lo,56,50,64,35,84,33);
   poly(d,light,11,19,21,19,32,28,18,28);
   line(d,22,30,66,30,3,on?0xffedab:0xdbb273);
   poly(d,on?0xffeb81:0x482933,40,32,46,26,52,32,46,38);
   d.dispose();return o;
 }
 static BufferedImage flame(boolean on){
   var o=img(56,56);var d=ctx(o);Path2D p=new Path2D.Double();
   p.moveTo(29,53);p.curveTo(10,53,4,43,9,24);p.quadTo(13,31,16,30);
   p.curveTo(13,18,31,16,26,3);p.curveTo(38,9,41,20,37,29);
   p.quadTo(45,24,44,18);p.curveTo(55,34,48,53,29,53);p.closePath();
   fill(d,p,on?grad(5,48,0xffd865,0xf87921,0xc63315):grad(3,50,0x90603d,0x5c352b));
   stroke(d,p,0x4c2620,3);
   p.reset();p.moveTo(28,52);p.curveTo(21,51,17,45,20,38);p.quadTo(22,41,24,40);
   p.quadTo(24,36,32,23);p.curveTo(28,34,46,41,34,50);p.closePath();
   fill(d,p,on?grad(23,28,0xffb521,0xfff395,0xffde4b):grad(24,27,0xaf7950,0x8d5734));
   if(on)circle(d,29,45,4,0xfff8b5);d.dispose();return o;
 }
 static void flow(Graphics2D d,int x,int y,int w,int h){d.drawImage(arrow8(false),x*4,y*4,w*4,h*4,null);}
 static void plus(Graphics2D d,int x,int y){
    for(int v=0;v<=1;v++){int t=v==0?17:8,c=v==0?0x4a2d26:0xb38852;
      line(d,x*4-15,y*4,x*4+15,y*4,t,c);line(d,x*4,y*4-15,x*4,y*4+15,t,c);}
 }
 static void trough(Graphics2D d,int x,int y,int w,int h){leather(d,x*4,y*4,w*4,h*4,6,0x533527,0xa36c36);}
 static void panel(String key)throws Exception{
   String s=P+"container/"+key;
   var prior=old(s);var o=img(prior.getWidth(),prior.getHeight());var d=ctx(o);
   boolean creative=key.startsWith("creative_inventory/"),trade=key.equals("villager");
   int W=creative?195:trade?276:switch(key){case "gamemode_switcher"->125;case "beacon"->230;default->176;};
   int H=creative?136:switch(key){case "gamemode_switcher"->75;case "beacon"->219;case "hopper"->133;case "generic_54"->222;default->166;};
   sheet(d,0,0,W*4,H*4,12);
   if(creative){
     if(key.endsWith("tab_inventory")){
       grid(d,9,54,9,3);cell(d,35,20);cell(d,173,112);well(d,72,5,34,44);
       for(int x:new int[]{54,108})for(int y:new int[]{6,33})cell(d,x,y);
       line(d,708,466,738,496,6,0xb2745d);line(d,738,466,708,496,6,0xb2745d);
     }else{
       grid(d,9,18,9,5);trough(d,174,17,14,90);
       if(key.endsWith("tab_item_search"))leather(d,320,16,336,48,5,0x271b27,gilt);
     }
     grid(d,9,112,9,1);
   }else if(key.equals("gamemode_switcher")){
     // The four selectors are separate sprites.
     leather(d,12,12,W*4-24,85,5,0x31212a,gilt);
     leather(d,12,219,W*4-24,69,5,0x31212a,gilt);
   }else{
     int x=trade?108:key.equals("beacon")?36:8,y=H-82;
     grid(d,x,y,9,3);grid(d,x,y+58,9,1);rule(d,(x+2)*4,(y+55)*4,624);
     switch(key){
      case "generic_54"->grid(d,8,18,9,6);
      case "shulker_box"->grid(d,8,18,9,3);
      case "hopper"->grid(d,44,20,5,1);
      case "dispenser"->grid(d,62,17,3,3);
      case "inventory"->{grid(d,8,8,1,4);well(d,26,7,49,72);cell(d,77,62);grid(d,98,18,2,2);flow(d,135,30,17,12);cell(d,154,28);}
      case "crafting_table"->{grid(d,30,17,3,3);flow(d,89,34,24,16);reward(d,124,35);}
      case "furnace","blast_furnace","smoker"->{
       cell(d,56,17);cell(d,56,53);reward(d,116,35);
       d.drawImage(flame(false),224,144,null);flow(d,79,34,24,16);
      }

      case "anvil"->{cell(d,27,47);cell(d,76,47);cell(d,134,47);plus(d,59,55);flow(d,101,47,24,16);}
      case "beacon"->{cell(d,136,110);rule(d,70,410,780);}
      case "brewing_stand"->{
       // Brass tubing behind the separate fuel and brewing sprites.
       for(int v=0;v<=1;v++){
        int co=v==0?bark:0xc89952,t=v==0?12:5;
        line(d,136,102,196,102,t,co);line(d,196,102,196,182,t,co);line(d,196,182,239,182,t,co);
        line(d,348,130,348,244,t,co);line(d,257,170,441,170,t,co);
        line(d,257,170,257,218,t,co);line(d,441,170,441,218,t,co);
       }
       cell(d,56,51);cell(d,79,58);cell(d,102,51);cell(d,79,17);cell(d,17,17);
       trough(d,60,44,18,4);well(d,97,16,9,28);
      }
      case "cartography_table"->{cell(d,15,15);cell(d,15,52);cell(d,145,39);flow(d,36,33,24,16);plus(d,23,42);}
      case "crafter"->{grid(d,26,17,3,3);cell(d,134,35);flow(d,94,34,24,16);}
      case "enchanting_table"->{cell(d,15,47);cell(d,35,47);}
      case "grindstone"->{cell(d,49,19);cell(d,49,40);cell(d,129,34);flow(d,93,33,24,16);}
      case "horse","nautilus"->{cell(d,8,18);cell(d,8,36);well(d,26,17,52,54);}
      case "loom"->{cell(d,13,26);cell(d,33,26);cell(d,23,45);cell(d,143,57);trough(d,58,12,59,58);trough(d,118,12,14,58);}
      case "smithing"->{grid(d,8,48,3,1);cell(d,98,48);flow(d,67,48,24,16);well(d,121,17,48,56);}
      case "stonecutter"->{cell(d,20,33);cell(d,143,33);trough(d,51,14,66,56);trough(d,118,14,14,56);}
      case "villager"->{
        cell(d,136,37);cell(d,162,37);cell(d,220,37);flow(d,185,37,24,16);
        trough(d,4,16,89,142);trough(d,93,16,8,142);
        for(int i=0;i<7;i++)sheet(d,22,68+i*80,348,80,5);
      }
      default->throw new IllegalArgumentException(key);
     }
   }
   d.dispose();put8(s,o);
 }
 static void mainPanels()throws Exception{
    section="Inventar";
    var set=base.stream().map(ZipEntry::getName).filter(k->k.startsWith(prefix+P+"container/")&&k.endsWith(".png")).toList();
    if(set.size()!=26)throw new AssertionError();
    for(var file:set)panel(file.substring((prefix+P+"container/").length(),file.length()-4));
    for(String machine:new String[]{"furnace","blast_furnace","smoker"}){
      put8(S+"container/"+machine+"/burn_progress",arrow8(true));
      put8(S+"container/"+machine+"/lit_progress",flame(true));
    }
    var book=img(1024,1024);var d=ctx(book);
    sheet(d,0,0,768,768,12);d.dispose();put8(P+"book",book);
    var screen=img(1024,1024);d=ctx(screen);
    sheet(d,0,0,1008,560,12);rim(d,30,66,948,464,6,0xa26b3e);
    d.setComposite(AlphaComposite.Clear);d.fillRect(36,72,936,452);d.dispose();
    put8(P+"advancements/window",screen);
    var chest=img(360,216);d=ctx(chest);grid(d,1,1,5,3);d.dispose();put8(S+"container/horse/chest_slots",chest);
 }
 static void hotbar()throws Exception{
   section="HUD";
   var im=img(728,88);var d=ctx(im);
   sheet(d,0,0,728,88,6);
   for(int i=0;i<9;i++)leather(d,7+80*i,7,74,74,4,0x251c28,0x89502d);
   for(int i=1;i<9;i++){
     int x=i*80+4;
     poly(d,bark,x-4,44,x,35,x+4,44,x,53);
     poly(d,0xf2bc6a,x-2,44,x,39,x+2,44,x,49);
   }
   d.dispose();put8(S+"hud/hotbar",im);
   im=img(96,92);d=ctx(im);
   rim(d,2,1,92,90,7,0xf0b556);rim(d,9,8,78,76,2,0xf6d393);
   for(int x:new int[]{9,87})for(int y:new int[]{9,83}){
    poly(d,bark,x-9,y,x,y-9,x+9,y,x,y+9);
    poly(d,0x57cfcc,x-6,y,x,y-6,x+6,y,x,y+6);
    poly(d,0xb7f8e9,x-6,y,x,y-6,x+3,y);
   }
   d.dispose();put8(S+"hud/hotbar_selection",im);
   for(String side:new String[]{"left","right"}){
     im=img(116,96);d=ctx(im);int start=side.equals("left")?0:20;
     sheet(d,start,0,96,96,7);leather(d,start+10,10,76,76,4,0x281e2a,0x925c36);
     d.dispose();put8(S+"hud/hotbar_offhand_"+side,im);
   }
 }
 static void flameBubbles()throws Exception{
    section="Braustand";
    var im=img(48,116);var d=ctx(im);
    int[] xx={16,34,12,25,37,14,26},yy={10,27,41,57,76,87,104};
    for(int i=0;i<7;i++){
      int r=5+i%3*2;circle(d,xx[i],yy[i],r+2,0x543b32);circle(d,xx[i],yy[i],r,0x3e9a98);
      circle(d,xx[i]-2,yy[i]-2,r*.46,0xdcf8dc);
    }
    d.dispose();put8(S+"container/brewing_stand/bubbles",im);
    im=img(36,112);d=ctx(im);
    Path2D p=new Path2D.Double();p.moveTo(6,4);p.lineTo(30,4);p.lineTo(30,82);p.lineTo(35,82);p.lineTo(18,109);p.lineTo(1,82);p.lineTo(6,82);p.closePath();
    fill(d,p,grad(0,112,0xa5f8ec,0x55bead,0x2a9097));stroke(d,p,0x2a4444,3);
    d.dispose();put8(S+"container/brewing_stand/brew_progress",im);
 }

 static void other(String key)throws Exception{
    String k=key.substring(key.lastIndexOf('/')+1);
    String path=key.substring(P.length());
    boolean hot=k.contains("highlighted"),active=k.contains("selected")&&!k.contains("unselected");
    boolean disabled=k.contains("disabled");
    boolean tab=path.contains("/tab_")||k.equals("tab");
    boolean wdg=path.startsWith("sprites/widget/"),hud=path.startsWith("sprites/hud/");
    boolean button=k.equals("button")||k.startsWith("button_")||k.startsWith("realms_button");
    boolean bar=k.endsWith("bar_background")||path.startsWith("sprites/boss_bar/")&&k.endsWith("_background")&&!k.startsWith("notched");
    String mode=null;
    if(path.startsWith("container/"))return;
    if(path.startsWith("sprites/")){
      if( (path.contains("/creative_inventory/")||path.contains("/advancements/")||path.contains("/recipe_book/")||wdg)&&tab)mode="tab";
      if(bar)mode="bar";
      if(k.startsWith("effect_background"))mode="effect";
      if(k.equals("slot_background")||path.equals("sprites/gamemode_switcher/slot"))mode="well";
      if(path.contains("gamemode_switcher/selection"))mode="outline";
      if(path.contains("recipe_book/slot_"))mode="recipe";
      if(path.contains("recipe_book/overlay_recipe"))mode="roll";
      if((path.contains("/recipe_book/")||wdg)&&k.startsWith("page_"))mode="page";
      if(path.contains("/toast/")&&Set.of("advancement","recipe","system","now_playing","tutorial").contains(k))
        mode=k.equals("recipe")||k.equals("tutorial")?"roll":"dark";
      if(path.contains("/friends/")||path.contains("/social_interactions/")||path.contains("/popup/")){
       if(k.contains("background"))mode="dark";
       if(button)mode="button";
      }
      if(path.contains("/tooltip/"))mode=k.equals("frame")?"outline":"tooltip";
      if(path.contains("advancements/")&&!tab)mode=k.contains("frame")?"badge":"dark";
      if(k.startsWith("scroller"))mode=k.endsWith("background")?"well":"handle";
      if(path.contains("/anvil/text_field"))mode="well";
      if(path.contains("/enchanting_table/enchantment_slot"))mode="edit";
      if(path.contains("/beacon/button")||path.contains("/loom/pattern")||path.contains("/stonecutter/recipe"))mode="small";
      if(wdg){
       if(button)mode="button";
       if(k.equals("slot_frame"))mode="outline";
       if(k.startsWith("text_field")||k.startsWith("slider")||k.equals("preedit"))mode=k.contains("handle")?"handle":"well";
      }
    }else if(k.endsWith("background"))mode="tile";
    if(mode==null)return;
    String family=path.startsWith("sprites/")?path.split("/")[1]:"menu";
    section=family;
    var src=old(key);int w=src.getWidth(),h=src.getHeight(),t=min(w,h);
    var im=img(w,h);var d=ctx(im);
    int edge=hot?0xf9cd7e:active?0xdeaa5c:disabled?0x937653:0xb78950;
    int e=min(8,max(3,t/10));
    switch(mode){
     case "tab"->{
      if(active&&!wdg)sheet(d,0,0,w,h,7);
      else leather(d,0,0,w,h,6,active?wine:hot?0x694139:0x352333,edge);
     }
     case "recipe"->{
      boolean multi=k.contains("many");int off=multi?8:0;
      if(multi)leather(d,off,0,w-off,h-off,6,bark,gilt);
      leather(d,0,off,w-off,h-off,6,k.contains("uncraftable")?0x623936:0x352331,k.contains("uncraftable")?0xad784f:gilt);
     }
     case "roll"->sheet(d,0,0,w,h,e);
     case "small"->{
       sheet(d,0,0,w,h,5);
       if(hot||active||disabled)box(d,4,4,w-8,h-8,rgba(disabled?0x3f3739:active?0x963c1e:0xffeba9,disabled?142:88));
       rim(d,0,0,w,h,6,edge);
     }
     case "edit"->{
       sheet(d,0,0,w,h,e);
       if(hot||disabled)box(d,e,e,w-2*e,h-2*e,rgba(hot?0xffe6aa:0x754533,hot?128:84));
     }
     case "badge"->leather(d,0,0,w,h,8,k.contains("_obtained")?0x78442f:0x34232a,k.contains("_obtained")?gilt:0x916c4c);
     case "dark"->leather(d,0,0,w,h,e,k.contains("dark")?0x211920:0x36212c,edge);
     case "well"->leather(d,0,0,w,h,min(e,4),disabled?0x493239:0x241926,edge);
     case "outline"->{
       int a=path.contains("/tooltip/")?9:2;
       rim(d,a,a,w-2*a,h-2*a,6,gilt);
     }
     case "tooltip"->{
       // A repeating dark paper inset for white item names and coloured lore.
       for(int y=0;y<h;y++)for(int x=0;x<w;x++){
         int col=vellum.getRGB(41+x,94+y);
         im.setRGB(x,y,alpha(mix(col,0x211420,.941),248));
       }
     }
     case "effect"->{
       sheet(d,0,0,w,h,8);
       leather(d,9,9,w-18,h-18,3,hud?0x38222a:0x180f1b,0x795437);
       if(k.endsWith("ambient"))rim(d,2,2,w-4,h-4,6,0x5cae9c);
     }
     case "button"->{
       leather(d,0,0,w,h,8,hot?0x8c4035:disabled?0x3c3537:0x5c2830,edge);
       box(d,10,9,w-20,2,rgba(0xffde9d,hot?157:88));
     }
     case "handle"->{
       sheet(d,0,0,w,h,min(5,e));
       if(disabled)box(d,0,0,w,h,rgba(0x413431,133));
       if(h>26)for(int y=h/2-5;y<=h/2+5;y+=5)box(d,w/4,y,w/2,2,rgba(0x663821,163));
     }
     case "page"->{
       if(k.contains("backward")){d.translate(w,0);d.scale(-1,1);}
       int c=hot?0xb13f29:0x543325;
       poly(d,c, w/5,h/8, w*9/10,h/2, w/5,h*7/8,w/3,h/2);
       poly(d,hot?0xffd067:0xc78740,w/3,h/4,w*3/4,h/2,w/3,h*3/4,w*4/9,h/2);
     }
     case "bar"->{
       fibers(d,0,0,w,h);box(d,0,0,w,h,rgba(0x251724,224));
       rim(d,0,0,w,h,min(4,e),0xb08253);
     }
     case "tile"->{
       boolean ingame=k.startsWith("inworld"),list=k.contains("list");int opacity=ingame?192:255;
       for(int y=0;y<h;y++)for(int x=0;x<w;x++){
         int col=vellum.getRGB(76+min(x,w-1-x),85+min(y,h-1-y));
         im.setRGB(x,y,alpha(mix(col,list?0x221422:0x31212a,list?.927:.887),opacity));
       }
     }
     default->throw new AssertionError(mode);
    }
    d.dispose();put8(key,im);
 }
 public static void main(String[] args)throws Exception{
    init(args);vellum=old(P+"recipe_book");
    mainPanels();hotbar();flameBubbles();
    for(var file:base.stream().map(ZipEntry::getName).filter(k->k.startsWith(prefix+P)&&k.endsWith(".png")).sorted().toList())
      other(file.substring(prefix.length(),file.length()-4));
    var lines=new ArrayList<String>();lines.add("Bereich\tTextur");
    changed.forEach((key,group)->lines.add(group+"\t"+key+".png"));
    Files.write(Path.of(dest,"HUD.tsv"),lines);
    System.out.println("HUD "+changed.size());
 }
}
