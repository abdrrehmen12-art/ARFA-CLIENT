package com.fpsclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * FPS boost for crowded places (lobbies, servers with many holograms):
 * stops drawing far-away mobs/players/armor stands and far-away nametags.
 */
public class EntityCulling {
    private static final double MAX_PLAYER_SQ = 48.0D * 48.0D;
    private static final double MAX_OTHER_SQ = 28.0D * 28.0D;
    private static final double MAX_NAMETAG_SQ = 20.0D * 20.0D;

    @SubscribeEvent
    public void onLiving(RenderLivingEvent.Pre e) {
        if (!Settings.cullEntities) return;
        EntityPlayerSP me = Minecraft.getMinecraft().thePlayer;
        EntityLivingBase en = e.entity;
        if (me == null || en == me) return;
        double max = en instanceof EntityPlayer ? MAX_PLAYER_SQ : MAX_OTHER_SQ;
        if (me.getDistanceSqToEntity(en) > max) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onNametag(RenderLivingEvent.Specials.Pre e) {
        if (!Settings.cullEntities) return;
        EntityPlayerSP me = Minecraft.getMinecraft().thePlayer;
        if (me == null || e.entity == me) return;
        if (me.getDistanceSqToEntity(e.entity) > MAX_NAMETAG_SQ) e.setCanceled(true);
    }
}
