package com.dungeon_additions.da.entity.render.desert_dungeon;

import com.dungeon_additions.da.animation.AzLib.DaEntityAnimator;
import com.dungeon_additions.da.entity.desert_dungeon.boss.EntityAegyptianWarlord;
import com.dungeon_additions.da.entity.render.layer.LayerMovingTexture;
import com.dungeon_additions.da.util.ModReference;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import mod.azure.azurelib.render.layer.AzAutoGlowingLayer;
import mod.azure.azurelib.render.vertex.RenderType;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

import java.util.UUID;

public class RenderAegyptianWarlord extends AzEntityRenderer<EntityAegyptianWarlord> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(ModReference.MOD_ID, "textures/entity/aegyptia/aegyptian_warlord.png");
    private static final ResourceLocation TEXTURE_TRANSITION = new ResourceLocation(ModReference.MOD_ID, "textures/entity/aegyptia/aegyptian_warlord_transition.png");
    private static final ResourceLocation MODEL_RESLOC = new ResourceLocation(ModReference.MOD_ID, "geo/entity/desert/geo.aegyptian_warlord.json");
    private static final ResourceLocation TEXTURE_INNER_ORB = new ResourceLocation(ModReference.MOD_ID, "textures/entity/aegyptia/aegyptian_warlord_shield.png");

    public RenderAegyptianWarlord(RenderManager renderManager) {
        super(AzEntityRendererConfig.<EntityAegyptianWarlord>builder($ -> MODEL_RESLOC, entity ->
                                entity.isHasPhaseTransitioned() ? TEXTURE_TRANSITION : TEXTURE)
                .setRenderType(entity -> entity.isHasPhaseTransitioned() ? RenderType.entityTranslucent(TEXTURE_TRANSITION) :
                        RenderType.entityTranslucent(TEXTURE))
                .setTranslucencySorting(true)
                        .addRenderLayer(new LayerMovingTexture<>(TEXTURE_INNER_ORB, EntityAegyptianWarlord::isShielded, 0.002F, 0.001F, 0.8F, 0xFFAAAAFF, 0.003F))
                        .addRenderLayer(new AzAutoGlowingLayer<>())
                        .setRenderEntry(contextPipeline -> {

                            contextPipeline.animatable().updateAnimations();
                            return contextPipeline;
                        })

                        .setAnimatorProvider(() -> new DaEntityAnimator<>("aegyptian_warlord", false, true, "HeadJoint"))
                        .setShadowRadius(0.5F)
                        .build()
                , renderManager);
    }
}
