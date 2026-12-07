package com.dungeon_additions.da.animation.AzLib.animators;

import com.dungeon_additions.da.animation.AzLib.DaEntityAnimator;
import com.dungeon_additions.da.animation.AzLib.DaReferenceStrings;
import com.dungeon_additions.da.entity.gaelon_dungeon.EntityApathyr;
import com.dungeon_additions.da.entity.sky_dungeon.EntityTridentGargoyle;
import com.dungeon_additions.da.util.ModRand;
import com.dungeon_additions.da.util.handlers.SoundsHandler;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.controller.AzBlendMode;
import mod.azure.azurelib.animation.controller.keyframe.AzKeyframeCallbacks;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;

import java.util.Random;

public class AnimatorTridentGargoyle extends DaEntityAnimator<EntityTridentGargoyle> {
    public AnimatorTridentGargoyle(String animation_name, boolean isSpell, boolean hasHead) {
        super(animation_name, false, hasHead);
    }

    @Override
    public void registerControllers(AzAnimationControllerContainer<EntityTridentGargoyle> animationControllerContainer) {
            animationControllerContainer.add(
                    AzAnimationController.builder(this, DaReferenceStrings.IDLE_UPPER_CTR).setBlendMode(AzBlendMode.ADDITIVE).setTransitionLength(4).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.IDLE_LOWER_CTR).setKeyframeCallbacks(
                            AzKeyframeCallbacks.<EntityTridentGargoyle>builder().setSoundKeyframeHandler(
                                    event -> {
                                        if(event.getKeyframeData().getSound().equals("flap")) {
                                            event.getAnimatable().world
                                                    .playSound(
                                                            event.getAnimatable().posX,
                                                            event.getAnimatable().posY,
                                                            event.getAnimatable().posZ,
                                                            SoundsHandler.GARGOYLE_WING_FLAP,
                                                            SoundCategory.HOSTILE,
                                                            1.0F,
                                                            0.9f / (ModRand.getFloat(1F) * 0.4F + 0.4f),
                                                            true
                                                    );
                                        }
                                    }
                            ).build()
                    ).setTransitionLength(4).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.WALK_UPPER_CTR).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.WALK_LOWER_CTR).build(),

                    AzAnimationController.builder(this, DaReferenceStrings.ATTACK_CTR).setWeight(1).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.COMBO_CTR).setWeight(1).setTransitionLength(8).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.STATE_CTR_ONE).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.STATE_CTR_TWO).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.IDLE_FULL_CTR).build(),
                    AzAnimationController.builder(this, DaReferenceStrings.WALK_FULL_CTR).build()
            );
        AzAnimationController<EntityTridentGargoyle> upper_idle = this.getAnimationControllerContainer().getOrNull(DaReferenceStrings.IDLE_UPPER_CTR);
        AzAnimationController<EntityTridentGargoyle> lower_idle = this.getAnimationControllerContainer().getOrNull(DaReferenceStrings.IDLE_LOWER_CTR);
        addUpdateHook((entity, partialTicks) -> upper_idle.setWeight(entity.isFullBodyUsage() || entity.isFightMode() ? 0 : 1) );
        addUpdateHook((entity, partialTicks) -> lower_idle.setWeight(entity.isFullBodyUsage() ? 0 : 1));
    }
}
