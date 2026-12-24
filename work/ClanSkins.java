import java.nio.file.*;
import java.util.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import static java.lang.Math.*;
/** Fill only the UV wells allocated by legion.py. No vanilla face rectangles are repainted. */
class ClanSkins extends Sculpt{
 record Dye(int[] palette,int[][] cells,String name){}
 static void bake(String key,Dye spec)throws Exception{
  var im=old(key);
  int[] c=materials(key,spec.name,mean(im)),p=spec.palette;
  c[0]=alpha(p[0],255);c[1]=mix(c[0],0x281a27,.31);c[2]=mix(c[0],0xffe6c2,.24);
  c[8]=mix(c[0],0xb4443c,.37);c[9]=key.endsWith("charging")?0xff7553:p[3];c[16]=p[1];c[19]=p[2];
  c[13]=spec.name.startsWith("villager")?0x397778:mix(alpha(p[3],255),0x226681,.55);
  c[5]=mix(alpha(p[2],255),0x333545,.66);c[6]=delta(c[5],45);
  int w=im.getWidth(),h=im.getHeight();
  var light=base.getEntry(prefix+key+"_e.png")==null?null:old(key+"_e");
  for(int n=0;n<20;n++){
   int[] cell=spec.cells[n];
   double x0=cell[0]*w/1024.,y0=cell[1]*h/1024.,dx=cell[2]*w/1024.,dy=cell[2]*h/1024.;
   for(int y=(int)ceil(y0);y<floor(y0+dy);y++)for(int x=(int)ceil(x0);x<floor(x0+dx);x++){
    double u=(x+.5-x0)/dx,v=(y+.5-y0)/dy;
    if(min(min(u,v),min(1-u,1-v))<.075)continue;
    int a=sample(n,c,sat((u-.2)/.6),sat((v-.2)/.6));
    if(n==16)a=delta(a,9*sin(17*u+2*sin(v*4))+8*cos(38*u+sin(7*v)));
    im.setRGB(x,y,alpha(a,255));
    if(n==9&&light!=null&&w==light.getWidth()&&h==light.getHeight())light.setRGB(x,y,alpha(a,255));
   }
  }
  if(spec.name.equals("villager")||spec.name.equals("wandering_trader"))
   new Dwarf10(key.endsWith("_baby"),spec.name.equals("wandering_trader")).bake(im);
  write(dest+"/"+prefix+key,im);
  if(light!=null)write(dest+"/"+prefix+key+"_e",light);
 }
 public static void main(String[] args)throws Exception{
  init(args);
  Map<String,Dye> data=new Gson().fromJson(Files.readString(Path.of("rev10/clans/materials.json")),new TypeToken<Map<String,Dye>>(){}.getType());
  for(var e:data.entrySet())bake(e.getKey(),e.getValue());
  System.out.println(dest+" palettes "+data.size());
 }
}
