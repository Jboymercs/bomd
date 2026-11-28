package com.dungeon_additions.da.animation.AzLib.animators;

import com.dungeon_additions.da.animation.AzLib.DaEntityAnimator;
import com.dungeon_additions.da.entity.blossom.EntityVoidBlossom;
import com.dungeon_additions.da.util.ModUtils;
import mod.azure.azurelib.model.AzBakedModel;
import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.model.AzBoneSnapshot;
import net.minecraft.util.math.MathHelper;
import mod.azure.azurelib.animation.pose.AzPoseModifierRegistry;
import mod.azure.azurelib.animation.pose.ik.AzIkTargets;
import mod.azure.azurelib.animation.pose.ik.AzLookAt;

public class VoidBlossomAnimator extends DaEntityAnimator<EntityVoidBlossom> {
    public VoidBlossomAnimator(String animation_name) {
        super(animation_name, false, false);
    }

    @Override
    public void setCustomAnimations(EntityVoidBlossom entity, float partialTicks) {
        super.setCustomAnimations(entity, partialTicks);
        AzBakedModel model = this.context().boneCache().getBakedModel();
        AzBone head = model.getBoneOrNull("StemY");
        AzBone thorns = model.getBoneOrNull("Thorns");

        if (head == null || thorns == null) {
            return;
        }

        // Where the entity is looking, relative to its body, in degrees.
        float bodyYaw = ModUtils.rotLerp(partialTicks, entity.prevRenderYawOffset, entity.renderYawOffset);
        float headYaw = -MathHelper.wrapDegrees(ModUtils.rotLerp(partialTicks, entity.prevRotationYawHead, entity.rotationYawHead) - bodyYaw);
        float headPitch = -ModUtils.lerp(partialTicks, entity.prevRotationPitch, entity.rotationPitch);
        if (!entity.lockLook && !entity.isDeathState()) {
            AzBoneSnapshot initial = head.getInitialAzSnapshot();
            head.setRotY(initial.getRotY() + headYaw * ((float) Math.PI / 180F));
        }

           // thorns.setRotY(headYaw);

    }

    @Override
    protected void registerPoseModifiers(AzPoseModifierRegistry<EntityVoidBlossom> modifiers) {
        modifiers.add("PetalTop8_look", AzLookAt.<EntityVoidBlossom>builder("Steam5")
                .target(AzIkTargets.entityEyes(entity -> entity.getAttackTarget() != null ? entity.getAttackTarget() : null))
                .build()).priority(40);
    }
}
