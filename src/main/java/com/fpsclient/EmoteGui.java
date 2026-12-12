package com.fpsclient;

import java.io.IOException;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;

/** Emote picker. */
public class EmoteGui extends GuiScreen {
    private static final int PW = 220;

    private int px, py, ph;

    @Override
    public void initGui() {
        int n = Emotes.Emote.values().length;
        ph = 60 + n * 26 + 34;
        px = (width - PW) / 2;
        py = (height - ph) / 2;
    }

    private int rowY(int i) { return py + 56 + i * 26; }
    private int stopY() { return py + ph - 30; }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        FontRenderer fr = fontRendererObj;

        Ui.rrect(px - 1, py - 1, px + PW + 1, py + ph + 1, 9, 0x44FFFFFF);
        Ui.rrect(px, py, px + PW, py + ph, 8, Ui.BG);
        Ui.header(fr, px, py, PW, "EMOTES  -  walk while dancing");

        Emotes.Emote[] all = Emotes.Emote.values();
        for (int i = 0; i < all.length; i++) {
            boolean active = Emotes.current == all[i];
            Ui.button(fr, px + 12, rowY(i), PW - 24, 22, all[i].label,
                    Ui.hit(mx, my, px + 12, rowY(i), PW - 24, 22), active);
        }
        Ui.button(fr, px + 12, stopY(), PW - 24, 22, "Stop emote",
                Ui.hit(mx, my, px + 12, stopY(), PW - 24, 22), false);
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        if (btn != 0) return;
        Emotes.Emote[] all = Emotes.Emote.values();
        for (int i = 0; i < all.length; i++) {
            if (Ui.hit(mx, my, px + 12, rowY(i), PW - 24, 22)) {
                Emotes.start(all[i]);
                mc.displayGuiScreen(null);
                return;
            }
        }
        if (Ui.hit(mx, my, px + 12, stopY(), PW - 24, 22)) {
            Emotes.stop();
            mc.displayGuiScreen(null);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
