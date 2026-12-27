package com.fpsclient;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityPainting;

/**
 * Extra savings while Ultra Boost is on: no rain or snow drawing, and
 * item frames / paintings are only drawn when you are fairly close.
 */
public class UltraBoost {
    private static int ticks = 0;
    private static boolean applied = false;

    public static void tick(Minecraft mc) {
        if (mc.theWorld == null) return;
        boolean on = Settings.ultraBoost;

        if (on) {
            mc.theWorld.setRainStrength(0F);
            mc.theWorld.setThunderStrength(0F);
        }

        // new entities keep appearing, so refresh once a second
        if (++ticks < 20 || (!on && !applied)) return;
        ticks = 0;
        for (Object o : mc.theWorld.loadedEntityList) {
            Entity e = (Entity) o;
            if (e instanceof EntityItemFrame) e.renderDistanceWeight = on ? 0.04D : 1.0D;
            else if (e instanceof EntityPainting) e.renderDistanceWeight = on ? 0.5D : 1.0D;
        }
        applied = on;
    }
}
