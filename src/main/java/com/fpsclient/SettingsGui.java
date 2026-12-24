package com.fpsclient;

import java.io.IOException;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;

/** ARFA Client menu: tabs (HUD, Gameplay, Cosmetics, Performance) with a card per mod. */
public class SettingsGui extends GuiScreen {
    private static final int PW = 400, PH = 240;
    private static final int GAP = 6;

    private static final String[] TABS = {"HUD", "Info", "Gameplay", "Cosmetics", "Performance"};

    // card ids: 0-9 toggles, 100+ are actions
    private static final int A_HUD = 100, A_EMOTES = 101, A_BOOST = 102;

    private static final String[] NAMES = {
            "FPS counter", "CPS counter", "Keystrokes", "Toggle sprint", "1.7 animations",
            "No hurt cam", "Own nametag", "ARFA logos", "ARFA cape", "Hide far entities",
            "Coordinates", "Ping", "Armor status", "Zoom (hold C)", "Fullbright",
            "Clock", "Potion effects", "Custom crosshair"};
    private static final String[] DESCS = {
            "Frames per second", "Clicks per second", "WASD and mouse keys", "Always sprint",
            "Block-hit swing", "No damage shake", "Name over your head", "See other ARFA users",
            "Your custom cape", "Skip distant mobs",
            "XYZ and direction", "Server latency", "Armor on screen", "Look closer", "Max brightness",
            "Time of day", "Active effects", "ARFA crosshair"};

    /** Cards per tab (ids). */
    private static final int[][] TAB_CARDS = {
            {0, 1, 2, A_HUD},
            {10, 11, 12, 15, 16},
            {3, 4, 5, 13, 17},
            {6, 7, 8, A_EMOTES},
            {9, 14, A_BOOST}};

    private static int lastTab = 0;
    private int px, py;
    private boolean boosted = false;
    private final float[] tabHover = new float[5];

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
            case 10: return Settings.showCoords;
            case 11: return Settings.showPing;
            case 12: return Settings.armorHud;
            case 13: return Settings.zoom;
            case 14: return Settings.fullbright;
            case 15: return Settings.showClock;
            case 16: return Settings.showPotions;
            case 17: return Settings.customCrosshair;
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
            case 10: Settings.showCoords = !Settings.showCoords; break;
            case 11: Settings.showPing = !Settings.showPing; break;
            case 12: Settings.armorHud = !Settings.armorHud; break;
            case 13: Settings.zoom = !Settings.zoom; break;
            case 14: Settings.fullbright = !Settings.fullbright; break;
            case 15: Settings.showClock = !Settings.showClock; break;
            case 16: Settings.showPotions = !Settings.showPotions; break;
            case 17: Settings.customCrosshair = !Settings.customCrosshair; break;
            default: Settings.cullEntities = !Settings.cullEntities; break;
        }
        Settings.save();
    }

    // ---- layout ----

    private static final int SIDE = 96;           // sidebar width
    private static final int CW2 = 134, CH2 = 48;  // card size

    private int tabY(int i) { return py + 58 + i * 24; }
    private int cardX(int slot) { return px + SIDE + 14 + (slot % 2) * (CW2 + GAP); }
    private int cardY(int slot) { return py + 58 + (slot / 2) * (CH2 + GAP); }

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

        Ui.rrect(px - 1, py - 1, px + PW + 1, py + PH + 1, 9, 0x33FFFFFF);
        Ui.rrect(px, py, px + PW, py + PH, 8, Ui.BG);
        Ui.header(fr, px, py, PW, "MODS");

        // sidebar
        Gui.drawRect(px + SIDE + 4, py + 54, px + SIDE + 5, py + PH - 24, 0x18FFFFFF);
        for (int i = 0; i < TABS.length; i++) {
            boolean on = i == lastTab;
            boolean hover = Ui.hit(mx, my, px + 10, tabY(i), SIDE - 8, 20);
            tabHover[i] += ((hover || on ? 1F : 0F) - tabHover[i]) * 0.3F;
            int col = Ui.lerp(0x00000000, on ? Ui.ACCENT : 0xFF2A2A3A, tabHover[i]);
            if (tabHover[i] > 0.02F) Ui.rrect(px + 10, tabY(i), px + SIDE - 2, tabY(i) + 20, 5, Ui.alpha(col, tabHover[i]));
            fr.drawString(TABS[i], px + 20, tabY(i) + 6, on ? 0xFFFFFF : 0xB8B8C8);
        }

        // cards
        int[] cards = TAB_CARDS[lastTab];
        for (int s = 0; s < cards.length; s++) {
            int id = cards[s], x = cardX(s), y = cardY(s);
            boolean hover = Ui.hit(mx, my, x, y, CW2, CH2);
            boolean action = id >= 100;
            boolean on = !action && get(id);

            Ui.rrect(x, y, x + CW2, y + CH2, 6, hover ? Ui.PANEL2_HOVER : Ui.PANEL2);
            if (on) Ui.rrect(x, y + 10, x + 2, y + CH2 - 10, 1, Ui.ACCENT);

            fr.drawString(fr.trimStringToWidth(name(id), CW2 - 16), x + 10, y + 9, 0xFFFFFF);
            fr.drawString(fr.trimStringToWidth(desc(id), CW2 - 16), x + 10, y + 21, Ui.MUTED);

            if (action) {
                String go = id == A_BOOST && boosted ? "Done" : "Open";
                fr.drawString(go + " >", x + CW2 - 10 - fr.getStringWidth(go + " >"), y + CH2 - 13, 0xC9A6FF);
            } else {
                Ui.toggle(x + CW2 - 10 - 26, y + CH2 - 19, on);
            }
        }

        // footer
        Gui.drawRect(px + 12, py + PH - 22, px + PW - 12, py + PH - 21, 0x18FFFFFF);
        fr.drawString("B emotes  X emote  C zoom  Alt free look", px + 12, py + PH - 14, Ui.MUTED);
        String v = "v2.0";
        fr.drawString(v, px + PW - 12 - fr.getStringWidth(v), py + PH - 14, Ui.MUTED);
    }

    // ---- input ----

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        if (btn != 0) return;
        for (int i = 0; i < TABS.length; i++) {
            if (Ui.hit(mx, my, px + 10, tabY(i), SIDE - 8, 20)) { lastTab = i; return; }
        }
        int[] cards = TAB_CARDS[lastTab];
        for (int s = 0; s < cards.length; s++) {
            if (!Ui.hit(mx, my, cardX(s), cardY(s), CW2, CH2)) continue;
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
