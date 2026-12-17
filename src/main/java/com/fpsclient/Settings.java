package com.fpsclient;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Settings {
    public static boolean showFps = true;
    public static boolean showCps = true;
    public static boolean keystrokes = true;
    public static boolean ownNametag = true;
    public static boolean toggleSprint = false;
    public static boolean noHurtCam = true;
    public static boolean oldAnimations = true;
    public static boolean cullEntities = true;
    public static boolean onlineLogos = true;
    public static boolean customCape = true;

    /** Address of your ARFA presence server, e.g. "https://arfa.example.com". Empty = feature off. */
    public static final String DEFAULT_API = "";
    public static String apiUrl = DEFAULT_API;

    /** HUD element positions / scales, indexed by Hud.FPS, Hud.CPS, Hud.KEYS, Hud.SPRINT. */
    public static final int[] DEF_X = {4, 4, 4, 4};
    public static final int[] DEF_Y = {4, 20, 38, 130};
    public static final int[] x = DEF_X.clone();
    public static final int[] y = DEF_Y.clone();
    public static final float[] scale = {1F, 1F, 1F, 1F};

    private static Configuration cfg;

    public static void load(File file) {
        cfg = new Configuration(file);
        showFps = cfg.get("hud", "showFps", true).getBoolean();
        showCps = cfg.get("hud", "showCps", true).getBoolean();
        keystrokes = cfg.get("hud", "keystrokes", true).getBoolean();
        ownNametag = cfg.get("hud", "ownNametag", true).getBoolean();
        toggleSprint = cfg.get("hud", "toggleSprint", false).getBoolean();
        noHurtCam = cfg.get("hud", "noHurtCam", true).getBoolean();
        oldAnimations = cfg.get("hud", "oldAnimations", true).getBoolean();
        cullEntities = cfg.get("hud", "cullEntities", true).getBoolean();
        onlineLogos = cfg.get("hud", "onlineLogos", true).getBoolean();
        customCape = cfg.get("hud", "customCape", true).getBoolean();
        apiUrl = cfg.get("online", "apiUrl", DEFAULT_API).getString().trim();
        for (int i = 0; i < Hud.COUNT; i++) {
            x[i] = cfg.get("layout", "x" + i, DEF_X[i]).getInt();
            y[i] = cfg.get("layout", "y" + i, DEF_Y[i]).getInt();
            scale[i] = (float) cfg.get("layout", "scale" + i, 1.0D).getDouble();
        }
        cfg.save();
    }

    public static void save() {
        if (cfg == null) return;
        cfg.get("hud", "showFps", true).set(showFps);
        cfg.get("hud", "showCps", true).set(showCps);
        cfg.get("hud", "keystrokes", true).set(keystrokes);
        cfg.get("hud", "ownNametag", true).set(ownNametag);
        cfg.get("hud", "toggleSprint", false).set(toggleSprint);
        cfg.get("hud", "noHurtCam", true).set(noHurtCam);
        cfg.get("hud", "oldAnimations", true).set(oldAnimations);
        cfg.get("hud", "cullEntities", true).set(cullEntities);
        cfg.get("hud", "onlineLogos", true).set(onlineLogos);
        cfg.get("hud", "customCape", true).set(customCape);
        for (int i = 0; i < Hud.COUNT; i++) {
            cfg.get("layout", "x" + i, DEF_X[i]).set(x[i]);
            cfg.get("layout", "y" + i, DEF_Y[i]).set(y[i]);
            cfg.get("layout", "scale" + i, 1.0D).set((double) scale[i]);
        }
        cfg.save();
    }

    public static void resetLayout() {
        for (int i = 0; i < Hud.COUNT; i++) {
            x[i] = DEF_X[i];
            y[i] = DEF_Y[i];
            scale[i] = 1F;
        }
        save();
    }
}
