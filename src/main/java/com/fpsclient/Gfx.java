package com.fpsclient;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

/** Menu graphics: smooth font atlas, icon sheet, blurred wallpaper and a real blur of the game world. */
public final class Gfx {
    private Gfx() {}

    private static ResourceLocation fontTex, iconTex, bgTex;

    private static ResourceLocation load(String key, String[] parts) {
        try {
            StringBuilder sb = new StringBuilder();
            for (String p : parts) sb.append(p);
            byte[] data = java.util.Base64.getDecoder().decode(sb.toString());
            java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(data));
            net.minecraft.client.renderer.texture.DynamicTexture tex = new net.minecraft.client.renderer.texture.DynamicTexture(img);
            return Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation(key, tex);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean bind(ResourceLocation r) {
        if (r == null) return false;
        Minecraft.getMinecraft().getTextureManager().bindTexture(r);
        linear();
        return true;
    }

    private static boolean bindFont() {
        if (fontTex == null) fontTex = load("arfa_font", GfxData.FONT);
        return bind(fontTex);
    }

    private static boolean bindIcons() {
        if (iconTex == null) iconTex = load("arfa_icons", GfxData.ICONS);
        return bind(iconTex);
    }

    private static boolean bindBg() {
        if (bgTex == null) bgTex = load("arfa_bg", GfxData.BG);
        return bind(bgTex);
    }

    // advance widths of ASCII 32..127 at the atlas font size (34 px)
    private static final int[] W = {9,11,11,30,22,27,26,6,17,17,17,24,8,20,8,17,22,12,20,20,22,22,22,19,22,22,8,10,21,26,20,18,35,24,21,26,24,18,18,26,24,9,19,22,15,30,25,27,20,27,21,21,19,23,24,34,22,21,19,16,24,16,22,27,9,23,23,20,23,21,11,23,22,9,9,19,9,35,22,22,23,23,13,18,13,22,20,28,17,20,16,18,11,18,19,9};
    private static final float NATIVE = 34F;

    private static void linear() {
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
    }

    private static void color(int argb) {
        float a = (argb >>> 24 & 255) / 255F;
        if ((argb >>> 24) == 0) a = 1F;
        GlStateManager.color((argb >> 16 & 255) / 255F, (argb >> 8 & 255) / 255F, (argb & 255) / 255F, a);
    }

    // ---- text ----

    public static float width(String s, float em) {
        int w = 0;
        for (int i = 0; i < s.length(); i++) w += adv(s.charAt(i));
        return w * em / NATIVE;
    }

    private static int adv(char c) {
        int i = c - 32;
        if (i < 0 || i >= W.length) i = 0;
        return W[i];
    }

    /** Text with its left edge at x and the vertical centre of capital letters at cy. */
    public static void text(String s, float x, float cy, float em, int argb) {
        if (s == null || s.isEmpty()) return;
        float sc = em / NATIVE;
        if (!bindFont()) return;
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        color(argb);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x - 4F * sc, cy - 25.7F * sc, 0F);
        GlStateManager.scale(sc, sc, 1F);
        int pen = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int gi = c - 32;
            if (gi < 0 || gi >= W.length) gi = 0;
            if (c != ' ') {
                Gui.drawScaledCustomSizeModalRect(pen, 0, (gi % 16) * 48, (gi / 16) * 48, 48, 48, 48, 48, 768F, 288F);
            }
            pen += W[gi];
        }
        GlStateManager.popMatrix();
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.disableBlend();
    }

    public static void textC(String s, float cx, float cy, float em, int argb) {
        text(s, cx - width(s, em) / 2F, cy, em, argb);
    }

    public static void textR(String s, float rx, float cy, float em, int argb) {
        text(s, rx - width(s, em), cy, em, argb);
    }

    // ---- icons (sheet of 64px icons, 6 per row) ----

    public static void icon(int idx, float x, float y, float size, int argb) {
        if (!bindIcons()) return;
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        color(argb);
        float sc = size / 64F;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0F);
        GlStateManager.scale(sc, sc, 1F);
        Gui.drawScaledCustomSizeModalRect(0, 0, (idx % 6) * 64, (idx / 6) * 64, 64, 64, 64, 64, 384F, 256F);
        GlStateManager.popMatrix();
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.disableBlend();
    }

    // ---- backgrounds ----

    /** Dark blurred wallpaper that drifts very slowly (used when no world is loaded). */
    public static void wallpaper(int w, int h, float t) {
        if (!bindBg()) {
            Gui.drawRect(0, 0, w, h, 0xFF0B0B10);
            return;
        }
        GlStateManager.disableBlend();
        GlStateManager.color(1F, 1F, 1F, 1F);
        float s = 1.1F;
        int dw = (int) (w * s), dh = (int) (h * s);
        int ox = (int) (-(dw - w) / 2F + Math.sin(t * 0.12) * (dw - w) / 2F);
        int oy = (int) (-(dh - h) / 2F + Math.cos(t * 0.10) * (dh - h) / 2F);
        Gui.drawScaledCustomSizeModalRect(ox, oy, 0F, 0F, 480, 270, dw, dh, 480F, 270F);
    }

    private static int blurTex = -1;
    private static boolean blurHas = false;

    /** Copy the frame that is currently on screen (the game world) into a texture. */
    public static void captureWorld() {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            if (blurTex == -1) blurTex = GL11.glGenTextures();
            GlStateManager.bindTexture(blurTex);
            GL11.glCopyTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGB, 0, 0, mc.displayWidth, mc.displayHeight, 0);
            linear();
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, 0x812F);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, 0x812F);
            blurHas = true;
        } catch (Throwable t) {
            blurHas = false;
        }
    }

    private static void texQuad(float x1, float y1, float x2, float y2) {
        Tessellator tess = Tessellator.getInstance();
        WorldRenderer wr = tess.getWorldRenderer();
        wr.begin(7, DefaultVertexFormats.POSITION_TEX);
        wr.pos(x1, y2, 0).tex(0, 0).endVertex();
        wr.pos(x2, y2, 0).tex(1, 0).endVertex();
        wr.pos(x2, y1, 0).tex(1, 1).endVertex();
        wr.pos(x1, y1, 0).tex(0, 1).endVertex();
        tess.draw();
    }

    /** The captured world, blurred and darkened. Falls back to a plain dark screen. */
    public static void blurBackdrop(int w, int h) {
        if (!blurHas) {
            Gui.drawRect(0, 0, w, h, 0xE00B0B10);
            return;
        }
        GlStateManager.enableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.bindTexture(blurTex);
        float r = Math.max(2F, w / 150F);
        int n = 0;
        for (int ring = 0; ring < 2; ring++) {
            for (int i = 0; i < (ring == 0 ? 1 : 12); i++) {
                float rad = ring == 0 ? 0F : (i % 2 == 0 ? r : r * 2.4F);
                double a = i * Math.PI * 2.0 / 12.0;
                float dx = (float) Math.cos(a) * rad, dy = (float) Math.sin(a) * rad;
                GlStateManager.color(1F, 1F, 1F, 1F / (n + 1));
                texQuad(dx, dy, w + dx, h + dy);
                n++;
            }
        }
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.disableBlend();
        Gui.drawRect(0, 0, w, h, 0xB00A0A10);
    }
}
