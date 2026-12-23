import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

/** Relief is shaded from the color of the material underneath it, without a separate metal trim. */
class Masonry extends Recast {
    static final String path="assets/minecraft/textures/block/";
    static final Map<String,BufferedImage> out=new TreeMap<>();
    static final Map<String,String> sources=new TreeMap<>();
    static final Map<String,String> notes=new TreeMap<>();
    static ZipFile base;
    static final Map<String,BufferedImage> raw=new HashMap<>();
    static BufferedImage src(String key)throws Exception {
        if(raw.containsKey(key))return raw.get(key);
        ZipEntry entry=base.getEntry(path+key+".png");
        if(entry==null)throw new IOException(key);
        try(InputStream in=base.getInputStream(entry)){
            BufferedImage i=ImageIO.read(in);
            raw.put(key,i);return i;
        }
    }
    static void putBlock(String name,String ref,String reason,BufferedImage pic) {
        out.put(name,pic);sources.put(name,ref);notes.put(name,reason);
    }
    static int mean(BufferedImage pic){
        long sumr=0,sumg=0,sumb=0,count=0;
        for(int p:pic.getRGB(0,0,pic.getWidth(),pic.getHeight(),null,0,pic.getWidth())){
            if(a(p)<128)continue;
            count++;sumr+=red(p);sumg+=g(p);sumb+=b(p);
        }
        return rgb(sumr/(double)count,sumg/(double)count,sumb/(double)count);
    }
    static int value(int p,double d){return alpha(rgb(red(p)+d,g(p)+d,b(p)+d),a(p));}
    static void path(Graphics2D g,float thickness,double... pts) {
        var line=new Path2D.Double();
        for(int i=0;i<pts.length;i+=2){if(i==0)line.moveTo(pts[i],pts[i+1]);else line.lineTo(pts[i],pts[i+1]);}
        g.setStroke(new BasicStroke(thickness,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER));
        g.draw(line);
    }
    static void cutFrame(Graphics2D d,int pad,int clip,int width){
        int a=pad,b=256-pad;
        path(d,width,a+clip,a,b-clip,a,b,a+clip,b,b-clip,b-clip,b,a+clip,b,a,b-clip,a,a+clip,a+clip,a,a+clip+2,a);
    }
    static void circle(Graphics2D d,int radius,int t) {
        d.setStroke(new BasicStroke(t));d.drawOval(128-radius,128-radius,2*radius,2*radius);
    }
    static BufferedImage mask(String shape){
        BufferedImage m=img(S,S);Graphics2D d=ctx(m);
        d.scale(2,2);d.setColor(Color.WHITE);
        boolean top=shape.endsWith("_top");
        if(!shape.equals("pillar"))cutFrame(d,21,shape.equals("quartz")?4:13,5);
        switch(shape) {
            case "ashlar" -> {
                cutFrame(d,53,7,9);cutFrame(d,88,4,10);
                for(int j=0;j<4;j++){
                    path(d,7,36,80,36,47,47,36,80,36);
                    path(d,6,74,103,74,74,103,74);d.rotate(pi/2,128,128);
                }
            }
            case "pillar" -> {cutFrame(d,8,2,6);cutFrame(d,22,3,3);}
            case "tuff","tuff_bricks" -> {
                int n=shape.equals("tuff")?1:2;
                for(int j=0;j<n;j++){
                    d.translate(0,n==2?j*106:0);d.scale(1,n==2?.54:1);
                    path(d,9,37,93,37,56,79,56,79,99,128,99,128,56,178,56,178,99,220,99,220,56);
                    path(d,9,37,159,79,159,79,202,128,202,128,159,178,159,178,202,220,202,220,159);
                    path(d,6,36,129,220,129);d.scale(1,n==2?1/.54:1);
                    d.translate(0,n==2?-j*106:0);
                }
            }
            case "copper" -> {
                circle(d,53,7);circle(d,26,10);
                for(int k=0;k<4;k++){
                    path(d,7,70,37,110,37,110,61,83,61,61,83,61,110,37,110,37,70);
                    path(d,6,128,26,128,72);d.rotate(pi/2,128,128);
                }
            }
            case "deepslate" -> {
                path(d,10,57,51,100,51,128,78,156,51,199,51);
                path(d,12,43,86,88,86,128,123,168,86,213,86);
                path(d,9,43,126,69,126,128,184,187,126,213,126);
                path(d,9,43,165,83,205,173,205,213,165);
            }
            case "nether","blackstone" -> {
                for(int j=0;j<2;j++){
                    path(d,9,43,191,43,72,81,43,115,43,115,77,74,77,74,149,104,181,104,215);
                    path(d,shape.equals("nether")?13:8,88,99,108,119,108,141);
                    d.translate(256,0);d.scale(-1,1);
                }
                if(shape.equals("nether"))path(d,8,128,104,128,207);
            }
            case "quartz","quartz_top" -> {
                cutFrame(d,39,3,4);
                if(top) {cutFrame(d,75,18,8);circle(d,26,5);}
                else for(int j=0;j<4;j++){
                    path(d,7,57,135,57,58,136,58,136,86,87,86,87,110);
                    d.rotate(pi/2,128,128);
                }
            }
            case "sandstone","red_sandstone" -> {
                path(d,7,38,53,218,53);path(d,7,38,204,218,204);
                path(d,4,38,40,218,40);path(d,4,38,216,218,216);
                if(shape.equals("sandstone")){
                    path(d,10,46,99,78,99,101,122,155,122,178,99,210,99);
                    path(d,9,53,169,74,169,99,145,157,145,182,169,203,169);
                    d.setStroke(new BasicStroke(7));d.drawOval(111,73,34,32);
                    path(d,7,128,145,128,188);
                }else{
                    circle(d,47,9);
                    for(int j=0;j<8;j++){path(d,6,128,67,128,77);d.rotate(pi/4,128,128);}
                    path(d,9,46,148,65,125,46,102);path(d,9,210,148,191,125,210,102);
                }
            }
            case "resin" -> {
                for(int j=0;j<2;j++){
                    path(d,10,119,218,119,97,84,66,84,42);
                    path(d,8,48,59,48,112,92,151,92,186,55,154,55,202);
                    d.translate(256,0);d.scale(-1,1);
                }
            }
            case "cinnabar","sulfur" -> {
                for(int j=0;j<4;j++){
                    path(d,9,47,110,47,47,110,47);path(d,7,66,98,66,66,98,66);
                    d.rotate(pi/2,128,128);
                }
                if(shape.equals("sulfur"))path(d,10,128,59,189,173,67,173,128,59,132,67);
                else {circle(d,54,9);path(d,8,103,93,152,163);path(d,8,153,93,104,163);}
            }
            default -> {cutFrame(d,48,16,6);cutFrame(d,81,8,8);if(shape.startsWith("tuff_bricks"))cutFrame(d,111,2,6);}
        }
        d.dispose();return m;
    }
    static double fog(BufferedImage mask,int x,int y,int w) {
        double f=0;int u=0;
        for(int j=-w;j<=w;j+=w)for(int i=-w;i<=w;i+=w){
            int k=(i==0?2:1)*(j==0?2:1);
            f+=k*a(mask.getRGB(clamp(x+i,0,S-1),clamp(y+j,0,S-1)));u+=k;
        }
        return f/(u*255.);
    }
    static void carve(String key,String material,String style)throws Exception {
        BufferedImage ref=src(material);int center=mean(ref);
        BufferedImage block=src("stone");
        if(style.equals("copper")||style.equals("pillar")||style.startsWith("quartz"))block=src("sand");
        if(style.startsWith("tuff"))block=src("tuff");
        if(style.contains("sandstone"))block=src("sandstone_top");
        if(style.equals("blackstone")||style.equals("deepslate"))block=src("deepslate_top");
        boolean ashlar=style.equals("ashlar");
        if(ashlar)block=blend(src("stone"),resize(cut(ref,180,169,332,171),512,512),.66);
        BufferedImage body=colored(block,center,ashlar?15:style.startsWith("quartz")?5:10);
        BufferedImage groove=mask(style);
        double exposure=.80+min(1,l(center)/150)*.20;
        double depth=style.equals("pillar")?.64:style.startsWith("quartz")?.86:1;
        BufferedImage tile=fn(body,(x,y,p)->{
            double t=2*pi*x/S,v=2*pi*y/S;
            int dx=(int)round(1.05*sin(6*t+4*v)+.8*cos(9*t-3*v));
            int dy=(int)round(1.03*sin(5*v-3*t)+.64*cos(7*t+9*v));
            int u=x+dx,w=y+dy;
            double m=fog(groove,u,w,2);
            double diff=fog(groove,u+3,w+3,2)-fog(groove,u-3,w-3,2);
            double delta=5.1-22*m-31*diff;
            int edge=min(min(x,S-1-x),min(y,S-1-y));
            double f=(x+y<S)?1:-1;
            if(!ashlar)delta+=-47*exp(-edge*.37)+f*16*exp(-pow((edge-11)/6.,2));
            return value(p,exposure*depth*delta);
        });
        int m=mean(tile);
        tile=fn(tile,(x,y,p)->rgb(red(p)+red(center)-red(m),g(p)+g(center)-g(m),b(p)+b(center)-b(m)));
        putBlock(key,material,style.equals("pillar")?"Quarzrand":"Materialgravur",tile);
    }
    static void relief()throws Exception {
        carve("chiseled_stone_bricks","stone_bricks","ashlar");
        carve("chiseled_quartz_block","quartz_block_side","quartz");
        carve("chiseled_quartz_block_top","quartz_block_top","quartz_top");
        carve("quartz_pillar_top","quartz_block_top","pillar");
        carve("chiseled_deepslate","deepslate","deepslate");
        carve("chiseled_nether_bricks","nether_bricks","nether");
        carve("chiseled_polished_blackstone","polished_blackstone","blackstone");
        carve("chiseled_resin_bricks","resin_bricks","resin");
        for(String p:new String[]{"sandstone","red_sandstone","tuff","tuff_bricks","sulfur","cinnabar"}){
            carve("chiseled_"+p,p,p);
            if(p.startsWith("tuff"))carve("chiseled_"+p+"_top",p,p+"_top");
        }
        for(String stage:new String[]{"","oxidized_","exposed_","weathered_"})
            carve(stage+"chiseled_copper",stage.isEmpty()?"copper_block":stage+"copper","copper");
    }


