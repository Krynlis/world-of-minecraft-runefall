import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.ForkJoinPool;
import java.util.zip.*;
import javax.imageio.ImageIO;

/** Quantize after the last resampling step. The renderer extrudes sprite boundaries. */
public class Cutout {
    static boolean item(ZipEntry e) {
        String n=e.getName();
        return n.endsWith(".png") && (n.startsWith("assets/minecraft/textures/item/")
            || n.startsWith("assets/minecraft/textures/trims/items/"));
    }

    static void bake(ZipFile zip, ZipEntry e, Path out) {
        try (InputStream stream=zip.getInputStream(e)) {
            BufferedImage src=ImageIO.read(stream);
            if (!src.getColorModel().hasAlpha()) return;
            int w=src.getWidth(), h=src.getHeight();
            int[] p=src.getRGB(0,0,w,h,null,0,w);
            int peak=0;
            boolean partial=false;
            for (int c:p) {
                int a=c>>>24;
                peak=Math.max(peak,a);
                partial |= a>0 && a<255;
            }
            if (!partial) return;
            int threshold=(peak+1)/2;
            for (int i=0;i<p.length;i++)
                p[i]=(p[i]>>>24)<threshold ? 0 : (p[i]|0xff000000);
            BufferedImage cut=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
            cut.setRGB(0,0,w,h,p,0,w);
            Path file=out.resolve(e.getName()).normalize();
            if (!file.startsWith(out)) throw new IOException("Invalid path");
            Files.createDirectories(file.getParent());
            ImageIO.write(cut,"png",file.toFile());
        } catch (IOException ex) { throw new UncheckedIOException(ex); }
    }

    public static void main(String[] args) throws Exception {
        ImageIO.setUseCache(false);
        try (ZipFile zip=new ZipFile(args[0]); ForkJoinPool workers=new ForkJoinPool(6)) {
            Path out=Path.of(args[1]).toAbsolutePath().normalize();
            Files.createDirectories(out);
            workers.submit(()->zip.stream().parallel().filter(Cutout::item)
                .forEach(e->bake(zip,e,out))).get();
        }
    }
}
