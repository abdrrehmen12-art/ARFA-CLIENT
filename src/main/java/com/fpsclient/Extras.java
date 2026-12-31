package com.fpsclient;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

/** Small utility mods: zoom (hold key) and fullbright. Called once per client tick. */
public class Extras {
    private static boolean zooming = false;
    private static float savedFov, savedSens;

    private static boolean sneakOn = false, sneakHeld = false;

    /** Toggle sneak: press the sneak key once to start sneaking, again to stop. Call at the START of a tick. */
    public static void sneakTick(Minecraft mc) {
        int k = mc.gameSettings.keyBindSneak.getKeyCode();
        if (Settings.toggleSneak && mc.thePlayer != null && mc.currentScreen == null) {
            boolean raw = k > 0 ? Keyboard.isKeyDown(k) : (k < 0 && Mouse.isButtonDown(k + 100));
            if (raw && !sneakHeld) sneakOn = !sneakOn;
            sneakHeld = raw;
            KeyBinding.setKeyBindState(k, sneakOn || raw);
        } else if (sneakOn) {
            sneakOn = false;
            KeyBinding.setKeyBindState(k, false);
        }
    }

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

        // ---- time changer (client side only) ----
        if (Settings.timeMode > 0 && mc.theWorld != null) {
            long t = Settings.timeMode == 1 ? 6000L : (Settings.timeMode == 2 ? 12500L : 18000L);
            mc.theWorld.setWorldTime(t);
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
