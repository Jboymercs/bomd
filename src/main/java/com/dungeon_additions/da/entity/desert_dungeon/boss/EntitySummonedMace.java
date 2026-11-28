package com.dungeon_additions.da.entity.desert_dungeon.boss;

import com.dungeon_additions.da.Main;
import com.dungeon_additions.da.animation.AzLib.DaEntityAnimDispatcher;
import com.dungeon_additions.da.entity.EntityAbstractBase;
import com.dungeon_additions.da.entity.desert_dungeon.EntityDesertBase;
import com.dungeon_additions.da.entity.desert_dungeon.boss.colossus.ActionColossusMaceSlam;
import com.dungeon_additions.da.util.AzFightUtils;
import com.dungeon_additions.da.util.ModUtils;
import com.dungeon_additions.da.util.damage.ModDamageSource;
import com.dungeon_additions.da.util.handlers.SoundsHandler;
import mod.azure.azurelib.hitbox.*;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.lwjgl.Sys;

public class EntitySummonedMace extends EntityDesertBase implements AzHitboxHolder {

    private static final DataParameter<Boolean> MELEE_VARIATION = EntityDataManager.createKey(EntitySummonedMace.class, DataSerializers.BOOLEAN);
    private EntityPlayer player;
    private float damageIn;
    private EntityAbstractBase ownerIn;
    private final DaEntityAnimDispatcher animator = new DaEntityAnimDispatcher(this, false);

    public void setMeleeVariation(boolean value) {this.dataManager.set(MELEE_VARIATION, Boolean.valueOf(value));}
    public boolean isMeleeVariation() {return this.dataManager.get(MELEE_VARIATION);}
    private final String ANIM_MACE_SLAM = "mace_impact";
    private final String ANIM_MACE_SWING = "mace_swing";

    public EntitySummonedMace(World worldIn, float x, float y, float z) {
        super(worldIn, x, y, z);
        this.setSize(1f, 4.5f);
        this.noClip = true;
        this.setImmovable(true);
        this.setNoAI(true);
    }

    public EntitySummonedMace(World worldIn) {
        super(worldIn);
        this.setSize(1f, 4.5f);
        this.noClip = true;
        this.setImmovable(true);
        this.setNoAI(true);
        this.damageIn = 10;
    }

    public EntitySummonedMace(World worldIn, boolean isMeleeVariant, float damageIn, EntityAbstractBase ownerInIn) {
        super(worldIn);
        if(isMeleeVariant) {
            this.setSize(1f, 1.75f);
        } else {
            this.setSize(1f, 4.5f);
        }
        this.noClip = true;
        this.setImmovable(true);
        this.setMeleeVariation(isMeleeVariant);
        this.setNoAI(true);
        this.damageIn = damageIn;
        this.ownerIn = ownerInIn;
    }

    public EntitySummonedMace(World worldIn, EntityPlayer player, boolean isMeleeVariant, float damageIn) {
        super(worldIn);
        if(isMeleeVariant) {
            this.setSize(3.5f, 1.75f);
        } else {
            this.setSize(1f, 4.5f);
        }
        this.setMeleeVariation(isMeleeVariant);
        this.noClip = true;
        this.setImmovable(true);
        this.setNoAI(true);
        this.player = player;
        this.damageIn = damageIn;
    }

    private static final AzHitboxSet HITBOXES = AzHitboxSet.builder()
            .add("MaceHand", h -> h.anchor().size(16, 16, 30).offset(0, 0, -20).inflate(6))
            .keepEntityBox(false).build();

    @Override
    public AzHitboxSet getHitboxSet() {
        return HITBOXES;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        nbt.setBoolean("Melee_Variation", this.isMeleeVariation());
        super.writeEntityToNBT(nbt);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        this.setMeleeVariation(nbt.getBoolean("Melee_Variation"));
        super.readEntityFromNBT(nbt);
    }

    @Override
    public void entityInit() {
        this.dataManager.register(MELEE_VARIATION, Boolean.valueOf(false));
        super.entityInit();
    }

    @Override
    public void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(0D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(damageIn);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0D);
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(5D);
        this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0D);
    }

    @Override
    protected void initEntityAI() {

    }

    @Override
    public void updateAnimations() {
        if(this.isMeleeVariation()) {
            animator.setStateAnim(ANIM_MACE_SWING);
        } else {
            animator.setStateAnim(ANIM_MACE_SLAM);
        }
    }

    private int hit_delay = 0;

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.motionX = 0;
        this.motionZ = 0;
        this.rotationYaw = 0;
        this.rotationPitch = 0;
        this.rotationYawHead = 0;
        this.renderYawOffset = 0;
        this.hit_delay--;

        if(ticksExisted == 2) {
            this.playSound(SoundsHandler.COLOSSUS_SUMMON_MACE, 1f, 0.7f / (rand.nextFloat() * 0.4f + 0.2f));
        }

        if(!world.isRemote) {
            if(this.isMeleeVariation()) {
                    if(ticksExisted == 27 || ticksExisted == 30  || ticksExisted == 34) {
                        this.playSound(SoundsHandler.COLOSSUS_SWING, 0.7f, 0.7f / (rand.nextFloat() * 0.4f + 0.2f));
                    }

                if(ticksExisted >= 26 && ticksExisted <= 40 && hit_delay <= 0)  {
                    AzOrientedBox mace_head = AzHitboxes.getWorldBox(this, "MaceHand");
                    EntityLivingBase baseIn = this;
                    if(player != null) {
                        baseIn = player;
                    }
                    if(mace_head != null) {
                        for(EntityLivingBase base : world.getEntitiesWithinAABB(EntityLivingBase.class, mace_head.bounds(), e -> !(e instanceof EntityDesertBase) && !e.getIsInvulnerable())) {
                            if(base != null) {
                                if(mace_head.intersects(base.getEntityBoundingBox())) {
                                    DamageSource source = ModDamageSource.builder().type(player != null ? ModDamageSource.MAGIC : ModDamageSource.PLAYER).directEntity(baseIn).disablesShields().build();
                                    float damage =(float) (damageIn);
                                    AzFightUtils.handleAzImpact(base, (e) -> damage, this, source, 1.3F, 0, 0.4F);
                                    this.hit_delay = 2;
                                }
                            }
                        }
                    }
                }

                if(ticksExisted > 49) {
                    this.setDead();
                }

            } else {

                if(ticksExisted == 29) {
                    this.playSound(SoundsHandler.COLOSSUS_SWING_SLAM, 0.7f, 0.7f / (rand.nextFloat() * 0.4f + 0.2f));
                }

                if(ticksExisted == 33) {
                    if(this.ownerIn != null) {
                        new ActionColossusMaceSlam(6).performAction(this, null);
                    } else {
                        new ActionColossusMaceSlam(6).performAction(this, null);
                    }
                    Main.proxy.spawnParticle(20,world, this.posX, this.posY + 0.5, this.posZ, 0, 0, 0);
                }

                if(ticksExisted > 54) {
                    this.setDead();
                }
            }
        }
    }

    @Override
    public final boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }
}
