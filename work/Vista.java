import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Vista extends Regalia {
 static final int W=1800,H=1390,DX=76,DY=35,DZ=86;
 static BufferedImage scene=img(W,H);static Graphics2D g=ctx(scene);
 static HashMap<String,BufferedImage> art=new HashMap<>();
 static BufferedImage tex(String key)throws Exception{
 if(art.containsKey(key))return art.get(key);
 String file=key.contains("/")?key:"block/"+key;BufferedImage o=load(tx+file);
 if(o.getHeight()>o.getWidth())o=cut(o,0,0,o.getWidth(),o.getWidth());
 if(key.equals("grass_block_side")){Graphics2D d=ctx(o);d.drawImage(fn(tex("grass_block_side_overlay"),(x,y,p)->tint(p,0x90d148)),0,0,null);d.dispose();}
 if(key.equals("oak_leaves"))o=fn(o,(x,y,p)->a(p)<5?0xff285224:tint(p,0x82cc38));
 if(key.equals("grass_block_top")||(key.equals("short_grass")||key.equals("fern")))o=fn(o,(x,y,p)->tint(p,0x93d949));
 if(key.equals("water_still"))o=fn(o,(x,y,p)->alpha(tint(p,0x28cffa),255));art.put(key,o);return o;}
 static int px(int x,int y){return 824+(x-y)*DX;}static int py(int x,int y,double z){return 480+(x+y)*DY-(int)round(z*DZ);}
 static void face(String key,int x,int y,int u,int v,int r,int s,int shade)throws Exception{
 String id=key+"#"+shade;BufferedImage o=art.get(id);
 if(o==null){o=fn(tex(key),(xx,yy,p)->light(p,shade*.01));art.put(id,o);}
 double w=o.getWidth(),h=o.getHeight();g.drawImage(o,new AffineTransform((u+signum(u)*.6)/w,v/w,r/h,(s+signum(s)*.5)/h,x,y),null);}
 static void cube(int a,int b,double h,String s)throws Exception{int x=px(a,b),y=py(a,b,h);String[] p=s.split(" ");String t=p[0],left=p.length>1?p[1]:t,right=p.length>2?p[2]:left;
 face(left,x-DX,y,DX,DY,0,DZ,92);face(right,x,y+DY,DX,-DY,0,DZ,68);face(t,x,y-DY,DX,DY,-DX,DY,113);
 if(s.contains("furnace_front_on"))halo(g,x-36,y+65,105,0xff8829,71);}
 static void flora(int a,int b,String key,double size)throws Exception{int x=px(a,b),y=py(a,b,0)+8;int w=(int)(110*size);g.setColor(rgba(0x171326,86));g.fillOval(x-w/3,y-w/13,2*w/3,w/7);g.drawImage(tex(key),x-w/2,y-w,w,w,null);}
 static String[] plot={"  ghhhhg "," gghhhhg ","ggghhhggg","gppppppgg","ggppggggg","gggpgwwgg","  gggwwg "};
 static char ground(int x,int y){if(x<0||x>=9||y<0||y>=7)return ' ';return plot[y].charAt(x);}
 static void island()throws Exception{
 for(int j=0;j<=14;j++)for(int x=0;x<9;x++){int y=j-x;char m=ground(x,y);if(m==' ')continue;
 int extra=abs(x-5)+abs(y-4)<5?1:0;String ore=(x==3&&y==6||x==6&&y==6)?"diamond_ore":(y==5&&x==8?"gold_ore":(x+y)%3==1?"cobblestone":"stone");
 if(extra==1&&j<=11)cube(x,y,-2,(x==4&&y==6)?"deepslate_diamond_ore":"deepslate");
 cube(x,y,-1,ore);
 cube(x,y,0,m=='w'?"water_still":m=='p'?"dirt_path_top dirt_path_side":m=='h'?"stone_bricks":"grass_block_top grass_block_side");
 if(y<3&&x>=3&&x<=6){
 for(int h=1;h<=2;h++){String f="spruce_planks";
 if((x==3||x==6)&&y%2==0)f="oak_log_top oak_log";
 if(x==4&&y==2)f="oak_door_"+(h==1?"bottom":"top");if(x==5&&y==2)f="bookshelf";
 if(x==6&&y==1)f=h==1?"stone_bricks furnace_front_on furnace_front_on":"stone_bricks";
 cube(x,y,h,f);}
 cube(x,y,3,"dark_oak_planks");
 if(y==1)cube(x,y,4,"prismarine_bricks");if(y==0&&x==5)cube(x,y,4,"stone_bricks");
 }
 if(x==0&&y==4){cube(x,y,1,"oak_log_top oak_log");cube(x,y,2,"oak_log_top oak_log");}
 if(x<=1&&y>=3&&y<=5){cube(x,y,3,"oak_leaves");if(x==0&&y==4)cube(x,y,4,"oak_leaves");}
 if(x==6&&y==3)cube(x,y,1,"crafting_table_top crafting_table_front crafting_table_side");
 if(x==7&&y==3)cube(x,y,1,"furnace_top furnace_front_on furnace_side");
 if(x==7&&y==2)cube(x,y,1,"barrel_top barrel_side");if(x==2&&y==2)cube(x,y,1,"mossy_stone_bricks");
 if(x==2&&y==3)cube(x,y,1,"spruce_log_top spruce_log");
 if(m=='g'&&j>3&&!(x==6&&y==3)&&!(x==7&&y==3)&&!(x==7&&y==2)&&!(x==0&&y==4)&&!(x==2&&y==2)){
 String key=new String[]{"poppy","fern","cornflower","short_grass","red_mushroom","oxeye_daisy","dandelion","short_grass","short_grass"}[(x*4+y*7)%9];
 if(x==2&&y==5)key="poppy";if(x==1&&y==4)key="short_grass";if(x==7&&y==4)key="dandelion";if(x==4&&y==6)key="oxeye_daisy";flora(x,y,key,.75+r()*.32);}
 }
 for(int z=2;z<=3;z++)for(int y=3;y<=5;y++)for(int x=0;x<=1;x++){if(z==2&&!(x==0&&y<5))continue;cube(x,y,z,"oak_leaves");}
 cube(0,4,4,"oak_leaves");cube(1,4,4,"oak_leaves");
 int cx=px(2,3),cy=py(2,3,1);halo(g,cx,cy-40,129,0xffb948,139);g.drawImage(tex("item/lantern"),cx-45,cy-82,90,90,null);
 }
 static void outline(){
 for(int i=0;i<2;i++){int off=22+i*9;g.setColor(rgba(0xe4ac55,i==0?180:69));g.setStroke(new BasicStroke(i==0?3:2));g.drawRect(off,off,W-off*2,H-off*2);}
 for(int x:new int[]{22,W-22})for(int y:new int[]{22,H-22}){facet(g,x-20,y-20,40,40,0xffc15e);facet(g,x-12,y-12,24,24,0x2dcee9);}}
 static void sides(int x,String[] ids,int co)throws Exception{
 int j=0;for(String id:ids){int y=364+j*178;box(g,x-74,y-74,148,148,grad(y-74,148,0x0b1120,0x1d2540,0x101220));halo(g,x,y,93,co,125);
 rim(g,x-74,y-74,148,148,7,0xb27534);rim(g,x-65,y-65,130,130,3,co);
 g.drawImage(tex("item/"+id),x-61,y-61,122,122,null);j++;}}
 static void beltPreview()throws Exception{
 int x=445,y=1224;String pre="gui/sprites/hud/";g.drawImage(tex(pre+"hotbar"),x,y,910,110,null);g.drawImage(tex(pre+"hotbar_selection"),x-5,y-5,120,115,null);
 String[] gear="diamond_sword iron_pickaxe bow arrow torch book golden_apple water_bucket ender_pearl".split(" ");
 for(int i=0;i<9;i++)g.drawImage(tex("item/"+gear[i]),x+15+100*i,y+15,80,80,null);
 BufferedImage bg=tex(pre+"experience_bar_background"),bar=tex(pre+"experience_bar_progress");g.drawImage(bg,x,y-36,910,25,null);g.drawImage(cut(bar,0,0,489,20),x,y-36,611,25,null);
 for(int i=0;i<10;i++){g.drawImage(tex(pre+"heart/full"),x+i*39,y-88,43,43,null);g.drawImage(tex(pre+"food_full"),x+867-i*39,y-88,43,43,null);}
 center(g,"26",serif(42),900,y-50,57,col(0xb6ef49));}
 static void show()throws Exception{
 box(g,0,0,W,H,grad(0,H,0x090d20,0x163455,0x2b6b85,0x121d34,0x080d1a));halo(g,900,570,740,0x42c7e9,142);
 for(int i=0;i<455;i++){int x=rnd(W),y=rnd(1100);int sz=rnd(4)+1;if(sz==4)halo(g,x,y,13,0x78befe,71);g.setColor(rgba(0xffe6a8,rnd(155)+65));g.fillOval(x,y,sz,sz);}
 for(int j=0;j<4;j++){Path2D p=new Path2D.Double();p.moveTo(0,H);for(int x=0;x<=W+40;x+=26){double y=670+93*j-abs(890-x)*.24+61*sin(x*.016+j*4)+rnd(65);p.lineTo(x,y);}p.lineTo(W,H);p.closePath();g.setPaint(grad(355,920,new int[]{0x285678,0x203d61,0x152947,0x101a34}[j],0x080d1c));g.fill(p);}
 g.setColor(rgba(0x050a12,91));g.fillOval(402,1002,996,93);g.translate(0,102);g.scale(1,.87);island();g.setTransform(new AffineTransform());sides(149,new String[]{"diamond_helmet","diamond_chestplate","diamond_leggings","diamond_boots"},0x16a8cc);
 sides(1651,new String[]{"netherite_sword","netherite_axe","enchanted_book","amethyst_shard"},0x934bca);
 g.drawImage(cut(tex("gui/title/minecraft"),0,0,1024,154),286,42,1228,185,null);
 center(g,"E C H O E S   O F   T H E   O V E R W O R L D",serif(36),900,270,823,col(0xfde5ac));
 for(int x:new int[]{381,1419}){line(g,x-68,256,x+68,256,2,0xd3984b);facet(g,x-19,241,38,30,0xf2c078);facet(g,x-11,246,22,20,0x4bddf4);}
 beltPreview();outline();g.dispose();write("../outputs/World of Minecraft - Battle of Steve - Basis - Vorschau",scene);write("./preview",resize(scene,1080,834));}
 public static void main(String[] args)throws Exception {init();show();}
}
