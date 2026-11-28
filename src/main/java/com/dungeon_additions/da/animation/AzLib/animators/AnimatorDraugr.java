package com.dungeon_additions.da.animation.AzLib.animators;

import com.dungeon_additions.da.animation.AzLib.DaEntityAnimator;
import com.dungeon_additions.da.entity.frost_dungeon.draugr.EntityDraugr;
import com.dungeon_additions.da.util.ModUtils;
import mod.azure.azurelib.model.AzBakedModel;
import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.model.AzBoneSnapshot;
import net.minecraft.util.math.MathHelper;


public class AnimatorDraugr extends DaEntityAnimator<EntityDraugr> {

    public AnimatorDraugr(String animation_name) {
        super(animation_name, false, false);
    }

    @Override
    public void setCustomAnimations(EntityDraugr entity, float partialTicks) {
        super.setCustomAnimations(entity, partialTicks);
        AzBakedModel model = this.context().boneCache().getBakedModel();
        AzBone head = model.getBoneOrNull("HeadJ");
        AzBone Torso = model.getBoneOrNull("Torso");
        AzBone LArm = model.getBoneOrNull("LArm");
        AzBone RArm = model.getBoneOrNull("RArm");
        AzBone LegGroup = model.getBoneOrNull("Hip");
        AzBone OffsetBone = model.getBoneOrNull("OffsetBone");
        AzBone leftLeg = model.getBoneOrNull("LLeg");
        AzBone rightLeg = model.getBoneOrNull("RLeg");

        if (head == null || Torso == null || LArm == null || RArm == null || LegGroup == null || leftLeg == null || rightLeg == null || OffsetBone == null) {
            return;
        }

        // Where the entity is looking, relative to its body, in degrees.
        float bodyYaw = ModUtils.rotLerp(partialTicks, entity.prevRenderYawOffset, entity.renderYawOffset);
        float headYaw = -MathHelper.wrapDegrees(ModUtils.rotLerp(partialTicks, entity.prevRotationYawHead, entity.rotationYawHead) - bodyYaw);
        float headPitch = -ModUtils.lerp(partialTicks, entity.prevRotationPitch, entity.rotationPitch);
        //for the default class, if the entity has it's look locked it will remain facing that direction.

            AzBoneSnapshot initial = head.getInitialAzSnapshot();
            head.setRotX(initial.getRotX() + headPitch * ((float) Math.PI / 180F));
            head.setRotY(initial.getRotY() + headYaw * ((float) Math.PI / 180F));


        if(!entity.isFullBodyUsage()) {

            float limbSwing = entity.limbSwing - entity.limbSwingAmount * (1.0F - partialTicks);
            float limbSwingAmount = Math.min(1.0F, entity.prevLimbSwingAmount + (entity.limbSwingAmount - entity.prevLimbSwingAmount) * partialTicks);

            float interpBodyYaw = entity.prevRenderYawOffset + (entity.renderYawOffset - entity.prevRenderYawOffset) * partialTicks;
            double dx = entity.posX - entity.prevPosX;
            double dz = entity.posZ - entity.prevPosZ;
            float speed = MathHelper.sqrt(dx * dx + dz * dz);

            float strafeRad = 0.0F;
            float hipTurnRad = 0.0F;

            if (speed > 0.005F) {
                double moveAngle = Math.toDegrees(Math.atan2(dz, dx)) - 90.0D;
                float strafeYaw = MathHelper.wrapDegrees((float) moveAngle - interpBodyYaw);
                strafeRad = (float) Math.toRadians(strafeYaw);

                float clampedHipYaw = MathHelper.clamp(strafeYaw, -30.0F, 30.0F);
                hipTurnRad = (float) Math.toRadians(clampedHipYaw);
            }
            //Turn the hips
            LegGroup.setRotY(-hipTurnRad);

            //walking shenanigans
            float remainingStrafe = strafeRad - hipTurnRad;
            float forwardFactor = MathHelper.cos(remainingStrafe);
            float strafeFactor = MathHelper.sin(remainingStrafe); // Positive = strafing left, Negative = strafing right
            float walkWave = MathHelper.cos(limbSwing * 0.9F) * 0.85F * limbSwingAmount;
            float crossWave = MathHelper.sin(limbSwing * 0.9F) * 0.65F * limbSwingAmount;

            if(speed > 0.005F) {
                rightLeg.setRotX(walkWave * forwardFactor);
                leftLeg.setRotX(-walkWave * forwardFactor);
            }

            float activeSplay = 0.03F * limbSwingAmount * (1.0F - Math.abs(strafeFactor));

            rightLeg.setRotZ(activeSplay + (crossWave * strafeFactor));
            leftLeg.setRotZ(-activeSplay - (crossWave * strafeFactor));

            //Z crossing for the legs during movement
            float rightCrossAmount = Math.max(0.0F, -(crossWave * strafeFactor));
            float leftCrossAmount = Math.max(0.0F, (crossWave * strafeFactor));

            rightLeg.setPosZ(rightCrossAmount * 1.5F);
            leftLeg.setPosZ(leftCrossAmount * 1.5F);

            float liftWave = MathHelper.sin(limbSwing * 0.9F);
            float liftHeight = 1.75F; // lift height in model pixels (1.0F = 1/16th block)

            float rightLift = Math.max(0.0F, liftWave) * liftHeight * limbSwingAmount;
            float leftLift = Math.max(0.0F, -liftWave) * liftHeight * limbSwingAmount;

            rightLeg.setPosY(rightLift);
            leftLeg.setPosY(leftLift);

            float bobHeight = Math.abs(MathHelper.sin(limbSwing * 0.9F)) * 1.2F * limbSwingAmount;
            Torso.setPosY(bobHeight);
            float movementFac = 0.2F;
            LegGroup.setRotX(LegGroup.getInitialAzSnapshot().getRotX() + movementFac);
            Torso.setRotX(Torso.getInitialAzSnapshot().getRotX() - movementFac);
            OffsetBone.setRotX(OffsetBone.getInitialAzSnapshot().getRotX() + (movementFac * 0.5F));

            //Arms, we don't want the arms to do any moving when utilizing the upper body
            if(!entity.isFightMode()) {
                float armStrafeFlare = -Math.abs(crossWave * strafeFactor) * 0.55F;
                float baseWalkFlare = -0.08F * limbSwingAmount;
                float shoulderLift = 0.4F;

                //Hopefully this works or looks good
                    RArm.setRotX(-walkWave * 0.6F * forwardFactor);
                    RArm.setRotZ(baseWalkFlare + armStrafeFlare);
                    RArm.setPosY(Math.max(0.0F, -liftWave) * shoulderLift * limbSwingAmount);

                if(entity.isHasShield() && !entity.isDisabledShield()) {
                    LArm.setRotX(LArm.getRotX() + walkWave * 0.2F * forwardFactor);
                    LArm.setRotZ(LArm.getInitialAzSnapshot().getRotZ() - baseWalkFlare - armStrafeFlare);
                } else {
                    LArm.setRotX(walkWave * 0.6F * forwardFactor);
                    LArm.setRotZ(-baseWalkFlare - armStrafeFlare);
                    LArm.setPosY(Math.max(0.0F, liftWave) * shoulderLift * limbSwingAmount);
                }
            }
        }
    }
}
