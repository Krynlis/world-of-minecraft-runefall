import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Workshop extends World {
 static String[] wood="oak spruce dark_oak birch jungle acacia mangrove cherry pale_oak poplar crimson warped bamboo".split(" ");
 static int[] bark={0x705038,0x48322a,0x372222,0xe4d6c6,0x655438,0x68605c,0x543d35,0x493039,0x595556,0xa08c6b,0x6a1637,0x1f5866,0x929737};
 static int[] planks={0xbc7b42,0x885030,0x5c3522,0xe1bf7b,0xa96545,0xc55b2c,0x913331,0xe7a6a4,0xe2dcd4,0xc78850,0x913559,0x248985,0xd4b849};
 static String[] dyes="white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black".split(" ");
 static int[] colors={0xe4e4e6,0xe87420,0xc63cbe,0x47a9db,0xfac331,0x76bd28,0xee8aaa,0x434251,0x96948c,0x128892,0x812bb0,0x303e9d,0x7b4e30,0x4c7720,0xb51b29,0x1b1924};
 static BufferedImage door(BufferedImage boards,int co,int style,boolean trap){
 int h=trap?256:512;BufferedImage o=img(256,h);Graphics2D d=ctx(o);d.drawImage(transpose(boards),0,0,256,h,null);rim(d,0,0,256,h,20,co);
 int metal=style==3||style==5||style==8?0xdbac5c:0x67637a;
 if(!trap){rim(d,19,261,218,231,10,co);rim(d,19,20,218,229,10,co);}
 boolean window=style==0||style==3||style==5||style==7||style==8||style==9||style==10||style>=12;
 if(window){int q=style==0?2:style==5?4:1;int wh=160/q;
 for(int y=0;y<q;y++)for(int x=0;x<q;x++){int u=48+x*wh,v=48+y*wh;rim(d,u-4,v-4,wh+8,wh+8,10,co);d.setComposite(AlphaComposite.Clear);d.fillRect(u+6,v+6,wh-12,wh-12);d.setComposite(AlphaComposite.SrcOver);}
 if(q==1){for(int x:new int[]{85,123,161}){box(d,x,52,10,154,metal);rim(d,x,52,10,154,4,metal);}box(d,52,124,152,10,metal);rim(d,52,124,152,10,4,metal);}}
 else{facet(d,52,49,152,155,light(co,.64));facet(d,80,74,96,105,metal);facet(d,98,93,60,67,style==1?0x2d99ca:0xb8392b);}
 for(int y:new int[]{20,h-44}){int w=trap?256:177;box(d,0,y,w,24,grad(y,24,light(metal,1.42),metal,light(metal,.55)));rim(d,0,y,w,24,5,metal);for(int x=23;x<w;x+=62)stud(d,x,y+12,7);}
 if(!trap){box(d,0,245,256,22,grad(245,22,light(co,1.6),co,light(co,.6)));rim(d,0,245,256,22,6,co);
 facet(d,174,268,62,69,metal);stud(d,205,302,13);d.setColor(col(0x302235));d.setStroke(new BasicStroke(11));d.drawOval(187,307,37,44);d.setColor(col(0xe4a754));d.setStroke(new BasicStroke(6));d.drawOval(187,305,37,44);}
 d.dispose();return o;}
 static void doors(int idx,String key,int co,BufferedImage board)throws Exception{
 BufferedImage door=door(board,co,idx,false);block(key+"_door_top",cut(door,0,0,256,256));block(key+"_door_bottom",cut(door,0,256,256,256));block(key+"_trapdoor",door(board,co,idx,true));BufferedImage it=img(128,128);Graphics2D d=ctx(it);d.drawImage(door,31,2,66,124,null);d.dispose();item(key+"_door",it);}
 static void woodwork()throws Exception{
 for(int i=0;i<wood.length;i++){String key=wood[i],log=key+(i==10||i==11?"_stem":i==12?"_block":"_log");int co=planks[i];
 BufferedImage side=flip(n[4],i%2==1,i%3==2);BufferedImage pl=block(key+"_planks",pal(side,light(co,.23),co,mix(co,0xffedb5,.8),.9));
 BufferedImage grain=tile(cut(n[4],0,6,256,48),false,true);
 block(log,i==3?k[9]:dye(shift(n[5],i*63,i*26),bark[i],.93));
 block(log+"_top",dye(k[8],co,.8));block("stripped_"+log,dye(transpose(grain),co,.38));block("stripped_"+log+"_top",dye(resize(cut(k[8],23,23,210,210),256,256),co,.51));doors(i,key,co,pl);
 if(i<10){boolean raw=i==7||i==8;BufferedImage leaf=shift(i==1?n[7]:n[6],i*27,i*45);
 BufferedImage mask=fn(leaf,(x,y,p)->l(p)<(key.equals("spruce")?43:48)?0:p);
 if(i!=9)block(key+"_leaves",raw?dye(mask,i==7?0xf08eae:0xc2bdb2,.7):grade(mask,181,48,.09));
 else for(String pop:new String[]{"yellow","red","orange"})block(pop+"_poplar_leaves",dye(mask,colors[pop.equals("yellow")?4:pop.equals("red")?14:1],.76));}
 }
 BufferedImage az=block("azalea_leaves",fn(n[6],(x,y,p)->l(p)<43?0:p));
 BufferedImage fl=copy(az);Graphics2D d=ctx(fl);for(int t=0;t<8;t++){int x=26+rnd(204),y=26+rnd(204);for(int j=0;j<5;j++){d.setPaint(grad(y-16,32,0xffc7e9,0xa3408b));d.fillOval(x-8+(int)(cos(j*1.257)*10),y-7+(int)(sin(j*1.257)*10),16,16);}stud(d,x,y,5);}d.dispose();block("flowering_azalea_leaves",fl);
 block("azalea_top",n[6]);block("flowering_azalea_top",fn(fl,(x,y,p)->a(p)==0?n[6].getRGB(x,y):p));
 block("bamboo_mosaic",repeat(get("bamboo_planks"),2,2));block("hay_block_side",k[10]);block("hay_block_top",dye(n[0],0xd99826,.78));
 block("bookshelf",k[4]);block("crafting_table_front",k[7]);block("crafting_table_side",flip(k[7],true,false));
 BufferedImage top=copy(get("oak_planks"));d=ctx(top);rim(d,0,0,N,N,22,0x69372b);
 d.drawImage(dye(k[2],0x8f4b2d,.6),23,23,210,210,null);
 for(int j=1;j<=2;j++){int u=23+70*j;line(d,u+2,24,u+2,232,7,0xf3b65e);line(d,24,u+2,232,u+2,7,0xf3b65e);line(d,u,24,u,232,6,0x361b21);line(d,24,u,232,u,6,0x361b21);}
 for(int x:new int[]{14,241})for(int y:new int[]{14,241})stud(d,x,y,10);d.dispose();block("crafting_table_top",top);
 for(String type:new String[]{"furnace","blast_furnace","smoker"}){int idx=type.startsWith("f")?0:type.startsWith("b")?1:2;BufferedImage main=idx==2?get("dark_oak_planks"):idx==1?dye(k[0],0x514f5c,.89):get("stone_bricks");
 block(type+"_side",plate(main,0x535363));block(type+"_top",plate(idx==2?get("spruce_log_top"):dye(k[2],idx==0?0x787581:0x464451,.63),0x554f60));
 for(int j=0;j<2;j++){BufferedImage f=copy(k[5+j]);if(idx>0){int metal=idx==1?0x77778b:0x764127;d=ctx(f);rim(d,0,0,N,N,23,metal);for(int x:new int[]{13,241})for(int y:new int[]{13,241})stud(d,x,y,9);
 if(idx==1)for(int y:new int[]{118,147}){box(d,39,y,178,11,metal);rim(d,39,y,178,11,4,metal);}d.dispose();}
 block(type+"_front"+(j==1?"_on":""),f);}}
 block("smoker_bottom",get("spruce_planks"));
 BufferedImage barrel=transpose(get("spruce_planks"));d=ctx(barrel);
 for(int y:new int[]{18,208}){box(d,0,y,256,30,grad(y,30,0xc2bed8,0x514a53,0x231e32));for(int x=16;x<256;x+=56)stud(d,x,y+15,6);}d.dispose();block("barrel_side",barrel);
 BufferedImage lid=plate(get("spruce_planks"),0x4b3b37);block("barrel_bottom",lid);lid=copy(lid);d=ctx(lid);stud(d,189,72,17);d.dispose();block("barrel_top",lid);
 lid=copy(lid);d=ctx(lid);box(d,17,17,222,222,0x28171b);rim(d,16,16,224,224,18,0x533737);d.dispose();block("barrel_top_open",lid);
 }
 static BufferedImage glass(int co,boolean clear){BufferedImage o=img();Graphics2D d=ctx(o);box(d,0,0,256,256,rgba(co,clear?0:85));
 for(int j=0;j<2;j++){int x=j*29;d.setColor(rgba(mix(co,0xffffff,.8),clear?92:74));d.setStroke(new BasicStroke(j==0?8:3));d.drawLine(18,122+x,122+x,18);d.drawLine(168+x,238,238,168+x);}
 rim(d,0,0,N,N,clear?4:7,mix(co,0x937760,.23));
 for(int x:new int[]{0,256})for(int y:new int[]{0,256}){facet(d,x-21,y-21,42,42,0xd29645);facet(d,x-12,y-12,24,24,co);}d.dispose();return o;}
 static void variants()throws Exception{
 BufferedImage fabric=tile(k[11],true,true);BufferedImage base=tile(cut(k[2],34,33,191,191),true,true);
 for(int i=0;i<16;i++){String key=dyes[i]+"_";int co=colors[i],soil=mix(light(co,.77),0x9a5c3c,.36);
 block(key+"wool",dye(repeat(fabric,2,2),co,.66));block(key+"concrete",dye(base,co,.14));
 block(key+"concrete_powder",dye(blend(n[8],n[10],.5),co,.33));block(key+"terracotta",dye(base,soil,.28));
 block(key+"stained_glass",glass(co,false));block(key+"stained_glass_pane_top",dye(base,co,.45));
 BufferedImage glaze=dye(k[2],co,.55);Graphics2D d=ctx(glaze);
 int second=colors[(i+5)%16];for(int j=0;j<4;j++){facet(d,54,10,148,104,second);facet(d,74,21,108,77,co);facet(d,108,38,40,44,0xe7b669);d.rotate(pi/2,128,128);}
 facet(d,59,59,138,138,0xebbf75);facet(d,72,72,112,112,co);facet(d,91,91,74,74,second);d.dispose();block(key+"glazed_terracotta",glaze);}
 block("glass",glass(0xb9e8ee,true));block("tinted_glass",glass(0x322543,false));block("glass_pane_top",dye(base,0xbad7d9,.44));block("terracotta",dye(base,0xad6247,.34));
 }
 public static void main(String[] args)throws Exception{init();terrain();woodwork();variants();}
}
