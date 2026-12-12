package com.fpsclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.entity.Entity;

/**
 * Player model that applies emote poses to the local player. It shares the
 * original model's parts so layers that captured them (e.g. custom heads)
 * keep following the animation.
 */
public class EmoteModel extends ModelPlayer {

    public EmoteModel(ModelPlayer o, boolean slim) {
        super(0.0F, slim);
        bipedHead = o.bipedHead;
        bipedHeadwear = o.bipedHeadwear;
        bipedBody = o.bipedBody;
        bipedRightArm = o.bipedRightArm;
        bipedLeftArm = o.bipedLeftArm;
        bipedRightLeg = o.bipedRightLeg;
        bipedLeftLeg = o.bipedLeftLeg;
        bipedLeftArmwear = o.bipedLeftArmwear;
        bipedRightArmwear = o.bipedRightArmwear;
        bipedLeftLegwear = o.bipedLeftLegwear;
        bipedRightLegwear = o.bipedRightLegwear;
        bipedBodyWear = o.bipedBodyWear;
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
                                  float netHeadYaw, float headPitch, float scale, Entity entity) {
        // ModelBiped never resets these, so a finished emote would leave you tilted
        bipedBody.rotateAngleY = 0F;
        bipedBody.rotateAngleZ = 0F;
        bipedHead.rotateAngleZ = 0F;
        super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);

        if (Emotes.current != null && entity == Minecraft.getMinecraft().thePlayer) {
            Emotes.pose(this, ageInTicks, limbSwingAmount < 0.05F);
            // keep the second skin layer in sync with the base layer
            copyModelAngles(bipedLeftLeg, bipedLeftLegwear);
            copyModelAngles(bipedRightLeg, bipedRightLegwear);
            copyModelAngles(bipedLeftArm, bipedLeftArmwear);
            copyModelAngles(bipedRightArm, bipedRightArmwear);
            copyModelAngles(bipedBody, bipedBodyWear);
            copyModelAngles(bipedHead, bipedHeadwear);
        }
    }
}
