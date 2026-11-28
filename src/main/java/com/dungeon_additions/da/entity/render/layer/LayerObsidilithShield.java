package com.dungeon_additions.da.entity.render.layer;

import com.dungeon_additions.da.entity.void_dungeon.EntityObsidilith;
import com.dungeon_additions.da.util.ModReference;
import com.dungeon_additions.da.util.glowLayer.EmissiveLighting;
import mod.azure.azurelib.cache.texture.AutoGlowingTexture;
import mod.azure.azurelib.model.AzBakedModel;
import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.render.AzRendererConfig;
import mod.azure.azurelib.render.AzRendererPipeline;
import mod.azure.azurelib.render.AzRendererPipelineContext;
import mod.azure.azurelib.render.layer.AzRenderLayer;
import mod.azure.azurelib.render.vertex.RenderType;
import mod.azure.azurelib.render.vertex.VertexConsumer;
import mod.azure.azurelib.util.client.ClientUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import java.util.UUID;

public class LayerObsidilithShield implements AzRenderLayer<UUID, EntityObsidilith> {

    private static final ResourceLocation MODEL_RESLOC = new ResourceLocation(ModReference.MOD_ID, "geo/entity/obsidilith/geo.obsidilith.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(ModReference.MOD_ID, "textures/entity/obsidilith.png");

    private static final ResourceLocation TEXTURE_INNER_ORB = new ResourceLocation(ModReference.MOD_ID, "textures/entity/obsidilith_shield.png");

    public LayerObsidilithShield() {

    }

    @Override
    public void preRender(AzRendererPipelineContext<UUID, EntityObsidilith> azRendererPipelineContext) {

    }

    @Override
    public void render(AzRendererPipelineContext<UUID, EntityObsidilith> azRendererPipelineContext) {
        if(azRendererPipelineContext.animatable() != null) {
            renderLayer(azRendererPipelineContext);
        }
    }

    @Override
    public void renderForBone(AzRendererPipelineContext<UUID, EntityObsidilith> azRendererPipelineContext, AzBone azBone) {

    }

    public void renderLayer(AzRendererPipelineContext<UUID, EntityObsidilith> context) {

    }

    @Override
    public void reRenderWithBakedModel(AzRendererPipelineContext<UUID, EntityObsidilith> context, AzBakedModel model) {
        AzRenderLayer.super.reRenderWithBakedModel(context, model);
    }
}
