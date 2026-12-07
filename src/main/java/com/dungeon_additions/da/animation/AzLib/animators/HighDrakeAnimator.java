package com.dungeon_additions.da.animation.AzLib.animators;

import com.dungeon_additions.da.animation.AzLib.DaEntityAnimator;
import com.dungeon_additions.da.animation.AzLib.DaReferenceStrings;
import com.dungeon_additions.da.entity.ai.IPitch;
import com.dungeon_additions.da.entity.sky_dungeon.high_king.EntityHighKingDrake;
import com.dungeon_additions.da.util.ModReference;
import com.dungeon_additions.da.util.ModUtils;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.controller.AzBlendMode;
import mod.azure.azurelib.animation.impl.AzEntityAnimator;
import mod.azure.azurelib.model.AzBakedModel;
import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.model.AzBoneSnapshot;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

import javax.annotation.Nonnull;

public class HighDrakeAnimator extends AzEntityAnimator<EntityHighKingDrake> {
    private final String animation_name;

    public HighDrakeAnimator(String animation_name) {
        this.animation_name = animation_name;
    }

    @Override
    public void registerControllers(AzAnimationControllerContainer<EntityHighKingDrake> animationControllerContainer) {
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
            AzAnimationController<EntityHighKingDrake> upper_idle = this.getAnimationControllerContainer().getOrNull(DaReferenceStrings.IDLE_UPPER_CTR);
            AzAnimationController<EntityHighKingDrake> lower_idle = this.getAnimationControllerContainer().getOrNull(DaReferenceStrings.IDLE_LOWER_CTR);
            //we want to ensure these are disabled when a mob is doing an attack by setting there weight to 0
            addUpdateHook((entity, partialTicks) -> upper_idle.setWeight(entity.isFullBodyUsage() || entity.isFightMode() || entity.isGrounded() ? 0 : 1) );
            addUpdateHook((entity, partialTicks) -> lower_idle.setWeight(entity.isFullBodyUsage() || entity.isGrounded() ? 0 : 1));


            //idle mode for the king
        AzAnimationController<EntityHighKingDrake> king_idle = this.getAnimationControllerContainer().getOrNull(DaReferenceStrings.WALK_LOWER_CTR);
        addUpdateHook((entity, partialTicks) -> king_idle.setWeight(!entity.isGrounded() && !entity.isKingFightMode() ? 1 : 0));

        //ground handling
        AzAnimationController<EntityHighKingDrake> full_idle = this.getAnimationControllerContainer().getOrNull(DaReferenceStrings.IDLE_FULL_CTR);
            addUpdateHook((entity, partialTicks) -> full_idle.setWeight(entity.isFullBodyUsage() || entity.isFightMode() || !entity.isGrounded() ? 0 : 1) );
    }

    @Nonnull
    @Override
    public ResourceLocation getAnimationLocation(EntityHighKingDrake entityHighKingDrake) {
        return new ResourceLocation(ModReference.MOD_ID, "animations/animation." + animation_name + ".json");
    }

    @Override
    public void setCustomAnimations(EntityHighKingDrake entity, float partialTicks) {
        super.setCustomAnimations(entity, partialTicks);
        AzBakedModel model = this.context().boneCache().getBakedModel();
        AzBone head = model.getBoneOrNull("InvisibleHead");
        AzBone Body = model.getBoneOrNull("Ground");

        if (head == null || Body == null) {
            return;
        }

        // Where the entity is looking, relative to its body, in degrees.
        float bodyYaw = ModUtils.rotLerp(partialTicks, entity.prevRenderYawOffset, entity.renderYawOffset);
        float headYaw = -MathHelper.wrapDegrees(ModUtils.rotLerp(partialTicks, entity.prevRotationYawHead, entity.rotationYawHead) - bodyYaw);
        float headPitch = -ModUtils.lerp(partialTicks, entity.prevRotationPitch, entity.rotationPitch);
        AzBoneSnapshot initial = head.getInitialAzSnapshot();
        head.setRotX(initial.getRotX() + headPitch * ((float) Math.PI / 180F));
        head.setRotY(initial.getRotY() + headYaw * ((float) Math.PI / 180F));
        if(entity != null) {
            if(entity.isGrounded()) {
                Body.setRotX(0);
            } else {
                Body.setRotX((float) Math.toRadians(((IPitch) entity).getPitch() * 0.35));
            }
        }
    }
}
