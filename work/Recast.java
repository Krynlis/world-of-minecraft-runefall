import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;
import static java.lang.Math.*;
import javax.imageio.ImageIO;

class Recast extends Forge {
    static final String prefix="assets/minecraft/textures/";
    static final Map<String,BufferedImage> art=new HashMap<>();
    static final int S=512;

    static BufferedImage panel(BufferedImage source,int x,int y) {
        int w=source.getWidth()/2,h=source.getHeight()/2;
        BufferedImage t=cut(source,w*x+6,h*y+6,w-12,h-12);
        t=tileX(t,t.getWidth()/6);
        t=transpose(tileX(transpose(t),t.getHeight()/6));
        return resize(t,S,S);
    }

    static BufferedImage colored(BufferedImage src,int co,double amplitude) {
        double[] a=stats(src);
        return fn(src,(x,y,p)->{
            double value=(l(p)-a[0])*amplitude/a[1];
            return rgb(red(co)+value,g(co)+value,b(co)+value);
        });
    }

    static BufferedImage boards(BufferedImage grain,int co) {
        return fn(grain,(x,y,p)->{
            int row=y/128;
            double v=(y%128)/128.,u=x*pi/256.;
            int pattern=grain.getRGB((x+57*row)%S,(y+133*row)%S);
            double diff=(l(pattern)-118)*.72 + 3.5*sin(25*v+1.4*cos(2*u+row)+.5*sin(4*u))
                      + 1.8*cos(56*v-1.6*sin(u+row)) + (row%2==0?4:-3);
            double cut=min(v,1-v);
            diff+= -48*exp(-cut*cut*1900)+12*exp(-pow((v-.055)*30,2))-7*exp(-pow((v-.945)*21,2));
            return rgb(red(co)+diff,g(co)+diff,b(co)+diff);
        });
    }

    static BufferedImage bank(BufferedImage earth,BufferedImage surface,boolean overlay,boolean snow) {
        return fn(earth,(x,y,p)->{
            double u=x*pi/256., depth=98+11*sin(2*u)+8*sin(5*u+.31)+5*sin(11*u+1.12)+3*sin(31*u);
            if(y>=depth)return overlay?0:light(p,1-.21*exp((depth-y)/15));
            int q=surface.getRGB(x,(y+190)%S);
            return light(overlay||snow?q:tint(q,0x93bd62),1.025-.20*y/depth);
        });
    }

    static BufferedImage ore(BufferedImage stone,int i) {
        return ore(stone,i,0);
    }

    static int[][] deposits(int seed) {
        if(seed==0)return new int[][]{{75,128},{218,65},{407,132},{309,238},{130,320},{400,389},{223,440}};
        Random points=new Random(6409L*seed+701);
        int[][] coords=new int[7][2];
        for(int k=0;k<coords.length;k++) {
            double best=-1;
            for(int j=0;j<20;j++) {
                int x=86+points.nextInt(341),y=86+points.nextInt(341);
                double gap=999;
                for(int p=0;p<k;p++)gap=min(gap,hypot(x-coords[p][0],y-coords[p][1]));
                if(gap>best){best=gap;coords[k]=new int[]{x,y};}
            }
        }
        return coords;
    }

    static BufferedImage ore(BufferedImage stone,int i,int variant) {
        BufferedImage out=copy(stone);Graphics2D d=ctx(out);
        Random dice=new Random(87L*i+541+1531L*variant);
        int color=ores[i];
        for(int[] at:deposits(variant==0?0:variant*11+i)) {
            int x=at[0]+dice.nextInt(45)-22,y=at[1]+dice.nextInt(45)-22;
            if(variant>0){x=clamp(x,85,427);y=clamp(y,85,427);}
            double tilt=dice.nextDouble()*2.2-1.1;
            int size=17+dice.nextInt(13);
            halo(d,x,y,size*2.7,0x1e1b23,128);
            for (int j=0;j<3;j++) {
                int dx=(int)((j-1)*cos(tilt)*size*1.14),dy=(int)((j-1)*sin(tilt)*size*.9);
                int co=(i==2&&j==0)?0x429783:color;
                int w=j==1?size:(int)(size*(.40+.25*dice.nextDouble()));
                var old=d.getTransform();
                d.translate(x+dx,y+dy+(j==1?-6:4));
                d.rotate(tilt+(.5-dice.nextDouble())*.73);
                d.scale(w/20.,w/28.);
                poly(d,light(co,.48),-19,4,-9,-18,8,-20,17,-10,19,8,2,17,-12,16);
                poly(d,light(co,.83),-15,2,-9,-16,7,-17,14,-9,16,6,2,12,-10,12);
                poly(d,mix(co,0xfffcdd,.34),-15,2,-9,-16,7,-17,3,-8,-7,0);
                poly(d,co,3,-8,7,-17,14,-9,16,6,-5,9,-7,0);
                d.setTransform(old);
            }
        }
        d.dispose();return out;
    }

