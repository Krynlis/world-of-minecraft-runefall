import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
import java.awt.font.*;
import java.text.Normalizer;
class BattleOfSteve extends Base {
 static Font roman=new Font("Palatino Linotype",Font.BOLD,116);
 static final FontRenderContext frc=new FontRenderContext(null,true,true);
 static Shape poly2(double... v){Path2D p=new Path2D.Double();p.moveTo(v[0],v[1]);for(int i=2;i<v.length;i+=2)p.lineTo(v[i],v[i+1]);p.closePath();return p;}
 static void wedge(Area a,double x,double y,double m,double k){
 a.add(new Area(poly2(x-14*m,y,x+14*m,y,x+6*m,y+6*k,x+5*m,y+13*k,x-5*m,y+12*k,x-6*m,y+6*k)));}
 static Area glyph(int code){
 String name=new String(Character.toChars(code));
 Font f=roman.canDisplay(code)?roman:new Font("Dialog",Font.BOLD,112);
 if(!f.canDisplay(code))return new Area();
 Shape src=f.createGlyphVector(frc,name).getOutline();
 Rectangle2D b=src.getBounds2D();if(b.isEmpty())return new Area();
 boolean cap=Character.isUpperCase(code),latin=code<128,digit=Character.isDigit(code);
 double sy=1.2;
 if(cap&&latin||digit)sy=100/b.getHeight();
 double width=min(115,b.getWidth()*1.025);double sx=width/b.getWidth();
 AffineTransform t=new AffineTransform();t.translate(-b.getX()*sx,100);t.scale(sx,sy);
 Area a=new Area(t.createTransformedShape(src));
 if(!latin)return a;
 if("BHIKLNRP".contains(name))wedge(a,12,100,1,-1);
 if("BFHIKLPR".contains(name))wedge(a,12,0,1,1);
 if("EF".contains(name)){a.add(new Area(poly2(width-23,1,width+2,-3,width-1,24,width-10,10,width-23,9)));a.add(new Area(poly2(width-18,48,width-6,36,width-6,59,width-18,51)));}
 if("EL".contains(name))a.add(new Area(poly2(width-27,89,width-10,88,width+1,75,width-2,101,width-28,99)));
 if(name.equals("T")){a.add(new Area(poly2(-2,24,0,-3,width*.5,2,width,-3,width+2,24,width-12,9,13,9)));wedge(a,width*.5,100,1.14,-1);}
 if(name.equals("R"))a.add(new Area(poly2(width*.57,58,width*.72,51,width*.9,84,width+6,103,width*.82,97)));
 if(name.equals("A")){a.add(new Area(poly2(width*.38,14,width*.57,-5,width*.64,23,width*.51,15)));a.add(new Area(poly2(width*.44,61,width*.5,55,width*.56,61,width*.5,70)));}
 if(name.equals("M")||name.equals("W"))a.add(new Area(poly2(width*.42,50,width*.5,38,width*.58,50,width*.5,63)));
 if("il".contains(name)&&name.equals("i")){a.subtract(new Area(new Rectangle2D.Double(-6,-18,width+14,43)));a.add(new Area(poly2(width/2,-1,width/2+11,10,width/2,21,width/2-11,10)));}
 if("bdhklnr".contains(name))a.add(new Area(poly2(0,100,27,100,22,93,13,87)));
 if(digit){a.add(new Area(new BasicStroke(1.7f,BasicStroke.CAP_SQUARE,BasicStroke.JOIN_BEVEL).createStrokedShape(a)));}
 return a;}
 static Area letter(int code){
 String name=new String(Character.toChars(code));String base=Normalizer.normalize(name,Normalizer.Form.NFD);
 if(base.length()==2&&base.charAt(0)<128&&"äöüëïÿÄÖÜËÏŸ".contains(name)){
 Area a=glyph(base.charAt(0));Rectangle2D box=a.getBounds2D();double y=box.getMinY()-17;
 for(int sign:new int[]{-1,1}){double x=box.getCenterX()+sign*max(14,box.getWidth()*.218);a.add(new Area(poly2(x,y-10,x+10,y,x,y+10,x-10,y)));}
 return a;}
 return glyph(code);}
 static void letters(String key)throws Exception{
 boolean accented=key.equals("accented");int w=accented?72:64,h=accented?96:64;
 var lines=Files.readAllLines(Path.of("cells_"+key+".txt"));BufferedImage o=img(w*16,h*lines.size());Graphics2D d=ctx(o);d.setColor(Color.WHITE);
 for(int j=0;j<lines.size();j++){int[] cp=lines.get(j).codePoints().toArray();for(int i=0;i<cp.length;i++){int c=cp[i];if(c==0||Character.isWhitespace(c))continue;
 Area a=letter(c);if(a.isEmpty())continue;Rectangle2D b=a.getBounds2D();double sy=.495;if(!accented&&b.getMaxY()>120)sy=min(sy,59/b.getHeight());
 double maxW=Character.isLowerCase(c)?43:49;if("WMwmÆŒæœ@%".indexOf(c)>=0)maxW=57;
 double sx=min(maxW/b.getWidth(),.521);double top=(accented?24:0)+52-sy*100;
 top=min(h-1-b.getMaxY()*sy,max(1-b.getY()*sy,top));
 AffineTransform t=new AffineTransform();t.translate(i*w+1-b.getX()*sx,j*h+top);t.scale(sx,sy);d.setClip(i*w,j*h,w,h);d.fill(t.createTransformedShape(a));}}
 d.dispose();write("scaled/64/font/"+key,o);}
 static BufferedImage edition(){
 BufferedImage o=img(1024,128);Graphics2D d=ctx(o);
 poly(d,0x151220,2,54,78,3,945,3,1021,54,944,109,78,109);
 poly(d,0xe3aa4d,15,54,81,9,942,9,1009,54,942,104,81,104);
 poly(d,0x12223c,30,54,85,15,939,15,995,54,939,98,85,98);
 for(int x:new int[]{101,923}){halo(d,x,55,47,0x0ddfff,118);facet(d,x-43,21,86,68,0xa16a29);facet(d,x-32,29,64,52,0x1de1ff);}
 // The existing title art says WORLD OF MINECRAFT. Fit its subtitle between the two gems.
 var wordmark=new Path2D.Double();
 double x=0;
 for(char c:"BATTLE OF STEVE".toCharArray()){
  if(c==' '){x+=53;continue;}
  Area glyph=letter(c);
  var bounds=glyph.getBounds2D();
  var place=AffineTransform.getTranslateInstance(x-bounds.getMinX(),-bounds.getMinY());
  wordmark.append(place.createTransformedShape(glyph),false);
  x+=bounds.getWidth()+15;
 }
 var b=wordmark.getBounds2D();
 var t=AffineTransform.getTranslateInstance(512,56);
 t.scale(704/b.getWidth(),62/b.getHeight());
 t.translate(-b.getCenterX(),-b.getCenterY());
 Shape sh=t.createTransformedShape(wordmark);
 d.setStroke(new BasicStroke(7,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));d.setColor(col(0x020817));d.draw(sh);d.setPaint(grad(22,67,0xfffff3,0xffdb77,0xffaa21,0xffe6a3));d.fill(sh);
 d.dispose();return o;}
 public static void main(String[] args)throws Exception{init();write("scaled/64/gui/title/edition",edition());for(String key:new String[]{"ascii","accented","nonlatin_european"})letters(key);}
}
