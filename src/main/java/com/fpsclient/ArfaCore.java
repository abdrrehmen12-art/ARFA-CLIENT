package com.fpsclient;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Base64;
import java.util.Map;
import java.util.Properties;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

/**
 * Runs before Minecraft starts loading. It restyles Forge's startup screen
 * (config/splash.properties + a small resource folder): dark background,
 * ARFA logo, no spinning Forge logo. Everything is wrapped in try/catch, so a
 * failure can never stop the game from starting.
 */
@IFMLLoadingPlugin.MCVersion("1.8.9")
@IFMLLoadingPlugin.TransformerExclusions({"com.fpsclient."})
public class ArfaCore implements IFMLLoadingPlugin {

    // small purple ring with the ARFA logo inside (shown in the middle of the startup screen)
    private static final String RING_PNG = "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";

    private static final String BLANK_PNG = "iVBORw0KGgoAAAANSUhEUgAAAAIAAAACCAYAAABytg0kAAAAC0lEQVR4XmNgQAcAABIAAQu7JJwAAAAASUVORK5CYII=";

    @Override
    public void injectData(Map<String, Object> data) {
        try {
            File mc = (File) data.get("mcLocation");
            if (mc != null) applySplash(mc);
        } catch (Throwable ignored) {
        }
    }

    private static void applySplash(File mc) throws Exception {
        File dir = new File(mc, "resources/assets/arfa/textures/gui");
        dir.mkdirs();
        write(new File(dir, "logo.png"), Base64.getDecoder().decode(RING_PNG));
        write(new File(dir, "blank.png"), Base64.getDecoder().decode(BLANK_PNG));

        File cfg = new File(mc, "config/splash.properties");
        cfg.getParentFile().mkdirs();
        Properties p = new Properties();
        if (cfg.exists()) {
            InputStream in = new FileInputStream(cfg);
            try { p.load(in); } finally { in.close(); }
        }
        // 'enabled' is left alone so you can still switch the splash off yourself
        // CM-style look: flat dark grey, small ring logo, slim purple bar, no memory bar
        p.setProperty("background", "0x181818");
        p.setProperty("font", "0xFFFFFF");
        p.setProperty("barBorder", "0x181818");
        p.setProperty("barBackground", "0x2C2C2C");
        p.setProperty("bar", "0xB04DFF");
        p.setProperty("memoryGood", "0x181818");
        p.setProperty("memoryWarn", "0x181818");
        p.setProperty("memoryLow", "0x181818");
        p.setProperty("logoTexture", "arfa:textures/gui/logo.png");
        p.setProperty("forgeTexture", "arfa:textures/gui/blank.png");
        p.setProperty("forgeFallbackTexture", "arfa:textures/gui/blank.png");
        p.setProperty("resourcePackPath", "resources");
        OutputStream out = new FileOutputStream(cfg);
        try { p.store(out, "ARFA Client startup screen"); } finally { out.close(); }
    }

    private static void write(File f, byte[] bytes) throws Exception {
        OutputStream out = new FileOutputStream(f);
        try { out.write(bytes); } finally { out.close(); }
    }

    @Override public String[] getASMTransformerClass() { return new String[0]; }
    @Override public String getModContainerClass() { return null; }
    @Override public String getSetupClass() { return null; }
    @Override public String getAccessTransformerClass() { return null; }
}
