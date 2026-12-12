package com.fpsclient;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MouseHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Hold the free look key and move the mouse to look around your player
 * without turning it. Release to snap back.
 */
public class FreeLook {
    public static boolean active;
    private static float offYaw, offPitch;
    private static int prevView;

    /** Mouse helper that diverts mouse movement into the camera while free look is held. */
    public static class Helper extends MouseHelper {
        @Override
        public void mouseXYChange() {
            super.mouseXYChange();
            if (active) {
                addDelta(deltaX, deltaY);
                deltaX = 0;
                deltaY = 0;
            }
        }
    }

    /** Called once per client tick. */
    public static void update(Minecraft mc) {
        if (!(mc.mouseHelper instanceof Helper)) mc.mouseHelper = new Helper();

        boolean want = FpsClientMod.keyFreeLook.isKeyDown() && mc.currentScreen == null && mc.thePlayer != null;
        if (want && !active) {
            active = true;
            offYaw = 0F;
            offPitch = 0F;
            prevView = mc.gameSettings.thirdPersonView;
            if (prevView == 0) mc.gameSettings.thirdPersonView = 1;
        } else if (!want && active) {
            active = false;
            mc.gameSettings.thirdPersonView = prevView;
        }
    }

    private static void addDelta(int dx, int dy) {
        Minecraft mc = Minecraft.getMinecraft();
        float f = mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
        float f1 = f * f * f * 8.0F;
        int invert = mc.gameSettings.invertMouse ? -1 : 1;
        offYaw += dx * f1 * 0.15F;
        offPitch -= dy * f1 * invert * 0.15F;
        if (mc.thePlayer != null) {
            float p = mc.thePlayer.rotationPitch;
            offPitch = MathHelper.clamp_float(offPitch, -90F - p, 90F - p);
        }
    }

    @SubscribeEvent
    public void onCamera(EntityViewRenderEvent.CameraSetup e) {
        if (!active) return;
        e.yaw += offYaw;
        e.pitch += offPitch;
    }
}
