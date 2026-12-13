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
        write(new File(dir, "logo.png"), Base64.getDecoder().decode(LogoData.PNG_BASE64));
        write(new File(dir, "blank.png"), Base64.getDecoder().decode(BLANK_PNG));

        File cfg = new File(mc, "config/splash.properties");
        cfg.getParentFile().mkdirs();
        Properties p = new Properties();
        if (cfg.exists()) {
            InputStream in = new FileInputStream(cfg);
            try { p.load(in); } finally { in.close(); }
        }
        // 'enabled' is left alone so you can still switch the splash off yourself
        // Lunar-like look: dark teal background, white text, slim bar, no memory bar
        p.setProperty("background", "0x0C1822");
        p.setProperty("font", "0xFFFFFF");
        p.setProperty("barBorder", "0x0C1822");
        p.setProperty("barBackground", "0x2A3A48");
        p.setProperty("bar", "0xFFFFFF");
        p.setProperty("memoryGood", "0x0C1822");
        p.setProperty("memoryWarn", "0x0C1822");
        p.setProperty("memoryLow", "0x0C1822");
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
