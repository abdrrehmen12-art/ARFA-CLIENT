package com.fpsclient;

import java.io.IOException;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiShareToLan;
import net.minecraft.client.multiplayer.WorldClient;

/** Clean pause menu (replaces the vanilla Esc menu). */
public class AbdoPauseMenu extends GuiScreen {
    private static final int RESUME = 0, OPTIONS = 1, MODS = 2, EMOTES = 3, LAN = 4, QUIT = 5;
    private static final int BW = 200, BH = 24, GAP = 6;

    private final long opened = Minecraft.getSystemTime();
    private int[] items;
    private String[] labels;
    private float[] hover;

    @Override
    public void initGui() {
        boolean lan = mc.isIntegratedServerRunning() && !mc.getIntegratedServer().getPublic();
        items = lan ? new int[]{RESUME, OPTIONS, MODS, EMOTES, LAN, QUIT}
                    : new int[]{RESUME, OPTIONS, MODS, EMOTES, QUIT};
        labels = new String[items.length];
        for (int i = 0; i < items.length; i++) labels[i] = label(items[i]);
        hover = new float[items.length];
    }

    private String label(int id) {
        switch (id) {
            case RESUME: return "Resume";
            case OPTIONS: return "Options";
            case MODS: return "ARFA Mods";
            case EMOTES: return "Emotes";
            case LAN: return "Open to LAN";
            default: return mc.isIntegratedServerRunning() ? "Save and Quit to Title" : "Disconnect";
        }
    }

    private int bx() { return width / 2 - BW / 2; }
    private int top() { return height / 2 - (items.length * (BH + GAP)) / 2 + 24; }
    private int by(int i) { return top() + i * (BH + GAP); }

    private static float easeOut(float v) {
        float t = 1F - Math.max(0F, Math.min(1F, v));
        return 1F - t * t * t;
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        float t = (Minecraft.getSystemTime() - opened) / 1000F;
        drawGradientRect(0, 0, width, height, 0xB00D0B18, 0xD02B1552);
        FontRenderer fr = fontRendererObj;
        int cx = width / 2;

        float intro = easeOut(t / 0.35F);
        int logoY = top() - 52 - (int) ((1F - intro) * 8F);
        Ui.logo(cx - 18, logoY, 36);
        String title = "ARFA CLIENT 2.0";
        fr.drawString(title, cx - fr.getStringWidth(title) / 2, logoY + 42, Ui.alpha(0xFFFFFFFF, intro));

        for (int i = 0; i < items.length; i++) {
            float appear = easeOut((t - 0.05F - i * 0.04F) / 0.3F);
            if (appear <= 0.01F) continue;
            boolean over = Ui.hit(mx, my, bx(), by(i), BW, BH);
            hover[i] += ((over ? 1F : 0F) - hover[i]) * 0.3F;
            float h = hover[i];
            int grow = (int) (h * 3F);
            int x = bx() - grow, w = BW + grow * 2;
            int y = by(i) + (int) ((1F - appear) * 8F);
            boolean primary = items[i] == RESUME;
            int base = primary ? Ui.ACCENT : 0xFF22222E;
            int hot = primary ? Ui.ACCENT_HOVER : Ui.ACCENT;
            Ui.rrect(x, y, x + w, y + BH, 5, Ui.alpha(Ui.lerp(base, hot, h), appear));
            int tc = Ui.alpha(0xFFFFFFFF, appear);
            if ((tc >>> 24) > 4) fr.drawString(labels[i], x + (w - fr.getStringWidth(labels[i])) / 2, y + (BH - 8) / 2, tc);
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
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
