package com.fpsclient;

import java.io.IOException;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;

/** ARFA Client menu: tabs (HUD, Gameplay, Cosmetics, Performance) with a card per mod. */
public class SettingsGui extends GuiScreen {
    private static final int PW = 372, PH = 214;
    private static final int CW = 112, CH = 44, GAP = 6;

    private static final String[] TABS = {"HUD", "Gameplay", "Cosmetics", "Performance"};

    // card ids: 0-9 toggles, 100+ are actions
    private static final int A_HUD = 100, A_EMOTES = 101, A_BOOST = 102;

    private static final String[] NAMES = {
            "FPS counter", "CPS counter", "Keystrokes", "Toggle sprint", "1.7 animations",
            "No hurt cam", "Own nametag", "ARFA logos", "ARFA cape", "Hide far entities"};
    private static final String[] DESCS = {
            "Frames per second", "Clicks per second", "WASD and mouse keys", "Always sprint",
            "Block-hit swing", "No damage shake", "Name over your head", "See other ARFA users",
            "Your custom cape", "Skip distant mobs"};

    /** Cards per tab (ids). */
    private static final int[][] TAB_CARDS = {
            {0, 1, 2, A_HUD},
            {3, 4, 5},
            {6, 7, 8, A_EMOTES},
            {9, A_BOOST}};

    private static int lastTab = 0;
    private int px, py;
    private boolean boosted = false;

    @Override
    public void initGui() {
        px = (width - PW) / 2;
        py = Math.max(4, (height - PH) / 2);
    }

    // ---- state ----

    private static boolean get(int id) {
        switch (id) {
            case 0: return Settings.showFps;
            case 1: return Settings.showCps;
            case 2: return Settings.keystrokes;
            case 3: return Settings.toggleSprint;
            case 4: return Settings.oldAnimations;
            case 5: return Settings.noHurtCam;
            case 6: return Settings.ownNametag;
            case 7: return Settings.onlineLogos;
            case 8: return Settings.customCape;
            default: return Settings.cullEntities;
        }
    }

    private static void flip(int id) {
        switch (id) {
            case 0: Settings.showFps = !Settings.showFps; break;
            case 1: Settings.showCps = !Settings.showCps; break;
            case 2: Settings.keystrokes = !Settings.keystrokes; break;
            case 3: Settings.toggleSprint = !Settings.toggleSprint; break;
            case 4: Settings.oldAnimations = !Settings.oldAnimations; break;
            case 5: Settings.noHurtCam = !Settings.noHurtCam; break;
            case 6: Settings.ownNametag = !Settings.ownNametag; break;
            case 7: Settings.onlineLogos = !Settings.onlineLogos; break;
            case 8: Settings.customCape = !Settings.customCape; break;
            default: Settings.cullEntities = !Settings.cullEntities; break;
        }
        Settings.save();
    }

    // ---- layout ----

    private int tabX(int i) {
        int x = px + 12;
        for (int k = 0; k < i; k++) x += fontRendererObj.getStringWidth(TABS[k]) + 20 + 4;
        return x;
    }
    private int tabW(int i) { return fontRendererObj.getStringWidth(TABS[i]) + 20; }
    private int tabY() { return py + 56; }

    private int cardX(int slot) { return px + 12 + (slot % 3) * (CW + GAP); }
    private int cardY(int slot) { return py + 86 + (slot / 3) * (CH + GAP); }

    private String name(int id) {
        switch (id) {
            case A_HUD: return "Edit HUD";
            case A_EMOTES: return "Emotes";
            case A_BOOST: return boosted ? "FPS boost applied" : "Apply FPS boost";
            default: return NAMES[id];
        }
    }

    private String desc(int id) {
        switch (id) {
            case A_HUD: return "Move and resize";
            case A_EMOTES: return "Pick an emote";
            case A_BOOST: return "Best video settings";
            default: return DESCS[id];
        }
    }

    // ---- drawing ----

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        FontRenderer fr = fontRendererObj;

        Ui.rrect(px - 1, py - 1, px + PW + 1, py + PH + 1, 9, 0x44FFFFFF);
        Ui.rrect(px, py, px + PW, py + PH, 8, Ui.BG);
        Ui.header(fr, px, py, PW, "MODS  -  version 2.0");

        // tabs
        for (int i = 0; i < TABS.length; i++) {
            boolean on = i == lastTab;
            boolean hover = Ui.hit(mx, my, tabX(i), tabY(), tabW(i), 18);
            if (on) Ui.rrect(tabX(i), tabY(), tabX(i) + tabW(i), tabY() + 18, 9, Ui.ACCENT);
            else if (hover) Ui.rrect(tabX(i), tabY(), tabX(i) + tabW(i), tabY() + 18, 9, 0x22FFFFFF);
            fr.drawString(TABS[i], tabX(i) + 10, tabY() + 5, on ? 0xFFFFFF : 0xB8B8C8);
        }

        // cards
        int[] cards = TAB_CARDS[lastTab];
        for (int s = 0; s < cards.length; s++) {
            int id = cards[s], x = cardX(s), y = cardY(s);
            boolean hover = Ui.hit(mx, my, x, y, CW, CH);
            boolean action = id >= 100;
            boolean on = !action && get(id);

            Ui.rrect(x, y, x + CW, y + CH, 6, hover ? Ui.PANEL2_HOVER : Ui.PANEL2);
            if (on) Ui.rrect(x, y + 8, x + 2, y + CH - 8, 1, Ui.ACCENT); // active marker

            fr.drawString(fr.trimStringToWidth(name(id), CW - 16), x + 9, y + 8, 0xFFFFFF);
            fr.drawString(fr.trimStringToWidth(desc(id), CW - 16), x + 9, y + 20, Ui.MUTED);

            if (action) {
                String go = id == A_BOOST && boosted ? "Done" : "Open";
                fr.drawString(go + " >", x + CW - 9 - fr.getStringWidth(go + " >"), y + CH - 12, 0xC9A6FF);
            } else {
                Ui.toggle(x + CW - 9 - 26, y + CH - 18, on);
            }
        }

        fr.drawString("B emotes   X quick emote   Alt free look", px + 12, py + PH - 16, Ui.MUTED);
    }

    // ---- input ----

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        if (btn != 0) return;
        for (int i = 0; i < TABS.length; i++) {
            if (Ui.hit(mx, my, tabX(i), tabY(), tabW(i), 18)) { lastTab = i; return; }
        }
        int[] cards = TAB_CARDS[lastTab];
        for (int s = 0; s < cards.length; s++) {
            if (!Ui.hit(mx, my, cardX(s), cardY(s), CW, CH)) continue;
            int id = cards[s];
            if (id == A_HUD) mc.displayGuiScreen(new HudEditorGui());
            else if (id == A_EMOTES) mc.displayGuiScreen(new EmoteGui());
            else if (id == A_BOOST) { BoostTweaks.apply(); boosted = true; }
            else flip(id);
            return;
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
