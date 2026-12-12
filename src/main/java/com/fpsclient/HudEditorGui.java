package com.fpsclient;

import java.io.IOException;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;

/** Drag HUD elements around, select one and resize it. */
public class HudEditorGui extends GuiScreen {
    private int selected = -1;
    private int dragging = -1;
    private int grabX, grabY;

    private int bx(int i) { return width / 2 - 138 + i * 70; }
    private int by() { return height - 32; }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        Gui.drawRect(0, 0, width, height, 0x88000000);
        FontRenderer fr = fontRendererObj;

        for (int id = 0; id < Hud.COUNT; id++) {
            float s = Settings.scale[id];
            int w = (int) (Hud.width(mc, id) * s), h = (int) (Hud.height(id) * s);
            Hud.drawAt(mc, id);
            boolean hover = Ui.hit(mx, my, Settings.x[id], Settings.y[id], w, h);
            int c = id == selected ? Ui.ACCENT : (hover ? 0xFFFFFFFF : 0x66FFFFFF);
            Ui.outline(Settings.x[id] - 2, Settings.y[id] - 2, Settings.x[id] + w + 2, Settings.y[id] + h + 2, c);
            if (!Hud.enabled(id)) {
                fr.drawString(Hud.NAMES[id] + " (off)", Settings.x[id], Settings.y[id] + h + 4, 0x888888);
            }
        }

        String hint = "Drag elements to move them. Click one, then use Scale.";
        int tw = fr.getStringWidth(hint);
        Ui.rrect(width / 2 - tw / 2 - 10, 10, width / 2 + tw / 2 + 10, 32, 5, Ui.BG);
        fr.drawString(hint, width / 2 - tw / 2, 17, 0xFFFFFF);

        String[] labels = {"Scale -", "Scale +", "Reset", "Done"};
        for (int i = 0; i < 4; i++) {
            Ui.button(fr, bx(i), by(), 64, 20, labels[i], Ui.hit(mx, my, bx(i), by(), 64, 20), i == 3);
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        if (btn != 0) return;
        for (int i = 0; i < 4; i++) {
            if (!Ui.hit(mx, my, bx(i), by(), 64, 20)) continue;
            if (i == 0 && selected >= 0) Settings.scale[selected] = Math.max(0.5F, round(Settings.scale[selected] - 0.1F));
            if (i == 1 && selected >= 0) Settings.scale[selected] = Math.min(2.0F, round(Settings.scale[selected] + 0.1F));
            if (i == 2) { Settings.resetLayout(); selected = -1; }
            if (i == 3) { Settings.save(); mc.displayGuiScreen(new SettingsGui()); }
            return;
        }
        // topmost (last drawn) element under the cursor
        for (int id = Hud.COUNT - 1; id >= 0; id--) {
            int w = (int) (Hud.width(mc, id) * Settings.scale[id]);
            int h = (int) (Hud.height(id) * Settings.scale[id]);
            if (Ui.hit(mx, my, Settings.x[id], Settings.y[id], w, h)) {
                selected = id;
                dragging = id;
                grabX = mx - Settings.x[id];
                grabY = my - Settings.y[id];
                return;
            }
        }
        selected = -1;
    }

    private static float round(float v) {
        return Math.round(v * 10F) / 10F;
    }

    @Override
    protected void mouseClickMove(int mx, int my, int btn, long time) {
        if (dragging < 0) return;
        int w = (int) (Hud.width(mc, dragging) * Settings.scale[dragging]);
        int h = (int) (Hud.height(dragging) * Settings.scale[dragging]);
        Settings.x[dragging] = Math.max(0, Math.min(width - w, mx - grabX));
        Settings.y[dragging] = Math.max(0, Math.min(height - h, my - grabY));
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        dragging = -1;
        Settings.save();
    }

    @Override
    public void onGuiClosed() {
        Settings.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
