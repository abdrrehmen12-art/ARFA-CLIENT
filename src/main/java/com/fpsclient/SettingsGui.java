package com.fpsclient;

import java.io.IOException;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;

/** Main ARFA Client menu. */
public class SettingsGui extends GuiScreen {
    private static final int PW = 260, PH = 280;
    private static final String[] NAMES = {
            "FPS counter", "CPS counter", "Keystrokes", "Own nametag", "Toggle sprint", "No hurt cam", "1.7 animations", "Hide far entities"};
    private static final String[] BUTTONS = {"Edit HUD", "Emotes", "FPS boost"};

    private int px, py;
    private boolean boosted = false;

    @Override
    public void initGui() {
        px = (width - PW) / 2;
        py = (height - PH) / 2;
    }

    private static boolean get(int i) {
        switch (i) {
            case 0: return Settings.showFps;
            case 1: return Settings.showCps;
            case 2: return Settings.keystrokes;
            case 3: return Settings.ownNametag;
            case 4: return Settings.toggleSprint;
            case 5: return Settings.noHurtCam;
            case 6: return Settings.oldAnimations;
            default: return Settings.cullEntities;
        }
    }

    private static void flip(int i) {
        switch (i) {
            case 0: Settings.showFps = !Settings.showFps; break;
            case 1: Settings.showCps = !Settings.showCps; break;
            case 2: Settings.keystrokes = !Settings.keystrokes; break;
            case 3: Settings.ownNametag = !Settings.ownNametag; break;
            case 4: Settings.toggleSprint = !Settings.toggleSprint; break;
            case 5: Settings.noHurtCam = !Settings.noHurtCam; break;
            case 6: Settings.oldAnimations = !Settings.oldAnimations; break;
            default: Settings.cullEntities = !Settings.cullEntities; break;
        }
        Settings.save();
    }

    private int rowY(int i) { return py + 56 + i * 22; }
    private int btnW() { return (PW - 24 - 12) / 3; }
    private int btnX(int i) { return px + 12 + i * (btnW() + 6); }
    private int btnY() { return py + PH - 34; }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        FontRenderer fr = fontRendererObj;

        Ui.rrect(px - 1, py - 1, px + PW + 1, py + PH + 1, 9, 0x44FFFFFF); // soft border
        Ui.rrect(px, py, px + PW, py + PH, 8, Ui.BG);
        Ui.header(fr, px, py, PW, "CLIENT  -  1.8.9");

        for (int i = 0; i < NAMES.length; i++) {
            int y = rowY(i);
            boolean hover = Ui.hit(mx, my, px + 8, y - 4, PW - 16, 20);
            if (hover) Ui.rrect(px + 8, y - 4, px + PW - 8, y + 16, 4, 0x18FFFFFF);
            fr.drawString(NAMES[i], px + 16, y + 2, 0xFFFFFF);
            Ui.toggle(px + PW - 16 - 26, y, get(i));
        }

        for (int i = 0; i < 3; i++) {
            String label = (i == 2 && boosted) ? "Applied!" : BUTTONS[i];
            Ui.button(fr, btnX(i), btnY(), btnW(), 22, label,
                    Ui.hit(mx, my, btnX(i), btnY(), btnW(), 22), i == 0);
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        if (btn != 0) return;
        for (int i = 0; i < NAMES.length; i++) {
            if (Ui.hit(mx, my, px + 8, rowY(i) - 4, PW - 16, 20)) {
                flip(i);
                return;
            }
        }
        for (int i = 0; i < 3; i++) {
            if (!Ui.hit(mx, my, btnX(i), btnY(), btnW(), 22)) continue;
            if (i == 0) mc.displayGuiScreen(new HudEditorGui());
            else if (i == 1) mc.displayGuiScreen(new EmoteGui());
            else { BoostTweaks.apply(); boosted = true; }
            return;
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
