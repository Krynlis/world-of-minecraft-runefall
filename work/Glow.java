import java.awt.image.*;
import java.util.*;
import java.nio.file.*;
import static java.lang.Math.*;
class Glow extends Beasts {
 static String[] set={"creeper/creeper 85ff38","blaze/blaze ffb221","skeleton/skeleton 83dfff","skeleton/wither_skeleton 9e75ff","zombie/zombie 86ff56","zombie/drowned 23f4ff","wither/wither b490ff","illager/vex 6ceaff","illager/vex_charging ff431d","allay/allay 76faff","sulfur_cube/sulfur_cube_inner ffd435","sulfur_cube/sulfur_cube_inner_small ffe330","slime/magmacube ff620a"};
 public static void main(String[] args)throws Exception{
 for(String line:Files.readAllLines(Path.of("layout.tsv"))){String[] p=line.split("\t");String name=p[0].replace("#main","");layout.computeIfAbsent(name,e->new ArrayList<>()).add(new Part(p[1],Integer.parseInt(p[2]),p[3],Double.parseDouble(p[4]),Double.parseDouble(p[5]),Double.parseDouble(p[6]),Double.parseDouble(p[7])));}
 for(String size:args)for(String spec:set){
 String s="entity/"+spec.split(" ")[0],m=model(s);
 int co=hex(spec.split(" ")[1]);
 String path=null;for(int n=64;n<=Integer.parseInt(size);n*=2)if(Files.exists(Path.of("scaled/"+n+"/"+s+".png")))path="scaled/"+n+"/"+s;
 BufferedImage base=load(path);int W=base.getWidth(),H=base.getHeight();BufferedImage out=img(W,H);
 for(Part q:layout.get(m)){
 boolean head=isHead(m,q)&&q.side().equals("front"),body=q.name().equals("/body")&&q.side().equals("front")&&one(m,"skeleton zombie drowned wither_skeleton creeper");
 boolean ember=(m.equals("blaze")&&!q.name().equals("/head"))||m.equals("magma_cube");
 if(!(head||body||ember))continue;
 int x0=(int)round(W*q.l()),y0=(int)round(H*q.t()),w=(int)round(W*q.r())-x0,h=(int)round(H*q.b())-y0;
 for(int y=0;y<h;y++)for(int x=0;x<w;x++){
 int xx=x+x0,yy=y+y0;if(xx<0||xx>=W||yy<0||yy>=H)continue;
 int p=base.getRGB(xx,yy);if(a(p)<128)continue;
 double u=abs((x+.5)/w-.5),v=(y+.5)/h,L=l(p)/255.,f=0;
 if(head){double z=pow((u-.239)/.119,2)+pow((v-.366)/.086,2);
 f=exp(-z*1.25)*(.28+1.6*L)+exp(-z*5)*.51;}
 if(body){if(m.equals("creeper")){double delta=abs(abs(v-.36)+u*.74-.145);
 f=exp(-pow(delta/.019,2))*.83+exp(-pow(u/.045,2)-pow((v-.36)/.086,2));}
 else f=exp(-pow(u/.125,2)-pow((v-.247)/.082,2))*L*1.8;}
 if(ember)f=sat((red(p)-98)/150.)*sat((red(p)-b(p))/80.)*.95;
 if(f>.065)out.setRGB(xx,yy,alpha(mix(co,0xfffee1,sat(f*.88+L*.31-.41)),c(min(.99,f)*a(p))));
 }}
 write("etf/"+size+"/"+s+"_e",out);
 }}
}
