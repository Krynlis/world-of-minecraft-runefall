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
/** Original World of Minecraft: Battle of Steve colours, normalized per creature and age. */
class Sculpt extends Coats {
 static int[] materials(String key,String kind,int v){
   String k=kind.replace("_baby","");
   boolean small=kind.contains("_baby");
   int f=switch(k){
     case "zombie","zombie_villager"->0x5c875f;
     case "husk"->0x948054;
     case "drowned"->0x437d77;
     case "villager","wandering_trader"->0xc0835e;
     case "vindicator","pillager","illusioner","evoker","witch"->0x8c827f;
     case "allay"->0x46c6dd;
     case "vex"->key.endsWith("charging")?0xb14f49:0x75889f;
     case "piglin","piglin_brute"->0xbf7760;
     case "zombified_piglin"->0x7d8352;
     case "wither_skeleton","wither"->key.endsWith("invulnerable")?0xa9bbc7:0x3b3647;
     case "skeleton","stray","parched"->0xc4b79e;
     case "bogged"->0x849069;
     case "ender_dragon","enderman"->0x332744;
     case "slime"->0x81b44d;
     case "iron_golem"->0x958e83;
     case "snow_golem"->0xd6e2eb;
     case "creaking"->0x605847;
     case "creeper"->0x577638;
     case "warden"->0x214448;
     case "blaze"->0xe4982e;
     case "breeze"->0x829aac;
     default->v;
   };
   f=alpha(f,255);
   if(small)f=delta(f,7);
   boolean orc=Set.of("zombie","drowned","husk","zombie_villager").contains(k);
   boolean end=k.startsWith("ender")||k.startsWith("wither")||k.equals("shulker");
   int metal=end?0x5a4968:orc?0x43434c:0x72717a;
   if(k.equals("copper_golem"))metal=mix(v,0x765034,.34);
   int eye=k.equals("drowned")?0x7cf5eb:0xffb439;
   int gem=end?0xb55bf6:k.equals("creeper")?0x99de45:0x2ca7ac;
   int rune=end?0xb564e4:k.equals("creeper")?0x9acf52:k.equals("warden")?0x39e4ca:0xf48422;
   int hair=switch(k){case "villager","wandering_trader"->0x733e27;case "creaking"->0x4c3b29;default->0x281f26;};
   int ear=orc?mix(f,0x6b3936,.48):mix(f,0xb3543d,.57);
   return new int[]{f,mix(f,0x251824,.33),mix(f,0xffe6bd,.25),0xeedeb9,0x9c6c3e,metal,delta(metal,41),0x6b4030,ear,eye,
    0x170f18,0xfff0cc,0xd39844,gem,0x992d2c,rune,hair,0xc9a978,0x33232a,k.equals("wandering_trader")?0x334a71:0x5c743f};
 }
 static int sample(int n,int[] cols,double u,double v){
   double edge=13*roll(v,.077,.068)-19*roll(v,.965,.13)+9*roll(u,.048,.042)-11*roll(u,.946,.083);
   double h=sin(31*u+sin(11*v))+sin(44*v+14*u)+sin(u*113-v*44)+cos(84*u+107*v);
   int p=cols[n];
   double normal=9-21*v+4*sin(5*u)+edge+h*1.6;
   if(n==16)return delta(p,normal+6*sin(55*u+sin(9*v))+3*cos(22*u+9*v));
   if(n==9||n==13||n==15){
    int c=delta(p,38-92*v+37*roll(u,.316,.213)+edge);
    return mix(c,0xffffba,(n==9?.51:.33)*roll(u,.43,.33)*roll(v,.427,.233));
   }
   if(n==4||n==5||n==6||n==12||n==17)
     return delta(p,normal+28*roll(u+v*.49,.528,.185)-17*roll(v,.66,.121)+6*sin(21*v+4*u));
   if(n==10)return delta(p,normal*.32);
   return delta(p,normal+4*cos(u*12-v*6));
 }
 static void inlay(String key,String model,int[][] atlas)throws Exception{
    var im=old(key);
    if(im.getColorModel() instanceof IndexColorModel)throw new IOException(key);
    int[] cols=materials(key,model,mean(im));
    double sx=im.getWidth()/1024.,sy=im.getHeight()/1024.;
    for(int n=0;n<atlas.length;n++){
       int i=atlas[n][0],j=atlas[n][1],r=atlas[n][2];
       int x1=(int)ceil(i*sx),y1=(int)ceil(j*sy);
       int x2=(int)floor((i+r)*sx),y2=(int)floor((j+r)*sy);
       for(int y=y1;y<y2;y++)for(int x=x1;x<x2;x++){
          double u=((x+.5)/sx-i)/r,v=((y+.5)/sy-j)/r;
          if(min(min(u,v),min(1-u,1-v))<.075)continue;
          im.setRGB(x,y,sample(n,cols,sat((u-.2)/.6),sat((v-.2)/.6)));
       }
    }
    write(dest+"/"+prefix+key,im);
 }
 public static void main(String[] args)throws Exception{
   init(args);
   Map<String,int[][]> atlas=new Gson().fromJson(Files.readString(Path.of("rev9/cells.json")),new TypeToken<Map<String,int[][]>>(){}.getType());
   var rows=Files.readAllLines(Path.of("bindings9.tsv"));
   for(String line:rows){var fields=line.split("\\s+");inlay(fields[0],fields[1],atlas.get(fields[1]));}
   System.out.println(dest+" skins "+rows.size());
 }
}
