package com.dungeon_additions.da.animation.AzLib.animators;

import com.dungeon_additions.da.animation.AzLib.DaEntityAnimator;
import com.dungeon_additions.da.animation.AzLib.DaReferenceStrings;
import com.dungeon_additions.da.entity.sky_dungeon.high_king.king.EntityHighKing;
import com.dungeon_additions.da.util.ModUtils;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.controller.AzBlendMode;
import mod.azure.azurelib.model.AzBakedModel;
import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.model.AzBoneSnapshot;
import net.minecraft.util.math.MathHelper;

public class HighKingAnimator extends DaEntityAnimator<EntityHighKing> {
    public HighKingAnimator(String animation_name) {
        super(animation_name, false, false);
    }

    @Override
    public void registerControllers(AzAnimationControllerContainer<EntityHighKing> animationControllerContainer) {
            animationControllerContainer.add(
                    AzAnimationController.builder(this, DaReferenceStrings.IDLE_UPPER_CTR).setBlendMode(AzBlendMode.ADDITIVE).setTransitionLength(4).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.IDLE_LOWER_CTR).setTransitionLength(4).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.WALK_UPPER_CTR).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.WALK_LOWER_CTR).build(),

                    AzAnimationController.builder(this, DaReferenceStrings.ATTACK_CTR).setWeight(1).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.COMBO_CTR).setWeight(1).setTransitionLength(8).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.STATE_CTR_ONE).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.STATE_CTR_TWO).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.IDLE_FULL_CTR).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.WALK_FULL_CTR).build()
            );
            AzAnimationController<EntityHighKing> upper_idle = this.getAnimationControllerContainer().getOrNull(DaReferenceStrings.IDLE_UPPER_CTR);
            AzAnimationController<EntityHighKing> lower_idle = this.getAnimationControllerContainer().getOrNull(DaReferenceStrings.IDLE_LOWER_CTR);
            AzAnimationController<EntityHighKing> full_idle = this.getAnimationControllerContainer().getOrNull(DaReferenceStrings.IDLE_FULL_CTR);
            //we want to ensure these are disabled when a mob is doing an attack by setting there weight to 0
            addUpdateHook((entity, partialTicks) -> upper_idle.setWeight(entity.isFullBodyUsage() || entity.isFightMode() || entity.isBlockAction() || entity.isBlockWithRanged() ? 0 : 1) );
            addUpdateHook((entity, partialTicks) -> lower_idle.setWeight(entity.isFullBodyUsage() ? 0 : 1));
            addUpdateHook((entity, partialTicks) -> full_idle.setWeight(entity.isFullBodyUsage() || entity.isFightMode() ? 0 : 1) );
    }

    @Override
    public void setCustomAnimations(EntityHighKing entity, float partialTicks) {
        super.setCustomAnimations(entity, partialTicks);
        AzBakedModel model = this.context().boneCache().getBakedModel();
        AzBone head = model.getBoneOrNull("HeadJ");
        AzBone LegGroup = model.getBoneOrNull("BeltJ");
        AzBone Torso = model.getBoneOrNull("Torso");
        AzBone LeftLeg = model.getBoneOrNull("LLeg");
        AzBone RightLeg = model.getBoneOrNull("RightLeg");
        AzBone LArm = model.getBoneOrNull("LArm");
        AzBone RArm = model.getBoneOrNull("RArm");

        if (head == null) {
            return;
        }

        // Where the entity is looking, relative to its body, in degrees.
        float bodyYaw = ModUtils.rotLerp(partialTicks, entity.prevRenderYawOffset, entity.renderYawOffset);
        float headYaw = -MathHelper.wrapDegrees(ModUtils.rotLerp(partialTicks, entity.prevRotationYawHead, entity.rotationYawHead) - bodyYaw);
        float headPitch = -ModUtils.lerp(partialTicks, entity.prevRotationPitch, entity.rotationPitch);
        AzBoneSnapshot initial = head.getInitialAzSnapshot();
        if(!entity.isSummonBoss() && !entity.isDeathBoss() && !entity.isPhaseTransition()) {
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
                float walkWave = MathHelper.cos(limbSwing * 0.65F) * 0.65F * limbSwingAmount;
                float crossWave = MathHelper.sin(limbSwing * 0.65F) * 0.45F * limbSwingAmount;

                if(speed > 0.005F) {
                    RightLeg.setRotX(walkWave * forwardFactor);
                    LeftLeg.setRotX(-walkWave * forwardFactor);
                }

                float activeSplay = 0.03F * limbSwingAmount * (1.0F - Math.abs(strafeFactor));

                RightLeg.setRotZ(activeSplay + (crossWave * strafeFactor));
                LeftLeg.setRotZ(-activeSplay - (crossWave * strafeFactor));

                //Z crossing for the legs during movement
                float rightCrossAmount = Math.max(0.0F, -(crossWave * strafeFactor));
                float leftCrossAmount = Math.max(0.0F, (crossWave * strafeFactor));

                RightLeg.setPosZ(rightCrossAmount * 1.5F);
                LeftLeg.setPosZ(leftCrossAmount * 1.5F);

                float liftWave = MathHelper.sin(limbSwing * 0.9F);
                float liftHeight = 2F; // lift height in model pixels (1.0F = 1/16th block)

                float rightLift = Math.max(0.0F, liftWave) * liftHeight * limbSwingAmount;
                float leftLift = Math.max(0.0F, -liftWave) * liftHeight * limbSwingAmount;

                RightLeg.setPosY(rightLift);
                LeftLeg.setPosY(leftLift);

                float bobHeight = Math.abs(MathHelper.sin(limbSwing * 0.9F)) * 0.9F * limbSwingAmount;
                Torso.setPosY(bobHeight);

                //Arms, we don't want the arms to do any moving when utilizing the upper body
                if(!entity.isFightMode() && !entity.isBlockWithRanged() && !entity.isBlockAction()) {
                    float movementFac = 0.35F;

                    LArm.setRotX(walkWave * 0.6F * forwardFactor);
                    RArm.setRotX((RArm.getInitialAzSnapshot().getRotX() - movementFac) -walkWave * 0.6F * forwardFactor);
                    float armStrafeFlare = Math.abs(crossWave * strafeFactor) * 0.35F;
                    float baseWalkFlare = 0.06F * limbSwingAmount;

                    LArm.setRotZ((LArm.getInitialAzSnapshot().getRotZ() - 0.15F) - baseWalkFlare + armStrafeFlare);
                    RArm.setRotZ((RArm.getInitialAzSnapshot().getRotZ() + movementFac) + baseWalkFlare - armStrafeFlare);
                    RArm.setRotY(RArm.getInitialAzSnapshot().getRotY() - (movementFac + 0.1F));


                    float shoulderLift = 0.4F;
                    LArm.setPosY(Math.max(0.0F, liftWave) * shoulderLift * limbSwingAmount);
                    RArm.setPosY(Math.max(0.0F, -liftWave) * shoulderLift * limbSwingAmount);
                }
            }
        }
    }
}
