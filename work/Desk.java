import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
/** Standalone layout proof. Uses World of Minecraft: Battle of Steve art and sample inventory entries. */
class Desk extends Vellum {
 static Graphics2D g;
 static BufferedImage art(String k)throws Exception{
    if(!changed.containsKey(k))return old(k);
    return ImageIO.read(Path.of(dest,prefix+k+".png").toFile());
 }
 static void sample(String key,int x,int y,int w,int h)throws Exception{
    var t=art(key);g.drawImage(t,x,y,w,h,null);
 }
 static void plate(String s,int x,int y)throws Exception{
    var im=art("gui/container/"+s);g.drawImage(im,x,y,x+528,y+498,0,0,704,664,null);
 }
 static void icon(String s,int x,int y,int size)throws Exception{
    sample("item/"+s,x,y,size,size);
 }
 static void text8(String t,int x,int y,int size,int co){
    g.setFont(new Font("Georgia",Font.BOLD,size));g.setColor(col(co));g.drawString(t,x,y);
 }
 static void button8(int x,int y)throws Exception{sample(S+"recipe_book/button",x,y,60,54);}
 static void sheet8()throws Exception{
    var im=img(1400,112+7*286);g=ctx(im);
    box(g,0,0,1400,im.getHeight(),grad(0,im.getHeight(),0x231b23,0x151720));int i=0;
    text8("World of Minecraft: Battle of Steve     /     Pergament",34,49,26,0xf2d295);
    rule(g,855,41,499);
    String[] labels=("Amboss|Leuchtfeuer|Schmelzofen|Braustand|Kartentisch|Werker|Werkbank|Kreativ · Inventar|Kreativ · Suche|Kreativ · Gegenstände|Werfer|Zaubertisch|Ofen|Spielmodus|Truhe|Schleifstein|Trichter|Pferd|Inventar|Webstuhl|Nautilus|Shulkerkiste|Schmiedetisch|Räucherofen|Steinsäge|Handel|Rezeptbuch|Fortschritte").split("[|]");
    var panels=new ArrayList<>(changed.keySet().stream().filter(k->k.startsWith("gui/container/")).toList());
    panels.add("gui/recipe_book");panels.add("gui/advancements/window");
    for(String k:panels){
      var f=art(k);int w=0,h=0;
      while(w<f.getWidth()&&a(f.getRGB(w,15))!=0)w++;
      while(h<f.getHeight()&&a(f.getRGB(16,h))!=0)h++;
      double sc=min(312./w,223./h);
      int mid=175+350*(i%4),line=88+286*(i/4);
      int x=mid-(int)(w*sc)/2,y=line+(223-(int)(h*sc))/2;
      g.drawImage(f,x,y,x+(int)(w*sc),y+(int)(h*sc),0,0,w,h,null);
      g.setFont(new Font("Georgia",Font.BOLD,17));
      text8(labels[i],mid-g.getFontMetrics().stringWidth(labels[i])/2,line+249,17,0xeed394);
      i++;
    }
    g.dispose();write("../outputs/World of Minecraft - Battle of Steve - Menues",im);
 }
 static void showcase()throws Exception{
    var im=img(1160,796);g=ctx(im);
    box(g,0,0,1160,796,grad(0,796,0x231b23,0x11151c,0x201820));
    text8("World of Minecraft: Battle of Steve",38,55,26,0xf2d295);
    text8("Pergament",949,55,26,0xf2d295);
    rule(g,650,45,270);
    String[] belt={"iron_sword","diamond_pickaxe","iron_axe","iron_shovel","bread","apple","bucket","torch","book"};
    for(int i=0;i<2;i++){
      g.translate(36+560*i,89);
      plate(i==0?"furnace":"crafting_table",0,0);
      text8("Inventar",24,231+0,23,0x44332f);
      if(i==0){
        text8("Ofen",228,38,24,0x44332f);
        icon("raw_iron",168,51,48);icon("coal",168,159,48);icon("iron_ingot",348,105,48);
        button8(60,102);sample(S+"container/furnace/lit_progress",168,108,42,42);
        g.setClip(237,102,47,48);sample(S+"container/furnace/burn_progress",237,102,72,48);
        g.setClip(null);
      }else{
        text8("Werkbank",86,38,24,0x44332f);
        for(int j=0;j<3;j++)icon("diamond",90+j*54,51,48);
        icon("stick",144,105,48);icon("stick",144,159,48);icon("diamond_pickaxe",372,105,48);
        button8(15,102);
      }
      String[] loot=i==0?new String[]{"gold_ingot","copper_ingot","emerald","diamond","lapis_lazuli","amethyst_shard","redstone"}:
        new String[]{"stick","string","flint","feather","leather","honeycomb","paper","bone"};
      for(int j=0;j<loot.length;j++)icon(loot[j],24+54*j,252,48);
      for(int j=0;j<9;j++)if(!belt[j].equals("torch"))icon(belt[j],24+54*j,426,48);
      g.translate(-36-560*i,-89);
    }
    sample(S+"hud/hotbar",216,661,728,88);sample(S+"hud/hotbar_selection",288,657,96,92);
    for(int j=0;j<9;j++)if(!belt[j].equals("torch"))icon(belt[j],228+80*j,673,64);
    sample(S+"hud/experience_bar_background",216,629,728,20);
    g.setClip(216,629,441,20);sample(S+"hud/experience_bar_progress",216,629,728,20);g.setClip(null);
    g.dispose();write("../outputs/World of Minecraft - Battle of Steve - Pergament",im);
 }
 public static void main(String[] args)throws Exception{
    init(args);
    var rows=Files.readAllLines(Path.of(dest,"HUD.tsv"));
    for(String row:rows.subList(1,rows.size()))changed.put(row.split("\\t")[1].replace(".png",""),"");
    sheet8();showcase();
 }
}
