import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Focus extends Insignia{
 static void hover()throws Exception{
 for(String dir:new String[]{"","bundle/"})for(int z=0;z<2;z++){
 var o=img(96,96);var g=ctx(o);
 if(z==0)box(g,16,16,64,64,rgba(0xffe6a3,24));
 else for(int i=0;i<4;i++){
 box(g,16,16,15,4,0xf0cd88);box(g,16,16,4,15,0xf0cd88);
 box(g,16,16,4,4,0xffefc9);g.rotate(pi/2,48,48);}
 g.dispose();emit(38,G+"container/"+dir+"slot_highlight_"+(z==0?"back":"front"),o);}
 for(String s:"checkbox_selected tab_selected tab".split(" ")){
 String k=G+"widget/"+s;var o=old(k);var g=ctx(o);
 int w=o.getWidth(),h=o.getHeight();stroke(g,new Rectangle2D.Double(3,3,w-6,h-6),0xffda8b,4);
 if(!s.contains("checkbox"))box(g,11,7,w-22,h-15,rgba(0xffd095,28));g.dispose();emit(28,k+"_highlighted",o);}
 String dir=G+"container/slot/";
 for(String s:"shield horse_armor llama_armor nautilus_armor nautilus_armor_inventory smithing_template_armor_trim smithing_template_netherite_upgrade".split(" ")){
 var o=img(256,256);var g=ctx(o);
 if(s.equals("shield")){poly(g,gleam,24,27,128,9,232,27,218,162,128,246,38,162);poly(g,bronze,56,54,128,40,200,54,186,148,128,208,70,148);}
 else if(s.startsWith("smithing"))mark(g,9,9,238,238,s.endsWith("upgrade")?6:9,gleam);
 else if(s.startsWith("llama")){poly(g,gleam,24,55,49,21,213,21,234,61,234,189,19,189);poly(g,bronze,34,72,218,72,134,173);for(int x=30;x<240;x+=32)line(g,x,184,x,218,14,gleam);}
 else{g.drawImage(current(I+(s.contains("horse")?"iron_horse_armor":"iron_nautilus_armor")),0,0,256,256,null);
 if(s.endsWith("inventory")){box(g,8,194,240,40,gleam);box(g,104,197,48,33,bronze);}}
 g.dispose();emit(28,dir+s,fn(o,(x,y,p)->a(p)<128?0:alpha(delta(0x776b66,(l(p)-90)*.26),196)));
 }}
 static void frames()throws Exception{
 int j=0;
 for(var s:"friends/loading icon/music_notes icon/trial_available realm_status/expires_soon".split(" ")){
 String k=G+s;var src=old(k);int w=src.getWidth(),n=new int[]{3,8,6,2}[j],h=src.getHeight()/n;
 var o=img(w,h*n);var g=ctx(o);
 for(int i=0;i<n;i++){
 var d=(Graphics2D)g.create();d.translate(0,h*i);d.clipRect(0,0,w,h);
 int c=0xffdb83;
 if(j==0){for(int u=0;u<3;u++)circle(d,4+6*u,u==i?3:5,2,u==i?c:steel);}
 if(j==1){
 d.translate(0,6*sin(i*pi/4));for(int x:new int[]{21,48}){int y=x==21?44:38;circle(d,x-7,y,10,ink);circle(d,x-7,y,8,c);line(d,x,y,x,y-28,5,c);}
 line(d,21,16,48,10,7,c);star(d,9,16,3+i%3,4,gleam);}
 if(j==2){facet(d,2,1,28,30,0x2a97bf);star(d,7+i*4,20-i*2,4+i%3,4,0xfff1af);}
 if(j==3){circle(d,20,56,20,ink);hoop(d,20,56,17,3,i==0?0xc68a46:0xf9cb72);line(d,20,56,20,44,3,c);line(d,20,56,30,56+i*6,3,c);}
 d.dispose();}
 g.dispose();emit(26,k,o);j++;
 }}
 static void particles()throws Exception{
 int i=0;for(String s:"angry critical_hit damage enchanted_hit".split(" ")){
 var o=img(128,128);var g=ctx(o);
 switch(i++){
 case 0->{for(int u=0;u<4;u++){stroke(g,new QuadCurve2D.Double(8,49,49,53,49,8),ink,17);stroke(g,new QuadCurve2D.Double(8,49,49,53,49,8),0xff7143,9);g.rotate(pi/2,64,64);}}
 case 1->{star(g,64,64,61,6,0xc08657);star(g,64,64,44,6,0xffedb5);}
 case 2->heart(g,8,10,112,0xa22d30,true);
 case 3->{facet(g,37,8,63,110,0x4cdbee);star(g,23,41,20,4,0xc1fffd);star(g,99,81,18,4,0x95fafb);}
 }g.dispose();emit(30,"particle/"+s,o);}
 for(String s:new String[]{"heart","bioluminescent_layer","pulsating_spots_1","pulsating_spots_2"}){
 var o=img(1024,1024);var g=ctx(o);if(s.equals("heart")){
 halo(g,160,169,68,0x21e7c7,166);heart(g,118,127,84,0x2bd0c4,false);heart(g,136,140,48,0xb6fff3,false);
 }else if(s.startsWith("bio")){
 for(int x:new int[]{-1,1})for(int j=0;j<4;j++){
 stroke(g,new QuadCurve2D.Double(160+x*67,111+29*j,160+x*46,120+29*j,160+x*37,139+29*j),0x51cabe,7);}
 for(var q:parts("warden"))if(q.name().endsWith("_arm")){
 var t=rect(o,q);if(t.isEmpty())continue;
 for(int u=0;u<3;u++)line(g,t.x+t.width/4,t.y+t.height/3+u*12,t.x+t.width*3/4,t.y+t.height/3+u*12-7,4,0x338c91);}
 }else for(int j=0;j<5;j++){int x=160+(s.endsWith("1")?1:-1)*(51+6*(j%2));halo(g,x,114+j*27,15,0x46fadd,198);circle(g,x,114+j*27,5,0xa4fff0);}
 g.dispose();emit(30,E+"warden/warden_"+s,o);
 }}
 public static void main(String[] args)throws Exception{init(args);setup();hover();frames();particles();finish("focus");}
}
