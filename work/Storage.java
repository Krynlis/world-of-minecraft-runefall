import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import java.io.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

/** Container materials in native 26.3 UV units. No model or shader mod required. */
class Storage extends Workshop {
    static final int U=16;
    static final String prefix="assets/minecraft/textures/";
    static final Map<String,BufferedImage> art=new LinkedHashMap<>();
    static int opaque(int c){return c|0xff000000;}
    static int delta(int col,double v){return rgb(red(col)+v,g(col)+v,b(col)+v);}
    static int hue(int i){return i<0?0x885999:mix(opaque(colors[i]),0xff898088,.11);}
    static double sq(double x){return x*x;}
    static double roll(double x,double m,double d){return exp(-sq((x-m)/d));}
    static void cutouts(BufferedImage o){
        int w=o.getWidth(),h=o.getHeight();
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int p=o.getRGB(x,y);
            if(a(p)!=255)o.setRGB(x,y,a(p)<128?0:opaque(p));
        }
    }
    static BufferedImage reduced(BufferedImage o,int n){
        while(o.getWidth()>n)o=resize(o,o.getWidth()/2,o.getHeight()/2);
        return copy(o);
    }
    static int patina(String key){
        return key.contains("oxidized")?0x458673:key.contains("weathered")?0x729474:
            key.contains("exposed")?0x9f6647:key.startsWith("copper")?0xc4784c:
            key.startsWith("ender")?0x264144:key.startsWith("trapped")?0x784132:
            key.startsWith("christmas")?0x315e4c:0x855033;
    }
    static BufferedImage wood(int w,int h,int co,boolean metal){
        return fn(img(w,h),(x,y,p)->{
            double t=x/(double)w,v=y/(double)h;
            double m=2*pi*(v+sin(t*2*pi)*.020+.011*cos(4*pi*t+v*3));
            double grain=metal?9*cos(5*t-4*v)+3*sin(13*t+v*6):
                4.2*cos(m*3.1)+3.6*sin(m*5+t*4)+1.9*sin(m*9+v*5+t*4);
            return delta(co,grain+7*sin(pi*t)-4-9*abs(2*v-1));
        });
    }
    static void band(Graphics2D g,int x,int y,int w,int h,int co){
        int lo=light(co,.51),hi=mix(co,0xffedde,.30);
        box(g,x,y,w,h,lo);
        if(w>=4&&h>=4)box(g,x+2,y+2,w-4,h-4,grad(y,h,hi,co,light(co,.85)));
    }
    static BufferedImage chestFace(String key,int w0,int h0,int side){
        boolean christmas=key.startsWith("christmas"),trap=key.startsWith("trapped");
        boolean copper=key.startsWith("copper"),end=key.equals("ender");
        boolean half=key.endsWith("left")||key.endsWith("right");
        boolean slab=side>=4;
        int w=w0*U,h=h0*U;
        int baseColor=patina(key);
        int rim=christmas?0x994039:end?0x377674:trap?0x71372f:copper?mix(baseColor,0x354845,.44):0x514139;
        int brass=end?0x89b6a2:copper?0xc89b63:christmas?0xd4ac62:0xb38a51;
        BufferedImage face=wood(w,h,baseColor,copper||end);
        Graphics2D g=ctx(face);
        // Keep the joint of both halves quiet. A single shared strap sits at the outside.
        boolean both=!(half&&(side==1||side==3||slab));
        boolean left=(key.endsWith("left")^(side==3||side==5));
        if(slab){
            for(int y:new int[]{0,h-14})band(g,0,y,w,14,rim);
            if(christmas)band(g,0,h/2-13,w,26,0x923536);
        }else if(h0>5){
            box(g,0,h/2-3,w,6,light(baseColor,.70));
            box(g,0,h/2-5,w,2,delta(baseColor,12));
            band(g,0,0,w,18,rim);
        }else band(g,0,h-13,w,13,rim);
        for(int i=0;i<2;i++)if(both||left==(i==0)){
            int x=i==0?15:w-41;int sw=26;
            box(g,x-2,0,sw+4,h,light(rim,.57));
            box(g,x,0,sw,h,new GradientPaint(x,0,col(delta(rim,15)),x+sw,0,col(delta(rim,-7))));
            box(g,x+3,0,4,h,delta(rim,24));
            if(h0!=5)stud(g,x+13,slab?28:23,6);
            stud(g,x+13,h-27,6);
        }
        if(christmas||trap||end){
            int d=(h0==5?34:27);
            if(!slab){box(g,0,d,w,6,brass);box(g,0,d+6,w,2,light(rim,.52));}
        }
        if(end && !slab && h0==10){
            facet(g,w/2-33,35,66,74,0x202c36);
            facet(g,w/2-24,46,48,53,0x427e72);facet(g,w/2-14,57,28,30,0x6fd8b6);
        }
        // Chest bottom y=[0,10], lid y=[9,14] both render the same one-unit band.
        // Match both faces exactly, including their border pixels, in the closed pose.
        if(!slab){
            int y=h0==5?0:h-U;
            box(g,0,y,w,U,light(rim,.65));
        }
        g.dispose();return face;
    }
    static BufferedImage chest(String key){
        boolean pair=key.endsWith("left")||key.endsWith("right");
        int width=pair?15:14;
        BufferedImage sheet=img(64*U,64*U);Graphics2D g=ctx(sheet);
        for(int row:new int[]{0,19}){
            int h=row==0?5:10;
            for(int k=0;k<2;k++)g.drawImage(chestFace(key,width,14,4+k),(14+k*width)*U,row*U,null);
            int x=0;
            for(int i=0;i<4;i++){
                int w=i%2==0?14:width;
                if(!(i==0&&key.endsWith("left"))&&!(i==2&&key.endsWith("right")))
                    g.drawImage(chestFace(key,w,h,i),x*U,(row+14)*U,null);
                x+=w;
            }
        }
        int clasp=key.startsWith("ender")?0x86c8ac:key.startsWith("trapped")?0xb14a3a:0xc09651;
        int lock=pair?1:2;
        box(g,U,0,2*lock*U,U,delta(clasp,9));
        box(g,0,U,(2+lock*2)*U,4*U,grad(U,4*U,light(clasp,.58),clasp,delta(clasp,38),clasp,light(clasp,.68)));
        // A continuous brass lock across the seam, regardless of the chest's seasonal color.
        for(int x:new int[]{U,(2+lock)*U}){
            box(g,x,U+11,lock*U,5,light(clasp,.61));
            box(g,x,U+49,lock*U,5,light(clasp,.61));
            if(!pair){
                g.setColor(col(0x443222));g.fillOval(x+11,U+27,10,10);g.fillRect(x+14,U+22,4,10);
            }
        }
        g.dispose();return sheet;
    }

    static BufferedImage shell(int co,int tile,int face){
        int w=16*U,h=(tile==0?12:tile==1?8:16)*U;
        return fn(img(w,h),(x,y,p)->{
            double v=(y+.5)/U,u=(x+.5)/U,t=u/16,uy=v/(h/(double)U);
            double diff=7.6*cos((t-.35)*pi)+4*sin((t+uy)*pi*2)+2.5*cos((t-uy)*pi*4);
            if(tile<2){
                double edge=min(u,16-u);
                // Complementary tabs in y=8..12 of the closed 16-unit shell.
                boolean lid=tile==0;
                if(lid&&v>=8&&edge>=4)return 0;
                if(!lid&&v<4&&edge<4)return 0;
                double fromJoin=lid?(edge<4?12:8)-v:v-(edge<4?4:0);
                double outer=lid?v:8-v;
                double seam=min(abs(edge-4),9.);
                diff+=lid?4:-6;
                diff-=22*roll(fromJoin,0,.49);
                diff+=9*roll(fromJoin,.72,.36);
                if((lid&&v>8)||(!lid&&v<4))diff-=19*roll(seam,0,.38);
                diff-=14*roll(edge,0,.68)+14*roll(outer,0,.65);
                diff+=7*roll(edge,1,.48)+8*roll(outer,.86,.54);
                double a=abs(u-8);
                if(lid){
                    double arc=3.0+2.6*cos(a*pi/8.4);
                    diff+=6*roll(v,arc-.52,.46)-11*roll(v,arc,.5);
                    double d=a*.85+abs(v-4.45);
                    diff+=10*roll(d,1.3,.5)-14*roll(d,1.85,.35);
                }
            }else{
                double dx=abs(u-8),dy=abs(v-8);
                double edge=8-max(dx,dy);
                double rim=pow(pow(dx,5)+pow(dy,5),.2);
                diff+=-19*roll(edge,0,.66)+12*roll(edge,1.12,.68);
                diff+=-14*roll(rim,5.6,.38)+7*roll(rim,5.05,.41);
                if(tile==2){
                    double ornament=abs(dx+dy-3.5);
                    diff+=-12*roll(ornament,0,.42)+7*roll(ornament,.72,.44);
                }else diff-=11;
            }
            return delta(co,diff);
        });
    }
    static BufferedImage shulker(int index,BufferedImage original){
        BufferedImage sheet=img(64*U,64*U);int co=hue(index);
        Graphics2D d=ctx(sheet);
        for(int i=0;i<4;i++) {
            d.drawImage(shell(co,0,i),16*i*U,16*U,null);
            d.drawImage(shell(co,1,i),16*i*U,44*U,null);
        }
        d.drawImage(shell(co,2,0),16*U,0,null);
        d.drawImage(shell(co,3,0),32*U,28*U,null);
        // Inner lips of the lid and base. Central areas stay clear when the box opens.
        for(int i=0;i<2;i++){
            int x=i==0?32*U:16*U,y=i==0?0:28*U;
            int edge=U;
            for(int a=0;a<2;a++){
                box(d,x,y+a*15*U,16*U,edge,light(co,.79));
                box(d,x+a*15*U,y,edge,16*U,light(co,.79));
            }
        }
        int os=original.getWidth()/64;
        d.drawImage(original,0,52*U,24*U,64*U,0,52*os,24*os,64*os,null);
        d.dispose();return sheet;
    }
    static void generate(ZipFile zip)throws Exception{
        for(String kind:new String[]{"normal","trapped","christmas","copper","copper_exposed","copper_weathered","copper_oxidized","ender"})
            for(String suffix:new String[]{"","_left","_right"}){
                if(kind.equals("ender")&&!suffix.isEmpty())continue;
                art.put("entity/chest/"+kind+suffix,chest(kind+suffix));
            }
        for(int i=-1;i<dyes.length;i++) {
            String name="entity/shulker/shulker"+(i<0?"":"_"+dyes[i]);
            try(InputStream s=zip.getInputStream(zip.getEntry(prefix+name+".png"))){
                art.put(name,shulker(i,ImageIO.read(s)));
            }
            art.put("block/"+(i<0?"":dyes[i]+"_")+"shulker_box",resize(shell(hue(i),2,0),S,S));
        }
    }
    static final int S=512;
    public static void main(String[] args)throws Exception{
        ImageIO.setUseCache(false);
        try(var zip=new ZipFile(args[0])){generate(zip);}
        for(int i=1;i<args.length;i+=2){
            int size=Integer.parseInt(args[i+1]);String folder=args[i]+"/"+prefix;
            art.entrySet().parallelStream().forEach(e->{
                BufferedImage o=reduced(e.getValue(),e.getKey().startsWith("block/")?size:min(512,size*2));
                cutouts(o);
                if(e.getKey().startsWith("entity/chest/")){
                    // Bicubic filtering can pick up texels from adjacent UV islands.
                    // Reapply the closed joint after the final downsampling step.
                    int u=o.getWidth()/64;
                    for(int x=0;x<o.getWidth();x++)for(int y=0;y<u;y++){
                        int band=e.getValue().getRGB(x*U/u+U/(u*2),14*U+U/2);
                        o.setRGB(x,14*u+y,band);
                        o.setRGB(x,42*u+y,band);
                    }
                }
                try{write(folder+e.getKey(),o);}catch(Exception ex){throw new RuntimeException(ex);}
            });
            System.out.println(size+"x: "+art.size()+" container surfaces");
        }
    }
}
