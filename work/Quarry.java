import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.util.*;
import java.nio.file.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

/** World of Minecraft: Battle of Steve. Periodic rock materials, matched strata and masonry. */
class Quarry extends Ballast {
 static final int S=512;
 static final double TAU=2*PI;
 static final Path out=Path.of("rev10/stone");
 static final Map<String,BufferedImage> art=new LinkedHashMap<>();
 static final Map<String,BufferedImage> paper=new HashMap<>();
 static final Map<String,Integer> variants=new LinkedHashMap<>();
 static ZipFile base;
 static final String prefix="assets/minecraft/textures/block/";
 interface Field {int sample(int x,int y);}
 static BufferedImage raster(int w,int h,Field f){
   int[] buf=new int[w*h];
   for(int y=0;y<h;y++)for(int x=0;x<w;x++)buf[y*w+x]=f.sample(x,y);
   var a=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
   a.setRGB(0,0,w,h,buf,0,w);return a;
 }
 static BufferedImage tile(Field f){return raster(S,S,f);}
 static int get(BufferedImage a,int x,int y){return a.getRGB(x&511,y&511);}
 static int linear(BufferedImage a,double x,double y){
   int u=(int)floor(x),v=(int)floor(y);
   return mix(mix(get(a,u,v),get(a,u+1,v),x-u),mix(get(a,u,v+1),get(a,u+1,v+1),x-u),y-v);
 }
 static BufferedImage blend(BufferedImage a,BufferedImage b,double t){
   return tile((x,y)->mix(get(a,x,y),get(b,x,y),t));
 }
 static BufferedImage raw(String id)throws Exception{
   try(var in=base.getInputStream(base.getEntry(prefix+id+".png"))){return ImageIO.read(in);}
 }
 static Graphics2D brush(BufferedImage a){
   Graphics2D g=a.createGraphics();
   g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
   g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
   g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
   return g;
 }
 // Select a low-error closed path through the overlap. Both material axes wrap.
 static BufferedImage wrap(BufferedImage a,boolean vertical,int radius){
   int h=vertical?a.getWidth():a.getHeight(),w=(vertical?a.getHeight():a.getWidth())-S;
   int[] score=new int[w];int[][] parent=new int[h][w];
   for(int y=0;y<h;y++){
     int[] row=new int[w];
     for(int x=0;x<w;x++){
       int p=px(a,x,y,vertical),q=px(a,x+S,y,vertical);
       int d=abs(lum(p)-lum(q))*4+abs(red(p)-red(q))+abs(blue(p)-blue(q));
       int j=x;
       for(int u=max(0,x-1);u<=min(w-1,x+1);u++)if(score[u]<score[j])j=u;
       int band=min(w/2-radius-1,min(y,h-1-y));
       row[x]=score[j]+d+max(0,abs(x-w/2)-band)*9000;
       parent[y][x]=j;
     }
     score=row;
   }
   int[] path=new int[h];int j=w/2;
   for(int y=h-1;y>=0;y--){path[y]=j;j=parent[y][j];}
   return raster(vertical?h:S,vertical?S:h,(x,y)->{
    int u=vertical?y:x,v=vertical?x:y;
    if(u>=w)return px(a,u,v,vertical);
    double t=smooth(.5+(u-path[v])/(2.*radius));
    return mix(px(a,u+S,v,vertical),px(a,u,v,vertical),t);
   });
 }
 static void load()throws Exception{
   for(char id='A';id<='G';id++){
    var atlas=ImageIO.read(Path.of("quarry"+id+".png").toFile());
    for(int q=0;q<4;q++){
     int width=atlas.getWidth()/2,height=atlas.getHeight()/2;
     int u=q%2*width,v=q/2*height;
     int n=id=='G'?S:608;
     var sub=new BufferedImage(n,n,BufferedImage.TYPE_INT_RGB);var g=brush(sub);
     g.drawImage(atlas,0,0,n,n,u+6,v+6,u+width-6,v+height-6,null);g.dispose();
     int r=id=='C'?24:id=='A'&&q==0?13:4;
     if(id!='G')sub=wrap(wrap(sub,false,r),true,r);
     paper.put(""+id+q,sub);
    }
   }
 }
 // Project a hand-painted material onto the palette and contrast of its family.
 static BufferedImage grade(BufferedImage a,int tone,double deviation,double hue){
   double r=0,g=0,b=0,s=0,ss=0,n=S*S;
   for(int y=0;y<S;y++)for(int x=0;x<S;x++){
    int p=get(a,x,y);r+=red(p);g+=green(p);b+=blue(p);s+=lum(p);ss+=lum(p)*lum(p);
   }
   double ar=r/n,ag=g/n,ab=b/n,avg=s/n,k=deviation/sqrt(max(.1,ss/n-avg*avg));
   return tile((x,y)->{
    int p=get(a,x,y);double z=lum(p)-avg,L=z*k;
    return rgb(red(tone)+L+(red(p)-ar-z)*hue,green(tone)+L+(green(p)-ag-z)*hue,blue(tone)+L+(blue(p)-ab-z)*hue);
   });
 }
 static BufferedImage tone(String pattern,int color,double contrast,double pigment){
   return grade(paper.get(pattern),color,contrast,pigment);
 }
 static BufferedImage save(String k,BufferedImage a){
   if(art.put(k,a)!=null)throw new IllegalStateException(k);
   return a;
 }
 static BufferedImage of(String k){return Objects.requireNonNull(art.get(k),k);}
 static String variant(String key,int v){return v==0?key:"runefall/"+key+"_"+v;}
 static BufferedImage vary(BufferedImage a,int i,boolean quiet){
   double p=i*2.39;
   int u=(i*173+25)%512,v=(i*213+71)%512;
   return tile((x,y)->{
     int anchor=get(a,x,y);
     double w=smooth((min(min(x,y),511-max(x,y))-12)/73.);
     if(w<=0)return anchor;
     double dx=sin(TAU*y/S+p)*11+sin(2*TAU*(x+y)/S-p)*5;
     double dy=cos(TAU*x/S-p*.618)*18+cos(3*TAU*y/S+p)*6;
     int body=linear(a,x+u+dx,y+v+dy);
     if(quiet)return mix(anchor,body,w);
     double cut=w+.032*(lum(body)-lum(anchor))*(w*(1-w));
     return mix(anchor,body,smooth((cut-.31)/.36));
   });
 }
 static void deposit(String key,BufferedImage a,int count,boolean quiet){
   save(key,a);if(count>1)variants.put(key,count);
   for(int i=1;i<count;i++)save(variant(key,i),vary(a,i,quiet));
 }
 static BufferedImage spin(BufferedImage a,int u,int v){return tile((x,y)->get(a,x+u,y+v));}
 static BufferedImage veil(BufferedImage stone,int dist,double fade){
  var blur=stone;
  for(int step=1;step<=dist;step*=2){
    final var prev=blur;final int d=step;
    blur=tile((x,y)->mix(mix(get(prev,x-d,y),get(prev,x+d,y),.5),mix(get(prev,x,y-d),get(prev,x,y+d),.5),.5));
  }
  return blend(stone,blur,fade);
 }
 static BufferedImage time(BufferedImage... frames){return raster(S,S*frames.length,(x,y)->get(frames[y/S],x,y));}
 static void rock(){
   var ash=blend(tone("C0",0x84878d,4.35,.27),tone("A0",0x84878d,6,.22),.16);
   deposit("stone",veil(ash,4,.34),4,true);
   var slate=blend(tone("C1",0x424652,5.3,.32),tone("A2",0x424652,7.8,.4),.23);
   deposit("deepslate",veil(slate,4,.35),4,true);
   deposit("deepslate_top",veil(blend(tone("C3",0x494b58,5.5,.4),tone("C1",0x494b58,6,.35),.15),4,.33),4,true);
   deposit("andesite",tone("B2",0x909597,9,.63),3,false);
   deposit("granite",tone("B0",0xa76f5c,15,.57),3,false);
   deposit("diorite",tone("B1",0xbcbab6,14,.63),3,false);
   deposit("tuff",tone("B3",0x6a726a,13,.75),3,false);
   deposit("calcite",tone("C2",0xdfdfdb,8,.95),3,true);
   deposit("cobblestone",tone("A1",0x707781,19,.78),1,false);
   save("cobbled_deepslate",tone("A3",0x434553,16,.68));
   save("dripstone_block",grade(blend(paper.get("E3"),paper.get("B3"),.46),0x907460,14,.38));
   save("smooth_stone",tone("C2",0xaaaeb2,4.6,.38));
   deposit("bedrock",grade(blend(paper.get("D1"),paper.get("B0"),.41),0x47464e,23,.32),3,false);
   deposit("netherrack",tone("D0",0x703738,16,.71),3,false);
   save("blackstone",tone("D1",0x3e3742,14,.46));
   save("blackstone_top",grade(blend(paper.get("D1"),paper.get("A3"),.58),0x403a45,13,.46));
   save("basalt_side",tone("E3",0x595964,15,.4));
   save("basalt_top",tone("A3",0x555660,13,.38));
   save("smooth_basalt",grade(blend(paper.get("C3"),paper.get("E3"),.12),0x535360,6.8,.52));
   save("obsidian",tone("D2",0x211c33,13,.68));
   save("crying_obsidian",tile((x,y)->{
     int p=get(of("obsidian"),x,y),q=get(paper.get("D3"),x+69,y+184);
     double glow=smooth((red(q)-80)/180.);
     return mix(offset(p,7),mix(0x5d1b9c,0xec99ff,glow),glow*.94);
   }));
   var heat=paper.get("D3");var lava=new BufferedImage[4];
   for(int i=0;i<4;i++){
    final int phase=i;
    lava[i]=tile((x,y)->{
     int p=get(heat,x,y);
     double q=sin(TAU*(phase*.25+x/512.+y/512.)),w=smooth((red(p)-90)/130.);
     return rgb(red(p)*.95+10+w*14*q,green(p)+w*28*q,blue(p)*.69+w*11*q);
    });
   }
   save("magma",time(lava));
   deposit("end_stone",tone("E1",0xcecda8,11,.83),3,false);
   deposit("sulfur",tone("E2",0xc6b262,18,.85),2,false);
   save("potent_sulfur",tone("E2",0xe5a839,23,1.05));
   deposit("cinnabar",tone("F3",0x9d4537,17,.83),2,false);
   save("amethyst_block",tone("F1",0x8865ac,20,.89));
   save("glowstone",grade(blend(paper.get("F1"),paper.get("E2"),.42),0xde9d40,32,.68));
   save("prismarine",time(tone("F0",0x5f9b9e,16,.85),tone("F0",0x649e8e,16,.84),tone("F0",0x64959a,16,.87),tone("F0",0x658ba5,16,.8)));
   for(boolean red:new boolean[]{false,true}){
    String name=red?"red_sandstone":"sandstone";
    int c=red?0xb96c42:0xd9bf8d;
    save(name,tone("E0",c,12,.54));
    save(name+"_top",grade(blend(paper.get("E1"),paper.get("C2"),.58),offset(c,7),7,.37));
    save(name+"_bottom",grade(blend(paper.get("B3"),paper.get("E0"),.46),offset(c,-6),13,.4));
   }
 }
 static double edge(int n){return min(n&511,511-(n&511));}
 static BufferedImage dressed(BufferedImage a,int units,int rows,boolean bond,double rough,double weight){
   int W=S/units,H=S/rows;
   var dust=paper.get("B3");
   return tile((x,y)->{
    int row=y/H,u=(x+(bond&&row%2==1?W/2:0))&511;
    int col=u/W;
    double X=u%W+.5,Y=y%H+.5;
    double xx=min(X,W-X),yy=min(Y,H-Y);
    double corner=max(0,1.35*min(8,W*.044)-max(xx,yy));
    int grain=lum(get(dust,x+81,y-57))-135;
    double wear=(grain*.035+.64*cos((x+y)*.064)+.39*sin(y*.188-x*.145))*rough;
    double d=(min(xx,yy)-.56*corner)-max(-.9,wear);
    double light=xx<yy?(X<W/2.?.69:-.71):(Y<H/2.?1:-.94);
    double bevel=min(11.5,H*.063)+2.5;
    double slope=smooth((bevel-d+.82*wear)/bevel);
    double gap=smooth((3.45-d+wear*.15)/2.75);
    int pix=get(a,x+col*137+row*47,y+row*113+col*83);
    double L=(sin(col*13+row*8)*3+sin((X/W+.2*Y/H)*3)*1.6)*rough;
    L+=light*(slope*20+11*exp(-pow((d-4)/1.8,2)))-slope*4.5;
    L+=rough*grain*.037;
    return offset(pix,weight*(L*(1-gap)-gap*(32+lum(pix)*.091)));
   });
 }
 static BufferedImage block(String key,int c,double sd,int units,int rows){
   return dressed(grade(of(key),c,sd,.64),units,rows,units>1,1,1);
 }
 static BufferedImage polished(String a,int c){
   return dressed(grade(blend(of(a),paper.get("C0"),.29),c,6.8,.52),1,1,false,.22,.59);
 }
 static BufferedImage moss(BufferedImage a){
   var pat=paper.get("F2");var mass=paper.get("B2");
   return tile((x,y)->{
    int p=get(a,x,y),m=get(pat,x,y);
    double k=.5*(lum(get(mass,x,y))-128)+.45*(lum(get(paper.get("A0"),x-34,y-158))-118);
    double light=lum(p)-lum(get(a,x+4,y+3));
    double r=smooth((k+4-.31*(lum(p)-102)+.1*(lum(m)-80)-.27*light)/11);
    int coat=offset(mix(m,0x53704c,.41),.35*(lum(p)-106));
    return mix(p,coat,r*.96);
   });
 }
 static BufferedImage cracks(BufferedImage a,long seed,int count,int tint){
   Random rand=new Random(seed);
   var mark=new BufferedImage(S,S,BufferedImage.TYPE_BYTE_GRAY);
   var g=brush(mark);g.setColor(Color.WHITE);
   for(int i=0;i<count;i++){
    double x=rand.nextInt(370)+72,y=rand.nextInt(370)+72,angle=rand.nextDouble()*TAU;
    for(int branch=0;branch<3;branch++){
     double px=x,py=y,t=angle+branch*2.11;
     int steps=branch==2?4:8+rand.nextInt(5);
     for(int j=0;j<steps;j++){
      double len=rand.nextInt(17)+10;
      t+=rand.nextDouble()*1.7-.85;
      double X=px+cos(t)*len,Y=py+sin(t)*len;
      if(min(min(X,Y),min(512-X,512-Y))<5)break;
      g.setStroke(new BasicStroke((float)(.9+(steps-j)*.39),BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
      g.draw(new Line2D.Double(px,py,X,Y));px=X;py=Y;
     }
    }
   }
   g.dispose();
   return tile((x,y)->{
     int p=get(a,x,y);
     double v=mark.getRaster().getSample(x,y,0)/255.;
     double below=mark.getRaster().getSample(max(0,x-1),max(0,y-2),0)/255.;
     return tint==0?offset(p,19*below-49*v):mix(p,tint,v*.94);
   });
 }
 static void masonry(){
   String[] polish={"granite","andesite","diorite","tuff","deepslate","blackstone","cinnabar","sulfur"};
   int[] tones={0xac755f,0x969a9f,0xcac7c1,0x707970,0x484b58,0x433d4b,0xa04d3e,0xc7ad5f};
   for(int i=0;i<polish.length;i++)save("polished_"+polish[i],polished(polish[i],tones[i]));
   save("smooth_stone_slab_side",dressed(of("smooth_stone"),1,2,false,.14,.56));
   save("stone_bricks",block("stone",0x787d89,8,2,4));
   save("mossy_stone_bricks",moss(of("stone_bricks")));
   save("mossy_cobblestone",moss(of("cobblestone")));
   save("deepslate_bricks",block("deepslate",0x474956,6,2,4));
   save("deepslate_tiles",block("deepslate_top",0x3c3e4a,5,4,8));
   save("tuff_bricks",block("tuff",0x71776d,9,2,4));
   save("cinnabar_bricks",block("cinnabar",0x954839,9,2,4));
   save("sulfur_bricks",block("sulfur",0xc0ad61,9,2,4));
   save("polished_blackstone_bricks",block("blackstone",0x433c4d,8,2,4));
   save("end_stone_bricks",block("end_stone",0xc9c8a9,6.8,2,4));
   save("nether_bricks",block("netherrack",0x482c39,7,4,8));
   save("red_nether_bricks",block("netherrack",0x742f32,8,4,8));
   save("bricks",block("granite",0xa55d49,10,4,8));
   save("mud_bricks",block("tuff",0x8c6951,8,2,4));
   save("resin_bricks",block("sulfur",0xcd6426,10,4,8));
   save("prismarine_bricks",block("prismarine",0x639591,10,2,4));
   save("dark_prismarine",dressed(grade(paper.get("F0"),0x325359,7.8,.39),4,4,false,.35,.68));
   save("purpur_block",dressed(tone("C3",0xa670a7,8,.74),2,2,false,.26,.72));
   save("quartz_block_side",tone("C2",0xe6ded4,5.5,.57));
   save("quartz_block_bottom",tone("C0",0xddd5ce,5.9,.45));
   save("quartz_block_top",spin(grade(of("quartz_block_side"),0xeae3da,5,.88),140,210));
   save("quartz_bricks",block("quartz_block_side",0xe8e0db,5,2,4));
   for(String t:new String[]{"sandstone","red_sandstone"})save("cut_"+t,dressed(of(t+"_top"),1,1,false,.16,.79));
   for(String t:new String[]{"stone_bricks","deepslate_bricks","deepslate_tiles","nether_bricks","polished_blackstone_bricks"}){
    save("cracked_"+t,cracks(of(t),t.hashCode(),6,0));
   }
   save("budding_amethyst",cracks(of("amethyst_block"),1102,5,0x4c285f));
   save("stonecutter_bottom",spin(of("stone_bricks"),256,256));
   save("stonecutter_side",dressed(grade(of("deepslate"),0x494958,6,.64),2,2,true,.62,.97));
   for(String key:new String[]{"purpur","quartz","polished_basalt"}){
    int c=key.equals("quartz")?0xe5ddd7:key.equals("purpur")?0xa476a5:0x5c5b68;
    String k=key.equals("polished_basalt")?key:key+"_pillar";
    var a=tone(key.equals("quartz")?"C2":key.equals("purpur")?"C3":"E3",c,6,.24);
    save(k+"_side",tile((x,y)->{
     double d=min(x%128,127-x%128);
     return offset(get(a,x,y),-14*exp(-d/7)+(x%128<64?1:-1)*10*exp(-pow((d-9)/4,2))+2*cos(TAU*x/128));
    }));
    save(k+"_top",tile((x,y)->{
     double d=min(edge(x),edge(y));
     double val=0;
     for(int l:new int[]{8,42,58,98})val+=12*exp(-pow((d-l-5)/4,2))-17*exp(-pow((d-l)/5,2));
     return offset(get(a,x,y),val);
    }));
   }
 }
 static void stroke(Graphics2D g,int width,int... pts){
  g.setStroke(new BasicStroke(width,BasicStroke.CAP_BUTT,BasicStroke.JOIN_BEVEL));
  var poly=new Path2D.Double();poly.moveTo(pts[0],pts[1]);
  for(int j=2;j<pts.length;j+=2)poly.lineTo(pts[j],pts[j+1]);
  g.draw(poly);
 }
 static void diamond(Graphics2D g,int x,int y,int r){g.fillPolygon(new int[]{x-r,x,x+r,x},new int[]{y,y-r,y,y+r},4);}
 static BufferedImage carve(BufferedImage stone,int id){
   var line=new BufferedImage(S,S,BufferedImage.TYPE_BYTE_GRAY);var g=brush(line);
   g.setColor(Color.WHITE);
   g.setStroke(new BasicStroke(9));g.drawRoundRect(34,34,444,444,14,14);
   g.translate(256,256);
   for(int j=0;j<4;j++){
    stroke(g,8,-198,-107,-198,-146,-146,-198,-107,-198);
    diamond(g,-181,-181,10);
    switch(id){
     case 0 -> { // nested stepped arch
      stroke(g,14,-120,-65,-120,-118,23,-118,23,-69,-42,-69);
      stroke(g,8,-122,-145,-68,-145,-54,-165,54,-165,68,-145,122,-145);
     }
     case 1 -> {stroke(g,13,-63,-108,0,-177,63,-108,0,-44,-63,-108);diamond(g,0,-109,24);}
     case 2 -> {stroke(g,14,-86,-54,-24,-116,-24,-167,0,-192,25,-167,25,-116,84,-58);stroke(g,10,-55,-145,-97,-145,-145,-97,-145,-55);}
     case 3 -> {stroke(g,12,-139,-86,-139,-139,139,-139,139,-69);stroke(g,15,-97,-63,-97,-96,33,-96,33,-52,-28,-52);}
     case 4 -> {stroke(g,11,-141,-90,-71,-160,66,-160,149,-87);stroke(g,15,-113,-27,-34,-104,19,-104,19,-57);diamond(g,94,-112,14);}
     case 5 -> {stroke(g,10,-89,-89,0,-184,89,-89,-89,-89);stroke(g,12,-41,-42,0,-90,41,-42);diamond(g,0,-121,17);}
     case 6 -> {stroke(g,16,-144,-44,-144,-140,-78,-140,-78,-76,-13,-76,-13,-151);diamond(g,35,-109,19);}
     case 7 -> {stroke(g,12,-124,-65,-57,-148,57,-148,113,-79);stroke(g,13,-41,-148,-41,-96,0,-48,42,-96,42,-148);}
     case 8 -> {stroke(g,18,-132,-58,-58,-132,54,-132,98,-84,53,-42);diamond(g,0,-83,18);}
     case 9 -> {stroke(g,12,-144,-107,-144,-144,-107,-144);stroke(g,14,-94,-83,0,-176,94,-83,29,-83,0,-53,-28,-83,-94,-83);}
     case 10 -> {stroke(g,13,-72,-100,0,-171,72,-100,0,-35,-72,-100);stroke(g,8,0,-89,0,-143);}
     case 11 -> {stroke(g,10,-146,-100,-82,-162,73,-162,137,-105);stroke(g,12,-92,-78,0,-135,92,-78,0,-24,-92,-78);}
     default -> {stroke(g,11,0,-185,37,-61,112,-115,61,-37,185,0);diamond(g,0,-80,15);}
    }
    g.rotate(PI/2);
   }
   if(id!=0&&id!=3&&id!=6)diamond(g,0,0,24);
   g.dispose();
   var mask=veil(line,2,.97);
   return tile((x,y)->{
    int p=get(stone,x,y);
    double q=lum(get(mask,x,y))/255.;
    double cut=(lum(get(mask,x-2,y-3))-lum(get(mask,x+2,y+3)))/255.;
    int dust=lum(get(paper.get("B2"),x*2,y*2))-128;
    return offset(p,cut*28-q*(12+lum(p)*.052+dust*.07));
   });
 }
 static void engraving(){
   String[] jobs={"stone_bricks stone","deepslate deepslate_top","nether_bricks netherrack","quartz_block quartz_block_side","polished_blackstone polished_blackstone","sandstone sandstone_top","red_sandstone red_sandstone_top","sulfur polished_sulfur","cinnabar polished_cinnabar","tuff tuff","tuff_bricks polished_tuff","resin_bricks resin_bricks"};
   for(int i=0;i<jobs.length;i++){
    String[] pair=jobs[i].split(" ");String key="chiseled_"+pair[0];
    BufferedImage ground=of(pair[1]);
    if(i==0)ground=grade(ground,0x787d89,8,.6);
    if(i==2)ground=grade(ground,0x482c39,7,.38);
    if(i==11)ground=tone("E2",0xc76b27,10,.48);
    var slab=dressed(ground,1,1,false,.36,.83);
    save(key,carve(slab,i));
    if(i==3||i==9||i==10)save(key+"_top",carve(slab,(i+2)%11));
   }
   save("lodestone_top",carve(dressed(tone("A0",0x737680,9,.69),1,1,false,.42,1),12));
   save("lodestone_side",dressed(tone("A2",0x70707c,7,.5),1,4,false,.55,.81));
   save("grindstone_side",dressed(tone("B2",0x818082,8,.56),1,1,false,.27,.68));
   save("grindstone_round",tone("A0",0x919195,8,.52));
   for(String face:new String[]{"top","bottom","side"}){
    var a=face.equals("side")?of("deepslate"):of("deepslate_top");
    var frame=face.equals("side")?of("polished_deepslate"):of("cobbled_deepslate");
    save("reinforced_deepslate_"+face,tile((x,y)->{
      double X=edge(x),Y=edge(y),d=min(X,Y),r=max(X,Y);
      int c=get(a,x,y);
      if(d<48)c=offset(get(frame,x,y),d<6||d>42?-15:d<13?7:1);
      if(d<90&&X+Y<122&&X+Y>38){
       double f=X+Y;
       int base=get(of("calcite"),x,y);
       c=offset(mix(c,base,.66),min(f-38,122-f)<9?-30:3);
      }
      if(max(X,Y)<48)c=offset(get(frame,x+95,y+124),r<34?32:-11);
      return c;
    }));
   }
 }
 static final String[] ores={"coal","iron","copper","gold","redstone","lapis","diamond","emerald","quartz"};
 static final int[] pigments={0x252631,0xe3aa80,0xd66e39,0xffbb27,0xf12035,0x2353d7,0x21e6e9,0x20de76,0xfee8dd};
 static final int[] shape={2,1,1,2,0,2,0,3,3};
 static double cyan(int p){return (green(p)+blue(p))*.5-red(p);}
 static class Embedding{
   BufferedImage image;
   int[] dist=new int[S*S];
   Embedding(int index){
    image=paper.get("G"+index);
    for(int y=0;y<S;y++)for(int x=0;x<S;x++){
     int p=get(image,x,y);
     dist[y*S+x]=cyan(p)>19?0:100;
    }
    for(int y=1;y<S;y++)for(int x=1;x<S;x++){
     int i=y*S+x;
     dist[i]=min(dist[i],1+min(dist[i-1],dist[i-S]));
    }
    for(int y=S-2;y>=0;y--)for(int x=S-2;x>=0;x--){
     int i=y*S+x;
     dist[i]=min(dist[i],1+min(dist[i+1],dist[i+S]));
    }
   }
   int set(int p,int x,int y,int type){
    if(x<5||x>506||y<5||y>506)return p;
    int d=dist[y*S+x];if(d>27)return p;
    int q=get(image,x,y);
    double L=lum(q),chroma=cyan(q);
    double signal=smooth((chroma-6)/19.);
    if(d<=3&&L>170)signal=max(signal,smooth((L-170)/38.));
    double s=smooth(1-d/26.);
    double shade=min(2,(L-128)*.58)*s-11*s-11*exp(-d*.36);
    int body=offset(p,shade);
    int color=pigments[type];
    if(type==2&&sin(.097*y+.039*x)+cos(y*.101-x*.137)>.68)color=0x40b599;
    double v=sat((L-53)/179.);
    int shadow=mix(color,0x191426,.79),shine=mix(color,0xfffbe7,type==0?.33:.92);
    int gem=v<.55?mix(shadow,color,v/.55):mix(color,shine,(v-.55)/.45);
    if(type==0)gem=offset(gem,6*cos(x*.33-y*.5));
    return mix(body,gem,signal);
   }
 }
 static Embedding[] veins=new Embedding[4];
 static BufferedImage ore(BufferedImage a,int type,int variation){
   Embedding e=veins[shape[type]];
   double phase=variation*3.1+type*2.35;
   return tile((x,y)->{
    int p=get(a,x,y);
    if(edge(x)<15||edge(y)<15)return p;
    double X=variation%2==1?511-x:x,Y=variation==2?511-y:y;
    int u=(int)round(256+(X-256)*.972+14*sin(Y/68.+phase)-8*cos(X/48.-phase));
    int v=(int)round(256+(Y-256)*.966+12*cos(X/76.-phase)+8*sin(Y/65.+phase));
    int mineral=e.set(p,u,v,type);
    return mix(p,mineral,smooth((min(edge(x),edge(y))-15)/12.));
   });
 }
 static void mineral(){
   for(int i=0;i<4;i++)veins[i]=new Embedding(i);
   for(int i=0;i<8;i++){
     String k=ores[i]+"_ore";
     for(int j=0;j<3;j++)save(variant(k,j),ore(of(variant("stone",j)),i,j));
     save("deepslate_"+k,ore(of("deepslate"),i,1));
     save("runefall/deepslate_"+k+"_top",ore(of("deepslate_top"),i,2));
   }
   save("nether_gold_ore",ore(of("netherrack"),3,2));
   save("nether_quartz_ore",ore(of("netherrack"),8,1));
   save("gilded_blackstone",ore(of("blackstone"),3,1));
   save("ancient_debris_side",dressed(tone("A2",0x6d493e,17,.4),1,4,false,1,.95));
   save("ancient_debris_top",tile((x,y)->{
     double r=hypot(x-256,y-256),ang=atan2(y-256,x-256);
     int p=get(paper.get("A2"),x,y);
     double rings=cos(.13*r-ang*2+.023*lum(p)+sin(ang*5));
     return offset(mix(0x714638,get(of("granite"),x,y),.25),rings*13+min(0,rings+.35)*37+(lum(p)-48)*.5);
   }));
   save("coal_block",dressed(tone("D2",0x292931,11,.27),1,1,false,.8,.67));
   for(int i:new int[]{1,2,3}){
     var base=tone(i==2?"F3":"B0",i==1?0xb4927b:i==2?0xa35d37:0xc29840,22,.55);
     var ore=tone("F1",pigments[i],36,.43);
     save("raw_"+ores[i]+"_block",tile((x,y)->mix(get(base,x,y),get(ore,x,y),smooth((lum(get(paper.get("A1"),x,y))-99)/30.))));
   }
   for(int i=4;i<8;i++){
     int c=mix(pigments[i],0x293044,.23);
     var surface=dressed(tone("F1",c,14,.32),1,1,false,.23,1.3);
     save(ores[i]+"_block",carve(surface,new int[]{10,4,0,7}[i-4]));
   }
 }
 // The spikes keep their game's exact UV silhouette and receive a new stone surface.
 static void spike(String id,BufferedImage rock,int strength)throws Exception{
    var cut=raw(id);var dst=new BufferedImage(S,S,BufferedImage.TYPE_INT_ARGB);
    for(int y=0;y<S;y++)for(int x=0;x<S;x++){
      int p=cut.getRGB(x,y);
      if((p>>>24)<128)continue;
      int base=get(rock,x,y);
      int c=offset(base,(lum(p)-strength)*.68);
      dst.setRGB(x,y,0xff000000|c);
    }
    save(id,dst);
 }
 static void growth()throws Exception{
   for(String pole:new String[]{"up","down"})for(String form:new String[]{"base","middle","frustum","tip","tip_merge"}){
     String suffix="_"+pole+"_"+form;
     spike("pointed_dripstone"+suffix,tone("E3",0x957862,10,.4),117);
     spike("sulfur_spike"+suffix,tone("E2",0xcdb962,12,.64),168);
   }
   for(String key:new String[]{"small_amethyst_bud","medium_amethyst_bud","large_amethyst_bud","amethyst_cluster"})
    spike(key,tone("F1",0x945db5,14,.7),95);
 }
 static BufferedImage half(BufferedImage img){
   int w=img.getWidth()/2,h=img.getHeight()/2;
   boolean alpha=img.getColorModel().hasAlpha();
   var dst=new BufferedImage(w,h,alpha?BufferedImage.TYPE_INT_ARGB:BufferedImage.TYPE_INT_RGB);
   for(int y=0;y<h;y++)for(int x=0;x<w;x++){
    int r=0,g=0,b=0,n=0;
    for(int j=0;j<2;j++)for(int i=0;i<2;i++){
      int p=img.getRGB(x*2+i,y*2+j);
      if((p>>>24)<128)continue;
      r+=red(p);g+=green(p);b+=blue(p);n++;
    }
    if(n>=2)dst.setRGB(x,y,0xff000000|rgb((double)r/n,(double)g/n,(double)b/n));
   }
   return dst;
 }
 static void write()throws Exception{
    Files.createDirectories(out);
    Files.write(out.resolve("list.txt"),art.keySet());
    Files.write(out.resolve("variation.tsv"),variants.entrySet().stream().map(t->t.getKey()+"\t"+t.getValue()).toList());
    for(var e:art.entrySet()){
      BufferedImage im=e.getValue();
      for(int n:new int[]{512,256,128,64}){
       Path f=out.resolve(n+"/"+e.getKey()+".png");
       Files.createDirectories(f.getParent());
       ImageIO.write(im,"png",f.toFile());
       if(n>64)im=half(im);
      }
    }
 }
 public static void main(String[] args)throws Exception{
   ImageIO.setUseCache(false);
   try(var src=new ZipFile("../outputs/Kiesvorschau/World-of-Minecraft-Battle-of-Steve-Kies-26.3-512x.zip")){
    base=src;
    load();rock();masonry();engraving();mineral();growth();
    System.out.println("Material set: "+art.size()+" textures");
    write();
   }
 }
}
