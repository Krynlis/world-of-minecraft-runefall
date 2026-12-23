import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Heroes extends Forge {
 static BufferedImage[] sprites(String name)throws Exception{
 BufferedImage input=load(name);int w=input.getWidth(),h=input.getHeight();int sz=w*h;
 int[] labels=new int[sz],q=new int[sz],minx=new int[16],maxx=new int[16],miny=new int[16],maxy=new int[16];Arrays.fill(minx,w);Arrays.fill(miny,h);
 for(int j=0;j<sz;j++){if(labels[j]!=0||a(input.getRGB(j%w,j/w))<90)continue;int head=0,end=1;q[0]=j;labels[j]=-1;double xsum=0,ysum=0;
 while(head<end){int z=q[head++];int x=z%w,y=z/w;xsum+=x;ysum+=y;
 for(int u=max(0,x-1);u<=min(w-1,x+1);u++)for(int v=max(0,y-1);v<=min(h-1,y+1);v++){int p=v*w+u;if(labels[p]==0&&a(input.getRGB(u,v))>=90){q[end++]=p;labels[p]=-1;}}}
 if(end<130)continue;int idx=(int)(4*xsum/end/w)+4*(int)(4*ysum/end/h);
 for(int k=0;k<end;k++){int p=q[k],x=p%w,y=p/w;labels[p]=idx+1;minx[idx]=min(minx[idx],x);maxx[idx]=max(maxx[idx],x);miny[idx]=min(miny[idx],y);maxy[idx]=max(maxy[idx],y);}}
 BufferedImage[] output=new BufferedImage[16];for(int idx=0;idx<16;idx++){int wi=maxx[idx]-minx[idx]+1,he=maxy[idx]-miny[idx]+1;if(wi<=0||he<=0||wi>w*.31||he>h*.31){System.out.println("inspect "+name+" "+idx+" "+wi+" "+he);if(wi<=0||he<=0){output[idx]=img();continue;}}
 BufferedImage t=img(wi,he);for(int y=0;y<he;y++)for(int x=0;x<wi;x++){int u=x+minx[idx],v=y+miny[idx];if(labels[v*w+u]==idx+1)t.setRGB(x,y,alpha(input.getRGB(u,v),255));}output[idx]=t;}
 return output;}
 static BufferedImage fit(BufferedImage s,int size,int limit,boolean plant){
 BufferedImage o=img(size,size);Graphics2D d=ctx(o);double f=limit/(double)max(s.getWidth(),s.getHeight());int w=(int)round(f*s.getWidth()),h=(int)round(f*s.getHeight());d.drawImage(s,(size-w)/2,plant?size-h:(size-h)/2,w,h,null);d.dispose();return fn(o,(x,y,p)->a(p)<72?0:alpha(p,255));}
 static BufferedImage icon(BufferedImage s){return fit(s,128,119,false);}
 static BufferedImage colorize(BufferedImage s,int co,Pixel mask){return fn(s,(x,y,p)->{
 if(a(p)<40||mask.apply(x,y,p)==0)return p;double v=l(p);int base=ramp((v-118)/60,light(co,.16),co,mix(0xffffee,co,.14));return alpha(v<24?light(base,v/24):base,a(p));});}
 static BufferedImage metal(BufferedImage s,int co){return colorize(s,co,(x,y,p)->red(p)>g(p)+18||b(p)>g(p)+30?0:1);}
 static BufferedImage magicIcon(BufferedImage s,int co){return colorize(s,co,(x,y,p)->g(p)>red(p)+12&&b(p)>red(p)+12?1:0);}
 static BufferedImage warm(BufferedImage s,int co){return colorize(s,co,(x,y,p)->red(p)>g(p)+16?1:0);}
 static void doublePlant(String key,BufferedImage p,int h)throws Exception{
 BufferedImage t=img(256,512);Graphics2D d=ctx(t);d.drawImage(p,5,512-h,246,h,null);d.dispose();block(key+"_top",cut(t,0,0,256,256));block(key+"_bottom",cut(t,0,256,256,256));}
 static void plants()throws Exception{
 BufferedImage[] f=sprites("plants");String[] names="short_grass fern bush dead_bush poppy dandelion oxeye_daisy cornflower orange_tulip allium lily_of_the_valley azure_bluet oak_sapling spruce_sapling red_mushroom brown_mushroom".split(" ");
 for(int i=0;i<16;i++){BufferedImage p=i<=1?grade(f[i],188,50,.09):f[i];if(i==2)p=grade(p,168,44,.68);
 block(names[i],fit(p,256,i>=14?126:i==0?218:i==11?157:i<4?239:207,true));}
 doublePlant("tall_grass",grade(f[2],187,50,.09),389);doublePlant("large_fern",grade(f[1],175,52,.12),399);
 block("short_dry_grass",dye(fit(f[0],256,198,true),0xd6ac53,.89));block("tall_dry_grass",dye(fit(f[2],256,239,true),0xd89a4c,.87));block("red_shrub",dye(get("bush"),0xae4226,.92));
 block("red_tulip",warm(get("orange_tulip"),0xe22135));block("white_tulip",warm(get("orange_tulip"),0xf1edfa));block("pink_tulip",warm(get("orange_tulip"),0xfe88bd));
 block("blue_orchid",colorize(get("cornflower"),0x20ceea,(x,y,p)->b(p)>g(p)+7?1:0));
 block("wither_rose",warm(get("poppy"),0x2f1e36));block("golden_dandelion",dye(get("dandelion"),0xefad27,1.26));block("vine",grade(fit(flip(f[1],false,true),256,254,false),156,45,.12));
 for(int i:new int[]{2,3,4,5,7,8,9}){int co=new int[]{0,0,0x446025,0x96b949,0x81bf28,0x9ea531,0,0xf396ba,0xb7b4af,0xe89c31}[i];block(wood[i]+"_sapling",colorize(get("oak_sapling"),co,(x,y,p)->g(p)>b(p)*1.6&&g(p)>red(p)*.93?1:0));}
 for(int i=0;i<8;i++){double t=i/7.;BufferedImage o=img();Graphics2D d=ctx(o);
 for(int j=0;j<16;j++){int x=4+j*16,h=(int)(36+t*184)+rnd(22),co=mix(0x5ca927,0xe2ac38,pow(t,1.8));line(d,x,256,x,256-h,6,light(co,.7));
 for(int k=0;k<3;k++){int y=241-k*h/5,dx=(k%2==0?1:-1)*(12+rnd(26));poly(d,co,x,y,x+dx/3,y-17,x+dx,y-32,x+dx/3,y-8);}
 if(i>3){for(int k=0;k<7;k++){int y=256-h+k*6;poly(d,light(co,.54),x-7,y,x,y-10,x+7,y,x,y+7);poly(d,light(co,1.16),x-5,y,x,y-8,x+4,y,x,y+3);}}}
 d.dispose();block("wheat_stage"+i,o);}
 }
 static void gear()throws Exception{
 BufferedImage[] f=sprites("gear"),ar=sprites("armor");for(int i=0;i<16;i++){f[i]=icon(f[i]);ar[i]=icon(ar[i]);}
 String[] material={"wooden","stone","iron","golden","diamond","netherite","copper"};int[] mco={0xb16c2b,0x4d4a56,0xc0c0d0,0xf5ab1a,0x2bcedf,0x592965,0xd36539};
 String[] tools={"pickaxe","axe","shovel","hoe"},parts={"helmet","chestplate","leggings","boots"};
 for(int i=0;i<7;i++){String key=material[i]+"_";int co=mco[i];
 item(key+"sword",i==6?metal(f[2],co):f[i]);
 for(int j=0;j<4;j++){BufferedImage t=i==4?f[12+j]:i==5?magicIcon(f[12+j],co):i==2?f[8+j]:metal(f[8+j],co);if(i==1)t=fn(t,(x,y,p)->(red(p)>g(p)+15)?p:light(p,.77+.11*sin(x*.5+y*.67)+.08*cos(y*1.1-x)));item(key+tools[j],t);
 if(i>=2){int jj=j;BufferedImage armor=i==2?ar[j]:i==4?ar[j+4]:i==5?ar[j+8]:metal(ar[j],co);item(key+parts[j],armor);
 if(i==2)item("chainmail_"+parts[j],ar[12+j]);}}
 BufferedImage sp=img();Graphics2D d=ctx(sp);d.rotate(-pi/4,128,128);line(d,-32,128,205,128,20,0x2b1620);line(d,-31,128,205,128,13,0x985424);line(d,-30,124,201,124,3,0xf3b068);
 for(int x:new int[]{-21,0,22,148,167,186}){box(d,x,117,10,22,grad(117,22,0xffdb79,0xa36b38,0x402438));}facet(d,177,96,115,64,co);d.dispose();item(key+"spear",resize(sp,128,128));}
 item("arrow",f[7]);item("spectral_arrow",dye(f[7],0xfbc74a,1.3));item("bow",f[6]);
 for(int i=0;i<3;i++){BufferedImage bow=copy(f[6]);Graphics2D d=ctx(bow);int s=76+i*12;line(d,13,115,s,s,1.3,0xd4c293);line(d,115,13,s,s,1.3,0xd4c293);d.drawImage(flip(f[7],true,false),s-87,s-87,92,92,null);d.dispose();item("bow_pulling_"+i,bow);}
 }
 static void treasure()throws Exception{
 BufferedImage[] t=sprites("loot"),p=sprites("pantry");String[] items="diamond emerald iron_ingot coal apple bread cooked_beef carrot book wheat torch feather ender_pearl redstone water_bucket leather".split(" ");
 String[] more="beef cooked_chicken chicken porkchop potato melon_slice sweet_berries egg stick lantern lead shears compass amethyst_shard lapis_lazuli quartz".split(" ");
 for(int j=0;j<16;j++){t[j]=icon(t[j]);p[j]=icon(p[j]);if(j!=10)item(items[j],t[j]);if(j!=12)item(more[j],p[j]);}
 for(int i:new int[]{2,3,9})item(oreTypes[i]+"_ingot",pal(t[2],light(ores[i],.19),ores[i],mix(ores[i],0xffffe0,.87),1.02));
 for(int i:new int[]{1,2,3}){item("raw_"+oreTypes[i],dye(t[3],ores[i],1.22));item(oreTypes[i]+"_nugget",fit(dye(t[0],ores[i],1.24),128,81,false));}
 item("charcoal",dye(t[3],0x513a32,1));item("flint",dye(p[13],0x343243,1.14));
 item("golden_apple",warm(t[4],0xffb712));item("golden_carrot",warm(t[7],0xffc42c));item("enchanted_book",warm(t[8],0x7539bf));
 item("glowstone_dust",dye(t[13],0xfab12c,1.2));item("gunpowder",dye(t[13],0x5e5960,.95));item("sugar",dye(t[13],0xe9f3f5,.56));item("blaze_powder",dye(t[13],0xf06a1f,1.1));item("bone_meal",dye(t[13],0xe3d3b6,.65));
 item("slime_ball",magicIcon(t[12],0x87dd42));item("magma_cream",magicIcon(t[12],0xee6628));
 BufferedImage eye=copy(t[12]);Graphics2D d=ctx(eye);halo(d,64,64,56,0xccf735,236);facet(d,34,16,60,96,0x9de537);facet(d,54,30,20,68,0x161a28);d.dispose();item("ender_eye",eye);
 item("lava_bucket",colorize(t[14],0xff7613,(x,y,c)->b(c)>red(c)+49?1:0));item("milk_bucket",colorize(t[14],0xfffbec,(x,y,c)->b(c)>red(c)+49?1:0));
 item("bucket",colorize(t[14],0x282736,(x,y,c)->b(c)>red(c)+49?1:0));
 item("baked_potato",dye(p[4],0xae5329,.94));item("poisonous_potato",dye(p[4],0x94a038,1.05));item("cooked_porkchop",warm(p[3],0x9b4424));item("glow_berries",warm(p[6],0xff9623));
 item("blue_egg",dye(p[7],0x8db7ce,.52));item("brown_egg",dye(p[7],0xab6438,.83));
 item("soul_lantern",warm(p[9],0x29bde9));item("copper_lantern",warm(p[9],0x36e88c));
 item("blaze_rod",dye(p[8],0xff9f14,1.15));item("breeze_rod",dye(p[8],0x92d9e9,1.17));
 for(int j=0;j<4;j++){BufferedImage cl=img();d=ctx(cl);int h=j*43+90;for(int u=-1;u<=1;u++){d.setTransform(new AffineTransform());d.translate(128+u*h/5,252);d.rotate(u*.52);d.rotate(-.64,0,-h/2);d.drawImage(p[13],-h/2,-h,h,h,null);}d.dispose();block(new String[]{"small_amethyst_bud","medium_amethyst_bud","large_amethyst_bud","amethyst_cluster"}[j],cl);}
 for(String type:new String[]{"torch","soul_torch","redstone_torch","redstone_torch_off","copper_torch"}){int co=type.startsWith("red")?0xf82736:type.startsWith("soul")?0x19dfed:type.startsWith("copper")?0x1dec9c:0xff9c12;
 BufferedImage torch=img();d=ctx(torch);d.drawImage(get("spruce_log"),112,96,32,160,null);box(d,112,96,32,38,grad(96,38,0xfffddc,co,light(co,.57)));box(d,112,134,32,16,grad(134,16,0xfcde87,0x673621,0x221622));d.dispose();block(type,torch);
 if(!type.endsWith("off")){item(type,co==0xff9c12?t[10]:warm(t[10],co));json("assets/minecraft/models/item/"+type+".json","{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"minecraft:item/"+type+"\"}}");}}
 }
 public static void main(String[] args)throws Exception{init();cache.put("block/spruce_log",load(tx+"block/spruce_log"));plants();gear();treasure();}
}
