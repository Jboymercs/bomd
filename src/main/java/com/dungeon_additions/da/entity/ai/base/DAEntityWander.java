package com.dungeon_additions.da.entity.ai.base;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nullable;

public class DAEntityWander extends EntityAIWander {

    protected final float probability;

    public DAEntityWander(EntityCreature p_i47301_1_, double p_i47301_2_) {
        this(p_i47301_1_, p_i47301_2_, 0.001F);
    }

    public DAEntityWander(EntityCreature p_i47302_1_, double p_i47302_2_, float p_i47302_4_) {
        super(p_i47302_1_, p_i47302_2_);
        this.probability = p_i47302_4_;
    }

    @Override
    public void updateTask() {
        super.updateTask();

        if(this.getPosition() != null) {
            Vec3d pos = this.getPosition();
            this.entity.getLookHelper().setLookPosition(pos.x, pos.y + this.entity.getEyeHeight(), pos.z, 5, 5);
        }
    }

    @Nullable
    protected Vec3d getPosition() {
        if (this.entity.isInWater()) {
            Vec3d vec3d = RandomPositionGenerator.getLandPos(this.entity, 15, 7);
            return vec3d == null ? super.getPosition() : vec3d;
        } else {
            return this.entity.getRNG().nextFloat() >= this.probability ? RandomPositionGenerator.getLandPos(this.entity, 10, 7) : super.getPosition();
        }
    }
}
