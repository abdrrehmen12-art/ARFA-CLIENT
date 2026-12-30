package com.fpsclient;

import java.io.IOException;

import org.lwjgl.input.Mouse;


/** ARFA mod menu: slim sidebar, search box, and a scrollable grid of outlined mod cards. */
public class SettingsGui extends ArfaScreen {
    private static final int COLS = 3, CH = 28, GAP = 7;

    // toggle ids 0-17, actions 100+
    private static final int A_HUD = 100, A_EMOTES = 101, A_BOOST = 102;

    private static final String[] NAMES = {
            "FPS", "CPS", "Keystrokes", "Toggle Sprint", "1.7 Animations", "No Hurt Cam",
            "Own Nametag", "ARFA Logos", "ARFA Cape", "Hide Far Entities", "Coordinates", "Ping Display",
            "Armor HUD", "Zoom (hold C)", "Fullbright", "Clock", "Potion Effects", "Crosshair", "Custom Skin", "ARFA Menus"};

    /** Card order on screen. */
    private static final int ORDER_SIZE = 23;
    private static final int[] ORDER = {
            0, 1, 2, 10, 11, 12, 15, 16, 17, 3, 4, 5, 13, 14, 6, 7, 8, 18, 19, 9, A_HUD, A_EMOTES, A_BOOST};

    private int px, py, pw, ph;
    private final float[] hov = new float[ORDER_SIZE];
    private float scroll = 0F;
    private boolean boosted = false;
    private String search = "";
    private boolean searchFocus = false;

    // touch / mouse drag scrolling
    private int pressX, pressY;
    private float scrollAtPress;
    private boolean pressing = false, dragged = false;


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
            case 17: return Settings.customCrosshair;
            case 18: return Settings.customSkin;
            default: return Settings.customMenus;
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
            case 17: Settings.customCrosshair = !Settings.customCrosshair; break;
            case 18: Settings.customSkin = !Settings.customSkin; break;
            default: Settings.customMenus = !Settings.customMenus; break;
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

    private int iconOf(int id) {
        switch (id) {
            case A_HUD: return 18;
            case A_EMOTES: return 19;
            case A_BOOST: return 20;
            case 18: return 6;
            case 19: return 23;
            default: return id;
        }
    }

    // ---- layout (canvas units) ----

    private void geometry() {
        pw = Math.min(vw - 70, 400);
        ph = 200;
        px = vw / 2 - pw / 2 + 12;
        py = VH / 2 - ph / 2;
    }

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

    private int gridX() { return px + 14; }
    private int gridY() { return py + 38; }
    private int gridW() { return pw - 14 - 16; }
    private int gridH() { return ph - 38 - 10; }
    private int cardW() { return (gridW() - (COLS - 1) * GAP) / COLS; }
    private int cardX(int slot) { return gridX() + (slot % COLS) * (cardW() + GAP); }
    private int cardY(int slot) { return gridY() + (slot / COLS) * (CH + GAP) - (int) scroll; }
    private int contentH(int n) { return ((n + COLS - 1) / COLS) * (CH + GAP) - GAP; }
    private float maxScroll(int n) { return Math.max(0F, contentH(n) - gridH()); }
    private int sideX() { return px - 26; }
    private int sideY(int i) { return py + 8 + i * 22; }
    private int sbX() { return px + pw - 150; } // search box
    private static final int SBW = 124;
    private int searchX() { return px + pw - 14 - SBW; }

    // ---- drawing ----

