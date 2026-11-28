package com.dungeon_additions.da.entity.blossom;

import com.dungeon_additions.da.blocks.boss.BlockEnumBossSummonState;
import com.dungeon_additions.da.config.MobConfig;
import com.dungeon_additions.da.config.ModConfig;
import com.dungeon_additions.da.entity.EntityAbstractBase;
import com.dungeon_additions.da.entity.ai.IPitch;
import com.dungeon_additions.da.entity.frost_dungeon.EntityAbstractGreatWyrk;
import com.dungeon_additions.da.entity.mini_blossom.EntityMiniBlossom;
import com.dungeon_additions.da.entity.tileEntity.TileEntityBossReSummon;
import com.dungeon_additions.da.entity.util.EntityBossSpawner;
import com.dungeon_additions.da.init.ModBlocks;
import com.dungeon_additions.da.util.ModUtils;
import com.dungeon_additions.da.util.ServerScaleUtil;
import com.dungeon_additions.da.util.damage.ModDamageSource;
import com.google.common.collect.Lists;
import mod.azure.azurelib.hitbox.*;
import mod.azure.azurelib.util.math.Vec3;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.*;
import net.minecraft.world.World;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public abstract class EntityAbstractVoidBlossom extends EntityAbstractBase implements IPitch, AzHitboxHolder {

    private static final DataParameter<Boolean> SPIKE_ATTACK = EntityDataManager.createKey(EntityAbstractVoidBlossom.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> SPIKE_WAVE = EntityDataManager.createKey(EntityAbstractVoidBlossom.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> LEAF_ATTACK = EntityDataManager.createKey(EntityAbstractVoidBlossom.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> SPORE_ATTACK = EntityDataManager.createKey(EntityAbstractVoidBlossom.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> IDLE_SPAWN = EntityDataManager.createKey(EntityAbstractVoidBlossom.class, DataSerializers.BOOLEAN);

    private static final DataParameter<Boolean> DEATH_STATE = EntityDataManager.createKey(EntityAbstractVoidBlossom.class, DataSerializers.BOOLEAN);

    private static final DataParameter<Boolean> HAD_PREVIOUS_TARGET = EntityDataManager.createKey(EntityAbstractVoidBlossom.class, DataSerializers.BOOLEAN);

    public static DataParameter<BlockPos> SPAWN_LOCATION = EntityDataManager.createKey(EntityAbstractVoidBlossom.class, DataSerializers.BLOCK_POS);
    public static DataParameter<Boolean> SET_SPAWN_LOC = EntityDataManager.createKey(EntityAbstractVoidBlossom.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Float> STAT_LINE = EntityDataManager.createKey(EntityAbstractVoidBlossom.class, DataSerializers.FLOAT);
    protected static final DataParameter<Float> LOOK = EntityDataManager.createKey(EntityAbstractVoidBlossom.class, DataSerializers.FLOAT);

    public List<WeakReference<Entity>> current_mobs = Lists.newArrayList();
    public boolean isHadPreviousTarget() {return this.dataManager.get(HAD_PREVIOUS_TARGET);}
    public void setHadPreviousTarget(boolean value) {this.dataManager.set(HAD_PREVIOUS_TARGET, Boolean.valueOf(value));}
    public boolean isIdleSpawn() {return this.dataManager.get(IDLE_SPAWN);}
    public void setIdleSpawn(boolean value) {this.dataManager.set(IDLE_SPAWN, Boolean.valueOf(value));}

    public boolean isSetSpawnLoc() {
        return this.dataManager.get(SET_SPAWN_LOC);
    }
    public void setSetSpawnLoc(boolean value) {
        this.dataManager.set(SET_SPAWN_LOC, Boolean.valueOf(value));
    }
    public void setSpawnLocation(BlockPos pos) {
        this.dataManager.set(SPAWN_LOCATION, pos);
    }

    public BlockPos getSpawnLocation() {
        return this.dataManager.get(SPAWN_LOCATION);
    }

    public EntityAbstractVoidBlossom(World worldIn) {
        super(worldIn);
        this.setSize(5.0f, 9.0f);
        this.experienceValue = 1000;
        this.iAmBossMob = true;
    }


    @Override
    public void entityInit() {
        this.dataManager.register(LOOK, 0f);
        this.dataManager.register(SPIKE_ATTACK, Boolean.valueOf(false));
        this.dataManager.register(SPIKE_WAVE, Boolean.valueOf(false));
        this.dataManager.register(LEAF_ATTACK, Boolean.valueOf(false));
        this.dataManager.register(SPORE_ATTACK, Boolean.valueOf(false));
        this.dataManager.register(DEATH_STATE, Boolean.valueOf(false));
        this.dataManager.register(HAD_PREVIOUS_TARGET, Boolean.valueOf(false));
        this.dataManager.register(SET_SPAWN_LOC, Boolean.valueOf(false));
        this.dataManager.register(IDLE_SPAWN, Boolean.valueOf(false));
        //
        this.dataManager.register(SPAWN_LOCATION, new BlockPos(this.getPositionVector().x, this.getPositionVector().y, this.getPositionVector().z));
        this.dataManager.register(STAT_LINE,  0.75F);
        super.entityInit();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        nbt.setBoolean("Spike_Attack", this.isSpikeAttack());
        nbt.setBoolean("Spike_Wave", this.isSpikeWave());
        nbt.setBoolean("Leaf_Attack", this.isLeafAttack());
        nbt.setBoolean("Spore_Attack", this.isSporeAttack());
        nbt.setBoolean("Idle_Spawn", this.isIdleSpawn());
        nbt.setBoolean("Death_State", this.isDeathState());
        nbt.setBoolean("Had_Target", this.dataManager.get(HAD_PREVIOUS_TARGET));
        nbt.setInteger("Spawn_Loc_X", this.getSpawnLocation().getX());
        nbt.setInteger("Spawn_Loc_Y", this.getSpawnLocation().getY());
        nbt.setInteger("Spawn_Loc_Z", this.getSpawnLocation().getZ());
        nbt.setBoolean("Set_Spawn_Loc", this.dataManager.get(SET_SPAWN_LOC));
        nbt.setFloat("Look", this.getPitch());
        nbt.setFloat("Stat_Line", this.getStatLine());
        NBTTagList mobs = new NBTTagList();
        for (WeakReference<Entity> ref : current_mobs) {
            if (ref.get() == null) continue;
            mobs.appendTag(NBTUtil.createUUIDTag(ref.get().getUniqueID()));
        }
        nbt.setTag("current_mobs", mobs);
        super.writeEntityToNBT(nbt);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        this.setSpikeAttack(nbt.getBoolean("Spike_Attack"));
        this.setSpikeWave(nbt.getBoolean("Spike_Wave"));
        this.setLeafAttack(nbt.getBoolean("Leaf_Attack"));
        this.setIdleSpawn(nbt.getBoolean("Idle_Spawn"));
        this.setSporeAttack(nbt.getBoolean("Spore_Attack"));
        this.setDeathState(nbt.getBoolean("Death_State"));
        this.setHadPreviousTarget(nbt.getBoolean("Had_Target"));
        this.dataManager.set(SET_SPAWN_LOC, nbt.getBoolean("Set_Spawn_Loc"));
        this.setSpawnLocation(new BlockPos(nbt.getInteger("Spawn_Loc_X"), nbt.getInteger("Spawn_Loc_Y"), nbt.getInteger("Spawn_Loc_Z")));
        this.dataManager.set(LOOK, nbt.getFloat("Look"));
        this.setStateLine(nbt.getFloat("Stat_Line"));
        super.readEntityFromNBT(nbt);
    }
    protected boolean hasLaunchedFlowersOne = false;
    protected boolean hasLaunchedFlowersTwice = false;
    protected boolean hasLaunchedFlowersThree = false;

    private static final AzHitboxSet HITBOXES = AzHitboxSet.builder()
            .add("Flower", h -> h.offset(0, 8, 0).inflate(4).damageMultiplier(1.2F))
            .add("StemY")
            .add("Stem2Y")
            .add("Strem3Y")
            .add("Steam4Y")
            .add("Steam5")
            .add("Thorns", h -> h.size(4, 1, 4).offset(0, 6, 0).inflate(35).damageMultiplier(0.5F).tag("thorns"))
            .keepEntityBox(false).build();

    @Override
    public AzHitboxSet getHitboxSet() {
        return HITBOXES;
    }


    protected int targetTrackingTimer = (ModConfig.boss_reset_timer * 20) * 2;
    public int minionCooldown = 400;
    @Override
    public void onUpdate() {
        super.onUpdate();

        double currentHealth = this.getHealth() / this.getMaxHealth();

        //updates the mobs currently summoned by the blossom
        this.clearInvalidEntities();
        hitDelay--;

        //Cool this works!
        if(!world.isRemote) {
            List<EntityLivingBase> nearbyEntities = this.world.getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().grow(0.85D, 0.4D, 0.85D), e -> !e.getIsInvulnerable());
            if(!nearbyEntities.isEmpty()) {
                for(EntityLivingBase base : nearbyEntities) {
                    if(base != this && !(base instanceof EntityVoidSpike) && !(base instanceof EntityGenericWave) && !(base instanceof EntityMiniBlossom) && hitDelay <= 0) {
                            Vec3d pos = base.getPositionVector().add(ModUtils.yVec(0.5));
                            DamageSource source = ModDamageSource.builder()
                                    .type(ModDamageSource.MOB)
                                    .directEntity(this)
                                    .build();
                            float damage = (float) (this.getAttack());
                            ModUtils.handleAreaImpact(0.25f, (e) -> damage, this, pos, source, 0.2F, 0, false);
                            this.playSound(SoundEvents.ENCHANT_THORNS_HIT, 1.0f, 1.0f / rand.nextFloat() * 0.4f + 0.4f);
                            hitDelay = 5;
                    }
                }
            }


            minionCooldown--;

            if (currentHealth < 0.75 && !hasLaunchedFlowersOne) {
                for (int i = 0; i < 5; i++) {
                    AxisAlignedBB box = getEntityBoundingBox().grow(20, 8, 20);
                    BlockPos setTooPos = ModUtils.searchForBlocks(box, world, this, ModBlocks.INDESTRUCTABLE_BLOCK.getDefaultState());
                    if (setTooPos != null) {
                        world.setBlockState(setTooPos.add(0, 1, 0), ModBlocks.SPORE_BLOSSOM.getDefaultState());

                        hasLaunchedFlowersOne = true;
                    }

                }
            }
            if (hasLaunchedFlowersOne) {
                AxisAlignedBB box = getEntityBoundingBox().grow(20, 8, 20);
                BlockPos setTooPos = ModUtils.searchForBlocks(box, world, this, ModBlocks.SPORE_BLOSSOM.getDefaultState());
                if (setTooPos == null) {
                    this.setStateLine((float) 0.5);
                }
            }

            if (currentHealth < 0.50 && !hasLaunchedFlowersTwice) {
                for (int i = 0; i < 7; i++) {
                    AxisAlignedBB box = getEntityBoundingBox().grow(20, 8, 20);
                    BlockPos setTooPos = ModUtils.searchForBlocks(box, world, this, ModBlocks.INDESTRUCTABLE_BLOCK.getDefaultState());
                    if (setTooPos != null) {
                        world.setBlockState(setTooPos.add(0, 1, 0), ModBlocks.SPORE_BLOSSOM.getDefaultState());

                        hasLaunchedFlowersTwice = true;
                    }

                }
            }
            if (hasLaunchedFlowersTwice) {
                AxisAlignedBB box = getEntityBoundingBox().grow(20, 8, 20);
                BlockPos setTooPos = ModUtils.searchForBlocks(box, world, this, ModBlocks.SPORE_BLOSSOM.getDefaultState());
                if (setTooPos == null) {
                    this.setStateLine((float) 0.25);
                }
            }

            if (currentHealth < 0.25 && !hasLaunchedFlowersThree) {
                for (int i = 0; i < 8; i++) {
                    AxisAlignedBB box = getEntityBoundingBox().grow(20, 8, 20);
                    BlockPos setTooPos = ModUtils.searchForBlocks(box, world, this, ModBlocks.INDESTRUCTABLE_BLOCK.getDefaultState());
                    if (setTooPos != null) {
                        world.setBlockState(setTooPos.add(0, 1, 0), ModBlocks.SPORE_BLOSSOM.getDefaultState());

                        hasLaunchedFlowersThree = true;
                    }

                }
            }
            if (hasLaunchedFlowersThree) {
                AxisAlignedBB box = getEntityBoundingBox().grow(20, 8, 20);
                BlockPos setTooPos = ModUtils.searchForBlocks(box, world, this, ModBlocks.SPORE_BLOSSOM.getDefaultState());
                if (setTooPos == null) {
                    this.setStateLine(0);
                }
            }
        }

        if(!world.isRemote) {
            EntityLivingBase target = this.getAttackTarget();

            if (this.getSpawnLocation() != null && this.isSetSpawnLoc()) {
                if (target != null) {
                    if (target instanceof EntityPlayer) {
                        this.setHadPreviousTarget(true);
                        //remove nearby mobs
                        List<EntityMob> nearbyEntities = this.world.getEntitiesWithinAABB(EntityMob.class, this.getEntityBoundingBox(), e -> !e.getIsInvulnerable());
                        if(!nearbyEntities.isEmpty()) {
                            for(EntityMob mob : nearbyEntities) {
                                mob.setDead();
                            }
                        }
                    }
                }

                //Creates a Target tracking to ensure if it can despawn or not
                if (target == null && this.isHadPreviousTarget() && ModConfig.boss_reset_enabled || this.getBossPlayerLives() <= 0 && ModConfig.boss_player_lives_enabled && this.getSpawnLocation() != null) {
                    int nearbyPlayers = ServerScaleUtil.getPlayersForReset(this, world);
                    if (nearbyPlayers == 0 || this.getBossPlayerLives() <= 0 && ModConfig.boss_player_lives_enabled) {
                        if (targetTrackingTimer > 0) {
                            targetTrackingTimer--;
                        }
                        if (targetTrackingTimer < 1 || this.getBossPlayerLives() <= 0 && ModConfig.boss_player_lives_enabled) {
                            if(this.timesUsed != 0) {
                                this.timesUsed--;
                                turnBossIntoSummonSpawner(this.getSpawnLocation());
                                this.setDead();
                            } else {
                                this.resetBossTask();
                            }
                        }
                    }
                }
            }
        }
    }

    protected void turnBossIntoSummonSpawner(BlockPos pos) {
        if(ModConfig.boss_resummon_enabled) {
            if (this.timesUsed <= ModConfig.boss_resummon_max_uses && !world.isRemote) {
                world.setBlockState(pos, ModBlocks.BOSS_RESUMMON_BLOCK.getDefaultState());
                TileEntity te = world.getTileEntity(pos);
                if (te instanceof TileEntityBossReSummon) {
                    TileEntityBossReSummon boss_spawner = ((TileEntityBossReSummon) te);
                    boss_spawner.setState(BlockEnumBossSummonState.INACTIVE, this.timesUsed, "void_blossom");
                }
            }
        }
    }

    private void resetBossTask() {
        this.setImmovable(true);
        this.setHadPreviousTarget(false);
        BlockPos pos = this.getSpawnLocation();
        EntityBossSpawner spawner = new EntityBossSpawner(world, 1, 8);
        spawner.setPosition(pos.getX(), pos.getY(), pos.getZ());
        world.spawnEntity(spawner);
        this.experienceValue = 0;
        this.setDropItemsWhenDead(false);
        this.setDead();
    }


    public void setSpikeAttack(boolean value) {this.dataManager.set(SPIKE_ATTACK, Boolean.valueOf(value));}
    public void setSpikeWave(boolean value) {this.dataManager.set(SPIKE_WAVE, Boolean.valueOf(value));}
    public void setLeafAttack(boolean value) {this.dataManager.set(LEAF_ATTACK, Boolean.valueOf(value));}
    public void setSporeAttack(boolean value) {this.dataManager.set(SPORE_ATTACK, Boolean.valueOf(value));}
    public void setDeathState(boolean value) {this.dataManager.set(DEATH_STATE, Boolean.valueOf(value));}

    public boolean isSpikeAttack() {return this.dataManager.get(SPIKE_ATTACK);}
    public boolean isSpikeWave() {return this.dataManager.get(SPIKE_WAVE);}
    public boolean isLeafAttack() {return this.dataManager.get(LEAF_ATTACK);}
    public boolean isSporeAttack() {return this.dataManager.get(SPORE_ATTACK);}
    public boolean isDeathState() {return this.dataManager.get(DEATH_STATE);}
    public void setStateLine(float value) {
        this.dataManager.set(STAT_LINE, Float.valueOf(value));
    }
    public float getStatLine() {
        return this.dataManager.get(STAT_LINE);
    }

    @Override
    public void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(28D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(MobConfig.blossom_attack_damange);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0D);
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(MobConfig.blossom_health);
        this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(MobConfig.blossom_armor);
        this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0D);
    }

    /**
     * This ensures that active mobs are still within a distance and are still alive to be accounted for
     */
    private void clearInvalidEntities() {
        current_mobs = current_mobs.stream().filter(ref -> ref.get() != null && ref.get().getDistance(this) <= 35 && ref.get().isEntityAlive()).collect(Collectors.toList());
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
    }


    @Override
    public void setPitch(Vec3d look) {
        float prevLook = this.getPitch();
        float newLook = (float) ModUtils.toPitch(look);
        float deltaLook = 5;
        float clampedLook = MathHelper.clamp(newLook, prevLook - deltaLook, prevLook + deltaLook);
        this.dataManager.set(LOOK, clampedLook);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public float getPitch() {
        return this.dataManager == null ? 0 : this.dataManager.get(LOOK);
    }

    @Override
    public void initEntityAI() {
        super.initEntityAI();
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, 1, true, false, null));
        this.targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
    }

    @Override
    public float onHitboxHit(AzHitboxHit hit, DamageSource source, float amount) {
        if(source.getImmediateSource() instanceof EntityVoidSpike) {
            return 0;
        }
        if(hit.hasTag("thorns") && hitDelay < 0) {
            if(!source.isProjectile() && !source.isExplosion()) {
                if(source.getImmediateSource() instanceof EntityLivingBase) {
                    EntityLivingBase base = (EntityLivingBase) source.getImmediateSource();
                    Vec3d pos = base.getPositionVector().add(ModUtils.yVec(0.5));
                    DamageSource currSource = ModDamageSource.builder()
                            .type(ModDamageSource.MOB)
                            .directEntity(this)
                            .build();
                    float damageTwo = (float) (this.getAttack());
                    ModUtils.handleAreaImpact(0.25f, (e) -> damageTwo, this, pos, currSource, 0.2F, 0, false);
                    this.playSound(SoundEvents.ENCHANT_THORNS_HIT, 1.0f, 1.0f / rand.nextFloat() * 0.4f + 0.4f);
                    hitDelay = 5;
                }
            }
        }
        if(ModConfig.boss_cap_damage_enabled && amount > MobConfig.blossom_damage_cap) {
            return MobConfig.blossom_damage_cap;
        }
        return amount * hit.hitbox().damageMultiplier();
    }


    public static java.util.Optional<Vec3d> clipWithHitboxes(Entity target, Entity direct, Vec3d from, Vec3d to) {
        RayTraceResult boxHit = target.getEntityBoundingBox().calculateIntercept(from, to);
        AzHitboxHolder holder = (AzHitboxHolder) AzHitboxes.getActiveHitboxes(target, AzHitbox::blocksProjectiles);


        if(!(target instanceof AzHitboxHolder) || AzHitboxes.getActiveHitboxes(target, AzHitbox::blocksProjectiles).isEmpty()) {
            return Optional.empty();
        }



        Optional<AzHitboxHit> hit = AzHitboxes.raycast(target, from, to, AzHitbox::blocksProjectiles);
        boolean keepEntityBox = holder.getHitboxSet().keepEntityBox();

      //  if (!hit.isPresent()) {
      //      return keepEntityBox ? boxHit : java.util.Optional.empty();
      //  }

        Vec3d location = hit.get().location();

        if (!target.world.isRemote) {
            AzHitboxDamageTracker.recordProjectileHit(direct, hit.get());
        }

        return Optional.of(location);
    }

    public static void performHitscanAttack(World world, EntityLivingBase shooter, Vec3d startVec, Vec3d endVec, float baseDamage) {
        // 1. Broad-phase search: find all entities along the ray path
        AxisAlignedBB searchBox = new AxisAlignedBB(startVec.x, startVec.y, startVec.z, endVec.x, endVec.y, endVec.z).grow(1.5D);
        List<Entity> candidates = world.getEntitiesInAABBexcluding(shooter, searchBox, e -> e instanceof EntityLivingBase && e.canBeCollidedWith());

        EntityLivingBase closestTarget = null;
        AzHitbox hitBoneBox = null;
        double closestDistSq = startVec.squareDistanceTo(endVec);

        for (Entity candidate : candidates) {
            if (candidate instanceof AzHitboxHolder) {
                // 2. Narrow-phase check: raycast directly against AzureLib's bone hitboxes
                AzHitboxHit result = null;
                if(AzHitboxes.raycast(candidate, startVec, endVec, h -> h.role() == AzHitboxRole.COMBAT).isPresent()) {
                    result = AzHitboxes.raycast(candidate, startVec, endVec, h -> h.role() == AzHitboxRole.COMBAT).get();
                }
                if (result != null) {
                    double distSq = startVec.squareDistanceTo(result.location());
                    if (distSq < closestDistSq) {
                        closestDistSq = distSq;
                        closestTarget = (EntityLivingBase) candidate;
                        hitBoneBox = result.hitbox();
                    }
                }
            } else {
                // 3. Fallback for vanilla mobs without AzureLib bone hitboxes
                RayTraceResult vanillaHit = candidate.getEntityBoundingBox().grow(0.1D).calculateIntercept(startVec, endVec);
                if (vanillaHit != null) {
                    double distSq = startVec.squareDistanceTo(vanillaHit.hitVec);
                    if (distSq < closestDistSq) {
                        closestDistSq = distSq;
                        closestTarget = (EntityLivingBase) candidate;
                        hitBoneBox = null;
                    }
                }
            }
        }

        // 4. Apply scaled damage based on which bone hitbox was struck
        if (closestTarget != null) {
            float multiplier = (hitBoneBox != null) ? hitBoneBox.damageMultiplier() : 1.0F;
            DamageSource source = (shooter instanceof EntityPlayer)
                    ? DamageSource.causePlayerDamage((EntityPlayer) shooter)
                    : DamageSource.causeMobDamage(shooter);

            closestTarget.attackEntityFrom(source, baseDamage * multiplier);
        }
    }


    int hitDelay = 0;

    @Override
    public final boolean attackEntityFrom(DamageSource source, float amount) {
        if(this.isIdleSpawn()) {
            return false;
        }
        if(ModConfig.boss_cap_damage_enabled && amount > MobConfig.blossom_damage_cap) {
            return super.attackEntityFrom(source, MobConfig.blossom_damage_cap);
        }
        return super.attackEntityFrom(source, amount);
    }
}
