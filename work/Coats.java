import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

/** World of Minecraft: Battle of Steve material palette for the additional 3D surfaces. */
class Coats extends Faces {
 static int[] palette(String t, String k, int v){
    String name=t.substring(t.lastIndexOf('/')+1).replace("_baby","");
    int f=switch(name){
      case "cow_cold" -> 0xa4999a;
      case "cow_temperate" -> 0x834e35;
      case "cow_warm" -> 0xae673e;
      case "mooshroom_brown" -> 0x77523c;
      case "mooshroom_red" -> 0xac3933;
      case "sheep" -> 0xb68b66;
      case "pig_cold" -> 0xcfbcc2;
      case "pig_temperate" -> 0xd88777;
      case "pig_warm" -> 0xda8e65;
      case "panda_brown" -> 0x805538;
      case "panda","panda_aggressive","panda_lazy","panda_playful","panda_weak","panda_worried","polarbear" -> 0xe9e3d6;
      case "sniffer" -> 0x637b42;
      case "fox_sleep","fox" -> 0xc07134;
      case "fox_snow","fox_snow_sleep" -> 0xdee0e4;
      case "cat_black" -> 0x40303c;
      case "cat_all_black" -> 0x211e26;
      case "horse_black","wolf_black" -> 0x3c3537;
      default -> v;
    };
    f=alpha(f,255);
    int mane=mix(f,0x21161b,.59),nose=mix(0xffc47868,f,.28),ear=mix(0xffc27563,f,.26);
    if(k.contains("horse")||k.contains("donkey")||k.contains("mule")||k.contains("llama"))nose=mix(f,0x322424,.49);
    if(k.contains("cow")||k.contains("mooshroom")){nose=mix(0xff906457,f,.14);ear=mix(0xffb87467,f,.26);}
    if(k.contains("cat")||k.contains("ocelot"))ear=mix(0xffcc796c,f,.25);
    if(k.contains("pig")){nose=0xe3917d;ear=0xcb6c60;}
    if(k.startsWith("axolotl"))ear=mix(f,0xec9375,.57);
    int fin=mix(f,0x52abab,.37);
    if(k.contains("chicken"))fin=mix(mane,0x435f5c,.48);
    if(k.contains("sniffer")||k.contains("turtle"))fin=0x5b773e;
    if(k.contains("salmon"))fin=0x964736;
    if(k.contains("glow_squid"))fin=0x338c91;
    if(k.contains("parrot"))fin=0x3575aa;
    return new int[]{f,mix(f,0x2b1820,.28),mix(f,0xffddb4,.31),0xecdcbc,nose,0x9c7651,0xd3ad76,
      0x402e2b,ear,0x603113,0x24171a,0xfff5dc,0xdf9a37,0x50c5bb,0xb84133,fin,mane,0xefddb3,mix(f,0x38252c,.47),0x899f4f};
 }
 static int paint(int n,int[] p,double x,double y){
    double t=x*43+sin(y*6+x*6)*1.22;
    double hair=sin(t+y*4)+.74*sin(2.4*t+y*9)+.59*cos(4.5*t+6*y);
    double bevel=roll(y,.084,.085)*9+roll(x,.087,.08)*4-13*roll(y,1,.17)-6*roll(x,.958,.105);
    double v=bevel+10-19*y+3*sin(x*5+.42);
    switch(n){
      case 5,6,17 -> v+=hair*1.1+sin(y*22+.6*sin(6*x))*3+7*roll(x,.27,.11)-17*roll(x,.027,.093);
      case 4,8 -> v+=16*roll(x,.4,.32)*roll(y,.19,.18)+hair*1.12-16*roll(y,.96,.16);
      case 12,13 -> v+=36*roll(x+y*.34,.44,.17)-20*roll(x,.77,.21);
      case 7,10 -> v=.52*v+hair*.96;
      case 9 -> {
        double u=(x-.5)*2,w=(y-.51)*2,r=hypot(u,w);
        int q=mix(0xff211315,0xab6728,sat(1.05*w+.35)*roll(r,.727,.33));
        q=mix(q,0x160f14,sat((.645-hypot(u,w*1.47+.14))*11));
        q=mix(q,0xfef5de,sat((.21-hypot(u+.335,w+.393))*10));
        return mix(q,0xfde5bf,sat((.079-hypot(u-.35,w+.31))*29));
      }
      default -> v+=hair*2.35+sin(x*14+4*y)*2;
    }
    return delta(p[n],v);
 }
 static void apply(BufferedImage im,int[][] atlas,int[] p){
    double sx=im.getWidth()/1024.,sy=im.getHeight()/1024.;
    for(int n=0;n<atlas.length;n++){
       int i=atlas[n][0],j=atlas[n][1],r=atlas[n][2];
       int x1=(int)ceil(i*sx),y1=(int)ceil(j*sy);
       int x2=(int)floor((i+r)*sx),y2=(int)floor((j+r)*sy);
       for(int y=y1;y<y2;y++)for(int x=x1;x<x2;x++){
          double u=((x+.5)/sx-i)/r,v=((y+.5)/sy-j)/r;
          if(min(min(u,v),min(1-u,1-v))<.075)continue;
          im.setRGB(x,y,paint(n,p,sat((u-.2)/.6),sat((v-.2)/.6)));
       }
    }
 }
 public static void main(String[] args)throws Exception{
    init(args);
    Map<String,int[][]> atlas=new Gson().fromJson(Files.readString(Path.of("rev7/cells.json")),new TypeToken<Map<String,int[][]>>(){}.getType());
    int num=0;
    for(String line:Files.readAllLines(Path.of("bindings7.tsv"))){
      String[] a=line.split("\\s+");String key=a[0],k=a[1];
      if(args.length>2 && !key.contains(args[2]))continue;
      BufferedImage im=old(key);
      if(im.getColorModel() instanceof IndexColorModel)throw new IOException("Indexed "+key);
      int[] palette=palette(key,k,mean(im));
      apply(im,atlas.get(k),palette);write(dest+"/"+prefix+key,im);num++;
    }
    System.out.println(dest+" skins "+num);
 }
}
