package com.fpsclient;

import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiSelectWorld;

/** Title screen: blurred wallpaper, one small centred panel with the logo ring and two buttons. */
public class AbdoMainMenu extends ArfaScreen {
    private static final int PW = 100, PH = 112, BW = 76, BH = 13;
    private static final String[] MAIN = {"SINGLEPLAYER", "MULTIPLAYER"};
    private final float[] hover = new float[5];

    private int px() { return vw / 2 - PW / 2; }
    private int py() { return VH / 2 - PH / 2 - 4; }
    private int bx() { return vw / 2 - BW / 2; }
    private int by(int i) { return py() + 74 + i * (BH + 5); }
    private int ix(int i) { return vw - 8 - (3 - i) * 21; }

    @Override
    protected void render(int mx, int my, float pt) {
        float t = time();
        float in = Math.max(0F, Math.min(1F, t / 0.6F));
        int cx = vw / 2;

        // brand, top left
        Ui.logo(7, 6, 12);
        Gfx.text("ARFA CLIENT", 24, 13, 8F, 0xFFFFFFFF);

        // small icon buttons, top right: options, mods, quit
        int[] icon = {23, 20, 22};
        for (int i = 0; i < 3; i++) {
            boolean over = Ui.hit(mx, my, ix(i), 6, 18, 16);
            hover[2 + i] += ((over ? 1F : 0F) - hover[2 + i]) * 0.3F;
            box(ix(i), 6, 18, 16, hover[2 + i], false);
            Gfx.icon(icon[i], ix(i) + 4, 8, 12, 0xFFFFFFFF);
        }

        // panel
        int yoff = (int) ((1F - in) * 8F);
        int x = px(), y = py() + yoff;
        Ui.rrect(x, y, x + PW, y + PH, 8, Ui.alpha(0xC0101016, in));

        // logo ring
        int ly = y + 36;
        Ui.circle(cx, ly, 24, Ui.alpha(0xFFB04DFF, in));
        Ui.circle(cx, ly, 22, Ui.alpha(0xFF101016, in));
        double a = t * 1.1;
        Ui.circle(cx + (int) (Math.cos(a) * 23), ly + (int) (Math.sin(a) * 23), 4, Ui.alpha(0xFF101016, in));
        Ui.logo(cx - 15, ly - 15, 30);

        for (int i = 0; i < MAIN.length; i++) {
            boolean over = Ui.hit(mx, my, bx(), by(i) + yoff, BW, BH);
            hover[i] += ((over ? 1F : 0F) - hover[i]) * 0.3F;
            box(bx(), by(i) + yoff, BW, BH, hover[i], false);
            Gfx.textC(MAIN[i], cx, by(i) + yoff + BH / 2F, 5.8F, 0xFFFFFFFF);
        }

        Gfx.text("ARFA CLIENT 1.8.9 (v2.0)", 8, VH - 8, 5.2F, 0x99FFFFFF);
        Gfx.textR("Copyright Mojang AB. Do not distribute!", vw - 8, VH - 8, 5.2F, 0x99FFFFFF);
    }

    @Override
    protected void press(int mx, int my, int btn) {
        if (btn != 0) return;
        for (int i = 0; i < MAIN.length; i++) {
            if (Ui.hit(mx, my, bx(), by(i), BW, BH)) {
                mc.displayGuiScreen(i == 0 ? new GuiSelectWorld(this) : new GuiMultiplayer(this));
                return;
            }
        }
        if (Ui.hit(mx, my, ix(0), 6, 18, 16)) mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings));
        else if (Ui.hit(mx, my, ix(1), 6, 18, 16)) mc.displayGuiScreen(new SettingsGui());
        else if (Ui.hit(mx, my, ix(2), 6, 18, 16)) mc.shutdown();
    }

    @Override
    protected void keyTyped(char c, int key) {
        // ESC does nothing on the title screen
    }
}
