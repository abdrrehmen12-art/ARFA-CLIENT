package com.fpsclient;

import org.lwjgl.opengl.GL11;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Replaces the black block outline with a purple one. */
public class BlockOverlay {
    @SubscribeEvent
    public void onHighlight(DrawBlockHighlightEvent e) {
        if (!Settings.blockOverlay) return;
        MovingObjectPosition t = e.target;
        if (t == null || t.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        EntityPlayer p = e.player;
        BlockPos pos = t.getBlockPos();
        Block b = p.worldObj.getBlockState(pos).getBlock();
        if (b.getMaterial() == Material.air || !p.worldObj.getWorldBorder().contains(pos)) return;
        e.setCanceled(true);
        b.setBlockBoundsBasedOnState(p.worldObj, pos);
        double dx = p.lastTickPosX + (p.posX - p.lastTickPosX) * e.partialTicks;
        double dy = p.lastTickPosY + (p.posY - p.lastTickPosY) * e.partialTicks;
        double dz = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * e.partialTicks;
        AxisAlignedBB bb = b.getSelectedBoundingBox(p.worldObj, pos).expand(0.002D, 0.002D, 0.002D).offset(-dx, -dy, -dz);

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableTexture2D();
        GlStateManager.depthMask(false);
        GL11.glLineWidth(2.5F);
        RenderGlobal.drawOutlinedBoundingBox(bb, 176, 77, 255, 230);
        GlStateManager.depthMask(true);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }
}
