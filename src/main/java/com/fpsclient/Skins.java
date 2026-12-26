package com.fpsclient;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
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

    /** Your own skin file as bytes, for ArfaNet to upload (null when none / not enabled). */
    static volatile byte[] mineBytes;
    static volatile boolean mineSlim;

    /** Skins of other ARFA players, filled by ArfaNet's thread, turned into textures here. */
    private static class Remote {
        volatile byte[] png;
        volatile boolean slim;
        byte[] builtFrom;
        ResourceLocation tex;
    }
    private static final Map<String, Remote> remote = new ConcurrentHashMap<String, Remote>();

    /** Called from the network thread. */
    static void offer(String name, byte[] png, boolean slim) {
        Remote r = remote.get(name.toLowerCase());
        if (r == null) {
            r = new Remote();
            remote.put(name.toLowerCase(), r);
        }
        r.slim = slim;
        r.png = png;
    }

    static boolean has(String name) {
        return remote.containsKey(name.toLowerCase());
    }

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

    /** Turns a 64x64 / 64x32 skin into a 64x64 image, or null if the size is wrong. */
    static BufferedImage prepare(BufferedImage src) {
        if (src == null || src.getWidth() != 64 || (src.getHeight() != 64 && src.getHeight() != 32)) return null;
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
        return img;
    }

    /** Loads the png if it changed. Returns false when there is no usable file. */
    private static boolean load(Minecraft mc) {
        try {
            File dir = new File(mc.mcDataDir, "arfa");
            if (!dir.exists()) dir.mkdirs();
            File f = null;
            boolean s = false;
            String sel = Settings.skinFile;
            if (sel != null && !sel.isEmpty()) {
                File c = new File(new File(dir, "skins"), sel);
                if (c.isFile()) {
                    f = c;
                    s = sel.toLowerCase().endsWith("_slim.png");
                }
            }
            if (f == null) f = new File(dir, "skin.png");
            if (f != null && !f.exists()) {
                f = new File(dir, "skin_slim.png");
                s = true;
            }
            if (!f.exists()) return false;
            long stamp = f.lastModified();
            if (tex != null && stamp == loadedStamp && f.getPath().equals(loadedPath)) return true;
            byte[] bytes = Files.readAllBytes(f.toPath());
            BufferedImage img = prepare(ImageIO.read(new ByteArrayInputStream(bytes)));
            if (img == null) return false;
            mineBytes = bytes;
            mineSlim = s;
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
            if (!Settings.customSkin) mineBytes = null;
            applyRemote(mc, net);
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

    private static void applyRemote(Minecraft mc, NetHandlerPlayClient net) {
        if (!Settings.onlineLogos) return;
        String me = mc.thePlayer.getName();
        for (Map.Entry<String, Remote> e : remote.entrySet()) {
            if (e.getKey().equalsIgnoreCase(me)) continue;
            Remote r = e.getValue();
            byte[] png = r.png;
            if (png == null) continue;
            try {
                if (png != r.builtFrom) {
                    BufferedImage img = prepare(ImageIO.read(new ByteArrayInputStream(png)));
                    r.builtFrom = png;
                    if (img == null) {
                        r.tex = null;
                    } else {
                        r.tex = mc.getTextureManager().getDynamicTextureLocation("arfa_skin" + (texId++), new DynamicTexture(img));
                    }
                }
                if (r.tex == null) continue;
                NetworkPlayerInfo info = net.getPlayerInfo(e.getKey());
                if (info == null) continue;
                if (skinField.get(info) != r.tex) skinField.set(info, r.tex);
                if (typeField != null) typeField.set(info, r.slim ? "slim" : "default");
            } catch (Throwable ignored) {
            }
        }
    }
}
