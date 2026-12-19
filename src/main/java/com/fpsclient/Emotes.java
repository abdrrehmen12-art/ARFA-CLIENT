package com.fpsclient;

import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/**
 * Client-side emotes for the local player (original animations).
 * Other players cannot see them since nothing is sent to the server.
 */
public class Emotes {

    public enum Emote {
        PARTY("Groove", 0),
        WAVE("Wave", 100),
        SPIN("Spin", 0),
        CHEER("Cheer", 0),
        FLOSS("Floss", 0),
        DAB("Dab", 0),
        CLAP("Clap", 0),
        FLIP("Flip", 0),
        ROBOT("Robot", 0),
        HEADBANG("Headbang", 0);

        public final String label;
        public final int duration; // ticks, 0 = until cancelled

        Emote(String label, int duration) {
            this.label = label;
            this.duration = duration;
        }
    }

    public static Emote current = null;
    private static int ticks = 0;
    private static int prevView = 0;
    private static boolean modelsInstalled = false;

    public static void start(Emote e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!modelsInstalled) installModels(mc);
        if (current == null) prevView = mc.gameSettings.thirdPersonView;
        current = e;
        ticks = 0;
        mc.gameSettings.thirdPersonView = 1; // second perspective (behind you)
    }

    public static void stop() {
        if (current == null) return;
        current = null;
        Minecraft.getMinecraft().gameSettings.thirdPersonView = prevView;
    }

    public static void tick() {
        if (current == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) { current = null; return; }
        ticks++;
        // walking does NOT cancel an emote; only jumping, the Stop button or its timer does
        boolean jumped = mc.thePlayer.movementInput != null && mc.thePlayer.movementInput.jump;
        if (jumped || (current.duration > 0 && ticks > current.duration)) stop();
    }

    /** Swap each skin renderer's main model for one that can apply emote poses. */
    private static void installModels(Minecraft mc) {
        Map<String, RenderPlayer> skins = mc.getRenderManager().getSkinMap();
        for (Map.Entry<String, RenderPlayer> en : skins.entrySet()) {
            RenderPlayer rp = en.getValue();
            boolean slim = "slim".equals(en.getKey());
            ReflectionHelper.setPrivateValue(RendererLivingEntity.class, rp,
                    new EmoteModel(rp.getMainModel(), slim), "mainModel", "field_77045_g");
        }
        modelsInstalled = true;
    }

    /** Left click stops the emote (and is swallowed so it doesn't also hit). */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMouse(MouseEvent e) {
        if (current != null && e.buttonstate && e.button == 0
                && Minecraft.getMinecraft().currentScreen == null) {
            stop();
            e.setCanceled(true);
        }
    }

    // ---- whole-body transforms (bounce / spin) ----

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPre(RenderPlayerEvent.Pre e) {
        if (current == null || e.entityPlayer != Minecraft.getMinecraft().thePlayer) return;
        float t = e.entityPlayer.ticksExisted + e.partialRenderTick;

        GlStateManager.pushMatrix();
        switch (current) {
            case PARTY:
                GlStateManager.translate(0.0F, Math.abs(MathHelperSin(t * 0.5F)) * 0.12F, 0.0F);
                break;
            case CHEER:
                GlStateManager.translate(0.0F, Math.abs(MathHelperSin(t * 0.4F)) * 0.3F, 0.0F);
                break;
            case SPIN:
                GlStateManager.translate((float) e.x, (float) e.y, (float) e.z);
                GlStateManager.rotate(t * 25.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.translate((float) -e.x, (float) -e.y, (float) -e.z);
                break;
            case FLOSS:
                GlStateManager.translate(0.0F, Math.abs(MathHelperSin(t * 0.5F)) * 0.04F, 0.0F);
                break;
            case HEADBANG:
                GlStateManager.translate(0.0F, Math.abs(MathHelperSin(t * 0.9F)) * 0.05F, 0.0F);
                break;
            case FLIP: {
                float cycle = (t % 50.0F) / 50.0F;
                float k = Math.min(cycle / 0.6F, 1.0F);
                float lift = (float) Math.sin(k * Math.PI) * 1.1F;
                float ang = k * 360.0F;
                float yaw = 180.0F - (e.entityPlayer.prevRenderYawOffset
                        + (e.entityPlayer.renderYawOffset - e.entityPlayer.prevRenderYawOffset) * e.partialRenderTick);
                GlStateManager.translate((float) e.x, (float) e.y + lift + 0.9F, (float) e.z);
                GlStateManager.rotate(yaw, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(ang, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(-yaw, 0.0F, 1.0F, 0.0F);
                GlStateManager.translate((float) -e.x, (float) -e.y - 0.9F, (float) -e.z);
                break;
            }
            default:
                break;
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPost(RenderPlayerEvent.Post e) {
        if (current == null || e.entityPlayer != Minecraft.getMinecraft().thePlayer) return;
        GlStateManager.popMatrix();
    }

    private static float MathHelperSin(float v) {
        return (float) Math.sin(v);
    }

    // ---- limb poses, called from EmoteModel ----

    public static void pose(ModelPlayer m, float t, boolean standing) {
        if (current == null) return;
        float s = (float) Math.sin(t * 0.5F);
        float pi = (float) Math.PI;
        switch (current) {
            case PARTY:
                m.bipedRightArm.rotateAngleX = -2.6F + s * 0.5F;
                m.bipedLeftArm.rotateAngleX = -2.6F - s * 0.5F;
                m.bipedRightArm.rotateAngleZ = 0.3F + s * 0.3F;
                m.bipedLeftArm.rotateAngleZ = -0.3F + s * 0.3F;
                if (standing) {
                    m.bipedRightLeg.rotateAngleX = s * 0.7F;
                    m.bipedLeftLeg.rotateAngleX = -s * 0.7F;
                }
                m.bipedHead.rotateAngleZ = s * 0.15F;
                m.bipedHead.rotateAngleY = -s * 0.35F;
                m.bipedBody.rotateAngleZ = s * 0.1F;
                m.bipedBody.rotateAngleY = s * 0.3F;
                break;
            case WAVE:
                m.bipedRightArm.rotateAngleX = -2.8F;
                m.bipedRightArm.rotateAngleZ = (float) Math.sin(t * 0.6F) * 0.5F;
                break;
            case SPIN:
                m.bipedRightArm.rotateAngleZ = 1.5F;
                m.bipedLeftArm.rotateAngleZ = -1.5F;
                m.bipedRightArm.rotateAngleX = 0F;
                m.bipedLeftArm.rotateAngleX = 0F;
                break;
            case CHEER:
                float c = (float) Math.sin(t * 0.4F);
                m.bipedRightArm.rotateAngleX = -pi + c * 0.25F;
                m.bipedLeftArm.rotateAngleX = -pi + c * 0.25F;
                m.bipedRightArm.rotateAngleZ = 0.4F;
                m.bipedLeftArm.rotateAngleZ = -0.4F;
                if (standing) {
                    m.bipedRightLeg.rotateAngleX = 0.2F;
                    m.bipedLeftLeg.rotateAngleX = -0.2F;
                }
                break;
            case FLOSS: {
                float f = (float) Math.sin(t * 0.5F);
                m.bipedRightArm.rotateAngleX = 0.5F;
                m.bipedLeftArm.rotateAngleX = 0.5F;
                m.bipedRightArm.rotateAngleZ = f * 0.9F + 0.2F;
                m.bipedLeftArm.rotateAngleZ = f * 0.9F - 0.2F;
                m.bipedBody.rotateAngleY = f * 0.3F;
                if (standing) {
                    m.bipedRightLeg.rotateAngleZ = f * 0.2F;
                    m.bipedLeftLeg.rotateAngleZ = f * 0.2F;
                    m.bipedRightLeg.rotateAngleX = -f * 0.2F;
                    m.bipedLeftLeg.rotateAngleX = f * 0.2F;
                }
                break;
            }
            case DAB:
                m.bipedHead.rotateAngleX = 0.6F;
                m.bipedHead.rotateAngleY = 0.5F;
                m.bipedRightArm.rotateAngleX = -1.2F;
                m.bipedRightArm.rotateAngleZ = -0.9F;
                m.bipedLeftArm.rotateAngleX = -1.5F;
                m.bipedLeftArm.rotateAngleY = -1.0F;
                m.bipedLeftArm.rotateAngleZ = 0.2F;
                break;
            case CLAP: {
                float cl = (float) Math.sin(t * 0.8F);
                m.bipedRightArm.rotateAngleX = -1.3F;
                m.bipedLeftArm.rotateAngleX = -1.3F;
                m.bipedRightArm.rotateAngleY = -0.1F - cl * 0.5F;
                m.bipedLeftArm.rotateAngleY = 0.1F + cl * 0.5F;
                break;
            }
            case ROBOT: {
                int step = ((int) (t / 12.0F)) % 4;
                float[][] r = {{-1.57F, 0F}, {0F, 1.57F}, {-1.57F, 1.57F}, {0F, 0F}};
                m.bipedRightArm.rotateAngleX = r[step][0];
                m.bipedRightArm.rotateAngleZ = r[step][1];
                m.bipedLeftArm.rotateAngleX = r[(step + 2) % 4][0];
                m.bipedLeftArm.rotateAngleZ = -r[(step + 2) % 4][1];
                m.bipedHead.rotateAngleY = (step % 2 == 0 ? 0.5F : -0.5F);
                break;
            }
            case HEADBANG:
                m.bipedHead.rotateAngleX = 0.5F * (float) Math.sin(t * 0.9F) + 0.3F;
                m.bipedRightArm.rotateAngleX = -1.0F;
                m.bipedRightArm.rotateAngleY = -0.4F;
                m.bipedLeftArm.rotateAngleX = -1.2F;
                m.bipedLeftArm.rotateAngleY = 0.6F;
                m.bipedRightArm.rotateAngleZ = 0.2F + (float) Math.sin(t * 1.8F) * 0.2F;
                break;
            case FLIP:
                m.bipedRightArm.rotateAngleX = -2.2F;
                m.bipedLeftArm.rotateAngleX = -2.2F;
                m.bipedRightLeg.rotateAngleX = -0.6F;
                m.bipedLeftLeg.rotateAngleX = -0.6F;
                break;
        }
    }
}
