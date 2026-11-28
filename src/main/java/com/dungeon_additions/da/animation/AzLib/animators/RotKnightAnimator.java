package com.dungeon_additions.da.animation.AzLib.animators;

import com.dungeon_additions.da.animation.AzLib.DaReferenceStrings;
import com.dungeon_additions.da.animation.model.BasicModelPart;
import com.dungeon_additions.da.animation.util.EZMath;
import com.dungeon_additions.da.entity.rot_knights.EntityRotKnight;
import com.dungeon_additions.da.util.ModReference;
import com.dungeon_additions.da.util.ModUtils;
import mod.azure.azurelib.animation.blend.AzBlendSpace1D;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.controller.AzBlendMode;
import mod.azure.azurelib.animation.controller.AzBoneMask;
import mod.azure.azurelib.animation.impl.AzEntityAnimator;
import mod.azure.azurelib.model.AzBakedModel;
import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.model.AzBoneSnapshot;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.Sys;

import javax.annotation.Nonnull;

public class RotKnightAnimator extends AzEntityAnimator<EntityRotKnight> {
    @Override
    public void registerControllers(AzAnimationControllerContainer<EntityRotKnight> container) {
        container.add(
                AzAnimationController.builder(this, DaReferenceStrings.IDLE_UPPER_CTR).setBlendMode(AzBlendMode.ADDITIVE).setTransitionLength(4).build(),
                AzAnimationController.builder(this, DaReferenceStrings.IDLE_LOWER_CTR).setBlendMode(AzBlendMode.ADDITIVE).setTransitionLength(4).build(),
                AzAnimationController.builder(this, DaReferenceStrings.WALK_UPPER_CTR).build(),
                AzAnimationController.builder(this, DaReferenceStrings.WALK_LOWER_CTR).build(),

                AzAnimationController.builder(this, DaReferenceStrings.ATTACK_CTR).build(),
                AzAnimationController.builder(this, DaReferenceStrings.COMBO_CTR).setTransitionLength(8).build(),
                AzAnimationController.builder(this, DaReferenceStrings.STATE_CTR_ONE).build(),
                AzAnimationController.builder(this, DaReferenceStrings.IDLE_FULL_CTR).build(),
                AzAnimationController.builder(this, DaReferenceStrings.WALK_FULL_CTR).build()
        );

        AzAnimationController<EntityRotKnight> upper_idle = this.getAnimationControllerContainer().getOrNull(DaReferenceStrings.IDLE_UPPER_CTR);
        AzAnimationController<EntityRotKnight> lower_idle = this.getAnimationControllerContainer().getOrNull(DaReferenceStrings.IDLE_LOWER_CTR);
        addUpdateHook((entity, partialTicks) -> upper_idle.setWeight(entity.isFullBodyUsage() || entity.isFightMode() ? 0 : 1) );
        addUpdateHook((entity, partialTicks) -> lower_idle.setWeight(entity.isFullBodyUsage() ? 0 : 1));
    }

    @Nonnull
    @Override
    public ResourceLocation getAnimationLocation(EntityRotKnight entityAbstractBase) {
        return new ResourceLocation(ModReference.MOD_ID, "animations/animation.rotknight.json");
    }

    @Override
    public void setCustomAnimations(EntityRotKnight entity, float partialTicks) {
        super.setCustomAnimations(entity, partialTicks);

            AzBakedModel model = this.context().boneCache().getBakedModel();
            AzBone head = model.getBoneOrNull("Head");
        AzBone Torso = model.getBoneOrNull("Torso");
        AzBone LArm = model.getBoneOrNull("ArmL");
        AzBone RArm = model.getBoneOrNull("ArmR");
        AzBone LegGroup = model.getBoneOrNull("LegGroup");
        AzBone leftLeg = model.getBoneOrNull("LegL");
        AzBone rightLeg = model.getBoneOrNull("LegR");

            if (head == null || Torso == null || LArm == null || RArm == null || LegGroup == null || leftLeg == null || rightLeg == null) {
                return;
            }

            // Where the entity is looking, relative to its body, in degrees.
            float bodyYaw = ModUtils.rotLerp(partialTicks, entity.prevRenderYawOffset, entity.renderYawOffset);
            float headYaw = -MathHelper.wrapDegrees(ModUtils.rotLerp(partialTicks, entity.prevRotationYawHead, entity.rotationYawHead) - bodyYaw);
            float headPitch = -ModUtils.lerp(partialTicks, entity.prevRotationPitch, entity.rotationPitch);
            //for the default class, if the entity has it's look locked it will remain facing that direction.

                if(!entity.isIdleMode()) {
                    AzBoneSnapshot initial = head.getInitialAzSnapshot();
                    head.setRotX(initial.getRotX() + headPitch * ((float) Math.PI / 180F));
                    head.setRotY(initial.getRotY() + headYaw * ((float) Math.PI / 180F));
                }

            if(!entity.isFullBodyUsage() && !entity.isIdleMode()) {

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

                //Arms, we don't want the arms to do any moving when utilizing the upper body
                if(!entity.isFightMode()) {
                    float armStrafeFlare = Math.abs(crossWave * strafeFactor) * 0.55F;
                    float baseWalkFlare = 0.08F * limbSwingAmount;
                    float shoulderLift = 0.4F;

                    //Hopefully this works or looks good
                    if(entity.isShielded() && !entity.isDisabledShield()) {
                        RArm.setRotX(RArm.getRotX() - (walkWave * 0.05F * forwardFactor));
                        RArm.setRotZ(RArm.getRotZ() + (baseWalkFlare + armStrafeFlare));
                    } else {
                        RArm.setRotX(-walkWave * 0.6F * forwardFactor);
                        RArm.setRotZ(baseWalkFlare + armStrafeFlare);
                        RArm.setPosY(Math.max(0.0F, -liftWave) * shoulderLift * limbSwingAmount);
                    }
                    LArm.setRotX(walkWave * 0.6F * forwardFactor);
                    LArm.setRotZ(-baseWalkFlare - armStrafeFlare);
                    LArm.setPosY(Math.max(0.0F, liftWave) * shoulderLift * limbSwingAmount);
                }
            }

    }

    public void rotateZWalk(AzBone bone, float speed, float degree, boolean invert, float offset, float weight, float flap, float flapAmount) {
        bone.setRotZ(+ this.calculateRotation(speed, degree, invert, offset, weight, flap, flapAmount));
    }

    private float calculateRotation(float speed, float degree, boolean invert, float offset, float weight, float f, float f1) {
        float movementScale = 1.0F;
        float rotation = (float) Math.cos(f * speed * movementScale + offset) * degree * movementScale * f1 + weight * f1;
        return invert ? -rotation : rotation;
    }
}
