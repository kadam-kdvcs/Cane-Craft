package org.kdvcs.canecraft.client.color;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TextureAverageColor
 *
 * 该工具类用于从 Minecraft 资源系统中读取指定纹理（Texture），
 * 计算其“视觉平均颜色”（Perceptual Average Color），并返回一个 ARGB 整数值。
 *
 * 本实现并非简单像素平均，而是进行了多项视觉层面的修正：
 * 1. 基于 Alpha 权重忽略透明像素；
 * 2. 可选中心裁剪，避免边缘噪声影响整体色调；
 * 3. 抑制高亮高光像素（Specular suppression），减少高光贴图污染；
 * 4. 在 Linear Color Space 中进行平均计算（sRGB → Linear → sRGB），
 *    使结果更符合真实视觉感知；
 * 5. 内置缓存机制，避免重复 IO 与图像解析开销。
 *
 * 该类适用于：
 * - 物品/方块 Tint 自动着色
 * - GUI 主色调提取（自动主题色）
 * - 流体颜色推导
 * - 动态粒子颜色生成
 * - JEI / GuideBook / HUD 视觉统一
 *
 * 开发者可在任意 Mod 中复用此类，只需提供 ResourceLocation，
 * 即可获得稳定且视觉一致的平均颜色结果。
 * 本类无实例化需求，设计为纯静态工具类。
 *
 * ---------------------------------------------------------------------
 *
 * This utility class computes a perceptual average color from a Minecraft
 * texture resource and returns it as an ARGB integer.
 *
 * Instead of performing a naive pixel average, this implementation applies
 * several visual corrections to produce artist-friendly and perceptually
 * accurate results:
 *
 * 1. Alpha-weighted sampling (transparent pixels ignored)
 * 2. Optional center cropping to avoid edge noise
 * 3. Specular highlight suppression to prevent bright pixels from skewing color
 * 4. Averaging performed in Linear color space (sRGB → Linear → sRGB)
 * 5. Built-in caching to minimize resource loading and image decoding cost
 *
 * Typical use cases include:
 * - Automatic item/block tint coloring
 * - GUI theme color extraction
 * - Fluid color derivation
 * - Particle color generation
 * - Visual consistency across JEI / guidebooks / HUD systems
 *
 * The class is designed as a reusable static utility and can be safely
 * integrated into other mods or rendering systems. Simply provide a
 * ResourceLocation pointing to a texture to obtain a stable average color.
 *
 * Thread-safe caching is used to ensure performance during repeated calls.
 */

public final class TextureAverageColor {

    private TextureAverageColor() {}

    private static final Map<ResourceLocation, Integer> CACHE = new ConcurrentHashMap<>();

    private static final int ALPHA_MIN = 8;
    private static final int STEP = 1;

    private static final boolean CROP_CENTER = true;
    private static final double CROP_RATIO = 0.5;

    private static final boolean SUPPRESS_SPECULAR = true;
    private static final int SPECULAR_LUM_CUTOFF = 248; // 245-252

    private static final int FALLBACK = 0xFFFFFFFF;

    public static int computeAverageColor(ResourceLocation textureRl) {
        return computeAverageColor(Minecraft.getInstance().getResourceManager(), textureRl);
    }

    public static int computeAverageColor(ResourceManager rm, ResourceLocation textureRl) {
        Integer cached = CACHE.get(textureRl);
        if (cached != null) return cached;

        int color = computeAverageColorInternal(rm, textureRl);
        CACHE.put(textureRl, color);
        return color;
    }

    public static void clearCache() {
        CACHE.clear();
    }

    private static int computeAverageColorInternal(ResourceManager rm, ResourceLocation textureRl) {
        ResourceLocation file = new ResourceLocation(
                textureRl.getNamespace(),
                "textures/" + textureRl.getPath() + ".png"
        );

        try {
            Resource res = rm.getResource(file).orElse(null);
            if (res == null) return FALLBACK;

            try (InputStream in = res.open()) {
                BufferedImage img = ImageIO.read(in);
                if (img == null) return FALLBACK;

                int w = img.getWidth();
                int h = img.getHeight();
                if (w <= 0 || h <= 0) return FALLBACK;

                int x0 = 0, y0 = 0, x1 = w, y1 = h;
                if (CROP_CENTER) {
                    int cw = (int) Math.max(1, Math.round(w * CROP_RATIO));
                    int ch = (int) Math.max(1, Math.round(h * CROP_RATIO));
                    x0 = (w - cw) / 2;
                    y0 = (h - ch) / 2;
                    x1 = x0 + cw;
                    y1 = y0 + ch;
                }

                double lr = 0.0, lg = 0.0, lb = 0.0;
                double wsum = 0.0;

                for (int y = y0; y < y1; y += STEP) {
                    for (int x = x0; x < x1; x += STEP) {
                        int argb = img.getRGB(x, y);
                        int a = (argb >>> 24) & 0xFF;
                        if (a < ALPHA_MIN) continue;

                        int rr = (argb >>> 16) & 0xFF;
                        int gg = (argb >>> 8) & 0xFF;
                        int bb = argb & 0xFF;

                        if (SUPPRESS_SPECULAR) {
                            int lum = (rr * 54 + gg * 183 + bb * 19) >> 8;
                            if (lum >= SPECULAR_LUM_CUTOFF) continue;
                        }

                        double wa = a / 255.0;

                        // sRGB -> linear
                        double rLin = srgbToLinear(rr / 255.0);
                        double gLin = srgbToLinear(gg / 255.0);
                        double bLin = srgbToLinear(bb / 255.0);

                        lr += rLin * wa;
                        lg += gLin * wa;
                        lb += bLin * wa;
                        wsum += wa;
                    }
                }

                if (wsum <= 1e-9) {
                    lr = lg = lb = 0.0;
                    wsum = 0.0;

                    for (int y = 0; y < h; y += STEP) {
                        for (int x = 0; x < w; x += STEP) {
                            int argb = img.getRGB(x, y);
                            int a = (argb >>> 24) & 0xFF;
                            if (a < ALPHA_MIN) continue;

                            int rr = (argb >>> 16) & 0xFF;
                            int gg = (argb >>> 8) & 0xFF;
                            int bb = argb & 0xFF;

                            double wa = a / 255.0;

                            lr += srgbToLinear(rr / 255.0) * wa;
                            lg += srgbToLinear(gg / 255.0) * wa;
                            lb += srgbToLinear(bb / 255.0) * wa;
                            wsum += wa;
                        }
                    }
                }

                if (wsum <= 1e-9) return FALLBACK;

                double rLinAvg = lr / wsum;
                double gLinAvg = lg / wsum;
                double bLinAvg = lb / wsum;

                int rOut = clamp255((int) Math.round(linearToSrgb(rLinAvg) * 255.0));
                int gOut = clamp255((int) Math.round(linearToSrgb(gLinAvg) * 255.0));
                int bOut = clamp255((int) Math.round(linearToSrgb(bLinAvg) * 255.0));

                return (0xFF << 24) | (rOut << 16) | (gOut << 8) | bOut;
            }
        } catch (Exception e) {
            return FALLBACK;
        }
    }

    private static double srgbToLinear(double c) {
        if (c <= 0.04045) return c / 12.92;
        return Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static double linearToSrgb(double c) {
        c = Math.max(0.0, Math.min(1.0, c));
        if (c <= 0.0031308) return c * 12.92;
        return 1.055 * Math.pow(c, 1.0 / 2.4) - 0.055;
    }

    private static int clamp255(int v) {
        return v < 0 ? 0 : Math.min(v, 255);
    }
}
