package com.dungeon_additions.da.animation.AzLib.animators;

import com.dungeon_additions.da.animation.AzLib.DaEntityAnimator;
import com.dungeon_additions.da.entity.ai.IPitch;
import com.dungeon_additions.da.entity.void_dungeon.EntityVoidiclysm;
import com.dungeon_additions.da.util.ModUtils;
import mod.azure.azurelib.model.AzBakedModel;
import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.model.AzBoneSnapshot;
import net.minecraft.util.math.MathHelper;

public class VoidclysmAnimator extends DaEntityAnimator<EntityVoidiclysm> {
    public VoidclysmAnimator(String animation_name) {
        super(animation_name, false, false);
    }

    @Override
    public void setCustomAnimations(EntityVoidiclysm entity, float partialTicks) {
        super.setCustomAnimations(entity, partialTicks);
        AzBakedModel model = this.context().boneCache().getBakedModel();
        AzBone head = model.getBoneOrNull("HeadJ");
        AzBone head2 = model.getBoneOrNull("HeadJ2");
        AzBone head3 = model.getBoneOrNull("HeadJ3");
        AzBone Body = model.getBoneOrNull("TorsoTwo");

        if (head == null || Body == null || head2 == null || head3 == null) {
            return;
        }

        // Where the entity is looking, relative to its body, in degrees.
        float bodyYaw = ModUtils.rotLerp(partialTicks, entity.prevRenderYawOffset, entity.renderYawOffset);
        float headYaw = -MathHelper.wrapDegrees(ModUtils.rotLerp(partialTicks, entity.prevRotationYawHead, entity.rotationYawHead) - bodyYaw);
        float headPitch = -ModUtils.lerp(partialTicks, entity.prevRotationPitch, entity.rotationPitch);
        AzBoneSnapshot initial = head.getInitialAzSnapshot();
        head.setRotX(initial.getRotX() + headPitch * ((float) Math.PI / 180F));
        head.setRotY(initial.getRotY() + headYaw * ((float) Math.PI / 180F));
        head2.setRotX(initial.getRotX() + headPitch * ((float) Math.PI / 180F));
        head2.setRotY(initial.getRotY() + headYaw * ((float) Math.PI / 180F));
        head3.setRotX(initial.getRotX() + headPitch * ((float) Math.PI / 180F));
        head3.setRotY(initial.getRotY() + headYaw * ((float) Math.PI / 180F));
        Body.setRotX((float) Math.toRadians(((IPitch) entity).getPitch()));
    }

}
