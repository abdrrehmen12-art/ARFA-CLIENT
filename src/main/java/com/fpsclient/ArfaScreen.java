package com.fpsclient;

import java.io.IOException;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;

/**
 * Base for the ARFA screens. Everything is drawn on a virtual canvas that is 240 units high,
 * so the layout looks the same on a phone and on a PC. Mouse positions arrive in canvas units.
 */
public abstract class ArfaScreen extends GuiScreen {
    protected static final int VH = 240;
    protected float u = 1F;
    protected int vw = 427;
    protected final long opened = Minecraft.getSystemTime();
    private boolean captured = false;

    protected float time() { return (Minecraft.getSystemTime() - opened) / 1000F; }

    private void layout() {
        u = Math.max(0.6F, Math.min(3F, height / (float) VH));
        vw = Math.round(width / u);
    }

    protected int vx(int mx) { return Math.round(mx / u); }
    protected int vy(int my) { return Math.round(my / u); }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        layout();
        if (!captured) {
            captured = true;
            if (mc.theWorld != null) Gfx.captureWorld();
        }
        if (mc.theWorld != null) Gfx.blurBackdrop(width, height);
        else Gfx.wallpaper(width, height, time());
        GlStateManager.pushMatrix();
        GlStateManager.scale(u, u, 1F);
        render(vx(mx), vy(my), pt);
        GlStateManager.popMatrix();
    }

    protected abstract void render(int mx, int my, float pt);

    protected void press(int x, int y, int btn) {}
    protected void drag(int x, int y) {}
    protected void release(int x, int y, int state) {}

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        layout();
        press(vx(mx), vy(my), btn);
    }

    @Override
    protected void mouseClickMove(int mx, int my, int btn, long t) {
        layout();
        drag(vx(mx), vy(my));
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        layout();
        release(vx(mx), vy(my), state);
    }

    /** Clip drawing to a canvas rectangle (GL scissor). Call unclip() afterwards. */
    protected void clip(int x, int y, int w, int h) {
        float f = mc.displayWidth / (float) width;
        int px = (int) (x * u * f);
        int py = (int) (mc.displayHeight - (y + h) * u * f);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(Math.max(0, px), Math.max(0, py), Math.max(1, (int) (w * u * f)), Math.max(1, (int) (h * u * f)));
    }

    protected void unclip() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    /** Outlined dark rounded box; the outline brightens with hv (0..1). */
    protected static void box(int x, int y, int w, int h, float hv, boolean on) {
        int edge = on ? Ui.lerp(0xFFE0E0EA, 0xFFFFFFFF, hv) : Ui.lerp(0xFF3A3A48, 0xFFB8B8C8, hv);
        int fill = Ui.lerp(0xFF171720, 0xFF22222E, hv);
        Ui.rrect(x, y, x + w, y + h, 4, edge);
        Ui.rrect(x + 1, y + 1, x + w - 1, y + h - 1, 4, fill);
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
