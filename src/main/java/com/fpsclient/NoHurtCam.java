package com.fpsclient;

import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Removes the camera shake when you take damage. hurtTime is zeroed just before
 * the game applies the hurt camera and restored right after, so the red
 * damage flash on your model still works.
 */
public class NoHurtCam {
    private EntityLivingBase target;
    private int saved;

    @SubscribeEvent
    public void beforeHurtCam(EntityViewRenderEvent.FOVModifier e) {
        if (!Settings.noHurtCam || target != null) return;
        if (e.entity instanceof EntityLivingBase) {
            EntityLivingBase l = (EntityLivingBase) e.entity;
            if (l.hurtTime > 0) {
                target = l;
                saved = l.hurtTime;
                l.hurtTime = 0;
            }
        }
    }

    @SubscribeEvent
    public void afterHurtCam(EntityViewRenderEvent.CameraSetup e) {
        restore();
    }

    @SubscribeEvent
    public void frameEnd(TickEvent.RenderTickEvent e) {
        if (e.phase == TickEvent.Phase.END) restore();
    }

    private void restore() {
        if (target != null) {
            target.hurtTime = saved;
            target = null;
        }
    }
}
