package com.fpsclient;

import java.io.IOException;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.renderer.GlStateManager;

/** Clean title screen: dark soft background, one centred panel with the logo ring and two buttons. */
public class AbdoMainMenu extends GuiScreen {
    private static final int PW = 180, PH = 168;
    private static final int BW = 128, BH = 17;
    private static final String[] MAIN = {"SINGLEPLAYER", "MULTIPLAYER"};

    private final long opened = Minecraft.getSystemTime();
    private final float[] hover = new float[MAIN.length + 3];

    private int px() { return width / 2 - PW / 2; }
    private int py() { return height / 2 - PH / 2 - 4; }
    private int bx() { return width / 2 - BW / 2; }
    private int by(int i) { return py() + 104 + i * (BH + 7); }
    // small icon buttons, top right
    private int ix(int i) { return width - 8 - (3 - i) * 22; }

    private static float clamp01(float v) { return Math.max(0F, Math.min(1F, v)); }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        float t = (Minecraft.getSystemTime() - opened) / 1000F;
        FontRenderer fr = fontRendererObj;
        int cx = width / 2;
        float in = clamp01(t / 0.6F);

        // background: deep dark gradient + a few huge, very soft glows
        drawGradientRect(0, 0, width, height, 0xFF09090D, 0xFF14111A);
        glow((int) (width * (0.25F + 0.04F * Math.sin(t * 0.3F))), (int) (height * 0.35F), 130, 0xFF8B40F2);
        glow((int) (width * (0.78F + 0.04F * Math.cos(t * 0.25F))), (int) (height * 0.70F), 150, 0xFFE0662A);
        glow(cx, (int) (height * 0.5F), 110, 0xFF3A2A70);

        // top-left brand
        Ui.logo(8, 7, 14);
        fr.drawString("ARFA CLIENT", 26, 11, Ui.alpha(0xFFFFFFFF, in));

        // top-right icon buttons: options, mods, quit
        String[] icons = {"=", "M", "X"};
        for (int i = 0; i < 3; i++) {
            boolean over = Ui.hit(mx, my, ix(i), 6, 18, 16);
            hover[MAIN.length + i] += ((over ? 1F : 0F) - hover[MAIN.length + i]) * 0.3F;
            box(ix(i), 6, 18, 16, hover[MAIN.length + i]);
            fr.drawString(icons[i], ix(i) + (18 - fr.getStringWidth(icons[i])) / 2, 10, 0xFFFFFF);
        }

        // centre panel
        int yoff = (int) ((1F - in) * 10F);
        int x = px(), y = py() + yoff;
        Ui.rrect(x - 1, y - 1, x + PW + 1, y + PH + 1, 11, Ui.alpha(0x22FFFFFF, in));
        Ui.rrect(x, y, x + PW, y + PH, 10, Ui.alpha(0xEE101016, in));

        // logo ring
        int ly = y + 50;
        Ui.circle(cx, ly, 36, Ui.alpha(0xFFB04DFF, in));
        Ui.circle(cx, ly, 34, Ui.alpha(0xFF101016, in));
        // little gap in the ring that slowly turns
        double a = t * 1.2;
        int gx = cx + (int) (Math.cos(a) * 35), gy = ly + (int) (Math.sin(a) * 35);
        Ui.circle(gx, gy, 5, Ui.alpha(0xFF101016, in));
        Ui.logo(cx - 22, ly - 22, 44);

        // buttons
        for (int i = 0; i < MAIN.length; i++) {
            boolean over = Ui.hit(mx, my, bx(), by(i) + yoff, BW, BH);
            hover[i] += ((over ? 1F : 0F) - hover[i]) * 0.3F;
            box(bx(), by(i) + yoff, BW, BH, hover[i]);
            fr.drawString(MAIN[i], cx - fr.getStringWidth(MAIN[i]) / 2, by(i) + yoff + (BH - 8) / 2, 0xFFFFFF);
        }

        fr.drawString("ARFA CLIENT 1.8.9 (v2.0)", 6, height - 12, 0x77FFFFFF);
        String c = "Copyright Mojang AB. Do not distribute!";
        fr.drawString(c, width - 6 - fr.getStringWidth(c), height - 12, 0x77FFFFFF);
    }

    /** Outlined dark button; the outline turns bright on hover. */
    private static void box(int x, int y, int w, int h, float hv) {
        int edge = Ui.lerp(0xFF3A3A48, 0xFFFFFFFF, hv);
        int fill = Ui.lerp(0xFF171720, 0xFF262633, hv);
        Ui.rrect(x, y, x + w, y + h, 3, edge);
        Ui.rrect(x + 1, y + 1, x + w - 1, y + h - 1, 3, fill);
    }

    private static void glow(int cx, int cy, int r, int rgb) {
        for (int k = 0; k < 9; k++) {
            Ui.circle(cx, cy, (int) (r * (1F - k * 0.1F)), (0x07 << 24) | (rgb & 0xFFFFFF));
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        if (btn != 0) return;
        int yoff = 0;
        for (int i = 0; i < MAIN.length; i++) {
            if (Ui.hit(mx, my, bx(), by(i) + yoff, BW, BH)) {
                mc.displayGuiScreen(i == 0 ? new GuiSelectWorld(this) : new GuiMultiplayer(this));
                return;
            }
        }
        if (Ui.hit(mx, my, ix(0), 6, 18, 16)) mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings));
        else if (Ui.hit(mx, my, ix(1), 6, 18, 16)) mc.displayGuiScreen(new SettingsGui());
        else if (Ui.hit(mx, my, ix(2), 6, 18, 16)) mc.shutdown();
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        // ESC does nothing on the title screen
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
