package com.fpsclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Custom ARFA crosshair (replaces the vanilla one in first person). */
public class Crosshair {
    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre e) {
        if (e.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;
        if (!Settings.customCrosshair) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.thirdPersonView != 0 || mc.gameSettings.showDebugInfo) return;
        e.setCanceled(true);
        int cx = e.resolution.getScaledWidth() / 2;
        int cy = e.resolution.getScaledHeight() / 2;
        int gap = 2, len = 5;
        int dark = 0xAA000000, col = 0xFFFFFFFF, acc = 0xFF8B40F2;
        // outline
        Gui.drawRect(cx - 1, cy - gap - len - 1, cx + 2, cy - gap + 1, dark);
        Gui.drawRect(cx - 1, cy + gap, cx + 2, cy + gap + len + 1, dark);
        Gui.drawRect(cx - gap - len - 1, cy - 1, cx - gap + 1, cy + 2, dark);
        Gui.drawRect(cx + gap, cy - 1, cx + gap + len + 1, cy + 2, dark);
        // arms
        Gui.drawRect(cx, cy - gap - len, cx + 1, cy - gap, col);
        Gui.drawRect(cx, cy + gap + 1, cx + 1, cy + gap + len + 1, col);
        Gui.drawRect(cx - gap - len, cy, cx - gap, cy + 1, col);
        Gui.drawRect(cx + gap + 1, cy, cx + gap + len + 1, cy + 1, col);
        // centre dot
        Gui.drawRect(cx, cy, cx + 1, cy + 1, acc);
    }
}
