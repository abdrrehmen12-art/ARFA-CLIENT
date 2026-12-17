package com.fpsclient;

import java.util.ArrayDeque;
import java.util.Deque;

import org.lwjgl.input.Mouse;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** HUD elements: FPS, CPS, keystrokes, sprint status. Positions come from Settings. */
public class Hud {
    public static final int FPS = 0, CPS = 1, KEYS = 2, SPRINT = 3, COUNT = 4;
    public static final String[] NAMES = {"FPS", "CPS", "Keystrokes", "Sprint"};

    private static final Deque<Long> leftClicks = new ArrayDeque<Long>();
    private static final Deque<Long> rightClicks = new ArrayDeque<Long>();

    private static int cps(Deque<Long> clicks) {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) clicks.pollFirst();
        return clicks.size();
    }

    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (!e.buttonstate) return;
        long now = System.currentTimeMillis();
        if (e.button == 0) leftClicks.addLast(now);
        else if (e.button == 1) rightClicks.addLast(now);
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.showDebugInfo) return;
        for (int i = 0; i < COUNT; i++) {
            if (enabled(i)) drawAt(mc, i);
        }
    }

    public static boolean enabled(int id) {
        switch (id) {
            case FPS: return Settings.showFps;
            case CPS: return Settings.showCps;
            case KEYS: return Settings.keystrokes;
            default: return Settings.toggleSprint;
        }
    }

    private static String text(int id) {
        switch (id) {
            case FPS: return "FPS: " + Minecraft.getDebugFPS();
            case CPS: return "CPS: " + cps(leftClicks) + " | " + cps(rightClicks);
            default: return "[Sprinting (Toggled)]";
        }
    }

    /** Unscaled size of an element, used by the HUD editor for hit-testing. */
    public static int width(Minecraft mc, int id) {
        return id == KEYS ? 70 : mc.fontRendererObj.getStringWidth(text(id)) + 10;
    }

    public static int height(int id) {
        return id == KEYS ? 88 : 13;
    }

    /** Draw an element at its saved position and scale. */
    public static void drawAt(Minecraft mc, int id) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) Settings.x[id], (float) Settings.y[id], 0F);
        GlStateManager.scale(Settings.scale[id], Settings.scale[id], 1F);
        draw(mc, id);
        GlStateManager.popMatrix();
    }

    /** Draw an element with its top-left corner at the current origin. */
    public static void draw(Minecraft mc, int id) {
        FontRenderer fr = mc.fontRendererObj;
        if (id == KEYS) {
            drawKeystrokes(mc, fr);
        } else {
            String t = text(id);
            Ui.rrect(0, 0, fr.getStringWidth(t) + 10, 13, 4, 0x70000000);
            fr.drawString(t, 5, 3, 0xFFFFFF);
        }
    }

    private static void drawKeystrokes(Minecraft mc, FontRenderer fr) {
        GameSettings gs = mc.gameSettings;
        final int s = 22, gap = 2;
        int l = cps(leftClicks), r = cps(rightClicks);

        key(fr, s + gap, 0, s, s, "W", gs.keyBindForward.isKeyDown());
        key(fr, 0, s + gap, s, s, "A", gs.keyBindLeft.isKeyDown());
        key(fr, s + gap, s + gap, s, s, "S", gs.keyBindBack.isKeyDown());
        key(fr, 2 * (s + gap), s + gap, s, s, "D", gs.keyBindRight.isKeyDown());

        int my = 2 * (s + gap);
        int bw = (3 * s + 2 * gap - gap) / 2;
        mouseKey(fr, 0, my, bw, 26, "LMB", l, Mouse.isButtonDown(0));
        mouseKey(fr, bw + gap, my, bw, 26, "RMB", r, Mouse.isButtonDown(1));

        int sy = my + 26 + gap;
        boolean jump = gs.keyBindJump.isKeyDown();
        key(fr, 0, sy, 3 * s + 2 * gap, 12, "", jump);
        Gui.drawRect(14, sy + 5, 3 * s + 2 * gap - 14, sy + 7, jump ? 0xFF000000 : 0xFFFFFFFF);
    }

    private static void key(FontRenderer fr, int x, int y, int w, int h, String label, boolean pressed) {
        Ui.rrect(x, y, x + w, y + h, 3, pressed ? 0x99FFFFFF : 0x70000000);
        if (!label.isEmpty()) {
            fr.drawString(label, x + (w - fr.getStringWidth(label)) / 2, y + (h - 8) / 2,
                    pressed ? 0x000000 : 0xFFFFFF);
        }
    }

    private static void mouseKey(FontRenderer fr, int x, int y, int w, int h, String label, int cps, boolean pressed) {
        Ui.rrect(x, y, x + w, y + h, 3, pressed ? 0x99FFFFFF : 0x70000000);
        int main = pressed ? 0x000000 : 0xFFFFFF;
        int sub = pressed ? 0x444444 : 0xAAAAAA;
        fr.drawString(label, x + (w - fr.getStringWidth(label)) / 2, y + 4, main);
        String c = cps + " CPS";
        fr.drawString(c, x + (w - fr.getStringWidth(c)) / 2, y + 15, sub);
    }
}
