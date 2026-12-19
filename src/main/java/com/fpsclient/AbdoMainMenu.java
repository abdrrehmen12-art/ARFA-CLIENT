package com.fpsclient;

import java.io.IOException;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fml.client.GuiModList;

/** Animated title screen: drifting stars, glowing orbs, floating logo, sliding buttons. */
public class AbdoMainMenu extends GuiScreen {
    private static final String[] LABELS = {"Singleplayer", "Multiplayer", "Options", "Mods", "Quit Game"};
    private static final int BW = 200, BH = 26, GAP = 6;
    private static final int STARS = 45;

    private final long opened = Minecraft.getSystemTime();
    private final float[] hover = new float[LABELS.length];

    private final float[] starX = new float[STARS];
    private final float[] starY = new float[STARS];
    private final float[] starSpeed = new float[STARS];
    private final float[] starPhase = new float[STARS];
    private final int[] starSize = new int[STARS];

    public AbdoMainMenu() {
        Random r = new Random(1337L);
        for (int i = 0; i < STARS; i++) {
            starX[i] = r.nextFloat();
            starY[i] = r.nextFloat();
            starSpeed[i] = 0.004F + r.nextFloat() * 0.012F;
            starPhase[i] = r.nextFloat() * 6.28F;
            starSize[i] = r.nextInt(4) == 0 ? 2 : 1;
        }
    }

    private static final int SW = 64; // small button width (Options / Mods / Quit)

    /** x of button i. 0,1 = full width; 2,3,4 = small row. */
    private int bx(int i) {
        if (i < 2) return width / 2 - BW / 2;
        return width / 2 - (3 * SW + 2 * GAP) / 2 + (i - 2) * (SW + GAP);
    }
    private int bw(int i) { return i < 2 ? BW : SW; }
    private int bh(int i) { return i < 2 ? 26 : 22; }
    private int by(int i) {
        int top = height / 2 - 2;
        if (i < 2) return top + i * (26 + GAP);
        return top + 2 * (26 + GAP) + 2;
    }

    private static float clamp01(float v) { return Math.max(0F, Math.min(1F, v)); }

    private static float easeOut(float v) {
        float t = 1F - clamp01(v);
        return 1F - t * t * t;
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        float t = (Minecraft.getSystemTime() - opened) / 1000F;
        FontRenderer fr = fontRendererObj;
        int cx = width / 2, cy = height / 2;

        drawGradientRect(0, 0, width, height, 0xFF0D0B18, 0xFF2B1552);
        drawOrbs(t);
        drawStars(t);

        // logo: floats gently, soft glow pulses behind it
        float intro = easeOut(t / 0.8F);
        int bob = (int) Math.round(Math.sin(t * 1.6F) * 2.5F);
        float pulse = 0.5F + 0.5F * (float) Math.sin(t * 1.3F);
        int logoY = cy - 124 + bob - (int) ((1F - intro) * 16F);
        for (int k = 0; k < 5; k++) {
            int rad = 52 + k * 9;
            Ui.circle(cx, logoY + 36, rad, Ui.alpha(0x238B40F2, intro * (0.3F + 0.3F * pulse) * (1F - k / 5F)));
        }
        Ui.logo(cx - 36, logoY, 72);

        // title + subtitle fade in
        String title = "A R F A   C L I E N T";
        float ts = 1.8F;
        int tAlpha = (int) (255 * easeOut((t - 0.15F) / 0.6F));
        if (tAlpha > 4) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(cx - fr.getStringWidth(title) * ts / 2F, cy - 54, 0F);
            GlStateManager.scale(ts, ts, 1F);
            fr.drawString(title, 0, 0, (tAlpha << 24) | 0xFFFFFF);
            GlStateManager.popMatrix();
            String sub = "2.0   -   MINECRAFT 1.8.9";
            fr.drawString(sub, cx - fr.getStringWidth(sub) / 2, cy - 34 + 12, (tAlpha << 24) | Ui.MUTED);
        }

        // buttons: staggered slide-up + fade, smooth hover
        for (int i = 0; i < LABELS.length; i++) {
            float appear = easeOut((t - 0.3F - i * 0.08F) / 0.45F);
            if (appear <= 0.01F) continue;

            boolean over = Ui.hit(mx, my, bx(i), by(i), bw(i), bh(i));
            hover[i] += ((over ? 1F : 0F) - hover[i]) * 0.25F;
            float h = hover[i];

            int grow = (int) (h * 3F);
            int x = bx(i) - grow, w = bw(i) + grow * 2, BH = bh(i);
            int y = by(i) + (int) ((1F - appear) * 14F);

            int base = i == 0 ? Ui.ACCENT : 0xFF22222E;
            int hot = i == 0 ? Ui.ACCENT_HOVER : Ui.ACCENT;
            Ui.rrect(x, y, x + w, y + BH, 5, Ui.alpha(Ui.lerp(base, hot, h), appear));

            int textCol = Ui.alpha(0xFFFFFFFF, appear);
            if ((textCol >>> 24) > 4) {
                fr.drawString(LABELS[i], x + (w - fr.getStringWidth(LABELS[i])) / 2, y + (BH - 8) / 2, textCol);
            }
        }

        fr.drawString("ARFA Client 2.0", 6, height - 12, Ui.MUTED);
    }

    private void drawOrbs(float t) {
        float[][] orbs = {
                {0.25F, 0.30F, 150F, 0.35F, 0.4F},
                {0.78F, 0.65F, 190F, 0.28F, 0.3F},
                {0.55F, 0.15F, 110F, 0.5F, 0.5F}};
        for (int i = 0; i < orbs.length; i++) {
            float[] o = orbs[i];
            int ox = (int) (width * (o[0] + 0.06F * (float) Math.sin(t * o[3] + i)));
            int oy = (int) (height * (o[1] + 0.05F * (float) Math.cos(t * o[4] + i * 2)));
            for (int k = 0; k < 6; k++) {
                int rad = (int) (o[2] * (1F - k * 0.15F));
                Ui.circle(ox, oy, rad, 0x078B40F2);
            }
        }
    }

    private void drawStars(float t) {
        for (int i = 0; i < STARS; i++) {
            float yy = (starY[i] - t * starSpeed[i]) % 1F;
            if (yy < 0F) yy += 1F;
            int x = (int) (starX[i] * width);
            int y = (int) (yy * height);
            float twinkle = 0.4F + 0.6F * Math.abs((float) Math.sin(t * 1.2F + starPhase[i]));
            int a = (int) (twinkle * 100F);
            Gui.drawRect(x, y, x + starSize[i], y + starSize[i], (a << 24) | 0xFFFFFF);
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        if (btn != 0) return;
        for (int i = 0; i < LABELS.length; i++) {
            if (!Ui.hit(mx, my, bx(i), by(i), bw(i), bh(i))) continue;
            switch (i) {
                case 0: mc.displayGuiScreen(new GuiSelectWorld(this)); break;
                case 1: mc.displayGuiScreen(new GuiMultiplayer(this)); break;
                case 2: mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); break;
                case 3: mc.displayGuiScreen(new GuiModList(this)); break;
                default: mc.shutdown(); break;
            }
            return;
        }
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        // ESC does nothing on the title screen
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
