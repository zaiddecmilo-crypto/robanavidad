package net.xmcstudio.robanavidad.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Formas redondeadas para el HUD "profesional". */
public final class GuiUtil {
    public static int argb(int rgb, float alpha) {
        int a = Math.max(0, Math.min(255, (int) (alpha * 255)));
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    /** Rectángulo con esquinas redondeadas (r = h/2 da una píldora). */
    public static void fillRound(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int row = 0; row < h; row++) {
            double d = 0;
            if (row < r) d = r - (row + 0.5);
            else if (row >= h - r) d = (row + 0.5) - (h - r);
            int inset = d > 0 ? (int) Math.round(r - Math.sqrt(Math.max(0, r * r - d * d))) : 0;
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    public static void fillCircle(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int row = 0; row < 2 * r; row++) {
            double dy = row + 0.5 - r;
            int half = (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy)));
            if (half > 0) g.fill(cx - half, cy - r + row, cx + half, cy - r + row + 1, color);
        }
    }

    /** Dibuja una textura cuadrada recortada en círculo. */
    public static void blitCircle(GuiGraphics g, ResourceLocation tex, int cx, int cy, int r, int texSize) {
        int d = 2 * r;
        float k = texSize / (float) d;
        for (int row = 0; row < d; row++) {
            double dy = row + 0.5 - r;
            int half = (int) Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)));
            if (half <= 0) continue;
            int w = 2 * half;
            int uW = Math.max(1, Math.round(w * k));
            int vH = Math.max(1, Math.round(k));
            float u = (r - half) * k;
            float v = Math.min(texSize - vH, row * k);
            g.blit(tex, cx - half, cy - r + row, w, 1, u, v, uW, vH, texSize, texSize);
        }
    }

    private GuiUtil() {}
}
