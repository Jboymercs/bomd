package com.dungeon_additions.da.entity.render.layer;

import java.util.UUID;
import java.util.function.Predicate;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.render.AzRendererPipelineContext;
import mod.azure.azurelib.render.layer.AzRenderLayer;
import mod.azure.azurelib.render.vertex.LightTexture;
import mod.azure.azurelib.render.vertex.MultiBufferSource;
import mod.azure.azurelib.render.vertex.RenderType;
import mod.azure.azurelib.render.vertex.VertexConsumer;

public class LayerMovingTexture <T extends Entity> implements AzRenderLayer<UUID, T> {

    private final ResourceLocation texture;
    private final Predicate<T> activePredicate;

    private final float speedU;
    private final float speedV;
    private final float alpha;
    private final int color;
    private final float surfaceOffset;

    /**
     * Creates a default blue energy swirl.
     */
    public LayerMovingTexture(ResourceLocation texture, Predicate<T> activePredicate) {
        this(texture, activePredicate,
                0.01F, 0.01F,
                0.6F, 0xFFAAAAFF,
                0.003F);
    }

    /**
     * Creates a customizable energy swirl.
     *
     * @param texture Overlay texture
     * @param activePredicate Condition for displaying the layer
     * @param speedU Horizontal texture scroll speed per tick
     * @param speedV Vertical texture scroll speed per tick
     * @param alpha Overlay opacity (0-1)
     * @param color RGB/ARGB tint color
     * @param surfaceOffset Outward offset to reduce z-fighting
     */
    public LayerMovingTexture(ResourceLocation texture, Predicate<T> activePredicate, float speedU, float speedV, float alpha, int color, float surfaceOffset) {
        this.texture = texture;
        this.activePredicate = activePredicate;
        this.speedU = speedU;
        this.speedV = speedV;
        this.alpha = Math.max(0F, Math.min(1F, alpha));
        this.color = color;
        this.surfaceOffset = surfaceOffset;
    }



    @Override
    public void preRender(
            AzRendererPipelineContext<UUID, T> context) {
    }

    @Override
    public void render(
            AzRendererPipelineContext<UUID, T> context) {

        T entity = context.animatable();

        if (!activePredicate.test(entity)) {
            return;
        }

        RenderType previousType = context.renderType();
        VertexConsumer previousConsumer = context.vertexConsumer();
        MultiBufferSource previousSource = context.multiBufferSource();

        int previousLight = context.packedLight();

        float previousRed = context.red();
        float previousGreen = context.green();
        float previousBlue = context.blue();
        float previousAlpha = context.alpha();

        RenderType swirlType = RenderType.emissive(texture, false);

        float time = entity.ticksExisted + context.partialTick();

        float scrollU = time * speedU;
        float scrollV = time * speedV;

        MultiBufferSource swirlSource = requestedType ->
                new ScrollingVertexConsumer(
                        previousSource.getBuffer(swirlType),
                        scrollU,
                        scrollV,
                        surfaceOffset
                );

        try {
            context.setMultiBufferSource(swirlSource);
            context.setRenderType(swirlType);
            context.setVertexConsumer(
                    swirlSource.getBuffer(swirlType)
            );

            context.setPackedLight(LightTexture.FULL_BRIGHT);

            context.setRed(
                    previousRed * ((color >> 16) & 0xFF) / 255F
            );
            context.setGreen(
                    previousGreen * ((color >> 8) & 0xFF) / 255F
            );
            context.setBlue(
                    previousBlue * (color & 0xFF) / 255F
            );
            context.setAlpha(
                    previousAlpha * alpha
                            * ((color >>> 24) & 0xFF) / 255F
            );

            context.rendererPipeline().reRender(context);

        } finally {
            context.setMultiBufferSource(previousSource);
            context.setRenderType(previousType);
            context.setVertexConsumer(previousConsumer);
            context.setPackedLight(previousLight);

            context.setRed(previousRed);
            context.setGreen(previousGreen);
            context.setBlue(previousBlue);
            context.setAlpha(previousAlpha);
        }
    }

    @Override
    public void renderForBone(
            AzRendererPipelineContext<UUID, T> context,
            AzBone bone) {
    }

    @Override
    public boolean sortsTranslucency() {
        return false;
    }

    private static final class ScrollingVertexConsumer
            implements VertexConsumer {

        private final VertexConsumer delegate;

        private final float scrollU;
        private final float scrollV;
        private final float offset;

        private float normalX;
        private float normalY;
        private float normalZ;

        private ScrollingVertexConsumer(
                VertexConsumer delegate,
                float scrollU,
                float scrollV,
                float offset) {

            this.delegate = delegate;
            this.scrollU = scrollU;
            this.scrollV = scrollV;
            this.offset = offset;
        }

        @Override
        public VertexConsumer vertex(
                double x, double y, double z) {

            delegate.vertex(
                    x + normalX * offset,
                    y + normalY * offset,
                    z + normalZ * offset
            );
            return this;
        }

        @Override
        public VertexConsumer color(
                int r, int g, int b, int a) {

            delegate.color(r, g, b, a);
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            delegate.uv(u + scrollU, v + scrollV);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            delegate.overlayCoords(u, v);
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            delegate.uv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(
                float x, float y, float z) {

            this.normalX = x;
            this.normalY = y;
            this.normalZ = z;

            delegate.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            delegate.endVertex();
        }

        @Override
        public void vertex(
                float x, float y, float z,
                float red, float green,
                float blue, float alpha,
                float u, float v,
                int overlayUV, int lightmapUV,
                float nx, float ny, float nz) {

            delegate.vertex(
                    x + nx * offset,
                    y + ny * offset,
                    z + nz * offset,
                    red, green, blue, alpha,
                    u + scrollU,
                    v + scrollV,
                    overlayUV, lightmapUV,
                    nx, ny, nz
            );
        }
    }
}
