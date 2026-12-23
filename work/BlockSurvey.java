import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import java.io.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

/** All frames contribute to the palette metrics. Contact sheets display frame one. */
class BlockSurvey {
    static final String prefix="assets/minecraft/textures/block/";
    static final String[] families=("red_sandstone sandstone polished_blackstone blackstone basalt nether_bricks red_nether_bricks quartz prismarine " +
        "deepslate tuff sulfur cinnabar end_stone mud_bricks resin stone_bricks cobblestone smooth_stone stone " +
        "andesite diorite granite grass_block dirt sand gravel snow mycelium grass moss " +
        "nether ore sculk obsidian amethyst purpur ice coral sponge mushroom "+
        "copper iron gold glass glazed_terracotta terracotta wool concrete_powder concrete candle "+
        "dark_oak pale_oak oak spruce birch jungle acacia mangrove cherry poplar bamboo crimson warped "+
        "door trapdoor leaves planks log shelf roots vine flower tulip sapling "+
        "command_block structure vault trial_spawner redstone piston rail furnace cauldron campfire "+
        "crafter anvil fire torch lantern bars chain pot").split(" ");
    static String group(String key){
        String label="_"+key.replace("runefall/","")+"_";
        for(String f:families)if(label.contains("_"+f+"_"))return f;
        return "zz";
    }
    static String report(BufferedImage src,String name){
        int w=src.getWidth(),h=src.getHeight();
        int[] p=src.getRGB(0,0,w,h,null,0,w);
        double r=0,g=0,b=0,sum=0,q=0,sat=0,gold=0,edges=0,total=0,dark=0,white=0,weight=0;
        for(int i=0;i<p.length;i++){
            int t=p[i];double a=(t>>>24)/255.;
            if(a==0)continue;
            int x=t>>16&255,y=t>>8&255,z=t&255;
            double v=x*.28+y*.59+z*.13;
            total+=a;r+=x*a;g+=y*a;b+=z*a;sum+=v*a;q+=v*v*a;
            sat+=a*(max(max(x,y),z)-min(min(x,y),z));
            if(x>117&&x-y>11&&y-z>25&&x>z*1.6)gold+=a;
            if(v<45)dark+=a;if(v>209)white+=a;
            if(i%w!=0&&(p[i-1]>>>24)>128){
                int f=p[i-1];double v1=(f>>16&255)*.28+(f>>8&255)*.59+(f&255)*.13;
                edges+=abs(v-v1)*a;weight+=a;
            }
        }
        total=max(total,.001);double mu=sum/total;
        return String.format(Locale.ROOT,"%s\t%s\t%d\t%d\t%.1f\t%.1f\t%.1f\t%.1f\t%.1f\t%.1f\t%.2f\t%.2f\t%.2f\t%.2f\t%.2f",
         name,group(name),w,h,r/total,g/total,b/total,mu,sqrt(max(0,q/total-mu*mu)),sat/total,100*gold/total,edges/max(1,weight),100*dark/total,100*white/total,100*total/p.length);
    }
    public static void main(String[] args)throws Exception{
        ImageIO.setUseCache(false);
        Path dir=Path.of(args[0]);Files.createDirectories(dir);
        for(int n=1;n<args.length;n++){
            try(ZipFile zip=new ZipFile(args[n])){
                var entries=zip.stream().filter(e->e.getName().startsWith(prefix)&&e.getName().endsWith(".png")).sorted(Comparator.comparing(e->group(e.getName().substring(prefix.length(),e.getName().length()-4))+"."+e.getName())).toList();
                String[] rows=new String[entries.size()];int cols=20,lines=17,cap=cols*lines,sz=60;
                int size=Integer.parseInt(args[n].replaceFirst("^.*-(?: |)([0-9]+)x.zip$","$1"));
                BufferedImage[] sheets=new BufferedImage[(entries.size()+cap-1)/cap];
                if(size==128)for(int j=0;j<sheets.length;j++){
                    var img=new BufferedImage(cols*sz,lines*(sz+11),BufferedImage.TYPE_INT_RGB);
                    Graphics2D g=img.createGraphics();g.setColor(new Color(0x283038));g.fillRect(0,0,img.getWidth(),img.getHeight());g.dispose();sheets[j]=img;}
                java.util.stream.IntStream.range(0,entries.size()).parallel().forEach(i->{
                    var entry=entries.get(i);String key=entry.getName().substring(prefix.length(),entry.getName().length()-4);
                    try(InputStream in=zip.getInputStream(entry)){
                        var src=ImageIO.read(in);rows[i]=i+"\t"+report(src,key);
                        if(size==128){
                            int x=i%cols*sz,y=(i%cap)/cols*(sz+11);
                            var sheet=sheets[i/cap];
                            synchronized(sheet){
                                Graphics2D g=sheet.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.setColor(new Color(0xddd8c9));g.setFont(new Font("Dialog",Font.PLAIN,10));g.drawImage(src,x+1,y+1,x+sz-1,y+sz-1,0,0,src.getWidth(),src.getWidth(),null);g.drawString(""+i,x+3,y+sz+9);g.dispose();
                            }
                        }
                    }catch(Exception e){throw new RuntimeException(e);}
                });
                if(size==128)for(int j=0;j<sheets.length;j++)ImageIO.write(sheets[j],"png",dir.resolve(j+".png").toFile());
                Files.writeString(dir.resolve(size+".tsv"),"id\tkey\tgroup\tw\th\tr\tg\tb\tmu\tsd\tchroma\tgold\tedge\tdark\twhite\talpha\n"+String.join("\n",rows)+"\n");
                System.out.println(size+"x "+entries.size()+" block textures");
            }
        }
    }
}
