package com.dungeon_additions.da.entity.render.layer;

import com.dungeon_additions.da.entity.gaelon_dungeon.EntityApathyr;
import com.dungeon_additions.da.util.ModReference;
import com.dungeon_additions.da.util.glowLayer.EmissiveLighting;
import mod.azure.azurelib.cache.texture.AutoGlowingTexture;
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

public class LayerApathyrShield implements AzRenderLayer<UUID, EntityApathyr> {
    private static final ResourceLocation MODEL_RESLOC = new ResourceLocation(ModReference.MOD_ID, "geo/entity/gaelon/geo.apathyr.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(ModReference.MOD_ID, "textures/entity/apathyr.png");

    private static final ResourceLocation TEXTURE_INNER_ORB = new ResourceLocation(ModReference.MOD_ID, "textures/entity/apathyr_shield.png");

    public LayerApathyrShield() {

    }

    @Override
    public void preRender(AzRendererPipelineContext<UUID, EntityApathyr> azRendererPipelineContext) {

    }

    @Override
    public void render(AzRendererPipelineContext<UUID, EntityApathyr> azRendererPipelineContext) {
        if(azRendererPipelineContext.animatable() != null && azRendererPipelineContext.animatable().isShielded()) {
            renderLayer(azRendererPipelineContext);
        }
    }

    @Override
    public void renderForBone(AzRendererPipelineContext<UUID, EntityApathyr> azRendererPipelineContext, AzBone azBone) {

    }

    public void renderLayer(AzRendererPipelineContext<UUID, EntityApathyr> context) {
    }

    protected RenderType determineRenderType(AzRendererPipelineContext<UUID, EntityApathyr> context) {
        AzRendererConfig<UUID, EntityApathyr> config = context.rendererPipeline().config();
        ResourceLocation textureLocation = config.textureLocation(context.currentEntity(), context.animatable());
        {
            Entity entity = (Entity) context.animatable();
            boolean isInvisible = entity.isInvisible();
            boolean appearsGlowing = entity.isGlowing();
            boolean isPlayerInvisible = entity.isInvisibleToPlayer(ClientUtils.getClientPlayer());
            if (isInvisible) {
                if (!isPlayerInvisible) {
                    return RenderType.itemEntityTranslucentCull(AutoGlowingTexture.getEmissiveResource(textureLocation));
                } else {
                    return appearsGlowing ? RenderType.outline(AutoGlowingTexture.getEmissiveResource(textureLocation)) : null;
                }
            } else {
                return appearsGlowing ? AutoGlowingTexture.getOutlineRenderType(textureLocation) : AutoGlowingTexture.getRenderType(textureLocation);
            }
        }
    }
}
