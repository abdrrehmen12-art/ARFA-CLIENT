package com.fpsclient;

import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiShareToLan;
import net.minecraft.client.multiplayer.WorldClient;

/** Pause menu: the game world blurred in the background, a short list of outlined buttons. */
public class AbdoPauseMenu extends ArfaScreen {
    private static final int RESUME = 0, OPTIONS = 1, MODS = 2, EMOTES = 3, LAN = 4, QUIT = 5;
    private static final int BW = 120, BH = 17, GAP = 6;

    private int[] items;
    private float[] hover;

    @Override
    public void initGui() {
        boolean lan = mc.isIntegratedServerRunning() && !mc.getIntegratedServer().getPublic();
        items = lan ? new int[]{RESUME, OPTIONS, MODS, EMOTES, LAN, QUIT}
                    : new int[]{RESUME, OPTIONS, MODS, EMOTES, QUIT};
        hover = new float[items.length];
    }

    private String label(int id) {
        switch (id) {
            case RESUME: return "RESUME";
            case OPTIONS: return "OPTIONS";
            case MODS: return "ARFA MODS";
            case EMOTES: return "EMOTES";
            case LAN: return "OPEN TO LAN";
            default: return mc.isIntegratedServerRunning() ? "SAVE AND QUIT" : "DISCONNECT";
        }
    }

    private int bx() { return vw / 2 - BW / 2; }
    private int top() { return VH / 2 - (items.length * (BH + GAP)) / 2 + 22; }
    private int by(int i) { return top() + i * (BH + GAP); }

    @Override
    protected void render(int mx, int my, float pt) {
        float in = Math.max(0F, Math.min(1F, time() / 0.3F));
        int cx = vw / 2;
        int ly = top() - 44;
        Ui.logo(cx - 14, ly, 28);
        Gfx.textC("ARFA CLIENT 2.0", cx, ly + 38, 8.5F, Ui.alpha(0xFFFFFFFF, in));

        for (int i = 0; i < items.length; i++) {
            boolean over = Ui.hit(mx, my, bx(), by(i), BW, BH);
            hover[i] += ((over ? 1F : 0F) - hover[i]) * 0.3F;
            box(bx(), by(i), BW, BH, hover[i], items[i] == RESUME);
            Gfx.textC(label(items[i]), cx, by(i) + BH / 2F, 6.8F, 0xFFFFFFFF);
        }
    }

    @Override
    protected void press(int mx, int my, int btn) {
        if (btn != 0) return;
        for (int i = 0; i < items.length; i++) {
            if (!Ui.hit(mx, my, bx(), by(i), BW, BH)) continue;
            switch (items[i]) {
                case RESUME:
                    mc.displayGuiScreen(null);
                    mc.setIngameFocus();
                    break;
                case OPTIONS: mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); break;
                case MODS: mc.displayGuiScreen(new SettingsGui()); break;
                case EMOTES: mc.displayGuiScreen(new EmoteGui()); break;
                case LAN: mc.displayGuiScreen(new GuiShareToLan(this)); break;
                default:
                    boolean single = mc.isIntegratedServerRunning();
                    mc.theWorld.sendQuittingDisconnectingPacket();
                    mc.loadWorld((WorldClient) null);
                    mc.displayGuiScreen(single ? new GuiMainMenu() : new GuiMultiplayer(new GuiMainMenu()));
                    break;
            }
            return;
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return true;
    }
}
