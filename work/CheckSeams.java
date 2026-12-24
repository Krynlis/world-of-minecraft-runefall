import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
/** Checks closed-pose joints in UV space. No client or game libraries needed. */
class CheckSeams {
    public static void main(String[] args)throws Exception{
        for(String file:args)try(var zip=new ZipFile(file)){
            int a=0,b=0,c=0;
            for(var e:zip.stream().filter(k->k.getName().endsWith(".png")).toList()){
                String name=e.getName();
                boolean chest=name.contains("/textures/entity/chest/");
                boolean box=name.contains("/textures/entity/shulker/shulker");
                boolean icon=name.contains("/textures/item/")&&name.endsWith("_cushion.png");
                if(!(chest||box||icon))continue;
                BufferedImage im;
                try(var in=zip.getInputStream(e)){im=ImageIO.read(in);}
                int u=im.getWidth()/64;
                if(chest){
                    boolean large=name.contains("_left")||name.contains("_right");
                    for(int x=0;x<(large?58:56)*u;x++)for(int y=0;y<u;y++){
                        if(im.getRGB(x,14*u+y)!=im.getRGB(x,42*u+y))throw new Error(name+" different joint "+x+","+y);
                    }
                    a++;
                }
                if(box){
                    for(int x=0;x<64*u;x++)for(int y=0;y<4*u;y++){
                        int lid=im.getRGB(x,24*u+y)>>>24,base=im.getRGB(x,44*u+y)>>>24;
                        if(lid+base!=255||lid*base!=0)throw new Error(name+" missing or overlapping at "+x+","+y);
                    }
                    b++;
                }
                if(icon){
                    for(int x=0;x<im.getWidth();x++)for(int y=0;y<im.getHeight();y++){
                        int alpha=im.getRGB(x,y)>>>24;
                        if(alpha!=0&&alpha!=255)throw new Error(name+" intermediate alpha");
                    }
                    c++;
                }
            }
            if(a!=22||b!=17||c!=16)throw new IllegalStateException(file);
            System.out.println(file+" OK: "+a+" identical chest joints, "+b+" complementary shells, "+c+" binary alpha cushion icons");
        }
    }
}
