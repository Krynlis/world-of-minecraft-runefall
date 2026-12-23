import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Sky extends Screens {
 static int value(String key){try{return Integer.parseInt(key.replaceAll("^.*?([0-9]+)$","$1"));}catch(Exception e){return 0;}}
 static BufferedImage elements(String s,int j)throws Exception{
 BufferedImage o=img();Graphics2D d=ctx(o);int v=value(s);double t=v*.75;
 if(any(s,"heart"))return heart(s.contains("gold")?"absorbing_full":"full");
 if(any(s,"leaf cherry pale_oak poplar"))return dye(petals("leaf"),s.contains("yellow")?0xf8c339:s.contains("red")?0xdf4927:s.contains("orange")?0xef7623:s.contains("cherry")?0xfcbcdc:0xe9ebe5,.54);
 if(s.startsWith("sga_")||s.contains("note")){text(d,s.startsWith("sga")?(""+s.charAt(4)).toUpperCase():"♪",128,195,169,0xfffdee);}
 else if(any(s,"flame lava")){BufferedImage f=src(s.contains("soul")?"soul_fire_0":"fire_0");return s.contains("copper")?dye(f,0x1af386,.94):f;}
 else if(any(s,"smoke gas geyser explosion generic effect spell goo")){
 boolean blast=s.startsWith("explosion");int co=blast?0xffad39:s.contains("gas")?0xcee955:0xf0f0ef;
 for(int i=0;i<11;i++){double a=i*2*pi/11+t;double dist=35+22*sin(a*3+t);
 halo(d,128+dist*cos(a),128+dist*sin(a),44+22*(1+sin(a+t)),co,c((blast?155:118)*(1-v*.019)));}
 if(blast)halo(d,128,128,93,0xffffe7,210);}
 else if(any(s,"gust sweep vibration shriek sonic_boom bubble splash")){
 d.setPaint(grad(13,213,0xfaffff,0xa0e7f2,0xffffff));d.setStroke(new BasicStroke(12));int r=s.contains("bubble")?100:53+(v*5+j*8)%61;
 d.drawArc(128-r,128-r,2*r,2*r,90+v*19,s.contains("sweep")?142:315);halo(d,128-r*.62,128-r*.68,44,0xfdfdfc,226);}
 else if(any(s,"drip")){disc(d,128,144,61,col(0xdadaea));poly(d,0xf4f5ff,128,31,74,108,177,108);halo(d,99,111,30,0xffffff,255);}
 else if(any(s,"ominous omen soul sculk infested nautilus")){int co=any(s,"soul sculk")?0x3cdade:0xaf75fd;halo(d,128,128,128,co,192);d.rotate(t,128,128);crest(d,128,128,64+(v*5)%48,co);}
 else{int radius=64+(v*11)%58;halo(d,128,128,radius,0xffffff,214);d.rotate(t,128,128);for(int i=0;i<4;i++){d.rotate(pi*.5,128,128);poly(d,0xfefefa,128,128-radius,151,128,105,128);}}
 d.dispose();return o;}
 static BufferedImage status(String key)throws Exception{
 String[] keys="absorption bad_omen blindness breath_of_the_nautilus conduit_power darkness dolphins_grace fire_resistance glowing haste health_boost hero_of_the_village hunger infested instant_damage instant_health invisibility jump_boost levitation luck mining_fatigue nausea night_vision oozing poison raid_omen regeneration resistance saturation slow_falling slowness speed strength trial_omen unluck water_breathing weakness weaving wind_charged wither".split(" ");
 String[] icons="golden_apple netherite_helmet spider_eye nautilus_shell heart_of_the_sea ender_pearl cod fire_charge glowstone_dust golden_pickaxe glistering_melon_slice emerald rotten_flesh spider_eye netherite_sword redheart glass_bottle rabbit_foot feather golden_carrot stone_pickaxe fermented_spider_eye ender_eye slime_ball poison raid_omen redheart iron_chestplate cooked_beef feather leather_boots diamond_boots iron_sword trial_key coal water_bucket wooden_sword string wind_charge skull".split(" ");
 int j=Arrays.asList(keys).indexOf(key);String icon=icons[j];
 BufferedImage im=switch(icon){case "redheart"->heart(j==26?"absorbing_full":"full");case "poison"->heart("poisoned_full");case "raid_omen"->emblem(ff[9],0xec6733,2);case "skull"->emblem(ff[13],0x72527a,2);default->iconOf(icon);};
 BufferedImage o=img();Graphics2D d=ctx(o);int co=any(key,"fatigue weak hunger omen bad poison infested nausea blindness dark unluck slow wither")?0x611e37:0x165270;
 box(d,0,0,256,256,grad(0,256,0x110e21,co,0x2a233e));halo(d,142,99,140,light(co,2.4),194);d.drawImage(im,22,22,212,212,null);rim(d,0,0,256,256,12,brass);d.dispose();return o;}
 static BufferedImage sky(String key)throws Exception{
 BufferedImage o=img();Graphics2D d=ctx(o);
 if(key.contains("moon")||any(key,"gibbous quarter crescent")){
 double f=key.contains("full")?1:key.contains("new")?0:key.contains("gibbous")?.79:key.contains("quarter")?.5:.2;boolean right=key.contains("waxing")||key.contains("first");BufferedImage moon=dye(n[2],0xe9f0ff,.34);
 return fn(o,(x,y,p)->{double dx=(x-127.5)/48,dy=(y-127.5)/48,r=hypot(dx,dy);if(r>1)return alpha(0x7dbaff,c(90*f*exp(-(r-1)*3)));boolean lit=(right?dx:-dx)>(1-2*f)*sqrt(1-dy*dy);
 return lit?light(moon.getRGB(x,y),1.1-.18*r):0xff080b15;});}
 if(key.equals("sun")){halo(d,128,128,127,0xffc963,207);disc(d,128,128,39,grad(89,78,0xfffce1,0xfff6aa,0xffbd3d));ring(d,128,128,45,2,0xf2bc59);}
 if(key.equals("clouds"))return fn(n[9],(x,y,p)->{double u=pi*x/128,v=pi*y/128,q=sin(5*u+sin(7*v)+cos(u*3))+cos(v*9+sin(u*2))+.47*cos(u*18-v*6)+.28*sin(23*v+4*u);return q>.44?alpha(0xfff6fa,c(169+19*q)):0;});
 if(key.equals("end_sky"))return grade(n[13],79,30,.73);
 if(key.equals("end_flash"))return faded(tech[14],.74);
 if(key.equals("snow")||key.equals("rain")){o=img(128,512);d=ctx(o);for(int i=0;i<110;i++){int x=rnd(128),y=rnd(512);if(key.equals("snow"))halo(d,x,y,3+r()*3,0xffffff,226);else{d.setColor(rgba(0xbbd8ff,65+rnd(93)));d.drawLine(x,y,x+1,y+18+rnd(25));}}}
 d.dispose();return o;}
 static BufferedImage overlay(String key)throws Exception{
 if(key.contains("enchanted"))return fn(n[14],(x,y,p)->{double u=x*pi/128.,v=y*pi/128.;double z=pow(abs(cos(u+3*v+.7*sin(u*3-v*2))),9);return alpha(rgb(51+123*z,10+83*z,91+150*z),c(45+135*z));});
 if(key.contains("unknown"))return resize(load("crest"),256,256);
 if(key.equals("forcefield"))return faded(through(grade(tech[4],163,55,.07),174),.58);
 if(key.equals("underwater"))return grade(n[14],174,24,.29);
 if(key.equals("shadow"))return fn(img(),(x,y,p)->alpha(0,c(217*sat(1-pow(hypot(x-128,y-128)/128.,2)))));
 if(key.contains("vignette")||key.equals("nausea"))return fn(img(),(x,y,p)->{double z=145*pow(sat((hypot(x-128,y-128)-66)/115.),2);return rgb(z,z,z);});
 if(key.equals("powder_snow_outline"))return fn(n[9],(x,y,p)->alpha(p,c((max(abs(x-128),abs(y-128))-92+7*sin(x*.13+y*.15))*7)));
 boolean spy=key.contains("spyglass");BufferedImage o=fn(img(),(x,y,p)->(spy?hypot(x-128,y-128)<119:hypot((abs(x-128)-58)*.7,(y-125)*1.25)<56)?0:0xff120e1c);if(spy){Graphics2D d=ctx(o);ring(d,128,128,120,7,0xc08642);d.dispose();}return o;}
 static BufferedImage fontSheet(String key,Info info)throws Exception{
 var lines=Files.readAllLines(Path.of("cells_"+key+".txt"));int unit=info.w()/16*4,h=info.h()/lines.size()*4;BufferedImage o=img(info.w()*4,info.h()*4);Graphics2D d=ctx(o);
 d.setColor(Color.WHITE);
 for(int j=0;j<lines.size();j++){int[] cp=lines.get(j).codePoints().toArray();for(int i=0;i<cp.length;i++){int u=cp[i];if(u==0||Character.isWhitespace(u))continue;
 int x=i*unit,y=j*h;String text=new String(Character.toChars(u));Font f=new Font("Georgia",Font.BOLD,(int)(h*.83));if(!f.canDisplay(u))f=new Font("Dialog",0,(int)(h*.81));
 d.setFont(f);d.setClip(x,y,unit,h);if(key.contains("sga")||key.contains("illager")){for(int z=0;z<4;z++){int a1=3+(u*(z+5)+z*5)%19,a2=2+(u*(z+8)+z*2)%21;line(d,x+a1,y+3,x+a2,y+h-5,3,0xffffff);}}
 else if(f.canDisplay(u)){Shape sh=f.createGlyphVector(d.getFontRenderContext(),text).getOutline();var b=sh.getBounds2D();double factor=min(1.,(unit-3.)/max(1,b.getWidth()));AffineTransform tr=new AffineTransform();tr.translate(x-b.getX()*factor,y+h*.78);tr.scale(factor,.91);d.fill(tr.createTransformedShape(sh));}}}
 d.dispose();return o;}
 static BufferedImage mapIcon(String key){if(key.startsWith("map_background")){BufferedImage o=grade(skins[15],219,16,.91);return key.contains("checker")?fn(o,(x,y,p)->(x/8+y/8)%2==0?light(p,.94):p):o;}
 BufferedImage o=img();Graphics2D d=ctx(o);int c=color(key,0xffb93c);
 if(key.contains("banner")){line(d,61,239,61,21,21,0x362434);poly(d,c,71,26,231,26,187,86,231,150,71,150);}
 else if(key.contains("_x")){for(int j:new int[]{0,1}){line(d,39,42,217,214,46,0x37151b);line(d,39,42,217,214,27,0xfb3430);d.rotate(pi/2,128,128);}}
 else if(key.startsWith("player")||key.contains("marker")){poly(d,0x1d152b,128,5,238,238,128,195,17,238);poly(d,key.startsWith("player")?0xfffaef:c,128,32,211,213,128,175,45,213);}
 else{int tint=colors[id(key,14)];poly(d,0x341e2b,9,130,128,18,247,130,216,130,216,235,40,235,40,130);poly(d,tint,23,126,128,32,233,126);crest(d,128,153,52,0xeccd88);}
 d.dispose();return o;}
 static void remaining()throws Exception{
 int counter=0;
 for(var e:all.entrySet()){String s=e.getKey(),type=s.split("/")[0],key=stem(s);Info info=e.getValue();BufferedImage o=null;if(info.old())continue;
 switch(type){
 case "gui","entity","trims","palettes","item","block":continue;
 case "font":o=fontSheet(key,info);break;
 case "effect":o=img(4,4);int[] bayer={0,8,2,10,12,4,14,6,3,11,1,9,15,7,13,5};for(int i=0;i<16;i++){int z=bayer[i]*16+8;o.setRGB(i%4,i/4,rgb(z,z,z));}break;
 case "map":o=mapIcon(key);break;
 case "painting":int i=counter++;BufferedImage p=key.equals("back")?n[4]:i<16?paint[i]:i<32?flip(paint[(i+7)%16],true,false):i<48?ff[(i*7)%48]:paint[(i+1)%16];if(i>=16&&i<32)p=tone(p,colors[i%16],.24);o=border(resize(p,info.w()*10,info.h()*10),0x93562e);break;
 case "environment":o=sky(key);break;
 case "misc":o=overlay(key);break;
 case "mob_effect":o=status(key);break;
 case "particle":if(key.equals("vibration")){o=img(64,448);for(int j=0;j<7;j++)paste(o,elements(key,j),0,j*64,64,64);}else o=resize(elements(key,0),64,64);break;
 default:System.out.println("unknown "+s);continue;}
 add(s,o);}
 for(int i=1;i<=15;i++)write("expanded/assets/realms/textures/gui/images/"+i,paint[i-1]);}
 public static void main(String[] args)throws Exception{initAll();remaining();}
}
