package net.xmcstudio.robanavidad.client;

import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.FormattedCharSequence;
import net.xmcstudio.robanavidad.RobanavidadMod;

/** Misión (arriba a la derecha), subtítulos (sobre el inventario) y cartel de créditos. Estética "profesional". */
public final class HudOverlays {
    // ===== DATOS DEL CREADOR (cámbialos) =====
    public static final String CREATOR_NAME = "XMC Studio";
    public static final String CREDITS_PHRASE = "Si no lo descargaste ahí… te robaré la Navidad.";
    public static final String OFFICIAL_SITE = "xmcstudio.net";
    // la foto de perfil es assets/robanavidad_exe/textures/gui/creator_pfp.png (64x64)

    private static final String TAG = "ROBANAVIDAD.EXE";
    private static final int PINE = 0x10231C, PINE_DARK = 0x0C1814, RED = 0xD0453A, TEXT = 0xEDE6D8,
            GOLD = 0xF2D36B, ACCENT = 0xFF7A55, CREAM = 0xD9D2C2;
    private static final ResourceLocation ARROW = RobanavidadMod.id("textures/gui/arrow.png");
    private static final ResourceLocation ICON = RobanavidadMod.id("textures/gui/icon_gift.png");
    private static final ResourceLocation PORTRAIT = RobanavidadMod.id("textures/gui/portrait_robanavidad.png");
    private static final ResourceLocation PFP = RobanavidadMod.id("textures/gui/creator_pfp.png");

