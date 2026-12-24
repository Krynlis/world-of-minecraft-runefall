import java.io.*;
import java.util.zip.*;
import java.nio.file.*;
import java.awt.*;
import java.awt.image.*;
import javax.imageio.ImageIO;
import java.util.*;
class Sheets{
 static final String prefix="assets/minecraft/textures/";
 static void draw(BufferedImage b,Graphics2D g,int x,int y,int s,boolean anim){
   int w=b.getWidth(),h=anim?Math.min(b.getWidth(),b.getHeight()):b.getHeight();
   double a=(double)s/Math.max(w,h);int u=(int)Math.max(1,w*a),v=(int)Math.max(1,h*a);
   x+=(s-u)/2;y+=(s-v)/2;
   g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(b,x,y,x+u,y+v,0,0,w,h,null);
 }
 static void make(ZipFile zip,ArrayList<String> names,String folder,String stem,int cols,int rows,int sz,boolean thumbs)throws Exception{
    for(int k=0;k<names.size();k+=cols*rows){
        int count=Math.min(cols*rows,names.size()-k);
        var sheet=new BufferedImage(sz*cols,(sz+12)*((count+cols-1)/cols),BufferedImage.TYPE_INT_RGB);
        var g=sheet.createGraphics();g.setColor(new Color(0x243440));g.fillRect(0,0,sheet.getWidth(),sheet.getHeight());g.setFont(new Font("Consolas",Font.PLAIN,11));
        for(int i=0;i<count;i++){
            String key=names.get(i+k);String f=key.startsWith("assets/")||key.equals("pack.png")?key:prefix+key;
            var e=zip.getEntry(f);if(e==null){System.out.println("absent "+f);continue;}
            BufferedImage img;
            try(var in=zip.getInputStream(e)){img=ImageIO.read(in);}
            boolean anim=zip.getEntry(f+".mcmeta")!=null&&img.getHeight()>img.getWidth()*1.7;
            int x=i%cols*sz,y=i/cols*(sz+12);
            draw(img,g,x,y,sz-2,anim);
            g.setColor(Color.lightGray);String label=thumbs?Integer.toString(i+k):key.substring(key.lastIndexOf('/')+1,key.length()-4).replace("_"," ");
            g.drawString(label.substring(0,Math.min(label.length(),sz/6)),x,y+sz+8);
            if(thumbs){
             var thumb=new BufferedImage(48,48,BufferedImage.TYPE_INT_ARGB);
             var a=thumb.createGraphics();draw(img,a,0,0,48,anim);a.dispose();
             ImageIO.write(thumb,"png",new File(folder+"/small/"+(i+k)+".png"));
            }
        }
        g.dispose();ImageIO.write(sheet,"png",new File(folder+"/"+stem+(k/(cols*rows))+".png"));
    }
 }
 public static void main(String[] args)throws Exception{
    ImageIO.setUseCache(false);String folder="audit9";Files.createDirectories(Path.of(folder,"small"));
    try(var zip=new ZipFile("github-pre9/Runefall-26.3-128x.zip")){
      if(args.length>0){make(zip,new ArrayList<>(Files.readAllLines(Path.of("audit9",args[0]+".txt"))),folder,args[0],8,10,125,false);return;}
      var names=new ArrayList<>(zip.stream().map(ZipEntry::getName).filter(k->k.endsWith(".png")).map(k->k.startsWith(prefix)?k.substring(prefix.length()):k).sorted().toList());
      Files.write(Path.of(folder,"names.txt"),names);
      make(zip,names,folder,"sheet",25,22,44,true);
    }
 }
}
