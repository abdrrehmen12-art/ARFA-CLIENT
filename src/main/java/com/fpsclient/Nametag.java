package com.fpsclient;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Draws your own nametag above your head while in third person. */
public class Nametag {

    @SubscribeEvent
    public void onPost(RenderPlayerEvent.Post e) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = e.entityPlayer;
        if (!Settings.ownNametag || p != mc.thePlayer) return;
        if (mc.gameSettings.thirdPersonView == 0 || p.isInvisible()) return;

        RenderManager rm = mc.getRenderManager();
        FontRenderer fr = mc.fontRendererObj;
        String name = p.getDisplayName().getFormattedText();
        float scale = 0.016666668F * 1.6F;
        float yOff = p.height + 0.5F - (p.isSneaking() ? 0.25F : 0F);
        int half = fr.getStringWidth(name) / 2;

        GlStateManager.pushMatrix();
        GlStateManager.translate((float) e.x, (float) e.y + yOff, (float) e.z);
        GL11.glNormal3f(0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-rm.playerViewY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(rm.playerViewX * (mc.gameSettings.thirdPersonView == 2 ? -1 : 1),
                1.0F, 0.0F, 0.0F);
        GlStateManager.scale(-scale, -scale, scale);
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

        GlStateManager.disableTexture2D();
        Tessellator t = Tessellator.getInstance();
        WorldRenderer wr = t.getWorldRenderer();
        wr.begin(7, DefaultVertexFormats.POSITION_COLOR);
        // layout: [A icon][gap][name], centered as a whole
        final int icon = 9, gap = 2;
        int full = half * 2 + icon + gap;
        int x0 = -full / 2;
        int x1 = x0 + full;

        // dark background behind icon + name
        wr.pos(x0 - 1, -1, 0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
        wr.pos(x0 - 1, 8, 0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
        wr.pos(x1 + 1, 8, 0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
        wr.pos(x1 + 1, -1, 0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
        t.draw();
        GlStateManager.enableTexture2D();

        Ui.logo(x0, -1, icon);
        fr.drawString(name, x0 + icon + gap, 0, -1);

        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    /** Draws the ARFA logo left of the name of other players who also use ARFA Client. */
    @SubscribeEvent
    public void onOthers(RenderLivingEvent.Specials.Post e) {
        if (!Settings.onlineLogos || !(e.entity instanceof EntityPlayer)) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = (EntityPlayer) e.entity;
        if (mc.thePlayer == null || p == mc.thePlayer || p.isSneaking() || p.isInvisible()) return;
        if (!ArfaNet.isArfa(p.getName())) return;
        double max = Settings.cullEntities ? 20.0D : 64.0D;
        if (mc.thePlayer.getDistanceSqToEntity(p) > max * max) return;

        RenderManager rm = mc.getRenderManager();
        FontRenderer fr = mc.fontRendererObj;
        int half = fr.getStringWidth(p.getDisplayName().getFormattedText()) / 2;
        float scale = 0.02666667F;
        float yOff = p.height + 0.5F - (p.isChild() ? p.height / 2.0F : 0F);

        GlStateManager.pushMatrix();
        GlStateManager.translate((float) e.x, (float) e.y + yOff, (float) e.z);
        GL11.glNormal3f(0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-rm.playerViewY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(rm.playerViewX * (mc.gameSettings.thirdPersonView == 2 ? -1 : 1),
                1.0F, 0.0F, 0.0F);
        GlStateManager.scale(-scale, -scale, scale);
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

        Gui.drawRect(-half - 12, -1, -half - 1, 8, 0x40000000);
        Ui.logo(-half - 11, -1, 9);

        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }
}
