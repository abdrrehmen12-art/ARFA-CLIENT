package com.fpsclient;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiSelectWorld;

/**
 * Title screen, Silent-Client style: purple-tinted blurred wallpaper, big logo and title,
 * three wide dark buttons, a row of small icon buttons, account chip top-left, news card bottom-right.
 */
public class AbdoMainMenu extends ArfaScreen {
    private static final int BW = 150, BH = 17, IS = 18, IGAP = 6;
    private static final String[] MAIN = {"SINGLEPLAYER", "MULTIPLAYER", "ARFA MODS"};
    private static final String[] ROW = {"SKINS", "EMOTES", "EDIT HUD", "OPTIONS", "QUIT"};
    private static final int[] ROW_ICON = {6, 19, 18, 23, 22};
    private final float[] hover = new float[MAIN.length + ROW.length];

    private int bx() { return vw / 2 - BW / 2; }
    private int by(int i) { return 112 + i * (BH + 4); }
    private int rx(int i) { return vw / 2 - (ROW.length * IS + (ROW.length - 1) * IGAP) / 2 + i * (IS + IGAP); }
    private static final int RY = 182;

    private static void pill(int x, int y, int w, int h, float hv) {
        Ui.rrect(x, y, x + w, y + h, 5, Ui.lerp(0xE6262838, 0xF2383B54, hv));
    }

    @Override
    protected void render(int mx, int my, float pt) {
        float t = time();
        float in = Math.max(0F, Math.min(1F, t / 0.6F));
        int cx = vw / 2;

        // purple tint over the blurred wallpaper
        Gui.drawRect(0, 0, vw, VH / 2, 0x609B4DFF);
        Gui.drawRect(0, VH / 2, vw, VH, 0x30B07CFF);

        // account chip, top left
        Ui.rrect(8, 7, 108, 29, 6, 0xE6262838);
        Ui.logo(12, 10, 16);
        Gfx.text(mc.getSession().getUsername(), 33, 15, 6.4F, 0xFFFFFFFF);
        Gfx.text("ARFA CLIENT", 33, 23, 4.6F, 0x88FFFFFF);

        // logo + title
        int yoff = (int) ((1F - in) * 8F);
        Ui.logo(cx - 24, 30 + yoff, 48);
        Gfx.textC("ARFA CLIENT", cx, 98 + yoff, 14F, Ui.alpha(0xFFFFFFFF, in));

        // wide buttons
        for (int i = 0; i < MAIN.length; i++) {
            boolean over = Ui.hit(mx, my, bx(), by(i), BW, BH);
            hover[i] += ((over ? 1F : 0F) - hover[i]) * 0.3F;
            pill(bx(), by(i) + yoff, BW, BH, hover[i]);
            Gfx.textC(MAIN[i], cx, by(i) + yoff + BH / 2F, 6.6F, 0xFFFFFFFF);
        }

        // icon row
        for (int i = 0; i < ROW.length; i++) {
            boolean over = Ui.hit(mx, my, rx(i), RY, IS, IS);
            hover[MAIN.length + i] += ((over ? 1F : 0F) - hover[MAIN.length + i]) * 0.3F;
            pill(rx(i), RY, IS, IS, hover[MAIN.length + i]);
            Gfx.icon(ROW_ICON[i], rx(i) + 3, RY + 3, 12, 0xFFFFFFFF);
            if (over) Gfx.textC(ROW[i], rx(i) + IS / 2F, RY + IS + 7, 5.2F, 0xFFFFFFFF);
        }

        // news card, bottom right
        int nw = 118, nh = 46, nx = vw - 8 - nw, ny = VH - 18 - nh;
        Ui.rrect(nx, ny, nx + nw, ny + nh, 6, 0xE61A1C28);
        Gfx.text("WHAT'S NEW", nx + 8, ny + 11, 7.4F, 0xFFC9A6FF);
        Gfx.text("ARFA CLIENT 2.0", nx + 8, ny + 22, 6F, 0xFFFFFFFF);
        Gfx.text("Custom skins, new menus,", nx + 8, ny + 31, 5F, 0x99FFFFFF);
        Gfx.text("emotes, zoom and more.", nx + 8, ny + 38, 5F, 0x99FFFFFF);

        Gfx.text("ARFA CLIENT 1.8.9 (v2.0)", 8, VH - 8, 5.2F, 0x99FFFFFF);
        Gfx.textC("MADE BY ARFA_1K", vw / 2F, VH - 8, 5.6F, 0xFFFFFFFF);
        Gfx.textR("Copyright Mojang AB. Do not distribute!", vw - 8, VH - 8, 5.2F, 0x99FFFFFF);
    }

    @Override
    protected void press(int mx, int my, int btn) {
        if (btn != 0) return;
        for (int i = 0; i < MAIN.length; i++) {
            if (!Ui.hit(mx, my, bx(), by(i), BW, BH)) continue;
            if (i == 0) mc.displayGuiScreen(new GuiSelectWorld(this));
            else if (i == 1) mc.displayGuiScreen(new GuiMultiplayer(this));
            else mc.displayGuiScreen(new SettingsGui());
            return;
        }
        for (int i = 0; i < ROW.length; i++) {
            if (!Ui.hit(mx, my, rx(i), RY, IS, IS)) continue;
            if (i == 0) mc.displayGuiScreen(new SkinGui());
            else if (i == 1) mc.displayGuiScreen(new EmoteGui());
            else if (i == 2) mc.displayGuiScreen(new HudEditorGui());
            else if (i == 3) mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings));
            else mc.shutdown();
            return;
        }
    }

    @Override
    protected void keyTyped(char c, int key) {
        // ESC does nothing on the title screen
    }
}
