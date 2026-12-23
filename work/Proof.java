import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Proof extends Base { public static void main(String[] args)throws Exception{
 int sz=Integer.parseInt(args[0]),nx=Integer.parseInt(args[1]),ny=(args.length-3+nx-1)/nx;
 BufferedImage p=img(nx*sz,ny*sz);Graphics2D d=ctx(p);box(d,0,0,nx*sz,ny*sz,0x243048);
 for(int j=3;j<args.length;j++){int x=(j-3)%nx*sz,y=(j-3)/nx*sz;String s=args[j];BufferedImage im=load(s.startsWith(".")?s:tx+(s.contains("/")?s:"block/"+s));
 if(s.equals("grass_block_side")){Graphics2D q=ctx(im);q.drawImage(fn(load(tx+"block/grass_block_side_overlay"),(a,b,c)->tint(c,0x8bc84c)),0,0,null);q.dispose();}
 if(s.equals("grass_block_top")||s.equals("oak_leaves"))im=fn(im,(a,b,c)->tint(c,0x8bc84c));d.drawImage(im,x,y,sz,sz,null);}
 d.dispose();write("./"+args[2],p);}}
