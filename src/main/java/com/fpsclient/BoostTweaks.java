package com.fpsclient;

import org.lwjgl.opengl.Display;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

/** One-click vanilla video settings that favour frame rate. */
public class BoostTweaks {

    public static void apply() {
        Minecraft mc = Minecraft.getMinecraft();
        GameSettings gs = mc.gameSettings;

        gs.fancyGraphics = false;
        gs.ambientOcclusion = 0;
        gs.particleSetting = 2;          // minimal
        gs.entityShadows = false;
        gs.clouds = 0;
        gs.allowBlockAlternatives = false;
        // VBOs left alone: they can glitch on mobile GL translation layers
        gs.enableVsync = false;
        gs.limitFramerate = 260;         // unlimited
        if (gs.renderDistanceChunks > 4) gs.renderDistanceChunks = 4;
        Settings.cullEntities = true;
        Settings.ultraBoost = true;
        Settings.save();

        Display.setVSyncEnabled(false);
        gs.saveOptions();
        if (mc.renderGlobal != null) mc.renderGlobal.loadRenderers();
    }
}
