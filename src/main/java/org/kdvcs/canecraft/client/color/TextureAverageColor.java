package org.kdvcs.canecraft.client.color;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;

public final class TextureAverageColor {

    private TextureAverageColor() {}

    public static int computeAverageColor(ResourceManager rm, ResourceLocation textureRl) {
        ResourceLocation file = new ResourceLocation(
                textureRl.getNamespace(),
                "textures/" + textureRl.getPath() + ".png"
        );

        try {
            Resource res = rm.getResource(file).orElse(null);
            if (res == null) return 0xFFFFFFFF;

            try (InputStream in = res.open()) {
                BufferedImage img = ImageIO.read(in);
                if (img == null) return 0xFFFFFFFF;

                long r = 0, g = 0, b = 0, n = 0;

                int w = img.getWidth();
                int h = img.getHeight();

                int step = 2;

                for (int y = 0; y < h; y += step) {
                    for (int x = 0; x < w; x += step) {
                        int argb = img.getRGB(x, y);
                        int a = (argb >>> 24) & 0xFF;
                        if (a < 32) continue;

                        int rr = (argb >>> 16) & 0xFF;
                        int gg = (argb >>> 8) & 0xFF;
                        int bb = argb & 0xFF;

                        int lum = (rr * 54 + gg * 183 + bb * 19) >> 8;

                        if (lum < 25) continue;
                        if (lum > 235) continue;

                        r += rr;
                        g += gg;
                        b += bb;
                        n++;
                    }
                }

                if (n <= 0) {
                    r = g = b = n = 0;
                    for (int y = 0; y < h; y += step) {
                        for (int x = 0; x < w; x += step) {
                            int argb = img.getRGB(x, y);
                            int a = (argb >>> 24) & 0xFF;
                            if (a < 32) continue;

                            int rr = (argb >>> 16) & 0xFF;
                            int gg = (argb >>> 8) & 0xFF;
                            int bb = argb & 0xFF;

                            r += rr;
                            g += gg;
                            b += bb;
                            n++;
                        }
                    }
                }

                if (n <= 0) return 0xFFFFFFFF;

                int rr = (int) (r / n);
                int gg = (int) (g / n);
                int bb = (int) (b / n);

                return (0xFF << 24) | (rr << 16) | (gg << 8) | bb;
            }
        } catch (Exception e) {
            return 0xFFFFFFFF;
        }
    }

    public static int computeAverageColor(ResourceLocation textureRl) {
        return computeAverageColor(Minecraft.getInstance().getResourceManager(), textureRl);
    }
}