    static BufferedImage basalt(BufferedImage top) {
        BufferedImage stone=colored(top,0x535360,9);
        return fn(stone,(x,y,p)->{
            double dx=x-256,dy=y-256;
            double radius=max(abs(dx),abs(dx)*.50+abs(dy)*.866);
            radius+=3.8*sin(x*.047+y*.073)+1.2*cos(x*.11-y*.042);
            double shade=-26*exp(-pow((radius-217)/7,2))+10*exp(-pow((radius-202)/7,2));
            return value(p,shade-5*sin(radius*.074));
        });
    }
    static BufferedImage soilEdge(BufferedImage body,BufferedImage cap,int height) {
        return fn(body,(x,y,p)->{
            double t=x*2*pi/S;double d=y-height-11*sin(2*t)-7*sin(5*t+.24)-4*cos(11*t)-2*sin(23*t);
            if(d<=0)return light(cap.getRGB(x,y),1-.16*exp(d/31));
            return light(p,1-.23*exp(-d/16));
        });
    }
    static BufferedImage find(BufferedImage base,int stage,boolean gravel){
        Random dice=new Random(gravel?791:812);
        BufferedImage surface=copy(base);
        Graphics2D d=ctx(surface);
        int color=mean(base);
        for(int i=0;i<30+stage*18;i++){
            int x=dice.nextInt(472)+20,y=dice.nextInt(472)+20;
            int w=7+dice.nextInt(11);
            var restore=d.getTransform();d.translate(x,y);d.rotate(dice.nextDouble()*pi);
            poly(d,value(color,15),-w,3,w,-3,w/2,4,0,8,-w/2,9);
            poly(d,value(color,-24-5*stage),-w,2,-w/3,-6,w,-5,w/2,1,-1,5);
            poly(d,value(color,-11),-w,2,-w/3,-6,2,-5,-1,1);
            d.setTransform(restore);
        }
        d.dispose();return surface;
    }
    static void rocks()throws Exception{
        BufferedImage top=src("deepslate_top");
        putBlock("basalt_top","basalt_side","Basaltquerschnitt",basalt(top));
        putBlock("prismarine_bricks","prismarine","Türkis statt Braungrün",colored(src("prismarine_bricks"),0x63918c,17));
        BufferedImage soil=src("dirt");
        for(String s:new String[]{"dirt_path","podzol","mycelium"}){
            String key=s+"_top";
            BufferedImage cap=src(key);
            if(s.equals("dirt_path")){
                cap=colored(blend(soil,src("sand"),.38),0xb48c5c,10);
                putBlock(key,"dirt","Verdichtete Erde",cap);
            }
            putBlock(s+"_side","dirt","Gleiche Erde an der Seite",soilEdge(soil,cap,s.equals("dirt_path")?79:101));
        }
        BufferedImage rooted=copy(soil);Graphics2D dr=ctx(rooted);
        Random dice=new Random(1228);
        for(int k=0;k<8;k++){
            double sx=dice.nextInt(440)+37,sy=dice.nextInt(250)+17;
            double dx=sx+dice.nextInt(180)-90,dy=sy+dice.nextInt(134)+63;
            var curve=new CubicCurve2D.Double(sx,sy,sx-33,sy+62,dx+41,dy-40,dx,dy);
            dr.setColor(rgba(0x513524,193));dr.setStroke(new BasicStroke(6));dr.draw(curve);
            dr.setColor(rgba(0xc19464,179));dr.setStroke(new BasicStroke(3));dr.draw(curve);
            dr.setColor(rgba(0x644024,192));dr.setStroke(new BasicStroke(2));dr.draw(new QuadCurve2D.Double(dx,dy,dx-18,dy+24,dx+19,dy+58));
        }
        dr.dispose();
        putBlock("rooted_dirt","dirt","Erdtextur mit feinen Wurzeln",rooted);
        for(String key:new String[]{"gravel","sand"})for(int stage=0;stage<4;stage++)
            putBlock("suspicious_"+key+"_"+stage,key,"Material mit erkennbaren Spuren",find(src(key),stage,key.equals("gravel")));
        for(int i=0;i<8;i++)putBlock("deepslate_"+oreTypes[i]+"_ore","deepslate","Eingelassene Erzadern",ore(src("deepslate"),i,i+7));
        for(int i:new int[]{3,8})putBlock("nether_"+oreTypes[i]+"_ore","netherrack","Eingelassene Erzadern",ore(src("netherrack"),i,41+i));
        putBlock("gilded_blackstone","blackstone","Eingelassene Goldadern",ore(src("blackstone"),3,37));
        for(String key:new String[]{"side","top"})
            putBlock("chiseled_bookshelf_"+key,"oak_planks","Holzton des Bücherregals",copy(src("oak_planks")));
    }

