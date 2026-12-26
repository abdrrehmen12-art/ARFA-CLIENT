package com.fpsclient;

import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

/**
 * Custom skin for your own player (client-side: only you see it).
 * Put a 64x64 (or old 64x32) PNG at  .minecraft/arfa/skin.png
 * (use  skin_slim.png  instead for the thin-arm "Alex" model).
 */
public class Skins {
    private static Field skinField, typeField, loadedField;
    private static boolean fieldsTried;
    private static ResourceLocation tex;
    private static long loadedStamp = -1;
    private static String loadedPath = "";
    private static boolean slim;
    private static boolean applied;
    private static int counter, texId;

    private static void findFields() {
        if (fieldsTried) return;
        fieldsTried = true;
        try {
            for (Field f : NetworkPlayerInfo.class.getDeclaredFields()) {
                if (f.getType() == ResourceLocation.class && skinField == null) skinField = f; // first = skin
                else if (f.getType() == String.class && typeField == null) typeField = f;
                else if (f.getType() == boolean.class && loadedField == null) loadedField = f;
            }
            if (skinField != null) skinField.setAccessible(true);
            if (typeField != null) typeField.setAccessible(true);
            if (loadedField != null) loadedField.setAccessible(true);
        } catch (Throwable t) {
            skinField = null;
        }
    }

    private static void flip(BufferedImage im, int x1, int y1, int w, int h, int x2, int y2) {
        for (int i = 0; i < w; i++)
            for (int j = 0; j < h; j++)
                im.setRGB(x2 + w - 1 - i, y2 + j, im.getRGB(x1 + i, y1 + j));
    }

    /** Loads the png if it changed. Returns false when there is no usable file. */
    private static boolean load(Minecraft mc) {
        try {
            File dir = new File(mc.mcDataDir, "arfa");
            if (!dir.exists()) dir.mkdirs();
            File f = new File(dir, "skin.png");
            boolean s = false;
            if (!f.exists()) {
                f = new File(dir, "skin_slim.png");
                s = true;
            }
            if (!f.exists()) return false;
            long stamp = f.lastModified();
            if (tex != null && stamp == loadedStamp && f.getPath().equals(loadedPath)) return true;
            BufferedImage src = ImageIO.read(f);
            if (src == null || src.getWidth() != 64 || (src.getHeight() != 64 && src.getHeight() != 32)) return false;
            BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
            img.getGraphics().drawImage(src, 0, 0, null);
            if (src.getHeight() == 32) {
                flip(img, 4, 16, 4, 4, 20, 48);  flip(img, 8, 16, 4, 4, 24, 48);
                flip(img, 0, 20, 4, 12, 24, 52); flip(img, 4, 20, 4, 12, 20, 52);
                flip(img, 8, 20, 4, 12, 16, 52); flip(img, 12, 20, 4, 12, 28, 52);
                flip(img, 44, 16, 4, 4, 36, 48); flip(img, 48, 16, 4, 4, 40, 48);
                flip(img, 40, 20, 4, 12, 40, 52); flip(img, 44, 20, 4, 12, 36, 52);
                flip(img, 48, 20, 4, 12, 32, 52); flip(img, 52, 20, 4, 12, 44, 52);
            }
            tex = mc.getTextureManager().getDynamicTextureLocation("arfa_skin" + (texId++), new DynamicTexture(img));
            loadedStamp = stamp;
            loadedPath = f.getPath();
            slim = s;
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void tick(Minecraft mc) {
        if (++counter < 5) return;
        counter = 0;
        if (mc.thePlayer == null) {
            applied = false;
            return;
        }
        try {
            findFields();
            NetHandlerPlayClient net = mc.getNetHandler();
            if (net == null || skinField == null) return;
            NetworkPlayerInfo info = net.getPlayerInfo(mc.thePlayer.getUniqueID());
            if (info == null) return;
            if (Settings.customSkin && load(mc)) {
                if (skinField.get(info) != tex) skinField.set(info, tex);
                if (typeField != null) typeField.set(info, slim ? "slim" : "default");
                applied = true;
            } else if (applied) {
                // hand control back to vanilla: it re-downloads your real skin
                skinField.set(info, null);
                if (typeField != null) typeField.set(info, null);
                if (loadedField != null) loadedField.set(info, Boolean.FALSE);
                applied = false;
            }
        } catch (Throwable ignored) {
        }
    }
}
