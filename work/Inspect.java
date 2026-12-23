import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Inspect extends Sky {
 static BufferedImage read(String key)throws Exception{return load((Files.exists(Path.of(tx+key+".png"))?tx:dest)+key);}
 static void show(String name,String list,int nx,int dim)throws Exception{
 String[] keys=list.split(" ");BufferedImage o=img(nx*dim,((keys.length+nx-1)/nx)*dim);Graphics2D d=ctx(o);box(d,0,0,o.getWidth(),o.getHeight(),0x212339);
 for(int j=0;j<keys.length;j++){String p=keys[j];if(p.startsWith("!"))p="entity/"+p.substring(1);else if(p.startsWith("+"))p="item/"+p.substring(1);else if(!p.contains("/"))p="block/"+p;
 BufferedImage im=read(p);if(p.startsWith("block/")&&im.getHeight()>im.getWidth())im=cut(im,0,0,im.getWidth(),im.getWidth());
 int w=im.getWidth(),h=im.getHeight();double f=(dim-2.)/max(w,h);int a=(int)(w*f),b=(int)(h*f);
 d.drawImage(im,(j%nx)*dim+(dim-a)/2,(j/nx)*dim+(dim-b)/2,a,b,null);}
 d.dispose();write("./"+name,o);}
 public static void main(String[] args)throws Exception{
 initAll();if(args.length==0){show("mcheck","!zombie/zombie !sheep/sheep !cow/cow_temperate !creeper/creeper !spider/spider !villager/villager !wolf/wolf !enderdragon/dragon",4,205);
 show("check2","sculk beehive_front_honey dispenser_front jack_o_lantern rail spiderweb tnt_side wheat_stage5 fire_0 vault_front_on +mace +cow_spawn_egg +iron_spear +clock_21 +recovery_compass_07 +crossbow_standby +blue_candle +light_blue_dye +pumpkin_pie +nether_star".replace("spiderweb","cobweb"),5,146);
 show("check3","gui/container/creative_inventory/tab_inventory gui/container/enchanting_table gui/container/villager gui/container/anvil gui/container/inventory gui/book",3,271);
 }else{all.keySet().parallelStream().forEach(n->{try{var o=read(n);
 int[] line=new int[o.getWidth()];int total=0;int min=65536,max=0,miny=65536,maxy=0;
 for(int y=0;y<o.getHeight();y++){o.getRGB(0,y,o.getWidth(),1,line,0,o.getWidth());for(int x=0;x<line.length;x++)if(a(line[x])>=10){total++;min=Math.min(min,x);max=Math.max(max,x);miny=Math.min(miny,y);maxy=Math.max(maxy,y);}}
 if(total==0)System.out.println("EMPTY "+n);if(n.startsWith("font/"))System.out.println(n+" "+total);
 }catch(Exception e){throw new RuntimeException(e);}});}}
}
