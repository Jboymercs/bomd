package com.dungeon_additions.da.animation.example.exampletwo;


import com.dungeon_additions.da.entity.render.RenderModEntity;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;


public class RenderAnimEverator extends RenderModEntity<EntityAnimEverator> {
    //Nothing changes when coming to rendering using the animation system, have fun
    public <U extends ModelBase> RenderAnimEverator(RenderManager rendermanagerIn) {

        super(rendermanagerIn, "everator.png", new ModelAnimEverator());
    }

    @Override
    public void doRender(EntityAnimEverator entity, double x, double y, double z, float entityYaw, float partialTicks) {
        GlStateManager.enableNormalize();
        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 0.75F);
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        super.doRender(entity, x, y, z, entityYaw, partialTicks);
        GlStateManager.disableBlend();
        GlStateManager.disableNormalize();
    }
}
