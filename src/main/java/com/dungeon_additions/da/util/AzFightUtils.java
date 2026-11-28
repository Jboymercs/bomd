package com.dungeon_additions.da.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MultiPartEntityPart;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class AzFightUtils {

    public static void handleAzImpact(EntityLivingBase target, Function<Entity, Float> maxDamage, Entity source, DamageSource damagesource, float knockBackFactor, int fireFactor) {
        if (source == null) {
            return;
        }

        double damage = maxDamage.apply(target);
        double avgEntitySize = target.getEntityBoundingBox().getAverageEdgeLength() * 0.75;
        if(damage > 0) {
            target.setFire((int) fireFactor);
            if(target.attackEntityFrom(damagesource, (float) damage)) {

                if(target instanceof EntityLivingBase) {
                    ModUtils.addFalterTooEnemies(((EntityLivingBase) target), 0.1F, 5);
                }

                double entitySizeFactor = avgEntitySize == 0 ? 1 : Math.max(0.5, Math.min(1, 1 / avgEntitySize));
                double entitySizeFactorSq = Math.pow(entitySizeFactor, 2);
                Vec3d velocity = getCenter(target.getEntityBoundingBox()).subtract(source.getPositionVector()).normalize().scale(1).scale(knockBackFactor).scale(entitySizeFactorSq);
                target.addVelocity(velocity.x, velocity.y, velocity.z);
            }
        }

    }

    public static void handleAzImpact(EntityLivingBase target, Function<Entity, Float> maxDamage, Entity source, DamageSource damagesource, float knockBackFactor, int fireFactor, float falterValue) {
        if (source == null) {
            return;
        }

        double damage = maxDamage.apply(target);
        double avgEntitySize = target.getEntityBoundingBox().getAverageEdgeLength() * 0.75;
        if(damage > 0) {
            target.setFire((int) fireFactor);
            if(target.attackEntityFrom(damagesource, (float) damage)) {

                if(target instanceof EntityLivingBase) {
                    ModUtils.addFalterTooEnemies(((EntityLivingBase) target), falterValue, (int) (falterValue * 30));
                }

                double entitySizeFactor = avgEntitySize == 0 ? 1 : Math.max(0.5, Math.min(1, 1 / avgEntitySize));
                double entitySizeFactorSq = Math.pow(entitySizeFactor, 2);
                Vec3d velocity = getCenter(target.getEntityBoundingBox()).subtract(source.getPositionVector()).normalize().scale(1).scale(knockBackFactor).scale(entitySizeFactorSq);
                target.addVelocity(velocity.x, velocity.y, velocity.z);
            }
        }

    }

    public static void handleAzImpact(EntityLivingBase target, Function<Entity, Float> maxDamage, Entity source, DamageSource damagesource, float knockBackFactor, int fireFactor, Potion effectIn, int amflifier, int time) {
        if (source == null) {
            return;
        }

        double damage = maxDamage.apply(target);
        double avgEntitySize = target.getEntityBoundingBox().getAverageEdgeLength() * 0.75;
        if(damage > 0) {
            target.setFire((int) fireFactor);
            if(target.attackEntityFrom(damagesource, (float) damage)) {

                if(target instanceof EntityLivingBase) {
                    ((EntityLivingBase)target).addPotionEffect(new PotionEffect(effectIn, time, amflifier, false, true));
                }

                double entitySizeFactor = avgEntitySize == 0 ? 1 : Math.max(0.5, Math.min(1, 1 / avgEntitySize));
                double entitySizeFactorSq = Math.pow(entitySizeFactor, 2);
                Vec3d velocity = getCenter(target.getEntityBoundingBox()).subtract(source.getPositionVector()).normalize().scale(1).scale(knockBackFactor).scale(entitySizeFactorSq);
                target.addVelocity(velocity.x, velocity.y, velocity.z);
            }
        }

    }

    public static void handleAzImpact(EntityLivingBase target, Function<Entity, Float> maxDamage, Entity source, DamageSource damagesource, float knockBackFactor, int fireFactor, Potion effectIn, int amflifier, int time, float falterValue) {
        if (source == null) {
            return;
        }

        double damage = maxDamage.apply(target);
        double avgEntitySize = target.getEntityBoundingBox().getAverageEdgeLength() * 0.75;
        if(damage > 0) {
            target.setFire((int) fireFactor);
            if(target.attackEntityFrom(damagesource, (float) damage)) {

                if(target instanceof EntityLivingBase) {
                    ((EntityLivingBase)target).addPotionEffect(new PotionEffect(effectIn, time, amflifier, false, true));
                    ModUtils.addFalterTooEnemies(((EntityLivingBase) target), falterValue, (int) (falterValue * 30));
                }

                double entitySizeFactor = avgEntitySize == 0 ? 1 : Math.max(0.5, Math.min(1, 1 / avgEntitySize));
                double entitySizeFactorSq = Math.pow(entitySizeFactor, 2);
                Vec3d velocity = getCenter(target.getEntityBoundingBox()).subtract(source.getPositionVector()).normalize().scale(1).scale(knockBackFactor).scale(entitySizeFactorSq);
                target.addVelocity(velocity.x, velocity.y, velocity.z);
            }
        }

    }

    private static Vec3d getCenter(AxisAlignedBB box) {
        return new Vec3d(box.minX + (box.maxX - box.minX) * 0.5D, box.minY + (box.maxY - box.minY) * 0.5D, box.minZ + (box.maxZ - box.minZ) * 0.5D);
    }
}
