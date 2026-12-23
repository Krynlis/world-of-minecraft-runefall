import java.awt.image.*;
import java.nio.file.*;
import static java.lang.Math.*;
import javax.imageio.ImageIO;

/** Material variants sampled from the full-size master. Each output is filtered once. */
class ToolForge extends Base {
    static final String[] materials="netherite diamond iron golden copper stone wooden".split(" ");
    static final int[] shade={0x28182f,0x082a42,0x232836,0x683105,0x572728,0x252327,0x48251e};
    static final int[] mid={0x724786,0x12bbbc,0x9eaabe,0xe29b23,0xcb6534,0x706e68,0x945126};
    static final int[] hi={0xffeafc,0xafffff,0xf6faff,0xffef99,0xffd49d,0xcac9bd,0xdeb278};
    static int variant(int p,int m){
        if(m==0)return p;
        double blueness=b(p)-g(p),redness=red(p)-b(p);
        double mask=sat((blueness-1)/8.)*sat((14-redness)/12.);
        double y=l(p);
        double f=sat((y-10)/218.);
        int metal=f<.43?mix(shade[m],mid[m],pow(f/.43,.90)):mix(mid[m],hi[m],(f-.43)/.57);
        if(m>=5)p=mix(p,rgb(y*1.03,y*.96,y*.87),m==5?.56:.19);
        return mix(p,metal,mask);
    }
    static BufferedImage render(BufferedImage source,int m,int size) {
        int n=source.getWidth();int h=source.getHeight();
        BufferedImage out=img(size,size);
        double sx=(double)n/size,sy=(double)h/size;
        // Exact pixel area integration before quantizing the alpha channel.
        for(int y=0;y<size;y++)for(int x=0;x<size;x++) {
            double r=0,green=0,blue=0,area=0;
            int x0=(int)(x*sx),y0=(int)(y*sy);
            for(int j=y0;j<min(h,(int)ceil((y+1)*sy));j++)for(int i=x0;i<min(n,(int)ceil((x+1)*sx));i++) {
                int p=source.getRGB(i,j);
                if(a(p)<15)continue;
                double amount=(min(i+1,(x+1)*sx)-max(i,x*sx))*(min(j+1,(y+1)*sy)-max(j,y*sy))*a(p)/255.;
                p=variant(p,m);
                area+=amount;r+=amount*red(p);green+=amount*g(p);blue+=amount*b(p);
            }
            if(area>=.5*sx*sy)out.setRGB(x,y,rgb(r/area,green/area,blue/area));
        }
        // Eliminate subpixel export dust without altering the continuous silhouette.
        int[] p=out.getRGB(0,0,size,size,null,0,size),label=new int[p.length],q=new int[p.length];
        int best=0,largest=0;
        for(int k=0;k<p.length;k++) {
            if(a(p[k])==0||label[k]!=0)continue;
            int start=0,end=1;q[0]=k;label[k]=k+1;
            while(start<end){
                int s=q[start++],u=s%size,v=s/size;
                for(int yy=max(0,v-1);yy<=min(size-1,v+1);yy++)for(int xx=max(0,u-1);xx<=min(size-1,u+1);xx++){
                    int t=xx+yy*size;
                    if(label[t]==0&&a(p[t])>0){label[t]=k+1;q[end++]=t;}
                }
            }
            if(end>largest){largest=end;best=k+1;}
        }
        for(int y=0;y<size;y++)for(int x=0;x<size;x++){
            int i=y*size+x;
            if(label[i]!=best){out.setRGB(x,y,0);continue;}
            if(x==0||y==0||x==size-1||y==size-1)continue;
            double avg=0,wt=0;
            for(int d:new int[]{-1,1,-size,size})if(label[i+d]==best){avg+=l(p[i+d]);wt++;}
            if(wt>0){
                double sharpen=max(-14,min(14,(l(p[i])-avg/wt)*.45));
                out.setRGB(x,y,rgb(red(p[i])+sharpen,g(p[i])+sharpen,b(p[i])+sharpen));
            }
        }
        return out;
    }
    public static void main(String[] args)throws Exception{
        BufferedImage master=load("pickaxe-master");
        System.out.println("Source "+master.getWidth()+" x "+master.getHeight());
        for(int j=0;j<args.length;j+=2){
            int size=Integer.parseInt(args[j+1]);Path target=Path.of(args[j]);
            for(int m=0;m<materials.length;m++){
                String key=materials[m]+"_pickaxe";
                BufferedImage icon=render(master,m,size);
                write(target.resolve("assets/minecraft/textures/item/"+key).toString(),icon);
                new PickaxeModel(icon,true).write(key,target);
            }
        }
    }
}
