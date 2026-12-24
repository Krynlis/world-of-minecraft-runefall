import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Renew extends Urgent {
 static void metalwork()throws Exception{
    for(int i=0;i<5;i++){
        var o=tile();Graphics2D g=ctx(o);int c=metals[i];
        for(int x:new int[]{71,220,369})rail(g,x,0,72,512,c);
        for(int y:new int[]{83,386}){
            rail(g,0,y,512,43,delta(c,-5));
            for(int x:new int[]{107,256,405})stud(g,x,y+21,13);
        }
        rail(g,224,223,64,66,c);stud(g,256,256,16);
        g.dispose();emit(7,B+steps[i]+"_bars",o);
    }
    for(int k=0;k<6;k++){
        final int index=k;
        String id=k==0?"lantern":k==5?"soul_lantern":steps[k]+"_lantern";
        int metal=k==0||k==5?steel:metals[k];
        int glass=k==5?0x42c8e5:k==0?0xffba57:0x74d694;
        movie(7,B+id,8,7,true,f->{
            var im=tile();var d=ctx(im);
            int glow=delta(glass,10*sin(2*pi*f/8)+3*cos(4*pi*f/8));
            // Side, cap, foot, standing handle, suspended chain.
            rail(d,32,0,128,64,metal);rail(d,0,64,192,224,metal);
            box(d,19,88,154,176,grad(88,176,light(glow,.48),glow,mix(glow,gleam,.54),light(glow,.55)));
            halo(d,94,189,74,0xfffcdf,157);
            for(int x:new int[]{22,170}){
               line(d,x,92,96,158,9,light(metal,.64));line(d,x,257,96,213,9,light(metal,.64));
            }
            for(int y:new int[]{74,269})rail(d,0,y,192,16,metal);
            stud(d,96,90,12);
            box(d,0,288,192,192,metal);rim(d,0,288,192,192,15,metal);
            box(d,32,320,128,128,grad(320,128,metal,delta(metal,28),metal));
            for(int y:new int[]{32,192,320})link(d,352,y,96,64,metal);
            rail(d,382,82,36,78,metal);rail(d,382,240,36,98,metal);
            d.dispose();return im;
        });
    }
 }
 static void plants()throws Exception{
    BufferedImage o=tile();var g=ctx(o);
    rail(g,234,184,39,328,0x809546);
    leaf(g,247,205,130,73,54,0x689244);leaf(g,247,211,345,42,49,0x89b048);
    leaf(g,238,160,197,47,37,0x849f3c);
    g.dispose();emit(8,B+"mangrove_propagule",o);
    o=tile();g=ctx(o);
    box(g,0,0,64,384,grad(0,384,0x667936,0xb0ba56,0x64792d,0x8c4a24));
    box(g,192,96,128,64,0x59682a);rail(g,96,0,64,320,0x95ab42);
    leaf(g,135,31,104,144,14,0x46602b);g.dispose();
    emit(8,B+"mangrove_propagule_hanging",o);
    for(boolean pink:new boolean[]{false,true}){
        String k=pink?"pink_petals":"wildflowers";
        o=tile();g=ctx(o);box(g,0,0,32,512,widthGrad(0,32,0xaaaa99));g.dispose();emit(9,B+k+"_stem",o);
        o=tile();g=ctx(o);Random r=new Random(836);
        for(int j=0;j<4;j++)for(int l=0;l<=j;l++){
            int x=256*(j/2)+(l==0?75:l==1?169:l==2?76:177),y=256*(j%2)+(l==0?90:l==1?151:l==2?189:57);
            x+=r.nextInt(16);y+=r.nextInt(11);
            int tone=pink?(l%2==0?0xe38da8:0xffbfd1):(l%2==0?0xf8e3b1:0xf2da5a);
            Graphics2D f=(Graphics2D)g.create();f.translate(x,y);
            for(int t=0;t<6;t++){f.rotate(pi/3);fill(f,new Ellipse2D.Double(-16,1,32,46),grad(0,47,delta(tone,-42),tone,delta(tone,18)));}
            circle(f,0,0,14,0xc57826);circle(f,-3,-4,9,0xf5c853);f.dispose();
        }
        g.dispose();emit(9,B+k,o);
    }
    for(String k:new String[]{"big_dripleaf_stem","small_dripleaf_stem_bottom","small_dripleaf_stem_top"}){
        boolean small=k.startsWith("small");o=tile();g=ctx(o);
        int x=small?272:264;
        rail(g,x-21,0,42,512,0x588537);
        for(int j=0;j<(small?3:4);j++){
            int y=93+j*114;int s=j%2==0?1:-1;leaf(g,x,y,x+s*(small?78:133),y-55,small?26:41,k.endsWith("top")?0x8ca849:0x739141);
        }
        g.dispose();emit(9,B+k,o);
    }
    for(String k:new String[]{"big_dripleaf_side","big_dripleaf_tip","small_dripleaf_side"}){
        o=tile();g=ctx(o);boolean small=k.startsWith("small"),tip=k.endsWith("tip");int w=small?256:512;
        for(int x=0;x<w;x++){
            int ht=small?20:(int)((tip?42:25)+7*sin(x*.047)+14*sin(pi*x/w));
            box(g,x,0,1,ht,grad(0,ht,0xa9bf58,0x678932,0x3e682e));
        }
        g.dispose();emit(9,B+k,o);
    }
    o=tile();g=ctx(o);
    for(int j=0;j<4;j++){
        int x=j*128;box(g,x,160,128,288,widthGrad(x,128,0x73953c));
        for(int p=0;p<4;p++)circle(g,x+21+(j+p)%3*29,185+p*37,9,0x456629);
    }
    for(int x:new int[]{128,256}){
        box(g,x,32,128,128,0x89a745);circle(g,x+64,96,49,0x4d772d);circle(g,x+64,96,29,0x2d5535);
    }
    for(int x:new int[]{64,448}){line(g,x,49,x,160,18,0xadc26c);circle(g,x,36,23,0xcbdd77);}
    g.dispose();emit(9,B+"sea_pickle",o);
 }
 static void saw()throws Exception{
    // Vanilla stonecutter samples [1,9,15,16], bottom edge of that region is the tabletop.
    movie(32,B+"stonecutter_saw",12,2,false,f->{
        var o=tile();var d=ctx(o);d.translate(256,512);
        Graphics2D r=(Graphics2D)d.create();r.rotate(2*pi*f/(12*18));
        for(int i=0;i<18;i++){
            r.rotate(2*pi/18);
            poly(r,0x41404d,-47,-177,-17,-217,14,-219,21,-181);
            poly(r,0xc9d1da,-39,-181,-15,-213,9,-216,12,-187);
            poly(r,0x8e9ba8,-39,-181,9,-216,12,-181);
        }
        r.dispose();circle(d,0,0,192,0x303141);
        fill(d,new Ellipse2D.Double(-186,-186,372,372),grad(-186,225,0xbac7d2,0x6f7a8a,0x45505d,0x9ca7b1));
        hoop(d,0,0,175,4,0xd1d7d2);hoop(d,0,0,151,7,0x46525e);
        hoop(d,0,0,145,3,0xa3aeb6);hoop(d,0,0,78,7,0x35404b);
        circle(d,0,0,62,0x433037);circle(d,0,0,53,0xb18244);circle(d,0,0,34,0x674529);stud(d,0,0,22);
        d.dispose();return o;
    });
    var o=wood(512,512,0x595560,true);var d=ctx(o);
    rim(d,0,0,512,512,18,0x403939);
    for(int x:new int[]{43,469})for(int y:new int[]{45,467})stud(d,x,y,15);
    for(int y:new int[]{200,294})rail(d,37,y,438,18,0x92704a);
    box(d,24,235,464,42,0x1e1c25);box(d,34,240,444,4,0x0f0d14);
    for(int x=75;x<464;x+=31)box(d,x,370,4,(x-75)%124==0?43:24,0xada39a);
    d.dispose();emit(32,B+"stonecutter_top",o);
    o=old("block/stonecutter_side");d=ctx(o);
    rail(d,0,224,512,38,steel);for(int x:new int[]{33,476})stud(d,x,243,12);
    d.dispose();emit(32,B+"stonecutter_side",o);
 }
 static void sights()throws Exception{
    for(String suffix:new String[]{"","_attack_indicator_background","_attack_indicator_progress","_attack_indicator_full"}){
        boolean aim=suffix.isEmpty(),full=suffix.endsWith("full");
        int w=aim?120:128,h=aim?120:full?128:32;
        var o=img(w,h);var g=ctx(o);g.translate(w/2,h/2);
        if(aim){
            for(int j=0;j<4;j++){
                g.rotate(PI*.5);
                poly(g,0xe5e5e5,-2,-18,2,-18,3,-12,0,-8,-3,-12);
            }
        }else if(full){
            line(g,-13,-31,0,-24,4,0xc8c8c8);line(g,0,-24,13,-31,4,0xc8c8c8);
        }else{
            int c=suffix.endsWith("progress")?0xebebeb:0x454545;
            // Keep the full linear span so the game can crop progress continuously.
            box(g,-64,-5,128,4,c);poly(g,c,-64,-11,-57,-3,-64,4);poly(g,c,64,-11,57,-3,64,4);
        }
        g.dispose();emit(31,G+"hud/crosshair"+suffix,o);
    }
 }
 public static void main(String[] args)throws Exception{
    init(args);chains();vines();redstone();brewing();metalwork();plants();saw();sights();finish("urgent");
 }
}
