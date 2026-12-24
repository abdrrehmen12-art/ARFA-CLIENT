package com.fpsclient;

/** Emote picker: two-column grid of outlined cards plus a Stop button. */
public class EmoteGui extends ArfaScreen {
    private static final int PW = 300, CW = 138, CH = 24, GAP = 8;
    private float[] hover;

    @Override
    public void initGui() {
        hover = new float[Emotes.Emote.values().length + 1];
    }

    private int px() { return vw / 2 - PW / 2; }
    private int rows() { return (Emotes.Emote.values().length + 1) / 2; }
    private int ph() { return 46 + rows() * (CH + GAP) + 34; }
    private int py() { return VH / 2 - ph() / 2; }
    private int cx(int i) { return px() + 14 + (i % 2) * (CW + GAP + 4); }
    private int cy(int i) { return py() + 42 + (i / 2) * (CH + GAP); }
    private int stopY() { return py() + ph() - 30; }

    @Override
    protected void render(int mx, int my, float pt) {
        int x = px(), y = py();
        Ui.rrect(x, y, x + PW, y + ph(), 8, 0xF0121218);
        Ui.logo(x + 12, y + 9, 18);
        Gfx.text("EMOTES", x + 36, y + 18, 9F, 0xFFFFFFFF);
        Gfx.textR("walk while emoting", x + PW - 14, y + 18, 6.2F, 0x99FFFFFF);

        Emotes.Emote[] all = Emotes.Emote.values();
        for (int i = 0; i < all.length; i++) {
            boolean over = Ui.hit(mx, my, cx(i), cy(i), CW, CH);
            hover[i] += ((over ? 1F : 0F) - hover[i]) * 0.3F;
            boolean active = Emotes.current == all[i];
            box(cx(i), cy(i), CW, CH, hover[i], active);
            Gfx.icon(19, cx(i) + 7, cy(i) + 6, 12, active ? 0xFFC9A6FF : 0xFFAAAAAA);
            Gfx.text(all[i].label.toUpperCase(), cx(i) + 26, cy(i) + CH / 2F, 6.8F, active ? 0xFFFFFFFF : 0xFFE0E0E8);
        }
        int s = all.length;
        boolean over = Ui.hit(mx, my, px() + 14, stopY(), PW - 28, 20);
        hover[s] += ((over ? 1F : 0F) - hover[s]) * 0.3F;
        box(px() + 14, stopY(), PW - 28, 20, hover[s], false);
        Gfx.textC("STOP EMOTE", vw / 2F, stopY() + 10, 6.8F, 0xFFFFFFFF);
    }

    @Override
    protected void press(int mx, int my, int btn) {
        if (btn != 0) return;
        Emotes.Emote[] all = Emotes.Emote.values();
        for (int i = 0; i < all.length; i++) {
            if (Ui.hit(mx, my, cx(i), cy(i), CW, CH)) {
                Emotes.start(all[i]);
                mc.displayGuiScreen(null);
                return;
            }
        }
        if (Ui.hit(mx, my, px() + 14, stopY(), PW - 28, 20)) {
            Emotes.stop();
            mc.displayGuiScreen(null);
        }
    }
}
