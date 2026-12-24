import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import static java.lang.Math.*;

/** Square cushion, 16 x 4 x 16. The item illustration uses the same cloth and trim. */
class Seat extends Storage {
    static int cloth(int id){return mix(opaque(colors[id]),0xff74474e,id==15?.08:.14);}
    static int cord(int base,double t){return mix(opaque(base),0xe5b769,.69+t*.11);}
    static BufferedImage panel(int base,boolean up){
        BufferedImage face=fn(img(S,S),(x,y,p)->{
            double a=2*(x+.5)/S-1,b=2*(y+.5)/S-1,u=abs(a),v=abs(b);
            double r=hypot(a,b),w=max(u,v),h=min(u,v);
            double q=pow(pow(u,11)+pow(v,11),1./11);
            double bloom=sin(atan2(b,a)*8+.55*r);
            double folds=roll(w-h,.028,.052)-.68*roll(w-h,.104,.046)+.48*roll(w-h,.19,.05);
            double val=10-11*b-6*a-24*roll(q,1.025,.127)+7*roll(q,.76,.105);
            val-=22*folds*roll(q,.91,.23);
            if(up)val-=33*roll(r,0,.225)+(9*bloom+4*cos(11*a-3*b))*roll(r,.15,.142);
            else val-=15;
            val+=1.85*sin(20*a+2*sin(17*b))+1.35*sin(23*b-3*sin(16*a));
            int c=delta(base,val);
            c=delta(c,-20*roll(q,.883,.02)+11*roll(q,.846,.021));
            double pipe=roll(q,.902,.012);
            return mix(c,cord(base,.6-b),pipe);
        });
        if(up){
            Graphics2D g=ctx(face);
            for(int i=0;i<4;i++){
                g.rotate(PI/2,S/2,S/2);
                // Folded four-point stitches, pointing towards the tuft.
                g.translate(78,78);g.rotate(-PI/4);
                poly(g,light(base,.64),0,-34,7,-5,25,0,6,6,0,37,-6,6,-25,0,-6,-5);
                poly(g,cord(base,.7),0,-29,5,-4,21,0,4,4,0,30,-4,4,-21,0,-5,-4);
                poly(g,cord(base,1.9),0,-29,0,0,-21,0,-5,-4);
                poly(g,cord(base,-1.7),0,29,0,0,21,0,4,4);
                g.rotate(PI/4);g.translate(-78,-78);
            }
            int cx=S/2;
            g.setColor(col(light(base,.51)));g.fillOval(cx-23,cx-19,46,46);
            g.setPaint(grad(cx-21,42,cord(base,2),cord(base,0),light(cord(base,0),.55)));
            g.fillOval(cx-21,cx-21,42,42);
            g.setPaint(grad(cx-15,30,delta(base,37),base,light(base,.70)));g.fillOval(cx-15,cx-15,30,30);
            g.dispose();
        }
        return face;
    }
    static BufferedImage side(int base){
        return fn(img(S,S/4),(x,y,p)->{
            double u=(x+.5)/S,v=(y+.5)/(S/4);
            double shade=8-13*v-19*roll(v,1,.21)-14*roll(v,0,.14)+6*roll(v,.24,.135);
            shade-=(14+6*cos(14*v))*roll(min(u,1-u),0,.072);
            shade-=19*roll(v,.545,.055);
            return mix(delta(base,shade),cord(base,1.-v*3),roll(v,.49,.038));
        });
    }
    static BufferedImage icon(BufferedImage top,BufferedImage side){
        BufferedImage out=img(1024,1024);Graphics2D g=ctx(out);
        g.setColor(col(0x291e24));
        g.setStroke(new BasicStroke(28,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        // Isometric projection of the two visible side strips and top.
        int[] px={54,606,970,970,418,54},py={424,144,344,602,882,682};
        Polygon rim=new Polygon(px,py,6);g.draw(rim);g.fill(rim);
        g.drawImage(side,new AffineTransform(364./512,200./512,0,258./128,54,424),null);
        g.drawImage(side,new AffineTransform(552./512,-280./512,0,258./128,418,624),null);
        polyShade(g,new int[]{418,970,970,418},new int[]{624,344,602,882});
        g.drawImage(top,new AffineTransform(364./512,200./512,-552./512,280./512,606,144),null);
        g.dispose();return out;
    }
    static void polyShade(Graphics2D g,int[] x,int[] y){
        g.setColor(new Color(26,15,34,48));g.fillPolygon(x,y,4);
    }
    public static void main(String[] args)throws Exception{
        for(int i=0;i<dyes.length;i++){
            int base=cloth(i);
            BufferedImage top=panel(base,true),side=side(base),bottom=panel(base,false);
            BufferedImage sheet=img(1024,1024);Graphics2D g=ctx(sheet);
            g.drawImage(resize(top,256,256),256,0,null);
            g.drawImage(resize(bottom,256,256),512,0,null);
            for(int j=0;j<4;j++)g.drawImage(resize(side,256,64),j*256,256,null);
            g.dispose(); BufferedImage item=icon(top,side);
            for(int k=0;k<args.length;k+=2){
                int n=Integer.parseInt(args[k+1]);String folder=args[k]+"/"+prefix;
                BufferedImage small=reduced(item,n);cutouts(small);
                write(folder+"item/"+dyes[i]+"_cushion",small);
                write(folder+"entity/cushion/"+dyes[i]+"_cushion",reduced(sheet,n*2));
            }
        }
        System.out.println("16 cushions and matching item icons");
    }
}
