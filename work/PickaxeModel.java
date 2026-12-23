import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.math.BigDecimal;

/** A closed extrusion. Each wall starts and ends at an actual connected span.
 * The interior, holes and gaps never contribute hidden, glint-catching quads.
 * Both broad sides use the original icon at its release resolution. */
final class PickaxeModel {
    final String Z0, Z1;
    final boolean useHandModel;
    final int n;
    final boolean[][] occupied;
    final StringBuilder elements=new StringBuilder(160000);
    final String[] coord, plus, minus;

    static String dec(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    PickaxeModel(BufferedImage source) {
        this(source,false);
    }

    PickaxeModel(BufferedImage source,boolean useHandModel) {
        this.useHandModel=useHandModel;
        Z0=useHandModel?"7.875":"7.625";
        Z1=useHandModel?"8.125":"8.375";
        n=source.getWidth();
        occupied=new boolean[n+2][n+2];
        coord=new String[n+1];plus=new String[n+1];minus=new String[n+1];
        for (int i=0;i<=n;i++) {
            coord[i]=dec(16.0*i/n);
            plus[i]=dec((16.0*i+3)/n);
            minus[i]=dec((16.0*i-3)/n);
        }
        for(int y=0;y<n;y++) for(int x=0;x<n;x++)
            occupied[y+1][x+1]=(source.getRGB(x,y)>>>24)>=128;
    }

    void wall(String face,int a,int b,int x,int y,int u,int v,int r,int t) {
        elements.append(",{\"from\":[").append(coord[a]).append(',').append(coord[n-b]).append(',').append(Z0)
          .append("],\"to\":[").append(coord[x]).append(',').append(coord[n-y]).append(',').append(Z1)
          .append("],\"faces\":{\"").append(face).append("\":{\"uv\":[").append(plus[u]).append(',').append(plus[v])
          .append(',').append(minus[r]).append(',').append(minus[t]).append("],\"texture\":\"#surface\"}}}");
    }

    void contour() {
        for(int dir:new int[]{-1,1}) {
            for(int y=0;y<n;y++) {
                int start=-1;
                for(int x=0;x<=n;x++) {
                    boolean edge=occupied[y+1][x+1] && !occupied[y+1+dir][x+1];
                    if(edge && start<0) start=x;
                    if(!edge && start>=0) {
                        wall(dir<0?"up":"down",start,y+1,x,y,start,y,x,y+1);
                        start=-1;
                    }
                }
            }
            for(int x=0;x<n;x++) {
                int start=-1;
                for(int y=0;y<=n;y++) {
                    boolean edge=occupied[y+1][x+1] && !occupied[y+1][x+1+dir];
                    if(edge && start<0) start=y;
                    if(!edge && start>=0) {
                        wall(dir<0?"west":"east",x,y,x+1,start,x,start,x+1,y);
                        start=-1;
                    }
                }
            }
        }
    }

    void write(String key,Path to) throws IOException {
        contour();
        String json="""
        {"gui_light":"front","textures":{"particle":"#surface","surface":"minecraft:item/%s"},
         "display":{
           "firstperson_righthand":{"rotation":[0,-90,25],"translation":[1.13,2.55,1.13],"scale":[0.586,0.586,0.586]},
           "firstperson_lefthand":{"rotation":[0,90,-25],"translation":[1.13,2.55,1.13],"scale":[0.586,0.586,0.586]},
           "thirdperson_righthand":{"rotation":[0,-90,55],"translation":[0,4,0.5],"scale":[0.85,0.85,0.85]},
           "thirdperson_lefthand":{"rotation":[0,90,-55],"translation":[0,4,0.5],"scale":[0.85,0.85,0.85]},
           "ground":{"translation":[0,2,0],"scale":[0.5,0.5,0.5]},
           "head":{"rotation":[0,180,0],"translation":[0,13,7]},
           "fixed":{"rotation":[0,180,0]}
         },
         "elements":[
           {"from":[0,0,%s],"to":[16,16,%s],"faces":{
             "south":{"texture":"#surface","uv":[0,0,16,16]},
             "north":{"texture":"#surface","uv":[16,0,0,16]}
           }}%s]}
        """.formatted(key,Z0,Z1,elements);
        Path file=to.resolve("assets/minecraft/models/item/"+key+".json");
        Files.createDirectories(file.getParent());
        Files.writeString(file,json);
        if(!useHandModel)return;
        // A side strip sampled from a single texel stretches conspicuously close to the camera.
        // In first person, use two opposing faces with matching UVs and no extruded pixel edges.
        Path inHand=to.resolve("assets/minecraft/models/item/runefall/"+key+"_hand.json");
        Files.createDirectories(inHand.getParent());
        Files.writeString(inHand,"""
        {"gui_light":"front","textures":{"particle":"#surface","surface":"minecraft:item/%s"},
         "display":{
            "firstperson_righthand":{"rotation":[0,-90,25],"translation":[1.13,2.55,1.13],"scale":[0.586,0.586,0.586]},
            "firstperson_lefthand":{"rotation":[0,90,-25],"translation":[1.13,2.55,1.13],"scale":[0.586,0.586,0.586]}
         },
         "elements":[{"from":[0,0,8],"to":[16,16,8],"faces":{
             "south":{"texture":"#surface","uv":[0,0,16,16]},
             "north":{"texture":"#surface","uv":[16,0,0,16]}
         }}]}
        """.formatted(key));
        Path definition=to.resolve("assets/minecraft/items/"+key+".json");
        Files.createDirectories(definition.getParent());
        Files.writeString(definition,"""
        {"model":{"type":"minecraft:select","property":"minecraft:display_context",
          "cases":[{"when":["firstperson_righthand","firstperson_lefthand"],
             "model":{"type":"minecraft:model","model":"minecraft:item/runefall/%s_hand"}}],
          "fallback":{"type":"minecraft:model","model":"minecraft:item/%s"}}}
        """.formatted(key,key));
    }
}