    // ------------------------------------------------------------------ MISIÓN
    public static void renderMission(GuiGraphics g, float pt, int sw, int sh) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || !ClientState.missionVisible || ClientState.objective.isEmpty()) return;
        Font font = mc.font;
        String shown = ClientState.objective + (ClientState.max > 0 ? " · " + ClientState.cur + "/" + ClientState.max : "");
        MutableComponent obj = Component.literal(shown).withStyle(Style.EMPTY.withBold(true).withColor(TEXT));
        int tw = font.width(obj);
        boolean arrow = ClientState.hasTarget;
        int arrowW = arrow ? 46 : 0;
        int circleD = 38, pillH = 28;
        int tagW = (int) (font.width(Component.literal(TAG).withStyle(Style.EMPTY.withBold(true))) * 0.75f) + 12;
        int pillW = Math.max(25 + tw + 14 + arrowW, 25 + tagW + 8);
        int pillX = sw - 10 - pillW;
        int cy = 12 + circleD / 2;
        int pillY = cy - pillH / 2;

        GuiUtil.fillRound(g, pillX, pillY, pillW, pillH, pillH / 2, GuiUtil.argb(PINE, 0.94f));
        // icono circular con aro de color
        GuiUtil.fillCircle(g, pillX, cy, circleD / 2, 0xFF000000 | RED);
        GuiUtil.fillCircle(g, pillX, cy, circleD / 2 - 3, 0xFF000000 | PINE_DARK);
        g.blit(ICON, pillX - 12, cy - 12, 24, 24, 0, 0, 32, 32, 32, 32);
        // etiqueta del add-on sobre el borde superior
        GuiUtil.fillRound(g, pillX + 22, pillY - 7, tagW, 12, 6, 0xFF000000 | RED);
        g.pose().pushPose();
        g.pose().translate(pillX + 28, pillY - 4.5f, 0);
        g.pose().scale(0.75f, 0.75f, 1f);
        g.drawString(font, Component.literal(TAG).withStyle(Style.EMPTY.withBold(true)), 0, 0, 0xFFF3EBDD, false);
        g.pose().popPose();
        // objetivo
        g.drawString(font, obj, pillX + 25, pillY + (pillH - 8) / 2 + 1, 0xFFFFFFFF, false);
        // flecha + distancia
        if (arrow) {
            double dx = ClientState.tx - mc.player.getX(), dz = ClientState.tz - mc.player.getZ();
            float targetYaw = (float) (Math.atan2(-dx, dz) * 180.0 / Math.PI);
            float rel = Mth.wrapDegrees(targetYaw - mc.player.getViewYRot(pt));
            int ax = pillX + pillW - arrowW + 8, ay = pillY + pillH / 2;
            g.pose().pushPose();
            g.pose().translate(ax, ay, 0);
            g.pose().mulPose(Axis.ZP.rotationDegrees(rel));
            g.blit(ARROW, -8, -8, 16, 16, 0, 0, 32, 32, 32, 32);
            g.pose().popPose();
            String dist = (int) Math.sqrt(dx * dx + dz * dz) + " m";
            g.drawString(font, Component.literal(dist).withStyle(Style.EMPTY.withBold(true)), pillX + pillW - 12 - font.width(dist), ay - 3, 0xFF000000 | GOLD, false);
        }
    }

    // ------------------------------------------------------------------ SUBTÍTULOS
    public static void renderSubtitle(GuiGraphics g, float pt, int sw, int sh) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || ClientState.subDuration <= 0 || ClientState.subText.isEmpty()) return;
        Font font = mc.font;
        int accent = 0xFF000000 | ClientState.subColor;

        // texto con palabras clave: *palabra* -> color + MAYÚSCULAS + negrita
        MutableComponent full = Component.empty();
        String[] parts = ClientState.subText.split("\\*", -1);
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].isEmpty()) continue;
            full.append(i % 2 == 1
                    ? Component.literal(parts[i].toUpperCase()).withStyle(Style.EMPTY.withBold(true).withColor(ACCENT))
                    : Component.literal(parts[i]).withStyle(Style.EMPTY.withColor(TEXT)));
        }

        int boxW = Math.min(sw - 90, 300);
        int portraitR = ClientState.subPortrait ? 22 : 0;
        int textX0 = portraitR > 0 ? 28 : 12;
        List<FormattedCharSequence> lines = font.split(full, boxW - textX0 - 12);
        int boxH = Math.max(34, lines.size() * 11 + 16);
        int totalW = boxW + portraitR;
        int left = (sw - totalW) / 2;
        int boxX = left + portraitR;
        int boxY = sh - 64 - boxH; // por encima de barra de vida/hambre y del inventario

        GuiUtil.fillRound(g, boxX, boxY, boxW, boxH, 12, GuiUtil.argb(PINE, 0.93f));
        if (portraitR > 0) {
            int cy = boxY + boxH / 2;
            GuiUtil.fillCircle(g, boxX, cy, portraitR, accent);
            GuiUtil.fillCircle(g, boxX, cy, portraitR - 3, 0xFF000000 | PINE_DARK);
            GuiUtil.blitCircle(g, PORTRAIT, boxX, cy, portraitR - 3, 64);
        }
        // etiqueta con el nombre
        MutableComponent name = Component.literal(ClientState.subSpeaker.toUpperCase()).withStyle(Style.EMPTY.withBold(true));
        int nameW = (int) (font.width(name) * 0.75f) + 12;
        GuiUtil.fillRound(g, boxX + textX0 - 6, boxY - 7, nameW, 12, 6, accent);
        g.pose().pushPose();
        g.pose().translate(boxX + textX0, boxY - 4.5f, 0);
        g.pose().scale(0.75f, 0.75f, 1f);
        g.drawString(font, name, 0, 0, 0xFF10231C, false);
        g.pose().popPose();

        // texto letra a letra
        int remaining = (int) ((ClientState.subAge + pt) * 1.6f) + 1;
        int y = boxY + 9;
        for (FormattedCharSequence line : lines) {
            MutableComponent part = Component.empty();
            final int rem = remaining;
            int[] count = {0};
            line.accept((idx, style, cp) -> {
                if (count[0] >= rem) return false;
                part.append(Component.literal(new String(Character.toChars(cp))).withStyle(style));
                count[0]++;
                return true;
            });
            remaining -= count[0];
            g.drawString(font, part, boxX + textX0, y, 0xFFFFFFFF, false);
            y += 11;
            if (remaining <= 0) break;
        }
    }

    // ------------------------------------------------------------------ CRÉDITOS (una sola vez)
    public static void renderCredits(GuiGraphics g, float pt, int sw, int sh) {
        Minecraft mc = Minecraft.getInstance();
        if (ClientState.creditsAge < 0) return;
        Font font = mc.font;
        float t = ClientState.creditsAge + pt;
        float a = Math.min(1f, t / 15f) * Math.min(1f, (ClientState.CREDITS_TICKS - t) / 20f);
        a = Mth.clamp(a, 0f, 1f);
        if (a <= 0.02f) return;

        g.fill(0, 0, sw, sh, GuiUtil.argb(0x0A1410, 0.55f * a));
        int pw = 290, ph = 150, px = (sw - pw) / 2, py = (sh - ph) / 2;
        GuiUtil.fillRound(g, px - 3, py - 3, pw + 6, ph + 6, 14, GuiUtil.argb(RED, a));
        GuiUtil.fillRound(g, px, py, pw, ph, 12, GuiUtil.argb(PINE, 0.98f * a));
        // cinta de bastón de caramelo arriba y abajo
        for (int x = 0; x < pw - 24; x += 8) {
            int col = (x / 8) % 2 == 0 ? RED : CREAM;
            g.fill(px + 12 + x, py + 8, px + 12 + Math.min(x + 8, pw - 24), py + 12, GuiUtil.argb(col, a));
            g.fill(px + 12 + x, py + ph - 12, px + 12 + Math.min(x + 8, pw - 24), py + ph - 8, GuiUtil.argb(col, a));
        }
        // nieve
        for (int i = 0; i < 26; i++) {
            float fx = (i * 47 % (pw - 20)) + 10 + Mth.sin(t * 0.05f + i) * 4f;
            float fy = ((t * (0.5f + (i % 4) * 0.15f) + i * 31) % (ph - 30)) + 15;
            int sx = px + (int) fx, sy = py + (int) fy;
            g.fill(sx, sy, sx + 1, sy + 1, GuiUtil.argb(0xDCE6E0, 0.8f * a));
            if (i % 5 == 0) { g.fill(sx - 1, sy, sx + 2, sy + 1, GuiUtil.argb(0xDCE6E0, 0.5f * a)); g.fill(sx, sy - 1, sx + 1, sy + 2, GuiUtil.argb(0xDCE6E0, 0.5f * a)); }
        }
        // foto de perfil
        int cx = px + 58, cy = py + ph / 2;
        GuiUtil.fillCircle(g, cx, cy, 36, GuiUtil.argb(GOLD, a));
        GuiUtil.fillCircle(g, cx, cy, 33, GuiUtil.argb(PINE_DARK, a));
        GuiUtil.blitCircle(g, PFP, cx, cy, 32, 64);

        if (a < 0.12f) return; // evita alfa de texto < 4/255
        int tx = px + 108;
        int ta = Math.max(1, (int) (a * 255)) << 24;
        g.drawString(font, "Este mod fue creado por:", tx, py + 24, ta | CREAM, false);
        textScaled(g, font, Component.literal(CREATOR_NAME).withStyle(Style.EMPTY.withBold(true)), tx, py + 36, 1.6f, ta | TEXT);
        g.drawString(font, "Página oficial de descarga:", tx, py + 62, ta | CREAM, false);
        textScaled(g, font, Component.literal(OFFICIAL_SITE).withStyle(Style.EMPTY.withBold(true)), tx, py + 74, 1.3f, ta | GOLD);
        int y = py + 100;
        for (FormattedCharSequence l : font.split(Component.literal(CREDITS_PHRASE).withStyle(Style.EMPTY.withItalic(true).withColor(ACCENT)), pw - 120)) {
            g.drawString(font, l, tx, y, ta | ACCENT, false);
            y += 10;
        }
    }

    private static void textScaled(GuiGraphics g, Font font, Component c, int x, int y, float s, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(s, s, 1f);
        g.drawString(font, c, 0, 0, color, false);
        g.pose().popPose();
    }

    private HudOverlays() {}
}
