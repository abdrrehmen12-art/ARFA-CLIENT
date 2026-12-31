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
    public static boolean showCoords = true;
    public static boolean showPing = false;
    public static boolean armorHud = true;
    public static boolean zoom = true;
    public static boolean fullbright = false;
    public static boolean showClock = true;
    public static boolean showPotions = true;
    public static boolean customCrosshair = true;
    public static boolean customSkin = false;
    public static boolean customMenus = false;
    public static boolean showDirection = false;
    public static boolean showSpeed = false;
    public static boolean showDays = false;
    public static boolean showServer = false;
    public static boolean showReach = false;
    public static boolean toggleSneak = false;
    public static boolean blockOverlay = false;
    /** Client-side time of day: 0 off, 1 day, 2 sunset, 3 night. */
    public static int timeMode = 0;
    public static String skinFile = "";

    /** Address of your ARFA presence server, e.g. "https://arfa.example.com". Empty = feature off. */
    public static final String DEFAULT_API = "";
    public static String apiUrl = DEFAULT_API;

    /** HUD element positions / scales, indexed by Hud.FPS, Hud.CPS, Hud.KEYS, Hud.SPRINT. */
    public static final int[] DEF_X = {4, 4, 4, 4, 60, 60, 80, 60, 4, 130, 130, 130, 130, 130};
    public static final int[] DEF_Y = {4, 20, 38, 130, 4, 20, 54, 36, 150, 4, 20, 36, 52, 68};
    public static final int[] x = DEF_X.clone();
    public static final int[] y = DEF_Y.clone();
    public static final float[] scale = {1F, 1F, 1F, 1F, 1F, 1F, 1F, 1F, 1F, 1F, 1F, 1F, 1F, 1F};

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
        showCoords = cfg.get("hud", "showCoords", true).getBoolean();
        showPing = cfg.get("hud", "showPing", false).getBoolean();
        armorHud = cfg.get("hud", "armorHud", true).getBoolean();
        zoom = cfg.get("hud", "zoom", true).getBoolean();
        fullbright = cfg.get("hud", "fullbright", false).getBoolean();
        showClock = cfg.get("hud", "showClock", true).getBoolean();
        showPotions = cfg.get("hud", "showPotions", true).getBoolean();
        customCrosshair = cfg.get("hud", "customCrosshair", true).getBoolean();
        customSkin = cfg.get("hud", "customSkin", false).getBoolean();
        customMenus = cfg.get("hud", "customMenus", false).getBoolean();
        skinFile = cfg.get("hud", "skinFile", "").getString().trim();
        showDirection = cfg.get("hud", "showDirection", false).getBoolean();
        showSpeed = cfg.get("hud", "showSpeed", false).getBoolean();
        showDays = cfg.get("hud", "showDays", false).getBoolean();
        showServer = cfg.get("hud", "showServer", false).getBoolean();
        showReach = cfg.get("hud", "showReach", false).getBoolean();
        toggleSneak = cfg.get("hud", "toggleSneak", false).getBoolean();
        blockOverlay = cfg.get("hud", "blockOverlay", false).getBoolean();
        timeMode = cfg.get("hud", "timeMode", 0).getInt();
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
        cfg.get("hud", "showCoords", true).set(showCoords);
        cfg.get("hud", "showPing", false).set(showPing);
        cfg.get("hud", "armorHud", true).set(armorHud);
        cfg.get("hud", "zoom", true).set(zoom);
        cfg.get("hud", "fullbright", false).set(fullbright);
        cfg.get("hud", "showClock", true).set(showClock);
        cfg.get("hud", "showPotions", true).set(showPotions);
        cfg.get("hud", "customCrosshair", true).set(customCrosshair);
        cfg.get("hud", "customSkin", false).set(customSkin);
        cfg.get("hud", "customMenus", false).set(customMenus);
        cfg.get("hud", "skinFile", "").set(skinFile);
        cfg.get("hud", "showDirection", false).set(showDirection);
        cfg.get("hud", "showSpeed", false).set(showSpeed);
        cfg.get("hud", "showDays", false).set(showDays);
        cfg.get("hud", "showServer", false).set(showServer);
        cfg.get("hud", "showReach", false).set(showReach);
        cfg.get("hud", "toggleSneak", false).set(toggleSneak);
        cfg.get("hud", "blockOverlay", false).set(blockOverlay);
        cfg.get("hud", "timeMode", 0).set(timeMode);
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
