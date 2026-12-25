import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

/** World of Minecraft: Battle of Steve pre.6 | native 26.3 surfaces. Render at 32 samples per UV unit. */
class Urgent extends Storage {
 static ZipFile base;
 static final int ink=0x291e27,bronze=0x875032,brass=0xc19656,gleam=0xf5dfaa,iron=0x8892a6,steel=0x474552;
 static final String[] steps={"iron","copper","exposed_copper","weathered_copper","oxidized_copper"};
 static final int[] metals={0x787581,0xc67344,0x985e46,0x739677,0x39897d};
 static final String B="block/",I="item/",E="entity/",G="gui/sprites/";
 static final Map<String,Integer> track=new TreeMap<>();
 static String dest;
 static void init(String[] args)throws Exception{
    ImageIO.setUseCache(false);base=new ZipFile(args[0]);dest=args[1];
 }
 static BufferedImage old(String key)throws Exception{
    ZipEntry e=base.getEntry(prefix+key+".png");if(e==null)throw new IOException(key);
    try(var in=base.getInputStream(e)){return ImageIO.read(in);}
 }
 static BufferedImage tile(){return img(512,512);}
 static void emit(int step,String key,BufferedImage im)throws Exception{
    track.put(key,step);write(dest+"/"+prefix+key,im);
 }
 static void finish(String file)throws Exception{
    try(var p=Files.newBufferedWriter(Path.of(dest,"..",file+".tsv"))){
        for(var e:track.entrySet())p.write(e.getValue()+"\t"+e.getKey()+"\n");
    }
    System.out.println(file+" "+track.size());base.close();
 }
 static void meta(String k,String json)throws Exception{
    Path p=Path.of(dest,prefix+k+".png.mcmeta");Files.createDirectories(p.getParent());Files.writeString(p,json);
 }
 interface Frame { BufferedImage get(int i)throws Exception; }
 static void movie(int step,String k,int count,int speed,boolean smooth,Frame src)throws Exception{
    BufferedImage sheet=null;Graphics2D g=null;
    for(int i=0;i<count;i++){
        var im=src.get(i);if(i==0){sheet=img(im.getWidth(),im.getHeight()*count);g=ctx(sheet);}
        g.drawImage(im,0,i*im.getHeight(),null);
    }
    g.dispose();emit(step,k,sheet);
    String dims=k.startsWith(B)?"":",\"width\":"+sheet.getWidth()+",\"height\":"+(sheet.getHeight()/count);
    meta(k,"{\"animation\":{\"frametime\":"+speed+dims+",\"interpolate\":"+smooth+"}}");
 }
 static void stroke(Graphics2D g,Shape p,int co,float w){
    g.setStroke(new BasicStroke(w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.setColor(col(co));g.draw(p);
 }
 static void fill(Graphics2D g,Shape p,Paint c){g.setPaint(c);g.fill(p);}
 static void circle(Graphics2D g,double x,double y,double r,int c){fill(g,new Ellipse2D.Double(x-r,y-r,2*r,2*r),col(c));}
 static void hoop(Graphics2D g,int x,int y,int r,int sz,int c){stroke(g,new Ellipse2D.Double(x-r,y-r,r*2,r*2),c,sz);}
 static Paint widthGrad(int x,int w,int c){return new GradientPaint(x,0,col(delta(c,41)),x+w,0,col(delta(c,-35)));}
 static void rail(Graphics2D g,int x,int y,int w,int h,int c){
    box(g,x,y,w,h,ink);int pad=max(1,min(min(w,h)/9,5));
    box(g,x+pad,y+pad,w-pad*2,h-pad*2,w>h?grad(y,h,delta(c,50),c,delta(c,-45)):widthGrad(x,w,c));
 }
 static void link(Graphics2D g,int x,int y,int w,int h,int co){
    var p=new RoundRectangle2D.Double(x+.16*w,y+.1*h,.68*w,.80*h,.62*w,.62*w);
    float t=.204f*w;
    stroke(g,p,ink,t*1.35f);stroke(g,p,co,t);
    g.translate(-t*.21,-t*.20);stroke(g,p,delta(co,48),t*.32f);g.translate(t*.21,t*.20);
 }
 static void leaf(Graphics2D g,int x,int y,int tx,int ty,int r,int c){
    double len=hypot(tx-x,ty-y);Graphics2D d=(Graphics2D)g.create();d.translate(x,y);d.rotate(atan2(ty-y,tx-x));
    Path2D p=new Path2D.Double();p.moveTo(0,0);p.curveTo(len*.26,-r,len*.50,-r,len,0);
    p.curveTo(len*.58,r,len*.36,r*1.17,0,0);
    fill(d,p,grad(-r,2*r,delta(c,55),c,delta(c,-35)));stroke(d,p,delta(c,-48),max(2,r*.05f));
    line(d,0,0,(int)(len*.87),0,max(2,r*.072),delta(c,45));d.dispose();
 }
 static void chains()throws Exception{
    for(int i=0;i<5;i++){
        int co=metals[i];var o=tile();var g=ctx(o);
        for(int p=0;p<2;p++)for(int j=-1;j<5;j++){
            int y=j*128-18,x=p*96;
            if((j+p)%2==0)link(g,x+1,y,94,164,co);else rail(g,x+33,y+6,30,152,co);
        }
        g.dispose();emit(1,B+steps[i]+"_chain",o);
    }
 }
 static void vines()throws Exception{
    for(int j=0;j<2;j++){
        String k=j==0?"melon_stem":"pumpkin_stem";
        BufferedImage o=tile();Graphics2D g=ctx(o);
        // All eight stages use progressively longer prefixes, from the top of the atlas.
        for(int h=0;h<8;h++){
            int y=h*64,u=h%2==0?1:-1,c=171+h*4;
            int x=256+(int)(16*sin(h*1.56)),t=256+(int)(16*sin((h+1)*1.56));
            line(g,x,y,t,y+68,30,0x585559);line(g,x-4,y,t-4,y+67,17,0xbfbeb2);
            int w=57+h*14+(j==1?12:0);
            leaf(g,x,y+34,x+u*w,y+7,27+h*2,rgb(c,c,c-4));
            if(h==0||h==4||h==6)leaf(g,x,y+47,x-u*w,y+17,21+h*2,0xa5a4a1);
        }
        g.dispose();emit(2,B+k,o);
        o=tile();g=ctx(o);
        var p=new CubicCurve2D.Double(253,528,249,245,188,298,-20,254);
        stroke(g,p,0x646363,46);stroke(g,p,0xc2bdb2,30);
        leaf(g,206,339,128,201,j==1?59:43,0xc7c8bb);
        g.dispose();emit(2,B+"attached_"+k,o);
    }
    for(int s=0;s<2;s++){
        final int st=s;
        var o=tile();var g=ctx(o);
        int w=s==0?160:224,h=s==0?112:160,sh=s==0?224:320;
        for(int j=0;j<2;j++){
            int cy=j==0?0:sh,ww=j==0?w:(s==0?96:128),hh=j==0?h:(s==0?64:96);
            for(int v=0;v<2;v++){
                boolean cap=v==0;int col0=cap?(st==0?0x9d542d:0x9a442c):0xc89158;
                var panel=fn(img(ww,hh),(x,y,p)->{
                    double u=(x-ww*.5)/ww*2,a=y/(double)hh;
                    double r=hypot(u*.83,a);
                    double bands=cap?15*cos(16*r)+6*sin(3.2*r+7*u):9*sin(atan2(u,a)*36);
                    int c=delta(col0,bands+12*u+9*(1-a));
                    return mix(c,0xeec582,sat((r-.78)*5.5));
                });
                g.drawImage(panel,0,cy+v*hh,null);
            }
            int edge=j==0?(s==0?32:48):(s==0?16:32);
            int sx=j==1&&s==0?160:ww,sy=j==1&&s==0?128:cy;
            for(int v=0;v<4;v++)box(g,sx,sy+v*edge,ww,edge,grad(sy+v*edge,edge,0xc78953,0x8b452a,0xe4be82));
        }
        g.dispose();emit(3,B+"shelf_mushroom_stage"+s,o);
    }
    for(var e:base.stream().map(ZipEntry::getName).filter(k->k.startsWith(prefix+"trims/entity/")&&k.endsWith(".png")).toList()){
        String k=e.substring(prefix.length(),e.length()-4);
        meta(k,"{\"palette\":{\"base_palette\":\"minecraft:trim_base\"}}");
        track.put(k+".png.mcmeta",4);
    }
 }
 static void redstone()throws Exception{
    for(int a=0;a<2;a++){
        var o=tile();var g=ctx(o);boolean lit=a==1;
        rail(g,224,192,64,320,0x885132);rail(g,224,259,64,23,brass);rail(g,224,306,64,14,bronze);
        box(g,224,192,64,66,grad(192,66,lit?0xffdc83:0x714338,lit?0xfb4822:0x4c2630,lit?0x9d1c24:0x312333));
        if(lit){
            for(int[] q:new int[][]{{6,5},{7,5},{8,5},{6,6},{6,7},{9,6},{9,7}}){
                int x=q[0]*32,y=q[1]*32;
                box(g,x,y,32,32,grad(y,32,0xffcb65,0xe84024,0xab1621));
                line(g,x+3,y+4,x+23,y+4,3,0xffedb5);
            }
        }
        g.dispose();emit(5,B+"redstone_torch"+(lit?"":"_off"),o);
    }
 }
 static void brewing()throws Exception{
    var o=tile();var g=ctx(o);
    for(int i=0;i<2;i++){
        Graphics2D d=(Graphics2D)g.create();d.translate(256,0);d.scale(i==0?-1:1,1);
        rail(d,0,191,191,31,steel);
        line(d,9,306,125,218,28,ink);line(d,9,306,125,218,16,bronze);
        if(i==0){
            var bulb=new Ellipse2D.Double(102,289,134,148);
            fill(d,bulb,grad(289,147,0xd1edf1,0x77bcb3,0x2a6671,0x193441));stroke(d,bulb,ink,8);
            rail(d,148,185,46,124,0x7db5ba);rail(d,138,169,66,24,brass);
            line(d,118,346,141,320,10,0xf5eaca);
        }
        rail(d,123,218,103,23,brass);rail(d,123,207,16,24,bronze);rail(d,210,207,16,24,bronze);
        stud(d,99,205,10);d.dispose();
    }
    rail(g,224,64,64,448,steel);
    for(int y:new int[]{68,136,250,416,476})rail(g,224,y,64,22,brass);
    g.dispose();emit(6,B+"brewing_stand",o);
    o=wood(512,512,0x544d50,true);g=ctx(o);
    for(int y=0;y<512;y+=128)for(int x=0;x<512;x+=128){rim(g,x,y,128,128,8,0x544b48);stud(g,x+19,y+19,8);}
    g.dispose();emit(6,B+"brewing_stand_base",o);
 }
}
