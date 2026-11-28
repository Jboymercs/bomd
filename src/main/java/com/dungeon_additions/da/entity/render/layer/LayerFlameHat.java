package com.dungeon_additions.da.entity.render.layer;

import com.dungeon_additions.da.entity.flame_knight.EntityFlameKnight;
import com.dungeon_additions.da.util.ModReference;
import mod.azure.azurelib.cache.texture.AnimatableTexture;
import mod.azure.azurelib.model.AzBakedModel;
import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.model.cache.AzBakedModelCache;
import mod.azure.azurelib.render.AzRendererPipelineContext;
import mod.azure.azurelib.render.layer.AzRenderLayer;
import mod.azure.azurelib.render.vertex.MultiBufferSource;
import mod.azure.azurelib.render.vertex.RenderType;
import net.minecraft.util.ResourceLocation;

import java.util.UUID;

public class LayerFlameHat implements AzRenderLayer<UUID, EntityFlameKnight> {


    private static final ResourceLocation MODEL_RESLOC = new ResourceLocation(ModReference.MOD_ID, "geo/entity/flame_knight/geo.flame_knight.json");

    private static final ResourceLocation TEXTURE_INNER_ORB = new ResourceLocation(ModReference.MOD_ID, "textures/entity/flame_knight_flame.png");

    public LayerFlameHat() {
    }

    @Override
    public void preRender(AzRendererPipelineContext<UUID, EntityFlameKnight> azRendererPipelineContext) {

    }

    @Override
    public void render(AzRendererPipelineContext<UUID, EntityFlameKnight> context) {
        if(!context.animatable().isLostHead()) {
            return;
        }

        AzBakedModel model = AzBakedModelCache.getInstance().getNullable(MODEL_RESLOC);

        // Skip until the model is loaded, otherwise the default (empty) model is rendered.
        if (model == null) {
            return;
        }

        MultiBufferSource bufferSource = context.multiBufferSource();
        RenderType previousRenderType = context.renderType();
        AnimatableTexture.setAndUpdate(TEXTURE_INNER_ORB);
        RenderType layerRenderType = RenderType.emissive(TEXTURE_INNER_ORB, false);

        context.setRenderType(layerRenderType);
        context.setVertexConsumer(bufferSource.getBuffer(layerRenderType));

        try {
            this.reRenderWithBakedModel(context, model);
        } finally {
            context.setRenderType(previousRenderType);
            // Request the buffer again instead of restoring the old reference: the old consumer may be a shared
            // BufferBuilder that is now building the overlay's render type.
            context.setVertexConsumer(bufferSource.getBuffer(previousRenderType));
        }
    }

    @Override
    public void renderForBone(AzRendererPipelineContext<UUID, EntityFlameKnight> azRendererPipelineContext, AzBone azBone) {

    }

    @Override
    public boolean sortsTranslucency() {
        return false;
    }
}
