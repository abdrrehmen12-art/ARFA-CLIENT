package com.fpsclient;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Remembers the distance of your last hit, for the Reach HUD element (information only). */
public class Reach {
    private static double last = -1D;
    private static long when;

    @SubscribeEvent
    public void onAttack(AttackEntityEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || e.entityPlayer != mc.thePlayer) return;
        MovingObjectPosition mop = mc.objectMouseOver;
        if (mop == null || mop.hitVec == null || mop.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY) return;
        Vec3 eye = mc.thePlayer.getPositionEyes(1F);
        last = eye.distanceTo(mop.hitVec);
        when = System.currentTimeMillis();
    }

    public static String text() {
        if (last < 0D) return "Reach: --";
        return String.format("Reach: %.2f", last);
    }
}