    static void blocks() throws Exception {
        BufferedImage atlas=load("calm");
        BufferedImage rock=panel(atlas,0,0),soil=panel(atlas,1,0),grass=panel(atlas,0,1),log=panel(atlas,1,1);
        BufferedImage stone=colored(blend(rock,shift(flip(rock,true,false),154,73),.38),0x83858a,9.0);
        BufferedImage dirt=colored(soil,0x896043,11);
        BufferedImage turf=grade(grass,183,16,.09);
        BufferedImage slate=colored(flip(rock,true,true),0x494958,9.5);
        art.put("stone",stone);art.put("dirt",dirt);art.put("grass_block_top",turf);
        art.put("grass_block_side",bank(dirt,turf,false,false));
        art.put("grass_block_side_overlay",bank(dirt,turf,true,false));
        art.put("grass_block_snow",bank(dirt,colored(grass,0xdbe3eb,6),false,true));
        art.put("deepslate_top",slate);
        art.put("andesite",colored(blend(rock,soil,.42),0x919395,11));
        art.put("granite",colored(blend(flip(rock,true,false),soil,.60),0xa8725c,13));
        art.put("diorite",colored(blend(flip(rock,false,true),soil,.51),0xbcbab6,12));
        art.put("sand",colored(blend(grass,soil,.59),0xddceaa,6.6));
        art.put("red_sand",colored(soil,0xc57844,8));
        art.put("coarse_dirt",colored(blend(soil,flip(rock,true,false),.31),0x81573d,15));
        art.put("gravel",colored(blend(soil,shift(soil,221,61),.38),0x8c8581,14));
        art.put("snow",colored(rock,0xdde5eb,5));
        art.put("powder_snow",colored(grass,0xe3eaf0,6));
        BufferedImage grain=transpose(colored(log,0x767676,9));
        for(int i=0;i<wood.length;i++) {
            int co=mix(planks[i],0x917455,.12);
            art.put(wood[i]+"_planks",boards(grain,co));
            if(i<10&&i!=3)art.put(wood[i]+"_log",colored(shift(log,39*i,84*i),bark[i],13.7));
        }
        for(int i=0;i<8;i++)art.put(oreTypes[i]+"_ore",ore(stone,i));
        art.put("@colormap/grass",tintMap(0xd0b976,0x88bd60,0x91b098));
        art.put("@colormap/foliage",tintMap(0xb9a367,0x75b05c,0x80a990));
        art.put("@colormap/dry_foliage",tintMap(0xd2995e,0xb69b66,0xbb9067));
    }