    @Override
    protected void render(int mx, int my, float pt) {
        geometry();

        // main panel + separate slim sidebar
        Ui.rrect(px, py, px + pw, py + ph, 8, 0xE6121218);
        Ui.rrect(sideX(), py, sideX() + 20, py + ph, 8, 0xE6121218);
        int[] sideIcon = {22, 21, 18, 19};
        for (int i = 0; i < sideIcon.length; i++) {
            boolean over = Ui.hit(mx, my, sideX() + 2, sideY(i), 16, 18);
            if (over) Ui.rrect(sideX() + 2, sideY(i), sideX() + 18, sideY(i) + 18, 4, 0xFF2C2C3A);
            Gfx.icon(sideIcon[i], sideX() + 5, sideY(i) + 3, 10, over ? 0xFFFFFFFF : 0xFFA0A0B0);
        }

        // title + search
        Ui.logo(px + 14, py + 9, 18);
        Gfx.text("ARFA MODS", px + 38, py + 18, 9F, 0xFFFFFFFF);
        int sx = searchX(), sy = py + 10;
        Ui.rrect(sx, sy, sx + SBW, sy + 17, 4, searchFocus ? 0xFFB04DFF : 0xFF2A2A36);
        Ui.rrect(sx + 1, sy + 1, sx + SBW - 1, sy + 16, 4, 0xFF171720);
        Gfx.icon(13, sx + 5, sy + 4, 9, 0xFF8A8A9A);
        boolean blink = searchFocus && (System.currentTimeMillis() / 500) % 2 == 0;
        String shown = search.isEmpty() && !searchFocus ? "Search..." : search + (blink ? "|" : "");
        Gfx.text(shown, sx + 18, sy + 8.5F, 6.8F, search.isEmpty() ? 0xFF7A7A8A : 0xFFFFFFFF);

        // cards, clipped to the grid area
        int[] vis = visible();
        scroll = Math.max(0F, Math.min(scroll, maxScroll(vis.length)));
        int top = gridY(), h = gridH();
        clip(px, top - 1, pw, h + 2);
        for (int s = 0; s < vis.length; s++) {
            int x = cardX(s), y = cardY(s);
            if (y + CH < top - 2 || y > top + h + 2) continue;
            boolean over = Ui.hit(mx, my, x, y, cardW(), CH) && my >= top && my < top + h;
            int id = vis[s];
            int hi = Math.max(0, Math.min(hov.length - 1, s));
            hov[hi] += ((over ? 1F : 0F) - hov[hi]) * 0.3F;
            card(id, x, y, hov[hi]);
        }
        unclip();
        if (vis.length == 0) Gfx.text("No mods found", gridX() + 4, gridY() + 10, 7F, 0xFF7A7A8A);

        // scrollbar
        if (maxScroll(vis.length) > 0) {
            int tx = px + pw - 9;
            net.minecraft.client.gui.Gui.drawRect(tx, top, tx + 2, top + h, 0x22FFFFFF);
            float frac = h / (float) contentH(vis.length);
            int th = Math.max(16, (int) (h * frac));
            int ty = top + (int) ((h - th) * (scroll / maxScroll(vis.length)));
            net.minecraft.client.gui.Gui.drawRect(tx, ty, tx + 2, ty + th, 0x99FFFFFF);
        }
    }

    private void card(int id, int x, int y, float hv) {
        boolean action = id >= 100;
        boolean on = action || get(id);
        int w = cardW();
        box(x, y, w, CH, hv, on);
        Gfx.icon(iconOf(id), x + 8, y + (CH - 14) / 2, 14, on ? 0xFFFFFFFF : 0xFF7A7A8A);
        net.minecraft.client.gui.Gui.drawRect(x + 29, y + 6, x + 30, y + CH - 6, 0x40FFFFFF);
        Gfx.text(name(id), x + 37, y + CH / 2F, 6.8F, on ? 0xFFFFFFFF : 0xFF8C8C9C);
        if (!action) Ui.circle(x + w - 8, y + CH / 2, 2, on ? 0xFFB04DFF : 0xFF3A3A48);
    }

    // ---- input (press / drag / release so touch scrolling works) ----

    @Override
    protected void press(int mx, int my, int btn) {
        if (btn != 0) return;
        pressing = true;
        dragged = false;
        pressX = mx;
        pressY = my;
        scrollAtPress = scroll;
    }

    @Override
    protected void drag(int mx, int my) {
        if (!pressing) return;
        if (Math.abs(my - pressY) > 3) dragged = true;
        if (dragged) scroll = scrollAtPress + (pressY - my);
    }

    @Override
    protected void release(int mx, int my, int state) {
        if (state != 0 || !pressing) return;
        pressing = false;
        if (!dragged) click(mx, my);
    }

    private void click(int mx, int my) {
        geometry();
        int sx = searchX(), sy = py + 10;
        searchFocus = Ui.hit(mx, my, sx, sy, SBW, 17);
        if (searchFocus) return;

        for (int i = 0; i < 4; i++) {
            if (!Ui.hit(mx, my, sideX() + 2, sideY(i), 16, 18)) continue;
            if (i == 0) mc.displayGuiScreen(null);
            else if (i == 1) { scroll = 0F; search = ""; }
            else if (i == 2) mc.displayGuiScreen(new HudEditorGui());
            else mc.displayGuiScreen(new EmoteGui());
            return;
        }

        int[] vis = visible();
        int top = gridY(), bottom = gridY() + gridH();
        for (int s = 0; s < vis.length; s++) {
            int x = cardX(s), y = cardY(s);
            if (!Ui.hit(mx, my, x, y, cardW(), CH) || my < top || my >= bottom) continue;
            int id = vis[s];
            if (id == A_HUD) mc.displayGuiScreen(new HudEditorGui());
            else if (id == A_EMOTES) mc.displayGuiScreen(new EmoteGui());
            else if (id == A_BOOST) { BoostTweaks.apply(); boosted = true; }
            else if (id == 18) mc.displayGuiScreen(new SkinGui());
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
            if (key == 14) {
                if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
                return;
            }
            if (key == 28) { searchFocus = false; return; }
            if (key != 1 && c >= 32 && c != 127 && search.length() < 20) {
                search += c;
                scroll = 0F;
                return;
            }
        }
        super.keyTyped(c, key);
    }
}
