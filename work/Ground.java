import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.*;
import static java.lang.Math.*;

/** All variations use the original orientation. The outer band is shared by
 * all tile versions, including at the scale of the 64x mip levels. */
class Ground extends Recast {
    static BufferedImage vary(BufferedImage source,int version) {
        int dx=new int[]{0,179,339,95}[version],dy=new int[]{0,297,118,184}[version];
        return fn(source,(x,y,p)->{
            double t=sat((min(min(x,S-1-x),min(y,S-1-y))-36.0)/83.);
            double q=t*t*(3-2*t);
            if(q==0)return p;
            double u=(x+dx)*2*pi/S,v=(y+dy)*2*pi/S;
            int a=floorMod(x+dx+(int)round(16*sin(2*v)+6*cos(3*u-v)),S);
            int b=floorMod(y+dy+(int)round(13*cos(2*u)+8*sin(2*v-u)),S);
            int alt=source.getRGB(a,b);
            // Equalize the energy of the short transition to avoid a visible grid.
            double blend=q*q+(1-q)*(1-q);
            double diff=(l(alt)-l(p))*(1-sqrt(blend))*(q-.5)*.8;
            int val=mix(p,alt,q);
            return rgb(red(val)+diff,g(val)+diff,b(val)+diff);
        });
    }

    static void save(String folder,int size,String name,int n,BufferedImage data)throws Exception {
        write(Path.of(folder,"assets/minecraft/textures/block/runefall/"+name+"_"+n).toString(),scaleDown(data,size));
    }

    public static void main(String[] args)throws Exception {
        blocks();
        for(int i=1;i<=3;i++){
            BufferedImage stone=vary(art.get("stone"),i);
            Map<String,BufferedImage> out=new TreeMap<>();
            out.put("stone",stone);
            out.put("dirt",vary(art.get("dirt"),i));
            out.put("grass_block",vary(art.get("grass_block_top"),i));
            if(i<=2) {
                for(String id:"gravel sand red_sand coarse_dirt andesite granite diorite".split(" "))
                    out.put(id,vary(art.get(id),i));
                for(int j=0;j<8;j++)out.put(oreTypes[j]+"_ore",ore(stone,j,i));
            }
            for(int k=0;k<args.length;k+=2)for(var e:out.entrySet())
                save(args[k],Integer.parseInt(args[k+1]),e.getKey(),i,e.getValue());
        }
    }
}
