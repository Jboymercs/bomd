package com.dungeon_additions.da.animation.AzLib.animators;

import com.dungeon_additions.da.animation.AzLib.DaEntityAnimator;
import com.dungeon_additions.da.animation.EZLegSolver;
import com.dungeon_additions.da.animation.util.EZMath;
import com.dungeon_additions.da.entity.rot_knights.EntityRotKnightBoss;
import com.dungeon_additions.da.util.ModUtils;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.model.AzBakedModel;
import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.model.AzBoneSnapshot;
import net.minecraft.util.math.MathHelper;

public class RotKnightBossAnimator extends DaEntityAnimator<EntityRotKnightBoss> {


    public RotKnightBossAnimator(String animation_name) {
        super(animation_name, false, false);
    }

    @Override
    public void setCustomAnimations(EntityRotKnightBoss entity, float partialTicks) {
        super.setCustomAnimations(entity, partialTicks);
            AzBakedModel model = this.context().boneCache().getBakedModel();
            AzBone head = model.getBoneOrNull("Head");
            AzBone LegGroup = model.getBoneOrNull("LegGroup");
            AzBone Torso = model.getBoneOrNull("Torso");
        AzBone LeftLeg = model.getBoneOrNull("LLeg");
        AzBone RightLeg = model.getBoneOrNull("Rleg");
        AzBone LArm = model.getBoneOrNull("LArm");
        AzBone RArm = model.getBoneOrNull("RArm");

            if (head == null || LegGroup == null || Torso == null || LeftLeg == null || RightLeg == null || RArm == null || LArm == null) {
                return;
            }

            // Where the entity is looking, relative to its body, in degrees.
            float bodyYaw = ModUtils.rotLerp(partialTicks, entity.prevRenderYawOffset, entity.renderYawOffset);
            float headYaw = -MathHelper.wrapDegrees(ModUtils.rotLerp(partialTicks, entity.prevRotationYawHead, entity.rotationYawHead) - bodyYaw);
            float headPitch = -ModUtils.lerp(partialTicks, entity.prevRotationPitch, entity.rotationPitch);
            if (!entity.isDeathState() && !entity.isRottenAmbition()) {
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
                    float walkWave = MathHelper.cos(limbSwing * 0.9F) * 0.65F * limbSwingAmount;
                    float crossWave = MathHelper.sin(limbSwing * 0.9F) * 0.45F * limbSwingAmount;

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
                    if(!entity.isFightMode()) {
                        float armStrafeFlare = Math.abs(crossWave * strafeFactor) * 0.55F;
                        float baseWalkFlare = 0.08F * limbSwingAmount;
                        float shoulderLift = 0.4F;
                        float movementFac = 0.35F;
                        //Hopefully this works or looks good

                        RArm.setRotX(-walkWave * 0.3F * forwardFactor);
                        RArm.setRotY((RArm.getInitialAzSnapshot().getRotY() - movementFac) + (0.2F * forwardFactor));
                        RArm.setRotZ((RArm.getInitialAzSnapshot().getRotZ() + movementFac) + baseWalkFlare + armStrafeFlare);
                        RArm.setPosY(Math.max(0.0F, -liftWave) * shoulderLift * limbSwingAmount);

                        LArm.setRotX(walkWave * 0.3F * forwardFactor);
                        LArm.setRotZ((LArm.getInitialAzSnapshot().getRotZ() - movementFac) - baseWalkFlare - armStrafeFlare);
                    }
                }
            }
    }
}
