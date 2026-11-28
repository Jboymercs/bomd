package com.dungeon_additions.da.entity;

import com.dungeon_additions.da.config.ModConfig;
import com.dungeon_additions.da.entity.desert_dungeon.EntityDesertBase;
import com.dungeon_additions.da.entity.pathing.MobGroundNavigate;
import com.dungeon_additions.da.init.ModItems;
import com.dungeon_additions.da.init.ModPotions;
import com.dungeon_additions.da.items.ItemTreasureBag;
import com.dungeon_additions.da.util.AzFightUtils;
import com.dungeon_additions.da.util.ModUtils;
import com.dungeon_additions.da.util.ServerScaleUtil;
import com.dungeon_additions.da.util.damage.ModDamageSource;
import mod.azure.azurelib.hitbox.AzHitboxes;
import mod.azure.azurelib.hitbox.AzOrientedBox;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.PriorityQueue;

public abstract class EntityAbstractBase extends EntityCreature {
    private float regenTimer;

    protected int targetTrackingTimer = ModConfig.boss_reset_timer * 20;
    private static final DataParameter<Boolean> FIGHT_MODE = EntityDataManager.createKey(EntityAbstractBase.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> FULL_BODY_USAGE = EntityDataManager.createKey(EntityAbstractBase.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> BOSS_PLAYER_LIVES = EntityDataManager.createKey(EntityAbstractBase.class, DataSerializers.VARINT);
    public void setFightMode(boolean value) {this.dataManager.set(FIGHT_MODE, Boolean.valueOf(value));}
    public boolean isFightMode() {return this.dataManager.get(FIGHT_MODE);}
    public void setFullBodyUsage(boolean value) {this.dataManager.set(FULL_BODY_USAGE, Boolean.valueOf(value));}
    public boolean isFullBodyUsage() {return this.dataManager.get(FULL_BODY_USAGE);}
    protected float sizeScaling = 1.0F;

    public void setBossPlayerLives(int skinType)
    {
        this.dataManager.set(BOSS_PLAYER_LIVES, Integer.valueOf(skinType));
    }
    public int getBossPlayerLives() {return this.dataManager.get(BOSS_PLAYER_LIVES);}

    protected int playersNearbyAmount = 0;
    public boolean iAmBossMob = false;
    public boolean iAmBossMobWyrkNerf = false;
    public boolean isFriendlyCreature = false;
    public boolean lockLook = false;
    protected int timesUsed = 0;

    protected float hemorrhage_resistance = 0;
    protected float falter_val = 0F;
    protected float falter_resistance = 1;
    protected boolean falter_immune = false;
    protected float magic_resistance = 0;
    protected float degradation_resistance = 0;
    protected double animation_attack_speed = 1.00D;

    public boolean holdPosition = false;

    public EntityAbstractBase(World worldIn, float x, float y, float z) {
        super(worldIn);
        this.setPosition(x, y, z);
    }

    public EntityAbstractBase(World world, int timesUsed, BlockPos pos) {
        super(world);
        this.timesUsed = timesUsed;
    }

    protected double healthScaledAttackFactor = 0.0; // Factor that determines how much attack is affected by health

    public float getAttack() {
        return ModUtils.getMobDamage(this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue(), healthScaledAttackFactor, this.getMaxHealth(),
                this.getHealth());
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {

        if(this.isFriendlyCreature && source.getImmediateSource() instanceof EntityAbstractBase) {
            EntityAbstractBase base = ((EntityAbstractBase) source.getImmediateSource());
            if(base.isFriendlyCreature) {
                return false;
            }
        }
        this.falter_val += 0.05F;
        return super.attackEntityFrom(source, amount);
    }

    public void setAnimationAttackSpeed(float val) {
        this.animation_attack_speed = val;
    }



    private PriorityQueue<TimedEvent> events = new PriorityQueue<TimedEvent>();

    private static float regenStartTimer = 20;

    private Vec3d initialPosition = null;
    private boolean bossEnraged = false;
    private double old_attack_damage;

    protected static final DataParameter<Boolean> IMMOVABLE = EntityDataManager.createKey(EntityAbstractBase.class, DataSerializers.BOOLEAN);

    public EntityAbstractBase(World worldIn) {
        super(worldIn);
        this.experienceValue = 5;

    }
    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(0);

    }
    public boolean isImmovable() {
        return this.dataManager == null ? false : this.dataManager.get(IMMOVABLE);
    }

    protected void setImmovable(boolean immovable) {
        this.dataManager.set(IMMOVABLE, immovable);
    }

    public void setImmovablePosition(Vec3d pos) {
        this.initialPosition = pos;
        this.setPosition(0, 0, 0);
    }

    @Override
    protected PathNavigate createNavigator(World worldIn) {
        return new MobGroundNavigate(this, worldIn);
    }

    @SideOnly(Side.CLIENT)
    protected void initAnimation() {
    }

    @Override
    public void move(MoverType type, double x, double y, double z) {
        if(!this.isImmovable()) {
            super.move(type, x, y, z);
        }
    }

    private boolean startedHolding = false;
    @Override
    public void onUpdate() {
        super.onUpdate();

        //faltering mobs
        if(!world.isRemote && falter_val > 0.01 && !this.falter_immune && ModConfig.falter_mobs) {
            if(ticksExisted % 20 == 0) {
                if(this.iAmBossMob && playersNearbyAmount > 1) {
                    //we want bosses falter time to decrease significantly more with more players around to balance spam faltering
                    falter_val -= (float) (0.07 + (0.03 * playersNearbyAmount));
                } else {
                    falter_val -= 0.07F;
                }
            }

            if(falter_val > falter_resistance) {
                if(this.getHealth() / this.getMaxHealth() > 0.01) {
                    this.falterMob();
                }
            }
        }

        //Locks look of entities
        if(this.lockLook) {

            this.rotationPitch = this.prevRotationPitch;
            this.rotationYaw = this.prevRotationYaw;
            this.rotationYawHead = this.prevRotationYawHead;
            this.renderYawOffset = this.rotationYaw;

        }

        if(this.holdPosition) {
            Vec3d currPos;
            if(!startedHolding) {
                currPos = this.getPositionVector();
                startedHolding = true;
            } else {
                currPos = null;
            }
            this.motionX = 0;
            this.motionZ = 0;
            if(currPos != null) {
                ModUtils.setEntityPosition(this, currPos);
            }
        } else {
            startedHolding = false;
        }
    }

    private void falterMob() {
        this.falter_val = 0;
        //sorts the time for the faltered effect on bosses
        double time = this.isNonBoss() ? (falter_resistance + 4.5) * 20 : (falter_resistance + 3.5) * 20;
        System.out.println("Falter time at");
        this.addPotionEffect(new PotionEffect(ModPotions.FALTERED, (int) time, 0, false, false));
        this.falter_resistance += 0.25F;
    }

    protected boolean hasStartedScaling = false;
    protected int checkNearbyPlayers = 250;


    protected void doBossReSummonScaling() {
        double healthModif = (this.getMaxHealth() * ModConfig.boss_resummon_added_health) * this.timesUsed;
        double attackModif = (this.getAttack() * ModConfig.boss_resummon_added_ad) * this.timesUsed;
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(this.getAttack() + attackModif);
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(this.getMaxHealth() + healthModif);
    }

    @Override
    public void onLivingUpdate() {
        EntityLivingBase target = this.getAttackTarget();
        if(this.iAmBossMob && target != null) {

            if(this.isPotionActive(MobEffects.LEVITATION)) {
                this.removePotionEffect(MobEffects.LEVITATION);
            }

            if(!this.hasStartedScaling && target instanceof EntityPlayer && !this.world.isRemote && ticksExisted == 2) {
                ModUtils.destroyBlocksInAABB(this.getEntityBoundingBox().offset(0, 0.5, 0), world, this);
                double changeAttackDamage = ServerScaleUtil.scaleAttackDamageInAccordanceWithPlayers(this, world);
                double changeAttackDamageWyrk = ServerScaleUtil.scaleAttackDamageInAccordanceWithPlayersWyrk(this, world);
                float healthCurrently = ServerScaleUtil.changeHealthAccordingToPlayers(this, world);
                double maxHealthCurrently = ServerScaleUtil.setMaxHealthWithPlayers(this, world);
                //This is change the Health in accordance with how many players are currently nearby // TEST
                this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(maxHealthCurrently);
                if(this.iAmBossMobWyrkNerf) {
                    this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(changeAttackDamageWyrk);
                } else {
                    this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(changeAttackDamage);
                }
                this.setHealth(this.getMaxHealth());
                //This is a static int that will affect cooldowns or other areas of the boss for multiplayer play and make it equally as challenging
                playersNearbyAmount = ServerScaleUtil.getPlayers(this, world);
                //Sets the lives for players around the boss
                this.setBossPlayerLives((playersNearbyAmount + ModConfig.boss_player_lives_additive) * ModConfig.boss_player_lives_multiplier);
                hasStartedScaling = true;
            }

            //Boss Enragement System
            if(!world.isRemote && ModConfig.boss_rage) {
                double healthFac = this.getHealth() / this.getMaxHealth();
                //Enables added damage bonus when the boss is below a certain health
                if(healthFac <= ModConfig.boss_rage_health_factor && !this.bossEnraged) {
                    double bonusDamage = this.getAttack() * ModConfig.boss_rage_damage_percentage;
                    this.old_attack_damage = this.getAttack();
                    this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(this.getAttack() + bonusDamage);
                    this.bossEnraged = true;
                }
                //Disables the bonus damage if the boss heals
                if(healthFac > ModConfig.boss_rage_health_factor && this.bossEnraged && old_attack_damage != 0) {
                    this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(old_attack_damage);
                    this.bossEnraged = false;
                }
            }
        }

        if(this.iAmBossMob) {
            List<EntityEnderCrystal> nearbyEyes = this.world.getEntitiesWithinAABB(EntityEnderCrystal.class, this.getEntityBoundingBox().grow(30D), e -> !e.getIsInvulnerable());
            List<EntityBoat> nearbyBoat = this.world.getEntitiesWithinAABB(EntityBoat.class, this.getEntityBoundingBox().grow(10D), e -> !e.getIsInvulnerable());

            if(!nearbyEyes.isEmpty()) {
                for(EntityEnderCrystal eye: nearbyEyes) {
                    eye.setDead();
                }
            }

            if(!nearbyBoat.isEmpty()) {
                for(EntityBoat boat : nearbyBoat) {
                    boat.setDead();
                }
            }
        }

        //This is where target Switching occurs for bosses
        if(this.iAmBossMob && checkNearbyPlayers <= 0 && target != null) {
            if(target instanceof EntityPlayer) {
                //Makes sure it's a player for the second time in here, just as a double check.
                this.setAttackTarget(ServerScaleUtil.targetSwitcher(this, world));
                this.checkNearbyPlayers = 250;
            }
        } else {
            checkNearbyPlayers--;
        }


        if (!isDead && this.getHealth() > 0) {
            boolean foundEvent = true;
            while (foundEvent) {
                TimedEvent event = events.peek();
                if (event != null && event.ticks <= this.ticksExisted) {
                    events.remove();
                    event.callback.run();
                } else {
                    foundEvent = false;
                }
            }
        }


        if (!world.isRemote) {
            if (this.getAttackTarget() == null && !this.isFriendlyCreature) {
                if (this.regenTimer > this.regenStartTimer) {
                    if (this.ticksExisted % 20 == 0) {
                        this.heal(this.getMaxHealth() * 0.015f);
                    }
                } else {
                    this.regenTimer++;
                }
            } else {
                this.regenTimer = 0;
            }
        }
        super.onLivingUpdate();
    }


    protected void createCoinSpawns(Vec3d pos, int copperAmount, int silverAmount, int goldenAmount) {
        if(!world.isRemote && ModConfig.bosses_drop_trader_coins) {
            if (copperAmount != 0) {
                EntityItem itemToThrow = new EntityItem(world, pos.x, pos.y + 0.25, pos.z, new ItemStack(ModItems.COPPER_COIN, copperAmount + playersNearbyAmount + timesUsed));
                world.spawnEntity(itemToThrow);
            }
            if (silverAmount != 0) {
                EntityItem itemToThrow = new EntityItem(world, pos.x, pos.y + 0.25, pos.z, new ItemStack(ModItems.SILVER_COIN, silverAmount + playersNearbyAmount + timesUsed));
                world.spawnEntity(itemToThrow);
            }
            if (goldenAmount != 0) {
                EntityItem itemToThrow = new EntityItem(world, pos.x, pos.y + 0.25, pos.z, new ItemStack(ModItems.GOLDEN_COIN, goldenAmount + playersNearbyAmount + timesUsed));
                world.spawnEntity(itemToThrow);
            }
        }
    }

    protected void createTreasureBag(Vec3d pos, String loot_table_name) {
        if(!world.isRemote && ModConfig.bosses_drop_treasure_bags) {
                ItemStack stack = new ItemStack(ModItems.TREASURE_BAG, 1 + playersNearbyAmount);
                if(stack.getItem() instanceof ItemTreasureBag) {
                    ItemTreasureBag item = ((ItemTreasureBag) stack.getItem());
                    item.setTreasureLootTable(stack, loot_table_name);
                }
                EntityItem itemToThrow = new EntityItem(world, pos.x, pos.y + 0.25, pos.z, stack);
                world.spawnEntity(itemToThrow);
        }
    }

    @Override
    protected void entityInit() {
        this.dataManager.register(BOSS_PLAYER_LIVES, 1);
        this.dataManager.register(IMMOVABLE, Boolean.valueOf(false));
        this.dataManager.register(FIGHT_MODE, Boolean.valueOf(false));
        this.dataManager.register(FULL_BODY_USAGE, Boolean.valueOf(false));
        super.entityInit();
    }

    public void clearEvents() {
        boolean foundEvent = true;
        while (foundEvent) {
            TimedEvent event = events.peek();
            if (event != null && event.ticks <= this.ticksExisted) {
                events.remove();
                event.callback.run();
            } else {
                foundEvent = false;
            }
        }
    }

    public void updateAnimations() {

    }


    public float getSizeVariation() {
        return this.sizeScaling;
    }


    public void doRender(RenderManager renderManager, double x, double y, double z, float entityYaw, float partialTicks) {
    }

    public void teleportTarget(double x, double y, double z) {
        this.setPosition(x , y, z);

    }

    public float getHemorrhageResistance() {
        return (float) (this.hemorrhage_resistance);
    }

    public float getFalterResistance() {
        return (float) this.falter_resistance;
    }

    public void addFalterCounter(float amount) {
        if(!this.falter_immune && ModConfig.falter_mobs) {
            this.falter_val += amount;
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        // Make sure we save as immovable to avoid some weird states
        nbt.setBoolean("isImmovable", this.isImmovable());
        nbt.setBoolean("Fight_Mode", this.isFightMode());
        nbt.setBoolean("Full_Body", this.isFullBodyUsage());
        nbt.setInteger("Times_Used", this.timesUsed);
        if(!this.isNonBoss()) {
            nbt.setInteger("Boss_Player_Lives", this.getBossPlayerLives());
        }
        super.writeEntityToNBT(nbt);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        this.setFightMode(nbt.getBoolean("Fight_Mode"));
        this.setFullBodyUsage(nbt.getBoolean("Full_Body"));
        this.timesUsed = nbt.getInteger("Times_Used");
        if (nbt.hasKey("isImmovable")) {
            this.setImmovable(nbt.getBoolean("isImmovable"));
        }
        if(!this.isNonBoss()) {
            this.setBossPlayerLives(nbt.getInteger("Boss_Player_Lives"));
        }
        super.readEntityFromNBT(nbt);
    }
    @Override
    protected void initEntityAI() {
        super.initEntityAI();
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));

    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean isNonBoss() {
        return !this.iAmBossMob && !this.iAmBossMobWyrkNerf;
    }

    /**
     * Adds an event to be executed at a later time. Negative ticks are executed immediately.
     *
     * @param runnable
     * @param ticksFromNow
     */
    public void addEvent(Runnable runnable, int ticksFromNow) {
        events.add(new TimedEvent(runnable, this.ticksExisted + (int) (ticksFromNow * (1/this.animation_attack_speed))));
    }

    public static class TimedEvent implements Comparable<TimedEvent> {
        Runnable callback;
        int ticks;

        public TimedEvent(Runnable callback, int ticks) {
            this.callback = callback;
            this.ticks = ticks;
        }

        @Override
        public int compareTo(TimedEvent event) {
            return event.ticks < ticks ? 1 : -1;
        }
    }

    public double getForwardSpeed() {
        double yaw = Math.toRadians(renderYawOffset);
        return (-Math.sin(yaw) * motionX + Math.cos(yaw) * motionZ) * 20;
    }

    public double getStrafeSpeed() {
        double yaw = Math.toRadians(renderYawOffset);
        return -(Math.cos(yaw) * motionX + Math.sin(yaw) * motionZ) * 20;
    }

    public void attackEntityWithHitBox(String hitBoxName, int time, float inflateAmount, String damageSourceType, boolean disablesShields, float damage, float knockBack) {
        this.attackEntityWithHitBox(hitBoxName, time, inflateAmount, damageSourceType, disablesShields, damage, knockBack, 0);
    }

    public void attackEntityWithHitBox(String hitBoxName, int time, float inflateAmount, String damageSourceType, boolean disablesShields, float damage, float knockBack, float falterVal) {
        AzOrientedBox mace_head = AzHitboxes.getWorldBox(this, hitBoxName);
        for(int i = 0; i <= time; i += 1) {
            addEvent(()-> {
                if(mace_head != null) {
                    AzOrientedBox box = mace_head.inflate(inflateAmount);
                    for(EntityLivingBase base : world.getEntitiesWithinAABB(EntityLivingBase.class, box.bounds(), e -> !(e instanceof EntityDesertBase) && !e.getIsInvulnerable())) {
                        if (base != null) {
                            if (box.intersects(base.getEntityBoundingBox())) {
                                DamageSource source;
                                if(disablesShields) {
                                    source = ModDamageSource.builder().type(damageSourceType).directEntity(this).disablesShields().build();
                                } else {
                                    source = ModDamageSource.builder().type(damageSourceType).directEntity(this).build();
                                }
                                AzFightUtils.handleAzImpact(base, (e) -> damage, this, source, knockBack, 0, falterVal);
                            }
                        }
                    }
                }
            }, i);
        }
    }

    public void attackEntityWithHitBox(String hitBoxName, int time, float inflateAmount, String damageSourceType, boolean disablesShields, float damage, float knockBack, float falterVal, Potion potionEffect, int amplifier, int potionTime) {
        AzOrientedBox mace_head = AzHitboxes.getWorldBox(this, hitBoxName);
        for(int i = 0; i <= time; i += 1) {
            addEvent(()-> {
                if(mace_head != null) {
                    AzOrientedBox box = mace_head.inflate(inflateAmount);
                    for(EntityLivingBase base : world.getEntitiesWithinAABB(EntityLivingBase.class, box.bounds(), e -> !(e instanceof EntityDesertBase) && !e.getIsInvulnerable())) {
                        if (base != null) {
                            if (box.intersects(base.getEntityBoundingBox())) {
                                DamageSource source;
                                if(disablesShields) {
                                    source = ModDamageSource.builder().type(damageSourceType).directEntity(this).disablesShields().build();
                                } else {
                                    source = ModDamageSource.builder().type(damageSourceType).directEntity(this).build();
                                }
                                AzFightUtils.handleAzImpact(base, (e) -> damage, this, source, knockBack, 0, potionEffect, amplifier, potionTime, falterVal);
                            }
                        }
                    }
                }
            }, i);
        }
    }
}
