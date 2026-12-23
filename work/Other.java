import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Other extends Loot {
 static BufferedImage banner(String s){boolean shield=s.contains("shield/");String key=stem(s);if(key.contains("base")&&!key.equals("base"))return shield?border(repeat(n[4],2,2),0x6a6779):dye(skins[8],0xdac6a0,.67);
 BufferedImage fabric=grade(skins[11],219,29,0);int width=shield?12:20,height=shield?22:40;
 BufferedImage layer=img(512,512);BufferedImage design=fn(fabric,(x,y,p)->{
 double u=x/256.,v=y/256.;boolean vis=switch(key){
 case "base"->true;case "border"->min(min(u,v),min(1-u,1-v))<.096;
 case "bricks"->(u*4+floor(v*10)*.5)%1<.84&&v*10%1<.8;
 case "circle"->hypot(u-.5,(v-.5)*2)<.29;
 case "cross"->min(abs(u-v),abs(u+v-1))<.118;
 case "straight_cross"->min(abs(u-.5),abs(v-.5)*1.6)<.145;
 case "curly_border"->min(min(u,v),min(1-u,1-v))<.123+.062*sin((u+v)*pi*12);
 case "diagonal_left"->u+v<1;case "diagonal_up_left"->u<v;case "diagonal_right"->u>v;case "diagonal_up_right"->u+v>1;
 case "gradient","gradient_up"->r()<(key.equals("gradient")?1-v:v);case "half_horizontal"->v<.5;case "half_horizontal_bottom"->v>=.5;case "half_vertical"->u<.5;case "half_vertical_right"->u>=.5;
 case "rhombus"->abs(u-.5)+abs(v-.5)<.44;case "small_stripes"->u*4%1<.52;case "stripe_top"->v<.29;case "stripe_bottom"->v>.71;case "stripe_center"->abs(u-.5)<.157;case "stripe_middle"->abs(v-.5)<.15;
 case "stripe_downleft"->abs(u+v-1)<.167;case "stripe_downright"->abs(u-v)<.167;case "stripe_left"->u<.33;case "stripe_right"->u>.67;
 case "square_top_right","square_top_left","square_bottom_right","square_bottom_left"->(key.contains("left")?u:1-u)<.45&&(key.contains("top")?v:1-v)<.3;
 case "triangle_bottom","triangle_top"->(key.contains("top")?v:1-v)<.5-abs(u-.5);case "triangles_bottom","triangles_top"->(key.contains("top")?v:1-v)<.16-.32*abs(u*4%1-.5);
 case "flower"->hypot(u-.5,v*2-1)<.32+.115*sin(atan2(v*2-1,u-.5)*7);case "flow","guster"->cos(atan2(v*2-1,u-.5)*4+19*hypot(u-.5,v*2-1))>0;
 case "globe"->hypot(u-.5,v*2-1)<.44&&(cos(u*20)<-.36||cos(v*30)>.25);
 default->l(ff[key.equals("creeper")?2:key.equals("skull")?1:key.equals("piglin")?11:7].getRGB(x,y))>126&&v>.15&&v<.85;};return vis?p:0;});paste(layer,design,0,0,(width+2)*8,(height+2)*8);return layer;}
 static int palette(int c,int level){return level<4?mix(light(c,.23),c,level/4.):mix(c,0xfffde3,(level-4)/4.);}
 static void plates()throws Exception{
 for(var entry:all.entrySet()){String s=entry.getKey(),key=stem(s);
 if(s.startsWith("palettes/")){BufferedImage o=img(8,1);int co=key.equals("trim_base")?0x887586:jewel(key);if(key.endsWith("darker"))co=light(co,.64);
 for(int j=0;j<8;j++)o.setRGB(j,0,alpha(palette(co,j),255));add(s,o);}
 if(s.startsWith("trims/")){int u=id(key,21);boolean item=s.contains("items/");BufferedImage base=item?iconOf("iron_"+key.replace("_trim","")):src("entity/equipment/"+s.split("/")[2]+"/iron");
 BufferedImage o=fn(base,(x,y,p)->{double q=(x*1.+y*.67)/base.getWidth();int z=(int)((abs(sin(x*.07+u))*2+l(p)/57))%8;
 return a(p)>150&&(item?abs(sin(q*15))<.27:(cos(x*.045+u)*sin(y*.1+u*2)>.67||sin(q*(11+u)+u)>.92))?alpha(palette(0x887586,z),255):0;});add(s,o);}
 }}
 static BufferedImage accessory(String s,Info info){
 String key=stem(s),cat=s.split("/")[2];int co=key.contains("leather")?0xd9d3cd:jewel(key);
 if(cat.equals("wings"))return dye(skins[4],0x8353bc,.97);
 if(cat.startsWith("humanoid")){boolean baby=cat.contains("baby");BufferedImage base=src("entity/equipment/"+(cat.contains("leggings")?"humanoid_leggings":"humanoid")+"/"+(any(key,"leather turtle")?"iron":key));
 BufferedImage o=key.contains("leather")?grade(base,172,46,.01):key.contains("turtle")?tone(base,0x37804b,.93):base;
 if(key.endsWith("overlay"))o=fn(base,(x,y,p)->red(p)>g(p)+13?p:0);
 if(baby){BufferedImage b=img(512,512);paste(b,o,0,0,512,256);paste(b,o,0,256,512,256);return b;}return o;}
 boolean saddle=cat.contains("saddle"),llama=cat.contains("llama"),harness=cat.contains("ghast");
 String model=cat.replace("_saddle","").replace("_body","");if(model.equals("camel_husk"))model="camel";if(model.equals("wolf"))co=key.contains("overlay")?0x915a47:0xe9e9df;
 if(llama&&key.contains("baby"))model+="_baby";
 if(harness)model="happy_ghast_harness";
 var parts=Beasts.layout.get(model+(llama?"#decor":saddle?"#saddle":""));int w=info.w()*8,h=info.h()*8;BufferedImage o=img(w,h);
 BufferedImage mat=saddle?skins[10]:dye(skins[llama||harness?8:9],co,.92);if(parts==null)return faded(mat,.65);
 Graphics2D d=ctx(o);for(var q:parts){
 String z=q.name();if(!saddle&&!llama&&!harness&&any(z,"head ear tail mane leg nose"))continue;
 int x=(int)(w*q.l()),y=(int)(h*q.t()),a=(int)((q.r()-q.l())*w),b=(int)((q.b()-q.t())*h);
 if(a<=0||b<=0)continue;
 if(key.contains("overlay")){rim(d,x,y,a,b,max(2,min(a,b)/9),0x946432);continue;}
 if(harness&&q.side().equals("front")&&a>w/10&&b>h/10){rim(d,x,y,a,b,min(a,b)/6,co);continue;}
 d.drawImage(mat,x,y,a,b,null);if(a>50&&b>46)rim(d,x,y,a,b,5,0xa27035);}
 d.dispose();return o;}
 static BufferedImage otherEntity(String s,Info inf){String group=s.split("/")[1],key=stem(s);int co=color(key,0x9b6244);
 if(group.equals("equipment"))return accessory(s,inf);
 if(one(group,"banner shield"))return banner(s);
 if(group.equals("decorated_pot")){if(key.contains("base")||key.endsWith("side"))return dye(k[2],0xb4643d,.54);BufferedImage p=loot(key.replace("_pottery_pattern","_pottery_sherd"));return fn(p,(x,y,q)->l(q)<59?q:0);}
 if(group.equals("cushion"))return dye(skins[11],co,.86);
 if(group.contains("boat")){BufferedImage pl=dye(n[4],woodColor(key),.83);return repeat(pl,3,3);}
 if(group.equals("chest")){BufferedImage o=src("entity/chest/normal"+(key.contains("left")?"_left":key.contains("right")?"_right":""));return key.startsWith("christmas")?dye(o,key.contains("left")?0x258440:0xc41c28,.98):dye(o,copper(key),.92);}
 if(group.equals("conduit")){if(key.contains("eye"))return key.startsWith("closed")?n[13]:ff[43];if(key.contains("wind"))return faded(tech[14],.45);return sigil(k[12],0x51ded8,true);}
 if(group.equals("experience")){BufferedImage o=img();Graphics2D d=ctx(o);for(int y=0;y<256;y+=64)for(int x=0;x<256;x+=64){int r=12+y/16+x/32;halo(d,x+32,y+32,31,0xc0ff53,162);facet(d,x+32-r,y+32-r,r*2,r*2,0xd4ff4e);}d.dispose();return o;}
 if(key.contains("beam"))return faded(dye(n[14],key.startsWith("end")?0xb754d3:0x9bebff,.92),.54);
 if(group.equals("llama"))return n[9];if(group.equals("illager"))return skins[7];if(key.equals("end_portal"))return grade(tech[14],35,23,.39);
 if(key.contains("wind")||key.contains("riptide"))return faded(tech[14],.32);
 if(group.equals("projectiles"))return dye(n[5],key.contains("spectral")?0xe4b546:0xa27842,.7);
 return switch(group){case "bell"->panel(0xd19a38);case "trident"->panel(0x278f9b);case "minecart"->skins[14];case "fishing"->emblem(n[9],0xef4424,0);case "enchantment"->skins[8];case "bee"->n[13];case "end_crystal"->faded(dye(tech[14],0xe784f3,1),.87);case "enderdragon"->key.contains("exploding")?through(k[14],88):emblem(tech[15],0xff6929,0);case "armorstand","lead_knot"->n[4];default->null;};}
 public static void main(String[] args)throws Exception{initAll();for(String line:Files.readAllLines(Path.of("layout.tsv"))){String[] p=line.split("\t");String name=p[0].replace("#main","");Beasts.layout.computeIfAbsent(name,e->new ArrayList<>()).add(new Beasts.Part(p[1],Integer.parseInt(p[2]),p[3],Double.parseDouble(p[4]),Double.parseDouble(p[5]),Double.parseDouble(p[6]),Double.parseDouble(p[7])));}
 for(var e:all.entrySet()){String s=e.getKey();if(!s.startsWith("entity/")||e.getValue().old()||new File(dest+s+".png").exists()&&!any(s,"entity/banner/ entity/shield/ entity/equipment/"))continue;
 var inf=e.getValue();BufferedImage o=otherEntity(s,inf);if(o==null)System.out.println("missing "+s);else if(s.contains("/conduit/wind"))sequence(s,strip(o,6,.41),3);else add(s,resize(o,inf.w()*8,inf.h()*8));}
 plates();}
}
