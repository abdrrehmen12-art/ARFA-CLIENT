package com.fpsclient;

import net.minecraft.client.Minecraft;

/** Small utility mods: zoom (hold key) and fullbright. Called once per client tick. */
public class Extras {
    private static boolean zooming = false;
    private static float savedFov, savedSens;

    private static boolean brightApplied = false;
    private static float savedGamma;

    public static void tick(Minecraft mc) {
        // ---- zoom ----
        boolean want = Settings.zoom && mc.currentScreen == null && mc.thePlayer != null
                && FpsClientMod.keyZoom != null && FpsClientMod.keyZoom.isKeyDown();
        if (want && !zooming) {
            savedFov = mc.gameSettings.fovSetting;
            savedSens = mc.gameSettings.mouseSensitivity;
            zooming = true;
        }
        if (zooming) {
            if (want) {
                mc.gameSettings.fovSetting = 20.0F;
                mc.gameSettings.mouseSensitivity = Math.max(0.02F, savedSens * 0.4F);
            } else {
                mc.gameSettings.fovSetting = savedFov;
                mc.gameSettings.mouseSensitivity = savedSens;
                zooming = false;
            }
        }

        // ---- fullbright ----
        if (Settings.fullbright && !brightApplied) {
            savedGamma = mc.gameSettings.gammaSetting;
            brightApplied = true;
        }
        if (Settings.fullbright) {
            mc.gameSettings.gammaSetting = 1000.0F;
        } else if (brightApplied) {
            mc.gameSettings.gammaSetting = savedGamma;
            brightApplied = false;
        }
    }
}
