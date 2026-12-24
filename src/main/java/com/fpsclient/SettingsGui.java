package com.fpsclient;

import java.io.IOException;

import org.lwjgl.input.Mouse;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;

/** ARFA mod menu: slim sidebar, search box, and a scrollable grid of outlined mod cards. */
public class SettingsGui extends GuiScreen {
    private static final int COLS = 3, CH = 26, GAP = 8, SIDE = 24;

    // toggle ids 0-17, actions 100+
    private static final int A_HUD = 100, A_EMOTES = 101, A_BOOST = 102;

    private static final String[] NAMES = {
            "FPS", "CPS", "Keystrokes", "Toggle Sprint", "1.7 Animations", "No Hurt Cam",
            "Own Nametag", "ARFA Logos", "ARFA Cape", "Hide Far Entities", "Coordinates", "Ping Display",
            "Armor HUD", "Zoom (hold C)", "Fullbright", "Clock", "Potion Effects", "Crosshair"};
    private static final String[] TAGS = {
            "FPS", "CPS", "KEY", "SPR", "1.7", "HIT", "TAG", "LOG", "CAP", "CUL",
            "XYZ", "PNG", "ARM", "ZM", "BRT", "CLK", "POT", "XH"};

    /** Card order on screen. */
    private static final int[] ORDER = {
            0, 1, 2, 10, 11, 12, 15, 16, 17, 3, 4, 5, 13, 14, 6, 7, 8, 9, A_HUD, A_EMOTES, A_BOOST};

    private int px, py, pw, ph;
    private float scroll = 0F;
    private boolean boosted = false;
    private String search = "";
    private boolean searchFocus = false;

    // touch / mouse drag scrolling
    private int pressX, pressY;
    private float scrollAtPress;
    private boolean pressing = false, dragged = false;

