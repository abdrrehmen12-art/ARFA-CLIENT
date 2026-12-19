package com.fpsclient;

import java.io.IOException;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;

/** Emote picker: two-column grid plus a Stop button. */
public class EmoteGui extends GuiScreen {
    private static final int PW = 300, BW = 134, BH = 24, GAP = 6;

    private int px, py, ph;

    @Override
    public void initGui() {
        int rows = (Emotes.Emote.values().length + 1) / 2;
        ph = 58 + rows * (BH + GAP) + 34;
        px = (width - PW) / 2;
        py = Math.max(4, (height - ph) / 2);
    }

    private int cx(int i) { return px + 14 + (i % 2) * (BW + GAP + 4); }
    private int cy(int i) { return py + 56 + (i / 2) * (BH + GAP); }
    private int stopY() { return py + ph - 30; }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        FontRenderer fr = fontRendererObj;

        Ui.rrect(px - 1, py - 1, px + PW + 1, py + ph + 1, 9, 0x33FFFFFF);
        Ui.rrect(px, py, px + PW, py + ph, 8, Ui.BG);
        Ui.header(fr, px, py, PW, "EMOTES  -  walk while emoting");

        Emotes.Emote[] all = Emotes.Emote.values();
        for (int i = 0; i < all.length; i++) {
            boolean active = Emotes.current == all[i];
            Ui.button(fr, cx(i), cy(i), BW, BH, all[i].label, Ui.hit(mx, my, cx(i), cy(i), BW, BH), active);
        }
        Ui.button(fr, px + 14, stopY(), PW - 28, 22, "Stop emote",
                Ui.hit(mx, my, px + 14, stopY(), PW - 28, 22), false);
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        if (btn != 0) return;
        Emotes.Emote[] all = Emotes.Emote.values();
        for (int i = 0; i < all.length; i++) {
            if (Ui.hit(mx, my, cx(i), cy(i), BW, BH)) {
                Emotes.start(all[i]);
                mc.displayGuiScreen(null);
                return;
            }
        }
        if (Ui.hit(mx, my, px + 14, stopY(), PW - 28, 22)) {
            Emotes.stop();
            mc.displayGuiScreen(null);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
