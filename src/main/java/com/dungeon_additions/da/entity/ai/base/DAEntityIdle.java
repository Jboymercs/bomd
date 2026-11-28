package com.dungeon_additions.da.entity.ai.base;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;

public class DAEntityIdle extends EntityAIBase {
    private final EntityLiving idleEntity;
    private double lookX;
    private double lookZ;
    private int idleTime;

    public DAEntityIdle(EntityLiving entitylivingIn) {
        this.idleEntity = entitylivingIn;
        this.setMutexBits(3);
    }

    public boolean shouldExecute() {
        return this.idleEntity.getRNG().nextFloat() < 0.02F && this.idleEntity.motionX == 0 && this.idleEntity.motionZ == 0;
    }

    public boolean shouldContinueExecuting() {
        return this.idleTime >= 0;
    }

    public void startExecuting() {
        double d0 = (Math.PI * 2D) * this.idleEntity.getRNG().nextDouble();
        this.lookX = Math.cos(d0);
        this.lookZ = Math.sin(d0);
        this.idleTime = 20 + this.idleEntity.getRNG().nextInt(20);
    }

    public void updateTask() {
        --this.idleTime;
        if(this.idleEntity.motionX == 0 && this.idleEntity.motionZ == 0) {
            this.idleEntity.getLookHelper().setLookPosition(this.idleEntity.posX + this.lookX, this.idleEntity.posY + (double) this.idleEntity.getEyeHeight(), this.idleEntity.posZ + this.lookZ, (float) this.idleEntity.getHorizontalFaceSpeed(), (float) this.idleEntity.getVerticalFaceSpeed());
        }
    }
}