    @Override
    public void initGui() {
        pw = Math.min(width - 16, 440);
        ph = Math.min(height - 12, 236);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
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
            case 9: return Settings.cullEntities;
            case 10: return Settings.showCoords;
            case 11: return Settings.showPing;
            case 12: return Settings.armorHud;
            case 13: return Settings.zoom;
            case 14: return Settings.fullbright;
            case 15: return Settings.showClock;
            case 16: return Settings.showPotions;
            default: return Settings.customCrosshair;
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
            case 9: Settings.cullEntities = !Settings.cullEntities; break;
            case 10: Settings.showCoords = !Settings.showCoords; break;
            case 11: Settings.showPing = !Settings.showPing; break;
            case 12: Settings.armorHud = !Settings.armorHud; break;
            case 13: Settings.zoom = !Settings.zoom; break;
            case 14: Settings.fullbright = !Settings.fullbright; break;
            case 15: Settings.showClock = !Settings.showClock; break;
            case 16: Settings.showPotions = !Settings.showPotions; break;
            default: Settings.customCrosshair = !Settings.customCrosshair; break;
        }
        Settings.save();
    }

    private String name(int id) {
        switch (id) {
            case A_HUD: return "Edit HUD";
            case A_EMOTES: return "Emotes";
            case A_BOOST: return boosted ? "FPS Boost: done" : "FPS Boost";
            default: return NAMES[id];
        }
    }

    private String tag(int id) {
        switch (id) {
            case A_HUD: return "HUD";
            case A_EMOTES: return "EMO";
            case A_BOOST: return "MAX";
            default: return TAGS[id];
        }
    }

    // ---- layout ----

    private int[] visible() {
        int n = 0;
        int[] out = new int[ORDER.length];
        String q = search.toLowerCase();
        for (int id : ORDER) {
            if (q.isEmpty() || name(id).toLowerCase().contains(q)) out[n++] = id;
        }
        int[] r = new int[n];
        System.arraycopy(out, 0, r, 0, n);
        return r;
    }

    private int gridX() { return px + SIDE + 16; }
    private int gridY() { return py + 34; }
    private int gridW() { return pw - SIDE - 16 - 12; }
    private int gridH() { return ph - 34 - 8; }
    private int cardW() { return (gridW() - (COLS - 1) * GAP) / COLS; }
    private int cardX(int slot) { return gridX() + (slot % COLS) * (cardW() + GAP); }
    private int cardY(int slot) { return gridY() + (slot / COLS) * (CH + GAP) - (int) scroll; }
    private int contentH(int n) { return ((n + COLS - 1) / COLS) * (CH + GAP); }
    private float maxScroll(int n) { return Math.max(0F, contentH(n) - gridH()); }

    // ---- drawing ----

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        FontRenderer fr = fontRendererObj;

        // panel + slim sidebar
        Ui.rrect(px - 1, py - 1, px + pw + 1, py + ph + 1, 9, 0x33FFFFFF);
        Ui.rrect(px, py, px + pw, py + ph, 8, 0xF0121218);
        Ui.rrect(px + 5, py + 5, px + 5 + SIDE - 4, py + ph - 5, 6, 0xFF1A1A23);
        String[] side = {"X", "H", "E", "B"};
        for (int i = 0; i < side.length; i++) {
            int sy = sideY(i);
            boolean over = Ui.hit(mx, my, px + 7, sy, SIDE - 8, 16);
            if (over) Ui.rrect(px + 7, sy, px + 7 + SIDE - 8, sy + 16, 4, 0xFF2C2C3A);
            fr.drawString(side[i], px + 7 + (SIDE - 8 - fr.getStringWidth(side[i])) / 2, sy + 4, over ? 0xFFFFFF : 0x9A9AAE);
        }

        // title + search
        Ui.logo(px + SIDE + 14, py + 8, 16);
        fr.drawString("ARFA MODS", px + SIDE + 34, py + 12, 0xFFFFFF);
        int sw = 108, sx = px + pw - 12 - sw, sy = py + 9;
        Ui.rrect(sx, sy, sx + sw, sy + 15, 3, searchFocus ? 0xFFB04DFF : 0xFF2A2A36);
        Ui.rrect(sx + 1, sy + 1, sx + sw - 1, sy + 14, 3, 0xFF171720);
        String shown = search.isEmpty() && !searchFocus ? "Search..." : search + (searchFocus && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
        fr.drawString(fr.trimStringToWidth(shown, sw - 10), sx + 5, sy + 4, search.isEmpty() ? 0x7A7A8A : 0xFFFFFF);

        // grid (clipped by drawing, so cards outside are skipped / cut)
        int[] vis = visible();
        scroll = Math.max(0F, Math.min(scroll, maxScroll(vis.length)));
        int top = gridY(), bottom = gridY() + gridH();
        for (int s = 0; s < vis.length; s++) {
            int x = cardX(s), y = cardY(s);
            if (y + CH < top || y > bottom) continue;
            if (y < top || y + CH > bottom) continue; // partially hidden cards are not drawn
            card(fr, vis[s], x, y, Ui.hit(mx, my, x, y, cardW(), CH) && my >= top && my < bottom);
        }
        if (vis.length == 0) fr.drawString("No mods found", gridX() + 4, gridY() + 6, 0x7A7A8A);

        // scrollbar
        if (maxScroll(vis.length) > 0) {
            int trackX = px + pw - 8;
            Gui.drawRect(trackX, top, trackX + 2, bottom, 0x22FFFFFF);
            float frac = gridH() / (float) contentH(vis.length);
            int th = Math.max(16, (int) (gridH() * frac));
            int ty = top + (int) ((gridH() - th) * (scroll / maxScroll(vis.length)));
            Gui.drawRect(trackX, ty, trackX + 2, ty + th, 0x88FFFFFF);
        }
    }

    private int sideY(int i) { return py + 10 + i * 20; }

    private void card(FontRenderer fr, int id, int x, int y, boolean hover) {
        boolean action = id >= 100;
        boolean on = action || get(id);
        int w = cardW();
        int edge = on ? (hover ? 0xFFFFFFFF : 0xFFE8E8F0) : (hover ? 0xFF8A8A9A : 0xFF3A3A48);
        int fill = hover ? 0xFF222230 : 0xFF1A1A24;
        Ui.rrect(x, y, x + w, y + CH, 5, edge);
        Ui.rrect(x + 1, y + 1, x + w - 1, y + CH - 1, 5, fill);

        int tagCol = on ? 0xFFC9A6FF : 0xFF6A6A7A;
        String tg = tag(id);
        fr.drawString(tg, x + 5 + (26 - fr.getStringWidth(tg)) / 2, y + (CH - 8) / 2, tagCol);
        Gui.drawRect(x + 33, y + 5, x + 34, y + CH - 5, 0x44FFFFFF);
        fr.drawString(fr.trimStringToWidth(name(id), w - 46), x + 40, y + (CH - 8) / 2, on ? 0xFFFFFF : 0x8A8A9A);
        // status dot
        if (!action) Ui.circle(x + w - 8, y + CH / 2, 2, on ? 0xFFB04DFF : 0xFF3A3A48);
    }

    // ---- input (press/drag/release so it also works with touch scrolling) ----

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        if (btn != 0) return;
        pressing = true;
        dragged = false;
        pressX = mx;
        pressY = my;
        scrollAtPress = scroll;
    }

    @Override
    protected void mouseClickMove(int mx, int my, int btn, long t) {
        if (!pressing) return;
        if (Math.abs(my - pressY) > 3) dragged = true;
        if (dragged) scroll = scrollAtPress + (pressY - my);
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        if (state != 0 || !pressing) return;
        pressing = false;
        if (dragged) return;
        click(mx, my);
    }

    private void click(int mx, int my) {
        FontRenderer fr = fontRendererObj;
        // search box
        int sw = 108, sx = px + pw - 12 - sw, sy = py + 9;
        searchFocus = Ui.hit(mx, my, sx, sy, sw, 15);
        if (searchFocus) return;

        // sidebar
        for (int i = 0; i < 4; i++) {
            if (!Ui.hit(mx, my, px + 7, sideY(i), SIDE - 8, 16)) continue;
            if (i == 0) mc.displayGuiScreen(null);
            else if (i == 1) { scroll = 0F; search = ""; }
            else if (i == 2) mc.displayGuiScreen(new HudEditorGui());
            else mc.displayGuiScreen(new EmoteGui());
            return;
        }

        // cards
        int[] vis = visible();
        int top = gridY(), bottom = gridY() + gridH();
        for (int s = 0; s < vis.length; s++) {
            int x = cardX(s), y = cardY(s);
            if (y < top || y + CH > bottom) continue;
            if (!Ui.hit(mx, my, x, y, cardW(), CH)) continue;
            int id = vis[s];
            if (id == A_HUD) mc.displayGuiScreen(new HudEditorGui());
            else if (id == A_EMOTES) mc.displayGuiScreen(new EmoteGui());
            else if (id == A_BOOST) { BoostTweaks.apply(); boosted = true; }
            else flip(id);
            return;
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) scroll -= Integer.signum(wheel) * 24;
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (searchFocus) {
            if (key == 14) { // backspace
                if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
                return;
            }
            if (key == 28) { searchFocus = false; return; } // enter
            if (key != 1 && c >= 32 && c != 127 && search.length() < 20) {
                search += c;
                scroll = 0F;
                return;
            }
        }
        super.keyTyped(c, key);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
