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
    private static final String RING_PNG = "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XbcVMqTm4MizSZSNaUd8JQ3eInzeAYiyaqXA2Zg2Cmb+pA+W1vd/uaPFn25X4jB2Ld8xJose2nXHzJ2DXztQuw4sZYNxCED4mUwK1gJsetuypvct+vqj7bmeRaNRFFrKdX1byb6h5+LHD352eOfg96M0C7RrFcUWt77nXwNm/HAxc47jROpvVe18gFQnSHRZW8qTqc2rvKu7PtzUV1riR5nRcRrHOcfzx6ITOx7affuyAyOPnGLwMwHQzzEJtPh91rvmfvkTV3avvyuIgTiLwpzt+QCwf2hL/Pzxr5Z3Dz5SHYkOp9qksMSFpRyxlFWfXFRndPg1MqORmVhrE0NBUHJ77GnNa7w5re8u9jQt9WGAIIlCSzzft4E9Q4//xXf3fODDI+GehMHPBEC/gOVBAFjZ/zsL1s742P1NXsu0cmyQmST0LMe1lJLhaFAfHNkcHhx5MhyovJiMhIfSMB3WiY5gTKrrk4ziKA+e3SIlr9eelJ/rTCks86cUl/pN7iTJDBAkcSjK9n1LUInLx54++pl3Pn3kv2820OCEHxMA/QKXCA0M2vPTnRum/+G7FnS/5wu+7RarKRClUWwpG44ltiglSQYEyYguJyd1lIzpKCtrGMCxCuJYJcnZHeJbLWILoI3RUaLTVKewxHNdCwjTNNwx+LXf2Xz4039/qrozHv8euNTHBEBvkd7A5OIV3jW9v/lvruz61Y+1+lPmGQNEGWqlvEbHSimtTO1wQQUltWIdozMNpMZoo40YJa4oC3Z9s99IdPyVVwfv+9TWY1/65rHKC9XX/53EBEBvgd6AUmoiKPNOm5rdsX7q7I5bbukrLb292Z+6xJHxi0NOv16/QmgMEKXAaHR4y9GxH35999AD39w79PC+IDkxPlyoTyTyqc8EQG/BoiGBgjrr6exYObTnZuc6C1d0teVmX1Lyeqb6dnu3LfkmaCDKqmNRNvjaWHzk4Knqrv0ng20Dg8Gr1URXzipGYuAzAdDbpmHVxMEfP25XXSmrfs9f1tDNRERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERERET/P/u/MkoWB1CnleIAAAAASUVORK5CYII=";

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
