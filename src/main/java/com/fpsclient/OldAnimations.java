package com.fpsclient;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * 1.7 style block-hit: the sword keeps its blocking pose and swings at the same
 * time (vanilla 1.8 freezes the swing while you block). Only active while
 * blocking and swinging in first person; everything else stays vanilla.
 */
public class OldAnimations {
    private static boolean reflectionTried;
    private static Field progressField, prevProgressField;

    /** Find ItemRenderer's two float fields (equippedProgress, prevEquippedProgress) by type. */
    private static void initReflection() {
        if (reflectionTried) return;
        reflectionTried = true;
        try {
            List<Field> floats = new ArrayList<Field>();
            for (Field f : ItemRenderer.class.getDeclaredFields()) {
                if (f.getType() == float.class) floats.add(f);
            }
            if (floats.size() >= 2) {
                progressField = floats.get(0);
                prevProgressField = floats.get(1);
                progressField.setAccessible(true);
                prevProgressField.setAccessible(true);
            }
        } catch (Throwable ignored) {
            progressField = null;
            prevProgressField = null;
        }
    }

    @SubscribeEvent
    public void onHand(RenderHandEvent e) {
        if (!Settings.oldAnimations) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP p = mc.thePlayer;
        if (p == null || mc.theWorld == null || mc.gameSettings.thirdPersonView != 0) return;

        ItemStack stack = p.getHeldItem();
        if (stack == null || !p.isUsingItem() || stack.getItemUseAction() != EnumAction.BLOCK) return;

        float swing = p.getSwingProgress(e.partialTicks);
        if (swing <= 0F) return; // not swinging: vanilla looks identical

        e.setCanceled(true);
        render(mc, p, stack, e.partialTicks, swing);
    }

    private void render(Minecraft mc, EntityPlayerSP p, ItemStack stack, float pt, float swing) {
        initReflection();
        float equipped = 1F, prevEquipped = 1F;
        try {
            if (progressField != null) {
                ItemRenderer ir = mc.getItemRenderer();
                equipped = progressField.getFloat(ir);
                prevEquipped = prevProgressField.getFloat(ir);
            }
        } catch (Throwable ignored) {
        }
        float equip = 1.0F - (prevEquipped + (equipped - prevEquipped) * pt);

        // camera-relative lighting, like vanilla
        float pitch = p.prevRotationPitch + (p.rotationPitch - p.prevRotationPitch) * pt;
        float yaw = p.prevRotationYaw + (p.rotationYaw - p.prevRotationYaw) * pt;
        GlStateManager.pushMatrix();
        GlStateManager.rotate(pitch, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(yaw, 0.0F, 1.0F, 0.0F);
        RenderHelper.enableStandardItemLighting();
        GlStateManager.popMatrix();

        int light = mc.theWorld.getCombinedLight(new BlockPos(p.posX, p.posY + p.getEyeHeight(), p.posZ), 0);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,
                (float) (light & 65535), (float) (light >> 16));

        // the small sway when you turn
        float armPitch = p.prevRenderArmPitch + (p.renderArmPitch - p.prevRenderArmPitch) * pt;
        float armYaw = p.prevRenderArmYaw + (p.renderArmYaw - p.prevRenderArmYaw) * pt;
        GlStateManager.rotate((p.rotationPitch - armPitch) * 0.1F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate((p.rotationYaw - armYaw) * 0.1F, 0.0F, 1.0F, 0.0F);

        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();
        try {
            // swing transform + block transform together = 1.7 block-hit
            GlStateManager.translate(0.56F, -0.52F, -0.71999997F);
            GlStateManager.translate(0.0F, equip * -0.6F, 0.0F);
            GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
            float f = MathHelper.sin(swing * swing * (float) Math.PI);
            float f1 = MathHelper.sin(MathHelper.sqrt_float(swing) * (float) Math.PI);
            GlStateManager.rotate(f * -20.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(f1 * -20.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(f1 * -80.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.scale(0.4F, 0.4F, 0.4F);

            GlStateManager.translate(-0.5F, 0.2F, 0.0F);
            GlStateManager.rotate(30.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-80.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(60.0F, 0.0F, 1.0F, 0.0F);

            mc.getItemRenderer().renderItem(p, stack, ItemCameraTransforms.TransformType.FIRST_PERSON);
        } finally {
            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
            RenderHelper.disableStandardItemLighting();
        }
    }
}