    static BufferedImage core(BufferedImage timber,int state,boolean top) {
        BufferedImage o=copy(timber);Graphics2D d=ctx(o);
        d.translate(256,256);if(top)d.scale(1.09,.77);
        int co=state==0?0x69402d:state==1?0xb15b28:0xee8a37;
        for(int j=0;j<2;j++) {
            for(int t=0;t<3;t++){
                int a=t*24;
                var crack=new Path2D.Float();
                crack.moveTo(20+a,-46);crack.lineTo(42+a,-95-a);
                crack.lineTo(32+a,-137-a);crack.lineTo(71+a,-170-a);
                crack.lineTo(63+a,-94-a);crack.lineTo(38+a,1);
                d.setColor(rgba(0x342527,160-32*t));d.fill(crack);
            }
            d.rotate(pi);
        }
        poly(d,0x35262b,-63,-28,-23,-116,15,-149,21,-86,64,-27,46,54,10,128,-47,73);
        poly(d,0x594032,-50,-15,-4,-112,11,-68,51,-19,20,68,7,111,-32,63);
        poly(d,co,-30,-24,-8,-78,0,-28,20,-42,33,-7,9,65,-5,83,-24,24);
        if(state==2){halo(d,0,0,107,0xff8421,86);poly(d,0xffca71,-10,-15,3,-41,14,-9,3,36,-8,17);}
        d.dispose();return o;
    }
    static BufferedImage echo(String name,int frame)throws Exception{
        boolean mouth=name.contains("shrieker"),bloom=name.contains("bloom");
        BufferedImage substrate=src(name.contains("sensor")?"sculk_sensor_side":"sculk");
        BufferedImage o=copy(cut(substrate,0,0,S,S));
        boolean summoning=name.contains("can_summon");
        int co=mouth?(summoning?0x5ed6cf:0x408995):name.contains("calibrated")?0xb492df:0x50acaa;
        int opacity=(bloom||summoning)?(int)(111+57*sin(pi*frame/2)):85;
        BufferedImage face=fn(o,(x,y,p)->{
            double dx=x-256,dy=y-256;double t=atan2(dy,dx);
            double r=hypot(dx,dy)*(1+.065*sin(5*t)+.06*cos(3*t));
            double wave=exp(-pow((r-105-8*sin(t*4+frame)) / 9.,2))+exp(-pow((r-152)/7.,2))*.72;
            int v=light(p,1-.48*exp(-r*r/7700));
            if(mouth&&r<67)v=light(v,.28);
            return mix(v,co,min(1,wave*.56));
        });
        Graphics2D g=ctx(face);
        for(int j=0;j<4;j++){
            g.rotate(pi/2,256,256);
            g.setColor(rgba(name.contains("sensor")?0x71c3bf:0xc2ceb1,163));g.setStroke(new BasicStroke(7));
            g.draw(new Arc2D.Float(71,71,370,370,9,49,Arc2D.OPEN));
            if(mouth){
                poly(g,0x627c7a,175,89,222,102,238,158,228,175,183,135);
                poly(g,0xbac7aa,179,93,207,110,228,163,197,135);
            }
        }
        halo(g,256,256,mouth?58:104,co,opacity);
        if(!mouth){
            int r=bloom?33+frame*6:26;
            g.setColor(rgba(co,204));g.setStroke(new BasicStroke(7));g.drawOval(256-r,256-r,r*2,r*2);
        }
        g.dispose();return face;
    }
    static void living()throws Exception{
        for(boolean top:new boolean[]{false,true}){
            String base=top?"pale_oak_log_top":"pale_oak_log";
            for(int i=0;i<3;i++) {
                String key="creaking_heart"+(top?"_top":"")+new String[]{"_dormant","","_awake"}[i];
                putBlock(key,base,"Holz mit lebendigem Kern",core(src(base),i,top));
            }
        }
        for(String key:("sculk_sensor_top calibrated_sculk_sensor_top calibrated_sculk_sensor_input_side sculk_catalyst_top "+
             "sculk_catalyst_top_bloom sculk_shrieker_top sculk_shrieker_inner_top sculk_shrieker_can_summon_inner_top").split(" ")){
            int frames=src(key).getHeight()/S;
            BufferedImage o=img(S,S*frames);Graphics2D d=ctx(o);
            for(int f=0;f<frames;f++)d.drawImage(echo(key,f),0,S*f,null);
            d.dispose();putBlock(key,"sculk","Sculk ohne Metallfassung",o);
        }
    }
    public static void main(String[] args)throws Exception{
        ImageIO.setUseCache(false);
        try(ZipFile zip=new ZipFile(args[0])){
            base=zip;relief();rocks();living();
            var notesText=new StringBuilder("Textur\tReferenz\tAnpassung\n");
            for(String key:out.keySet())notesText.append(key+"\t"+sources.get(key)+"\t"+notes.get(key)+"\n");
            Files.writeString(Path.of(args[1]),notesText.toString());
            for(int n=2;n<args.length;n+=2){
                int size=Integer.parseInt(args[n+1]);String folder=args[n]+"/"+path;
                out.entrySet().parallelStream().forEach(e->{
                    try{write(folder+e.getKey(),scaleDown(e.getValue(),size));}catch(Exception ex){throw new RuntimeException(e.getKey(),ex);}
                });
                System.out.println(size+"x: "+out.size()+" surfaces");
            }
        }
    }
}
