package com.dungeon_additions.da.event;


import com.dungeon_additions.da.util.ModReference;
import mod.azure.azurelib.hitbox.AzHitboxHit;
import mod.azure.azurelib.hitbox.AzHitboxHolder;
import mod.azure.azurelib.hitbox.AzHitboxRole;
import mod.azure.azurelib.hitbox.AzHitboxes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = ModReference.MOD_ID)
public class EventAzHitBoxHandler {

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        EntityLivingBase target = event.getEntityLiving();

        // 1. Only run on the server and only for entities with AzureLib hitboxes
        if (target.world.isRemote || !(target instanceof AzHitboxHolder)) {
            return;
        }

        DamageSource source = event.getSource();
        Entity immediate = source.getImmediateSource(); // Arrow, bullet entity, or melee attacker
        Entity trueAttacker = source.getTrueSource();   // Player or shooter

        Vec3d startVec = null;
        Vec3d endVec = null;

        // 2. Reconstruct the ray based on whether the hit came from a projectile or direct/hitscan attack
        if (immediate != null && immediate != trueAttacker) {
            // Projectile hit (arrows, modded bullets): trace along the projectile's trajectory
            startVec = new Vec3d(immediate.posX - immediate.motionX, immediate.posY - immediate.motionY, immediate.posZ - immediate.motionZ);
            endVec = new Vec3d(immediate.posX + immediate.motionX * 2.0D, immediate.posY + immediate.motionY * 2.0D, immediate.posZ + immediate.motionZ * 2.0D);
        } else if (trueAttacker instanceof EntityLivingBase) {
            // Melee swing or hitscan weapon: trace from attacker's eye position along their look vector
            EntityLivingBase attacker = (EntityLivingBase) trueAttacker;
            startVec = attacker.getPositionEyes(1.0F);
            Vec3d lookVec = attacker.getLook(1.0F);
            double reach = Math.max(6.0D, attacker.getDistance(target) + 2.0D);
            endVec = startVec.add(lookVec.x * reach, lookVec.y * reach, lookVec.z * reach);
        }

        // 3. Perform the AzureLib bone raycast and apply the bone's damage multiplier
        if (startVec != null && endVec != null) {
            AzHitboxHit hit = null;
            if(AzHitboxes.raycast(target, startVec, endVec, h -> h.role() == AzHitboxRole.COMBAT).isPresent()) {
                hit = AzHitboxes.raycast(target, startVec, endVec, h -> h.role() == AzHitboxRole.COMBAT).get();
            }
            if (hit != null) {
                float multiplier = hit.hitbox().damageMultiplier();
                event.setAmount(event.getAmount() * multiplier);
            }
        }
    }
}
