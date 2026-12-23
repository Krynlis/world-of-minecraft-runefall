import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

/** The bread uses the same item artwork at all six hunger states.
 * Empty slots are drawn first in game. Half slots fill from the right. */
public class BreadHud extends Base {
    static BufferedImage loaf(BufferedImage source,String fill,boolean poisoned) {
        final int canvas=108;
        BufferedImage bread=img(canvas,canvas);
        Graphics2D g=ctx(bread);
        g.drawImage(source,4,0,100,106,null);
        g.dispose();
        boolean empty=fill.equals("empty"),half=fill.equals("half");
        int edge=poisoned?0x232214:0x281821;
        BufferedImage out=fn(bread,(x,y,p)->{
            if(half && x<canvas/2)return 0;
            if(a(p)<128) {
                for(int u=-4;u<=4;u++)for(int v=-4;v<=4;v++)
                    if(u*u+v*v<=16 && x+u>=0&&x+u<canvas && y+v>=0&&y+v<canvas
                        && a(bread.getRGB(x+u,y+v))>=128)return alpha(edge,255);
                return 0;
            }
            double f=l(p)/255.0;
            if(empty)return mix(poisoned?0xff26271e:0xff2a1c24,poisoned?0xff5d5c42:0xff675046,f);
            int c=poisoned?0xff809138:0xffc77a32;
            int shade=poisoned?0xff435128:0xff794017;
            int crumb=poisoned?0xffdeeb92:0xffffe7a4;
            int tone=f<.43?mix(shade,c,f/.43):mix(c,crumb,(f-.43)/.48);
            return alpha(tone,255);
        });
        return resize(out,54,54);
    }
    public static void main(String[] args)throws Exception {
        Path p=Path.of(args[0],"assets/minecraft/textures");
        BufferedImage item=ImageIO.read(p.resolve("item/bread.png").toFile());
        for(boolean effect:new boolean[]{false,true})for(String fill:new String[]{"full","empty","half"})
            write(p.resolve("gui/sprites/hud/food_"+fill+(effect?"_hunger":"")).toString(),loaf(item,fill,effect));
    }
}
