package com.dungeon_additions.da.animation.AzLib.animators;

import com.dungeon_additions.da.animation.AzLib.DaEntityAnimator;
import com.dungeon_additions.da.animation.AzLib.DaReferenceStrings;
import com.dungeon_additions.da.animation.util.EZMath;
import com.dungeon_additions.da.entity.rot_knights.EntityRotKnightRapier;
import com.dungeon_additions.da.util.ModUtils;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.model.AzBakedModel;
import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.model.AzBoneSnapshot;
import net.minecraft.util.math.MathHelper;

public class RotKnightRapierAnimator extends DaEntityAnimator<EntityRotKnightRapier> {

    public RotKnightRapierAnimator(String animation_name) {
        super(animation_name, false, false);
    }

    @Override
    public void setCustomAnimations(EntityRotKnightRapier entity, float partialTicks) {
        super.setCustomAnimations(entity, partialTicks);

        AzBakedModel model = this.context().boneCache().getBakedModel();
        AzBone head = model.getBoneOrNull("Head");
        AzBone LowTorso = model.getBoneOrNull("LowerTorso");
        AzBone Torso = model.getBoneOrNull("Torso");
        AzBone LArm = model.getBoneOrNull("ArmL");
        AzBone RArm = model.getBoneOrNull("ArmR");
        AzBone LegGroup = model.getBoneOrNull("LegGroup");
        AzBone leftLeg = model.getBoneOrNull("LegL");
        AzBone rightLeg = model.getBoneOrNull("LegR");

        if (head == null || LowTorso == null || Torso == null || LArm == null || LegGroup == null || RArm == null || leftLeg == null || rightLeg == null) {
            return;
        }

        float walkSpeed = 0.25F;
        float walkDegree = 1F;

        // Where the entity is looking, relative to its body, in degrees.
        float bodyYaw = ModUtils.rotLerp(partialTicks, entity.prevRenderYawOffset, entity.renderYawOffset);
        float headYaw = -MathHelper.wrapDegrees(ModUtils.rotLerp(partialTicks, entity.prevRotationYawHead, entity.rotationYawHead) - bodyYaw);
        float headPitch = -ModUtils.lerp(partialTicks, entity.prevRotationPitch, entity.rotationPitch);
        //for the default class, if the entity has it's look locked it will remain facing that direction.

        AzBoneSnapshot initial = head.getInitialAzSnapshot();
        head.setRotX(initial.getRotX() + headPitch * ((float) Math.PI / 180F));
        head.setRotY(initial.getRotY() + headYaw * ((float) Math.PI / 180F));

        if(!entity.isFullBodyUsage() && !entity.isIdleMode()) {
           // float bodyBob = EZMath.walkValue(entity.limbSwing, entity.limbSwingAmount, walkSpeed * 1.5F, -0.2F, 1F, true);
           // Torso.setPosY(+bodyBob);
            if(!entity.isFightMode()) {
                rotateZWalk(LArm, walkSpeed, walkDegree * 0.08F, false, 2F, 0F, entity.limbSwing, entity.limbSwingAmount);
                rotateZWalk(RArm, walkSpeed, walkDegree * 0.08F, true, 2F, 0F, entity.limbSwing, entity.limbSwingAmount);
            }
            double moveAngle = Math.toDegrees(Math.atan2(entity.motionZ, entity.motionX)) - 90.0D;
            float moveDir = entity.getForwardSpeed() > 0 ? -1 : 1;
            float yawDiff = MathHelper.wrapDegrees((float) moveAngle - entity.renderYawOffset);
            float speed = MathHelper.sqrt(entity.motionX * entity.motionX + entity.motionZ * entity.motionZ);
            if (speed > 0.01F) {
                float lowTorsoYaw = (float) Math.toRadians(MathHelper.clamp(yawDiff, -15.0F, 15.0F)) * moveDir;
                float targetHipYaw = (float) Math.toRadians(MathHelper.clamp(yawDiff, -30.0F, 30.0F)) * moveDir;

                // Smoothly interpolate the hip rotation
                LowTorso.setRotY(Torso.getRotY() + ((targetHipYaw - Torso.getRotY()) * 0.2F));
                LegGroup.setRotY(LegGroup.getRotY() + ((lowTorsoYaw - LegGroup.getRotY()) * 0.2F));

                float strafeRad = (float) Math.toRadians(yawDiff);
                float remainingAngle = strafeRad - LegGroup.getRotY();
                float walkWave = MathHelper.cos(entity.limbSwing * 0.6662F) * 0.8F * entity.limbSwingAmount;
                // 4. Split the swing between X (forward/back) and Z (side-to-side)
                float forwardFactor = MathHelper.cos(remainingAngle);
                float strafeFactor = MathHelper.sin(remainingAngle);

                leftLeg.setRotX(leftLeg.getInitialAzSnapshot().getRotX() + MathHelper.clamp(walkWave * forwardFactor, -45, 45));
                rightLeg.setRotX(rightLeg.getInitialAzSnapshot().getRotX() - MathHelper.clamp(walkWave * forwardFactor, -45, 45));
                leftLeg.setRotY(-MathHelper.clamp(walkWave * forwardFactor, -10, 10));
                rightLeg.setRotY(MathHelper.clamp(walkWave * forwardFactor, -10, 10));
                leftLeg.setRotZ(MathHelper.clamp(walkWave * strafeFactor, -30, 30));
                rightLeg.setRotZ(-MathHelper.clamp(walkWave * strafeFactor, -30, 30));
                float bodyBob = -((Math.abs(leftLeg.getRotX()) + Math.abs(rightLeg.getRotX()))/45);
                Torso.setPosY(bodyBob);
            } else {
                // Return hips to center when standing still
                LegGroup.setRotY(LegGroup.getRotY() * 0.8F);
                LowTorso.setRotY(Torso.getRotY() * 0.8F);
                leftLeg.setRotZ(leftLeg.getRotZ() * 0.8F);
                rightLeg.setRotZ(rightLeg.getRotZ() * 0.8F);
            }
        }

    }
}
