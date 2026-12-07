package com.dungeon_additions.da.entity.render.dark_dungeon;

import com.dungeon_additions.da.animation.AzLib.DaEntityAnimator;
import com.dungeon_additions.da.entity.dark_dungeon.EntityDarkRoyal;
import com.dungeon_additions.da.entity.desert_dungeon.aegyptia.EntityAegyptia;
import com.dungeon_additions.da.util.ModReference;
import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.render.AzRendererPipelineContext;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import mod.azure.azurelib.render.layer.AzAutoGlowingLayer;
import mod.azure.azurelib.render.layer.AzBlockAndItemLayer;
import mod.azure.azurelib.render.vertex.RenderType;
import mod.azure.azurelib.util.math.Vector3f;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.UUID;

public class RenderDarkRoyal extends AzEntityRenderer<EntityDarkRoyal> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(ModReference.MOD_ID, "textures/entity/royal/dark_royal.png");
    private static final ResourceLocation TEXTURE_TWO = new ResourceLocation(ModReference.MOD_ID, "textures/entity/royal/dark_royal_2.png");
    private static final ResourceLocation TEXTURE_THREE = new ResourceLocation(ModReference.MOD_ID, "textures/entity/royal/dark_royal_3.png");
    private static final ResourceLocation TEXTURE_FOUR = new ResourceLocation(ModReference.MOD_ID, "textures/entity/royal/dark_royal_4.png");
    private static final ResourceLocation MODEL_RESLOC = new ResourceLocation(ModReference.MOD_ID, "geo/entity/dark/geo.dark_royal.json");

    public RenderDarkRoyal(RenderManager renderManager) {
        super(AzEntityRendererConfig.<EntityDarkRoyal>builder($ -> MODEL_RESLOC, entity ->
                                entity.getSkin() == 4 ? TEXTURE_FOUR : entity.getSkin() == 3 ? TEXTURE_THREE :
                                        entity.getSkin() == 2 ? TEXTURE_TWO :TEXTURE)
                .setRenderType(entity -> entity.getSkin() == 4 ? RenderType.entityTranslucent(TEXTURE_FOUR) : entity.getSkin() == 3 ? RenderType.entityTranslucent(TEXTURE_THREE) :
                        entity.getSkin() == 2 ? RenderType.entityTranslucent(TEXTURE_TWO) : RenderType.entityTranslucent(TEXTURE))
                        .setRenderEntry(contextPipeline -> {

                            contextPipeline.animatable().updateAnimations();
                            return contextPipeline;
                        })
                        .addRenderLayer(new AzBlockAndItemLayer<UUID, EntityDarkRoyal>() {
                            @Override
                            public ItemStack itemStackForBone(AzBone bone, EntityDarkRoyal animatable) {
                                if (bone.getName().equals("HoldJoint")) {
                                    return animatable.getItemFromRoyalHand(EntityDarkRoyal.ROYAL_HAND.HAND);
                                }

                                return null;
                            }

                            @Override
                            protected ItemCameraTransforms.TransformType getTransformTypeForStack(
                                    AzBone bone,
                                    ItemStack stack,
                                    EntityDarkRoyal animatable
                            ) {
                                return ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND;
                            }

                            @Override
                            protected void renderItemForBone(
                                    AzRendererPipelineContext<UUID, EntityDarkRoyal> context,
                                    AzBone bone,
                                    ItemStack itemStack,
                                    EntityDarkRoyal animatable
                            ) {
                                context.poseStack().mulPose(Vector3f.XP.rotationDegrees(-90));
                                context.poseStack().mulPose(Vector3f.YP.rotationDegrees(0));
                                context.poseStack().mulPose(Vector3f.ZP.rotationDegrees(0f));
                                context.poseStack().translate(0D, 0D, 0D);
                                context.poseStack().scale(1f, 1f, 1f);
                                super.renderItemForBone(context, bone, itemStack, animatable);
                            }
                        })

                        .setAnimatorProvider(() -> new DaEntityAnimator<>("dark_royal", false, true,"HeadJ"))
                        .addRenderLayer(new AzAutoGlowingLayer<>())
                        .setShadowRadius(0.3F)
                        .build()
                , renderManager);
    }
}
