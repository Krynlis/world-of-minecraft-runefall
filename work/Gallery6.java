import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Gallery6 extends Scale6{
 static BufferedImage drawSlot()throws Exception{
 var o=img(216,216);var g=ctx(o);box(g,0,0,216,216,0x231e2b);
 var slot=old(G+"container/slot");
 for(int j=0;j<9;j++)g.drawImage(slot,(j%3)*72,j/3*72,72,72,null);
 g.drawImage(old(G+"container/slot_highlight_back"),60,60,null);
 String[] items="apple leather lapis_lazuli emerald cake gold_ingot bread diamond paper".split(" ");
 for(int j=0;j<9;j++)g.drawImage(old(I+items[j]),(j%3)*72+4,j/3*72+4,64,64,null);
 g.drawImage(old(G+"container/slot_highlight_front"),60,60,null);g.dispose();return o;
 }
 static BufferedImage pair(String k)throws Exception{
 if(k.equals("hover"))return drawSlot();
 if(k.equals("book")){
 var p=resize(old(E+"enchantment/enchanting_table_book"),1024,512);var o=img(208,162);var g=ctx(o);
 g.drawImage(cut(p,0,0,96,160),4,1,null);g.drawImage(cut(p,256,0,96,160),108,1,null);
 g.drawImage(cut(p,16,176,80,128),23,18,null);g.drawImage(cut(p,208,176,80,128),105,18,null);g.dispose();return o;}
 if(k.equals("crystal")){
 var p=resize(old(E+"end_crystal/end_crystal"),1024,512);var o=tile();var g=ctx(o);g.translate(256,256);
 g.rotate(.25);g.drawImage(cut(p,640,128,128,128),-95,-95,190,190,null);
 g.rotate(.53);g.drawImage(cut(p,128,128,128,128),-142,-142,284,284,null);
 g.rotate(-.94);g.drawImage(cut(p,128,128,128,128),-202,-202,404,404,null);g.dispose();return o;}
 if(k.equals("wool")){
 var h=resize(old("entity/sheep/sheep"),1024,512);var w=resize(old("entity/sheep/sheep_wool"),1024,512);var o=img(256,248);var g=ctx(o);
 var coat=fn(w,(x,y,p)->tint(p,0x794b31));g.drawImage(cut(coat,544,128,128,96),0,59,256,189,null);
 g.drawImage(cut(coat,96,0,96,96),34,0,188,183,null);
 g.drawImage(cut(h,128,128,96,96),45,14,166,166,null);g.dispose();return o;}
 if(k.equals("runes")){
 var sheet=old("font/nonlatin_european");var o=img(256,192);var g=ctx(o);int j=0,z=0;
 for(var row:Files.readAllLines(Path.of("cells_nonlatin_european.txt"))){
 int i=0;for(int u:row.codePoints().toArray()){
 if(u>=0x16a0&&u<0x1700&&z<12){g.drawImage(cut(sheet,i*64,j*64,64,64),z%4*64,z/4*64,null);z++;}i++;}j++;}g.dispose();return o;
 }
 var q=old(k);
 if(k.equals(B+"stonecutter_saw"))return cut(q,16,144,224,112);
 if(k.equals(B+"iron_chain"))return cut(q,0,0,96,256);
 if(k.equals(B+"melon_stem"))return cut(q,0,0,256,128);
 if(k.equals(E+"bell/bell_body"))return cut(q,48,48,48,56);
 if(k.equals(E+"warden/warden_heart"))return cut(q,44,44,72,84);
 if(k.contains("/profession/"))return cut(q,48,352,64,160);
 if(k.equals("gui/sprites/icon/music_notes"))return cut(q,0,0,64,64);
 if(k.startsWith(B)&&q.getHeight()>q.getWidth())return cut(q,0,0,q.getWidth(),q.getWidth());
 return q;
 }
 static void render(String dir,String label,BufferedImage o)throws Exception{
 double f=196./max(o.getWidth(),o.getHeight());
 var t=scale(o,max(1,(int)(o.getWidth()*f)),max(1,(int)(o.getHeight()*f)));write("rev6/"+dir+"/"+label,t);}
 public static void main(String[] args)throws Exception{
 setup();var strip=img(516,304);var g=ctx(strip);box(g,0,0,516,304,0x16131e);
 for(int i=0;i<2;i++){
 String dir=i==0?"prev":"now";base=new ZipFile(i==0?"github-pre5/Runefall-26.3-256x.zip":"../outputs/World of Minecraft - Battle of Steve - 256x.zip");
 int x=i*244+28;g.setFont(new Font("Segoe UI",Font.BOLD,17));g.setColor(col(i==0?0xc2b7ad:0xf9d58f));g.drawString(i==0?"Bisher  ·  pre.5":"Neu  ·  pre.6",x,40);g.drawImage(drawSlot(),x,61,null);
 var list=Files.readAllLines(Path.of("guide6.txt"));int id=0;for(String s:list){
 var q=pair(s.split("\\|")[0]);render(dir,"t"+(++id),q);}
 int n=0;var data=new StringBuilder();for(String line:Files.readAllLines(Path.of("rev6/mobmap.txt"))){
 String[] f=line.split("\t");if(!f[2].equals("base"))continue;
 String k=f[0],m=f[1];var o=old(k);var atlas=o;var part=parts(m).stream().filter(p->head(m,p)&&p.side().equals("front")&&!rect(atlas,p).isEmpty()).findFirst();
 if(part.isPresent())o=sub(o,part.get());else if(m.equals("magma_cube")){var b=img(128,128);var d=ctx(b);for(var p:parts(m))if(p.name().matches(".*/cube[0-7]")&&p.side().equals("front"))d.drawImage(sub(o,p),0,Integer.parseInt(p.name().substring(p.name().length()-1))*16,128,16,null);d.dispose();o=b;}
 if(m.startsWith("llama"))o=cut(o,0,0,o.getWidth(),min(o.getWidth()*3/2,o.getHeight()));
 write("rev6/"+dir+"/m"+n,scale(o,88,max(24,min(116,(int)(88.*o.getHeight()/o.getWidth())))));
 data.append(n++).append("\t").append(k).append("\t").append(m).append("\n");}
 Files.writeString(Path.of("rev6/heads.txt"),data);base.close();}
 g.dispose();write("../outputs/World of Minecraft - Battle of Steve - Inventar",strip);
 }
}
