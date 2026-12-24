import java.awt.*;
import java.awt.image.*;
import java.util.zip.*;
import java.io.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

/** The 16 native UV slots are also used by toolsmith.py. */
class Materials extends Storage {
    static final String[] tiers="wooden stone copper iron golden diamond netherite".split(" ");
    static final int[] heads={0xa66c3c,0x7d7e87,0xb46642,0x99a6bc,0xd3983c,0x299eac,0x483058};
    static final int[] gems={0x4c976d,0xc57844,0x489c90,0x467eab,0xc44243,0x48ddd8,0x9d58cd};
    static BufferedImage palette(int tier){
        int steel=opaque(heads[tier]);
        int[] pal={steel,mix(steel,tier==6?0xdcc6ff:0xfff6df,tier==0?.24:.48),
            light(steel,.56),gems[tier],0xba8640,0x754421,0x58312e,0x864e30,
            0xa0aec2,0x322d3b,0xd9bf93,0x288e86,0xa43436,0xd37736,0x5a853f,0xe3d5ad};
        return fn(img(S,S),(x,y,p)->{
            int id=x/128+4*(y/128);
            double u=(x%128+.5)/128,v=(y%128+.5)/128;
            double m=2*pi*(u+.034*sin(6*v+sin(u*5))+.017*sin(11*v+3*u));
            double value=0;
            if(id==7||(id<3&&tier==0)){
                value=7*cos(2*m)+4*sin(5*m)+3*sin(9*m+cos(v*9))+8*cos(4*u-2);
            }else if(id==6||id==10){
                double k=id==6?v*3.1+u*.36:u*6.2+v*.5;
                value=6*sin(2*pi*k)-16*roll(k%1,.85,.11)+10*roll(k%1,.66,.095)+6*sin(4*u);
            }else if(id==3){
                double r=abs(u-.5)+abs(v-.5);
                value=26*cos(4.5*r)+29*sin(6*(u+v))+48*roll(u,.36,.15)*roll(v,.24,.14);
            }else{
                double t=v+.38*u+.02*cos(u*9+v*5);
                value=(21*roll(t,.37,.11)-11*roll(t,.65,.14)+14*roll(t,.89,.13)+5*cos(31*t))
                      *(id==9?.43:id==2?.48:1);
                if(id<3&&tier==1)value=.42*value+6*cos(14*t+sin(11*u));
                value+=2.8*sin(12*u+2*cos(17*v))+2.1*sin(32*v+6*u);
            }
            double edge=min(min(u,1-u),min(v,1-v));
            value+=8-14*v-18*roll(edge,0,.063)+11*roll(edge,.097,.034);
            return delta(pal[id],value);
        });
    }
    static void linen(ZipFile zip)throws Exception{
        BufferedImage raw=load("pillow-source");
        Rectangle bounds=null;
        for(int y=0;y<raw.getHeight();y++)for(int x=0;x<raw.getWidth();x++)
            if(a(raw.getRGB(x,y))>90){if(bounds==null)bounds=new Rectangle(x,y,1,1);else bounds.add(x,y);}
        System.out.println("Linen "+bounds);
        BufferedImage patch=raw.getSubimage(bounds.x,bounds.y,bounds.width,bounds.height);
        while(patch.getWidth()>950)patch=resize(patch,patch.getWidth()/2,patch.getHeight()/2);
        BufferedImage pillow=resize(patch,458,214);
        for(String dye:dyes){
            BufferedImage cloth;
            try(InputStream s=zip.getInputStream(zip.getEntry(prefix+"block/"+dye+"_bed_foot_up.png"))){
                cloth=ImageIO.read(s);
            }
            BufferedImage bed=fn(cloth,(x,y,p)->{
                double dist=pow(pow(abs((x-258.)/215),6)+pow(abs((y-137.)/102),6),1./6);
                return mix(p,0x1e1321,.47*exp(-sq(max(0,dist-.98)/.108)));
            });
            Graphics2D g=ctx(bed);g.drawImage(pillow,27,19,null);g.dispose();
            art.put("block/"+dye+"_bed_head_up",bed);
        }
    }
    public static void main(String[] args)throws Exception{
        ImageIO.setUseCache(false);
        try(var zip=new ZipFile(args[0])){linen(zip);}
        for(int i=0;i<tiers.length;i++)art.put("item/runefall/forge/"+tiers[i],palette(i));
        for(int i=1;i<args.length;i+=2){
            int size=Integer.parseInt(args[i+1]);
            for(var e:art.entrySet())write(args[i]+"/"+prefix+e.getKey(),reduced(e.getValue(),size));
            System.out.println(size+"x: "+art.size()+" bed tops and material sheets");
        }
    }
}
