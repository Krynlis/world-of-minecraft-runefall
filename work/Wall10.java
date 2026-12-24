import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.imageio.IIOImage;
import javax.imageio.ImageWriteParam;
import java.util.zip.ZipFile;

/** Compile original illustrations into the exact aspect ratios of the 26.3 paintings. */
class Wall10 extends Finery10 {
 static final Path art=Path.of("midnight");
 static BufferedImage render(String[] row,int n,BufferedImage source) {
  int w=Integer.parseInt(row[1]), h=Integer.parseInt(row[2]);
  int nativeUnit=Math.min(source.getWidth()/w,source.getHeight()/h);
  if(nativeUnit<64)throw new IllegalArgumentException(row[0]);
  // Use native detail for the largest pictures instead of enlarging them to 2048px.
  int density=Math.min(n,nativeUnit/16*16);
  int x=(source.getWidth()-w*nativeUnit)/2, y=(source.getHeight()-h*nativeUnit)/2;
  var frame=cut(source,x,y,w*nativeUnit,h*nativeUnit);
  return scaleTo(frame,w*density,h*density);
 }
 static java.util.List<String[]> rows() throws Exception {
  return Files.readAllLines(art.resolve("scenes.tsv")).stream().skip(1).map(s->s.split("\t")).toList();
 }
 static void paintings()throws Exception{
  var ids=new HashSet<String>();
  for(var row:rows()){
   String id=row[0];
   if(!ids.add(id)||!id.matches("[a-z0-9_]+")||id.equals("back"))throw new IllegalArgumentException(id);
   var src=ImageIO.read(art.resolve(id+".png").toFile());
   for(int n:inputs.keySet())save(n,"painting/"+id,render(row,n,src));
  }
  if(ids.size()!=51)throw new IllegalStateException(ids.size()+" painting ids");
 }
 // The HTML uses compact JPEG previews of the actual 512x ZIP entries.
 // The game and the original illustrations remain lossless.
 static void catalogue(Path file)throws Exception{
  Path folder=Files.createDirectories(Path.of("rev10/wall-preview"));
  var writer=ImageIO.getImageWritersByFormatName("jpeg").next();
  var params=writer.getDefaultWriteParam();
  params.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
  params.setCompressionQuality(.90f);
  try(var zip=new ZipFile(file.toFile())){
   for(var row:rows()){
    String id=row[0];
    try(var input=zip.getInputStream(zip.getEntry(prefix+"painting/"+id+".png"));
        var out=ImageIO.createImageOutputStream(folder.resolve(id+".jpg").toFile())){
     var source=ImageIO.read(input);
     var b=new BufferedImage(source.getWidth(),source.getHeight(),BufferedImage.TYPE_INT_RGB);
     var g=b.createGraphics();g.drawImage(source,0,0,null);g.dispose();
     writer.setOutput(out);writer.write(null,new IIOImage(b,null,null),params);
    }
   }
  }finally{writer.dispose();}
 }
 // Review the same crops used by the game. Allow partial sheets during production.
 public static void main(String[] args)throws Exception{
  ImageIO.setUseCache(false);
  if(args.length==1){catalogue(Path.of(args[0]));return;}
  var entries=rows().stream().filter(r->Files.isRegularFile(art.resolve(r[0]+".png"))).toList();
  int cols=5,w=244,h=190;
  var sheet=new BufferedImage(w*cols,h*((entries.size()+cols-1)/cols),BufferedImage.TYPE_INT_RGB);
  var g=ctx(sheet);g.setColor(new Color(0x101621));g.fillRect(0,0,sheet.getWidth(),sheet.getHeight());
  g.setColor(new Color(0xf4d9aa));g.setFont(new Font("Segoe UI",Font.PLAIN,13));
  for(int i=0;i<entries.size();i++){
   var row=entries.get(i);var b=render(row,256,ImageIO.read(art.resolve(row[0]+".png").toFile()));
   double s=Math.min((w-10.)/b.getWidth(),(h-31.)/b.getHeight());
   int x=i%cols*w,y=i/cols*h, a=(int)(b.getWidth()*s), c=(int)(b.getHeight()*s);
   g.drawImage(scaleTo(b,a,c),x+(w-a)/2,y+(h-c-20)/2,null);
   g.drawString(row[0]+"  ·  "+row[4],x+5,y+h-5);
  }
  g.dispose();ImageIO.write(sheet,"jpg",Path.of("rev10/wall-review.jpg").toFile());
  System.out.println(entries.size()+" pictures");
 }
}
