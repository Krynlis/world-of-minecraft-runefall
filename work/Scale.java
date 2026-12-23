import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
import javax.imageio.ImageIO;
import java.util.concurrent.*;
import java.util.zip.*;
class Scale extends Inspect {
 static Map<String,Integer> pick=new HashMap<>();
 static String[] modes={"64","128","256","512"};
 static int[] rank(String s){
 int n=0;if(s.matches(".*(ore|stone|sand|dirt|gravel|clay|grass_block.*|moss_block|snow|.*_log|.*_planks|.*_leaves|bedrock|dirt_path.*|.*bricks|cobblestone|grass|short_grass|tall_grass.*|.*obsidian|diorite|andesite|granite|deepslate|netherrack|ice|gravel|mud|tuff|.*_nylium|basalt.*|calcite|.*_log_top|.*_stem|.*_trapdoor)"))n+=200;
 if(any(s,"crafting_table furnace_front torch water_ lava_ lamp lantern bookshelf glass oak_ mossy_ portal glowstone amethyst anvil barrel diamond gold_block iron_block sandstone cobbled spawner deepslate_ prismarine quartz_ flower dandelion poppy"))n+=102;
 if(any(s,"tiny amethyst_bud _stage _bed_ command_block test_ jigsaw structure _candle _sign _shelf _particle _stem_ destroy_ shulker concrete_powder _stained_glass_pane_top _banner _chain potted _skull _coral_fan bubble_ tripwire _rod comparator bars rail_ redstone_dust _hanging vault_ hydrat pointed _spike _copper_ crop sculk_sensor candle _shelf debug"))n-=196;
 if(any(s,"stone_bricks mossy_ grass_block_top dirt_path_ grass_block_side oak_planks stone_block cobblestone water_still stone_ore diamond_ore wheat_stage7"))n+=232;
 if(one(s,"stone sand dirt grass_block_snow granite andesite diorite oak_log oak_leaves oak_log_top spruce_log spruce_leaves gravel deepslate snow bedrock short_grass netherrack"))n+=505;
 return new int[]{n,id(s,12289)};}
 static void priorities()throws Exception{
 java.util.List<String> names=new ArrayList<>(all.keySet().stream().filter(n->n.startsWith("block/")).toList());
 names.sort(Comparator.comparingInt((String s)->rank(stem(s))[0]*13000+rank(stem(s))[1]).reversed());
 for(int i=0;i<names.size();i++)pick.put(names.get(i),i<334?512:i<940?256:128);
 StringBuilder sb=new StringBuilder();for(String n:names)sb.append(n+"\t"+pick.get(n)+"\n");Files.writeString(Path.of("mix.tsv"),sb);}
 static BufferedImage fine(BufferedImage o){
 int w=o.getWidth(),h=o.getHeight();int[] pixel=((DataBufferInt)o.getRaster().getDataBuffer()).getData();int[] old=pixel.clone();
 for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){int i=y*w+x,p=old[i];if(a(p)<200)continue;
 double c1=l(old[i+1]),c2=l(old[i-1]),c3=l(old[i+w]),c4=l(old[i-w]),v=l(p);
 double f=v-(c1+c2+c3+c4)*.25;
 int xx=(x+(y>>1))>>2,yy=y-(x>>3);int value=xx*123453991+yy*92533897;value=(value^(value>>>15))*1871;double grain=((value&255)/255.-.5)*3.25;
 double delta=max(-12,min(12,.75*f))+grain*sat(v/30);
 pixel[i]=alpha(rgb(red(p)+delta,g(p)+delta,b(p)+delta),a(p));}
 return o;}
 static BufferedImage clean(BufferedImage i,boolean pixelArt){
 BufferedImage o=img(i.getWidth(),i.getHeight());Graphics2D d=ctx(o);d.drawImage(i,0,0,null);d.dispose();return o;}
 static BufferedImage buildSize(String key,BufferedImage im,int n)throws Exception{
 int w=im.getWidth(),h=im.getHeight(),tw=w,th=h;
 String type=key.split("/")[0];boolean trim=type.equals("trims");
 if(type.equals("block")||type.equals("item")){tw=n;th=tw*(h/w);}
 else if(type.equals("entity")){
 if(key.contains("conduit/wind")){tw=min(256,n);th=tw*(h/w);}
 else{Info inf=all.get(key);int k=inf==null?1:inf.w()>=128?min(8,n/32):max(4,n/32);
 if(any(key,"chest/normal chest/trapped chest/ender equipment/humanoid/ equipment/humanoid_leggings/"))k=min(k,8);
 tw=inf==null?w:inf.w()*k;th=inf==null?h:inf.h()*k;}}
 else if(trim){int k=key.startsWith("trims/items/")?n:min(512,max(256,n*2));tw=k;th=tw*h/w;}
 else if(type.equals("painting")){tw=all.get(key).w()*min(12,n/16);th=all.get(key).h()*min(12,n/16);}
 if(tw==w&&th==h)return im;
 if(trim){BufferedImage o=img(tw,th);Graphics2D d=ctx(o);d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);d.drawImage(im,0,0,tw,th,null);d.dispose();return o;}
 while(w>=tw*2&&h>=th*2&&w%2==0&&h%2==0){w/=2;h/=2;im=resize(im,w,h);}
 if(tw!=w||th!=h)im=resize(im,tw,th);
 if((type.equals("block")||type.equals("item"))&&n==512)return fine(im);return im;}
 static void process(String name)throws Exception{
 BufferedImage o=read(name);
 int prevW=-1,prevH=-1;Path last=null;
 for(String mode:modes){int size=Integer.parseInt(mode);BufferedImage next=buildSize(name,o,size);Path fp=Path.of("scaled",mode,name+".png");
 if(next.getWidth()!=prevW||next.getHeight()!=prevH){Files.createDirectories(fp.getParent());if(next==o){Path from=Path.of((Files.exists(Path.of(tx+name+".png"))?tx:dest)+name+".png");
 Files.copy(from,fp,StandardCopyOption.REPLACE_EXISTING);}else{ImageIO.write(next,"png",fp.toFile());}
 prevW=next.getWidth();prevH=next.getHeight();last=fp;}
 }}
 public static void main(String[] args)throws Exception{initAll();priorities();ArrayList<String> names=new ArrayList<>(all.keySet());for(String s:new String[]{"torch","soul_torch","redstone_torch","copper_torch"})names.add("item/"+s);
 if(args.length!=0)names.removeIf(key->Arrays.stream(args).noneMatch(key::startsWith));
 Collections.shuffle(names,new Random(124));java.util.concurrent.atomic.AtomicInteger counter=new java.util.concurrent.atomic.AtomicInteger();
 names.parallelStream().forEach(name->{try{process(name);int i=counter.incrementAndGet();if(i%400==0)System.out.println("Scaled "+i);}catch(Exception e){throw new RuntimeException(name,e);}});System.out.println("done "+counter.get());}
}