    static BufferedImage sights(String key) {
        boolean small=key.equals("crosshair");
        int w=small?15:16,h=small?15:key.endsWith("full")?16:4;
        BufferedImage image=img(w*8,h*8);
        Graphics2D g=ctx(image);g.scale(8,8);g.translate(w*.5,h*.5);
        if(small) {
            for(int j=0;j<4;j++) {
                g.rotate(PI/2);
                Path2D.Float p=new Path2D.Float();
                p.moveTo(0,-.8);p.lineTo(.455,-1.30);p.lineTo(.29,-2.61);
                p.lineTo(-.29,-2.61);p.lineTo(-.455,-1.30);p.closePath();
                g.setColor(col(0xf6f6f6));g.fill(p);
            }
        } else if(key.endsWith("full")) {
            g.setStroke(new BasicStroke(.65f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            g.setColor(col(0xd6d6d6));
            g.draw(new Line2D.Double(-1.9,-4.8,0,-3.65));
            g.draw(new Line2D.Double(1.9,-4.8,0,-3.65));
        } else {
            // The game clips this texture from left to right. Keep the entire length proportional.
            g.setColor(col(key.endsWith("progress")?0xdedede:0x505050));
            g.fill(new RoundRectangle2D.Double(-7.6,-.33,15.2,.66,.6,.6));
        }
        g.dispose();return image;
    }


    static BufferedImage tone(BufferedImage source,String name) {
        boolean block=name.startsWith("block/"), gui=name.startsWith("gui/"), npc=name.startsWith("entity/"),
            item=name.startsWith("item/"),fx=name.startsWith("particle/")||name.startsWith("effect/"),
            emissive=name.endsWith("_e");
        boolean nature=block&&(name.contains("_leaves")||name.contains("_grass")||name.contains("fern")||name.contains("moss")||name.contains("vine"));
        boolean common=block&&(name.contains("cobble")||name.contains("stone")||name.contains("slate")||
           name.contains("tuff")||name.contains("brick")||name.contains("basalt")||name.contains("nylium")||
           name.contains("netherrack")||name.contains("gravel")||name.contains("sand")||name.contains("dirt"));
        boolean ore=block&&name.endsWith("_ore");
        boolean fire=block&&(name.contains("fire")||name.contains("lava"));
        boolean water=block&&(name.startsWith("block/water_")||name.contains("portal"));
        boolean hud=gui&&name.contains("/hud/");
        boolean book=name.startsWith("item/runefall/");
        int w=source.getWidth(),h=source.getHeight();
        int[] pixels=source.getRGB(0,0,w,h,null,0,w);
        double total=0;long sum=0;
        for(int p:pixels){int a=p>>>24;total+=l(p)*a;sum+=a;}
        if(sum==0)return source;
        double mean=total/sum;
        double contrast=ore?.84:water?.55:fire?.75:common?.64:nature?.55:block?.76:hud?.93:gui?.90:npc?.85:book?.98:item?.91:.84;
        double chroma=ore?.91:water?.77:fire?.81:common?.74:nature?.80:block?.80:hud?.85:gui?.83:emissive?.74:npc?.85:book?.98:item?.92:.81;
        double base=mean;
        if(block&&mean>156)base=156+(mean-156)*(nature?.68:.88);
        if(npc&&emissive)base*=.74;
        double ease=block?(nature?.59:common?.54:.42):npc?.16:0;
        int offset=clamp(w/225,1,3);
        int[] orig=ease>0?pixels.clone():pixels;
        for(int i=0;i<pixels.length;i++) {
            int p=orig[i],alpha=a(p);if(alpha==0)continue;
            double v=l(p),v2=v;
            if(ease>0&&i>w*offset&&i+offset*w<pixels.length&&i%w>=offset&&i%w+offset<w) {
                int left=orig[i-offset],right=orig[i+offset],up=orig[i-w*offset],down=orig[i+w*offset];
                if(a(left)>170&&a(right)>170&&a(up)>170&&a(down)>170) {
                    double diff=(l(left)+l(right)+l(up)+l(down))*.25-v;
                    v2+=ease*max(-24,min(24,diff));
                }
            }
            double m=base+contrast*(v2-mean);
            if(fire||water||emissive||fx)m*=.9;
            if(m>218&&!book)m=218+(m-218)*.75;
            pixels[i]=alpha(rgb(m+(red(p)-v)*chroma,m+(g(p)-v)*chroma,m+(b(p)-v)*chroma),alpha);
        }
        BufferedImage out=img(w,h);out.setRGB(0,0,w,h,pixels,0,w);return out;
    }

    static int clamp(int x,int a,int b){return min(max(x,a),b);}
    static BufferedImage scaleDown(BufferedImage i,int width) {
        while(i.getWidth()>width)i=resize(i,i.getWidth()/2,i.getHeight()/2);
        return i;
    }
    static void bake(ZipFile zip,ZipEntry e,Path cutout,Path target,int size) {
        try {
            String full=e.getName();
            if(!full.startsWith(prefix)||!full.endsWith(".png"))return;
            String name=full.substring(prefix.length(),full.length()-4);
            String key=name.substring(name.lastIndexOf('/')+1);
            String group=name.substring(0,name.indexOf('/'));
            BufferedImage out;
            if(name.startsWith("gui/sprites/hud/crosshair"))out=sights(key);
            else if(name.startsWith("misc/enchanted_glint_")) {
                out=fn(img(),(x,y,p)->{
                    double u=x*pi/128.,v=y*pi/128.;
                    double z=pow(abs(cos(u+2*v+.33*sin(u*3-v*2))),5);
                    return alpha(rgb(26+62*z,14+51*z,48+91*z),c(34+66*z));
                });
            } else if(art.containsKey("@"+name))out=art.get("@"+name);
            else if(group.equals("block")&&art.containsKey(key))out=scaleDown(art.get(key),size);
            else {
                Path quantized=cutout.resolve(full);
                boolean quant=Files.isRegularFile(quantized);
                if(group.equals("trims")&&quant)out=ImageIO.read(quantized.toFile());
                else {
                    if(!Set.of("block","entity","item","environment","gui","mob_effect","effect","particle","painting").contains(group))return;
                    BufferedImage src;
                    try(InputStream in=quant?Files.newInputStream(quantized):zip.getInputStream(e)){src=ImageIO.read(in);}
                    out=tone(src,name);
                    if(group.equals("item")&&key.endsWith("_pickaxe"))new PickaxeModel(out).write(key,target);
                }
            }
            Path dest=target.resolve(full).normalize();
            if(!dest.startsWith(target))throw new IOException("Invalid output path");
            Files.createDirectories(dest.getParent());
            ImageIO.write(out,"png",dest.toFile());
        } catch(Exception error){throw new RuntimeException(e.getName(),error);}
    }

    public static void main(String[] args) throws Exception {
        ImageIO.setUseCache(false);blocks();
        Path cutout=Path.of(args[1]).toAbsolutePath().normalize();
        Path target=Path.of(args[2]).toAbsolutePath().normalize();
        int size=Integer.parseInt(args[3]);
        try(ZipFile zip=new ZipFile(args[0]); ForkJoinPool workers=new ForkJoinPool(7)) {
            var entries=zip.stream().filter(e->e.getName().endsWith(".png")).toList();
            workers.submit(()->entries.parallelStream().forEach(e->bake(zip,e,cutout,target,size))).get();
        }
        System.out.println("World of Minecraft: Battle of Steve "+size+"x");
    }
}
