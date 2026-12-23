import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Ui extends Heroes {
 static int brass=0xcb8d40,ink=0x1b1120;
 static void hud(String key,BufferedImage o)throws Exception {put("gui/sprites/hud/"+key,o);}
 static BufferedImage heart(String name){
 boolean empty=name.contains("container"),blink=name.contains("blinking"),hard=name.contains("hardcore");
 int co=name.contains("frozen")?0x42c8ff:name.contains("poisoned")?0x89be24:name.contains("withered")?0x755287:name.contains("absorbing")?0xffbd19:name.contains("vehicle")?0xdd7642:0xec1736;
 BufferedImage o=img(54,54);Graphics2D d=ctx(o);Path2D h=new Path2D.Double();h.moveTo(27,48);h.curveTo(15,38,4,30,4,18);h.curveTo(4,4,19,1,27,12);h.curveTo(36,1,50,5,50,18);h.curveTo(50,30,39,39,27,48);h.closePath();
 d.setStroke(new BasicStroke(7,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));d.setColor(col(blink?0xfff0c3:0x160f1d));d.draw(h);
 d.setPaint(empty?grad(5,46,0x130e1b,0x443347,0x261d2a):grad(5,46,mix(co,0xffddb5,.68),co,light(co,.81),light(co,.34)));d.fill(h);
 d.setPaint(grad(4,43,0xffeb9a,0x7d4326,0xd18c45));d.setStroke(new BasicStroke(2.6f));d.draw(h);
 if(!empty){halo(d,18,16,12,0xffe6ce,139);line(d,12,18,17,13,4,0xfff7ce);if(hard)facet(d,18,16,18,23,0x362033);}
 if(name.contains("half")){d.setComposite(AlphaComposite.Clear);d.fillRect(27,0,27,54);}
 d.dispose();return o;}
 static BufferedImage bar(int w,int h,int co,boolean progress){
 BufferedImage o=img(w,h);Graphics2D d=ctx(o);
 box(d,0,0,w,h,grad(0,h,0x151122,0x241e35,0x30293b));rim(d,0,0,w,h,5,0xab7740);
 if(progress)box(d,4,4,w-8,h-8,grad(4,h-8,mix(co,0xebffbf,.83),co,light(co,.55)));
 for(int j=1;j<18;j++)box(d,j*w/18,4,2,h-8,rgba(0x171222,150));d.dispose();return o;}
 static BufferedImage disc(String type){
 boolean empty=type.contains("empty");BufferedImage o=img(54,54);Graphics2D d=ctx(o);
 if(type.startsWith("armor")){int co=empty?0x453747:0x99b9d1;poly(d,ink,3,7,27,1,51,7,50,30,41,44,27,53,13,44,4,30);
 poly(d,brass,7,10,27,5,47,10,46,29,38,41,27,49,16,41,8,29);
 poly(d,co,10,13,27,8,44,13,42,29,35,39,27,45,19,39,12,29);
 poly(d,light(co,.6),27,8,44,13,42,29,35,39,27,45);if(!empty)facet(d,17,12,20,25,0xf2e5ad);}
 if(type.startsWith("food")){BufferedImage s=get("item/cooked_chicken");if(empty)s=pal(s,0x1c1222,0x493342,0x664a39,.93);else if(type.contains("hunger"))s=dye(s,0x91ab26,1);d.drawImage(s,0,0,54,54,null);}
 if(type.startsWith("air")){d.setPaint(grad(5,42,0xe5fffb,0x49d5ff,0x106089));d.setStroke(new BasicStroke(5));d.drawOval(6,6,42,42);if(!empty)halo(d,22,17,16,0xd0ffff,199);if(type.contains("bursting")){d.setComposite(AlphaComposite.Clear);d.fillRect(19,0,17,14);}}
 if(type.contains("half")){d.setComposite(AlphaComposite.Clear);d.fillRect(type.startsWith("food")?0:27,0,27,54);}d.dispose();return o;}
 static BufferedImage belt(int count,boolean select){
 int w=count==9?728:count==1?96:116,h=count==9?88:count==1?92:96;BufferedImage o=img(w,h);Graphics2D d=ctx(o);
 if(!select){box(d,0,0,w,h,grad(0,h,0x412436,0x130f20,0x2d2336));rim(d,0,0,w,h,7,brass);for(int i=0;i<(count==9?9:1);i++){
 int x=count==9?5+i*80:19,y=count==9?5:9;box(d,x,y,78,78,grad(y,78,0x100f19,0x201e32,0x41354a));rim(d,x,y,78,78,4,0x8c6f54);}
 for(int x=0;x<=count&&count==9;x++){facet(d,x*80-1,0,11,11,0xfbc761);facet(d,x*80-1,77,11,11,0xcb8f4b);}}
 else{rim(d,1,0,w-2,h,10,0xffc543);rim(d,10,9,w-20,h-18,3,0xfeeea1);for(int x:new int[]{0,w-18})for(int y:new int[]{0,h-18})facet(d,x,y,18,18,0x35deff);}
 d.dispose();return o;}
 static void hudAll()throws Exception{
 for(String f:names){if(!f.contains("textures/gui/sprites/hud/")||!f.endsWith(".png"))continue;
 String key=f.split("sprites/hud/")[1].replace(".png","");
 if(key.startsWith("heart/"))hud(key,heart(key));else if(key.matches("(food|air|armor).*"))hud(key,disc(key));}
 hud("hotbar",belt(9,false));hud("hotbar_selection",belt(1,true));hud("hotbar_offhand_left",belt(2,false));hud("hotbar_offhand_right",flip(belt(2,false),true,false));
 for(String type:new String[]{"experience","jump"}){hud(type+"_bar_background",bar(728,20,0,false));hud(type+"_bar_progress",bar(728,20,type.equals("jump")?0x3cdaf4:0x8be238,true));}hud("jump_bar_cooldown",bar(728,20,0xe28942,true));
 for(int i=0;i<3;i++){BufferedImage o=img(800,80);Graphics2D d=ctx(o);int co=i==1?0xc52e24:i==2?0x343038:0x78191c;
 box(d,0,0,800,80,grad(0,80,light(co,1.4),co,light(co,.55)));rim(d,0,0,800,80,12,i==2?0x75707b:i==1?0xffcf5a:brass);d.dispose();
 String key="gui/sprites/widget/button"+(i==1?"_highlighted":i==2?"_disabled":"");put(key,o);
 json("assets/minecraft/textures/"+key+".png.mcmeta","{\"gui\":{\"scaling\":{\"type\":\"nine_slice\",\"width\":200,\"height\":20,\"border\":3}}}");}
 }
 static void slot(Graphics2D d,int x,int y,int size){
 int u=x*4-4,v=y*4-4,w=size*4+8;box(d,u,v,w,w,grad(v,w,0x100e1a,0x29233a,0x3c3346));rim(d,u,v,w,w,5,0xa3794d);}
 static void slots(Graphics2D d,int x,int y,int cols,int rows){
 for(int i=0;i<cols;i++)for(int j=0;j<rows;j++)slot(d,x+i*18,y+j*18,16);}
 static void arrow(Graphics2D d,int x,int y){
 poly(d,0x392136,x,y+11,x+49,y+11,x+49,y,x+87,y+33,x+49,y+66,x+49,y+55,x,y+55);
 poly(d,0x896043,x+6,y+17,x+56,y+17,x+56,y+13,x+78,y+33,x+56,y+52,x+56,y+48,x+6,y+48);}
 static void container(String key)throws Exception{
 boolean chest=key.equals("generic_54"),inventory=key.equals("inventory"),craft=key.equals("crafting_table"),hopper=key.equals("hopper"),shulker=key.equals("shulker_box");
 int height=chest?222:hopper?133:166,origin=chest?140:hopper?51:84;
 BufferedImage o=img(1024,1024);Graphics2D d=ctx(o);d.drawImage(dye(k[2],0xefd49e,.24),0,0,704,height*4,null);
 rim(d,0,0,704,height*4,16,0x603127);rim(d,5,5,694,height*4-10,8,0xe6a24e);
 slots(d,8,origin,9,3);slots(d,8,origin+58,9,1);
 for(int x:new int[]{12,691})for(int y:new int[]{12,height*4-13})stud(d,x,y,9);
 if(inventory){slots(d,8,8,1,4);box(d,103,28,199,288,grad(28,288,0x130e1e,0x28273d,0x54384a));halo(d,202,161,142,0x329bbf,105);rim(d,103,28,199,288,7,0x8a673d);slot(d,77,62,16);
 slots(d,98,18,2,2);d.translate(538,119);d.scale(.81,.8);arrow(d,0,0);d.setTransform(new AffineTransform());slot(d,154,28,16);
 }else if(chest)slots(d,8,18,9,6);else if(shulker)slots(d,8,18,9,3);else if(hopper)slots(d,44,20,5,1);
 else if(craft){slots(d,30,17,3,3);slot(d,120,31,24);arrow(d,358,137);}
 else if(key.equals("dispenser"))slots(d,62,17,3,3);
 else{slot(d,56,17,16);slot(d,56,53,16);slot(d,112,31,24);arrow(d,316,137);poly(d,0x614136,224,190,228,167,241,178,252,144,272,181,266,197,245,204);}
 d.dispose();put("gui/container/"+key,o);}
 static void interfaceArt()throws Exception{
 hudAll();for(String key:"inventory crafting_table furnace blast_furnace smoker generic_54 hopper shulker_box dispenser".split(" "))container(key);
 }
 public static void main(String[] args)throws Exception{init();k=readTiles("castle","01245678bc","a","");cache.put("item/cooked_chicken",load(tx+"item/cooked_chicken"));interfaceArt();}
}
