package com.dungeon_additions.da.entity.gaelon_dungeon.apathyr;

import com.dungeon_additions.da.animation.AzLib.DaEntityAnimDispatcher;
import com.dungeon_additions.da.entity.gaelon_dungeon.EntityApathyr;
import com.dungeon_additions.da.entity.gaelon_dungeon.EntityGaelonBase;
import com.dungeon_additions.da.util.ModRand;
import com.dungeon_additions.da.util.ModUtils;
import com.dungeon_additions.da.util.damage.ModDamageSource;
import com.dungeon_additions.da.util.handlers.SoundsHandler;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import mod.azure.azurelib.hitbox.AzHitboxHolder;
import mod.azure.azurelib.hitbox.AzHitboxSet;

import java.util.function.Consumer;

public class EntityApathyrGhost extends EntityGaelonBase implements AzHitboxHolder {

    private final DaEntityAnimDispatcher animator = new DaEntityAnimDispatcher(this, false);

    private static final DataParameter<Boolean> JAB = EntityDataManager.createKey(EntityApathyrGhost.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> SWING = EntityDataManager.createKey(EntityApathyrGhost.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> SWING_CONNECT = EntityDataManager.createKey(EntityApathyrGhost.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> CIRCLE_ATTACK = EntityDataManager.createKey(EntityApathyrGhost.class, DataSerializers.BOOLEAN);

    private void setJab(boolean value) {this.dataManager.set(JAB, Boolean.valueOf(value));}
    private boolean isJab() {return this.dataManager.get(JAB);}
    private void setSwing(boolean value) {this.dataManager.set(SWING, Boolean.valueOf(value));}
    private boolean isSwing() {return this.dataManager.get(SWING);}
    private void setSwingConnect(boolean value) {this.dataManager.set(SWING_CONNECT, Boolean.valueOf(value));}
    private boolean isSwingConnect() {return this.dataManager.get(SWING_CONNECT);}
    private void setCircleAttack(boolean value) {this.dataManager.set(CIRCLE_ATTACK, Boolean.valueOf(value));}
    private boolean isCircleAttack() {return this.dataManager.get(CIRCLE_ATTACK);}

    private final String ANIM_SWING = "swing";
    private final String ANIM_SWING_CONNECT = "swing_connect";
    private final String ANIM_JAB = "jab";
    private final String ANIM_CIRCLE_ATTACK = "circle_swing";


    private EntityApathyr parent;

    private float damageIn = 0;
    private EntityPlayer player;

    public EntityApathyrGhost(World worldIn, float x, float y, float z) {
        super(worldIn, x, y, z);
    }

    public EntityApathyrGhost(World worldIn) {
        super(worldIn);
    }

    public EntityApathyrGhost(World world, EntityApathyr parent) {
        super(world);
        this.parent = parent;
        damageIn = parent.getAttack();
        this.selectAttack();
    }

    public EntityApathyrGhost(World world, EntityPlayer player) {
        super(world);
        this.player = player;
    }

    private void selectAttack() {
        if(this.parent != null) {
            EntityLivingBase target = this.parent.getAttackTarget();
            if(target != null) {
                    int randI = ModRand.range(1, 4);
                    if(randI == 1) {
                        circle_swing_attack.accept(target);
                    } else if (randI == 2) {
                        jab_attack.accept(target);
                    } else {
                        swing.accept(target);
                    }
            }
        } else {
            this.setDead();
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if(!world.isRemote) {
            if(parent != null) {
                EntityLivingBase target = this.parent.getAttackTarget();
                if(target != null && !this.lockLook) {
                    this.faceEntity(target, 30F, 30F);
                }
            } else {
                this.setDead();
            }
        }
    }

    private final Consumer<EntityLivingBase> circle_swing_attack = (target) -> {
        this.setFightMode(true);
        this.setImmovable(true);
        this.setCircleAttack(true);

        addEvent(()-> {
            this.lockLook = true;
            Vec3d posSet = target.getPositionVector().subtract(this.getPositionVector()).normalize();
            Vec3d targetedPos = target.getPositionVector().add(posSet.scale(3));
            addEvent(()-> {
                this.setImmovable(false);
                double distance = this.getPositionVector().distanceTo(targetedPos);
                ModUtils.leapTowards(this, targetedPos, (float) (distance * 0.33),0.1F);
            }, 4);
        }, 21);

        addEvent(()-> {
            this.attackEntityWithHitBox("AxeGroup", 10, 3F, ModDamageSource.MOB, false, damageIn, 0.9F, 0.5F);
            this.playSound(SoundsHandler.APATHYR_SWING, 0.8f, 0.7f / (rand.nextFloat() * 0.4f + 0.2f));
        }, 29);

        addEvent(() -> this.playSound(SoundsHandler.APATHYR_SWING, 0.8f, 0.7f / (rand.nextFloat() * 0.4f + 0.2f)), 35);

        addEvent(()-> {
            this.setImmovable(true);
        }, 45);

        addEvent(()-> {
            this.lockLook = false;
        }, 65);

        addEvent(() -> {
            this.setImmovable(false);
            this.setFightMode(false);
            this.setCircleAttack(false);
            this.setFullBodyUsage(false);
            this.setDead();
        }, 75);
    };

    private final Consumer<EntityLivingBase> swing = (target) -> {
        this.setFightMode(true);
        this.setImmovable(true);
        boolean randI = rand.nextBoolean();

        if(randI) {
            this.setSwingConnect(true);
            addEvent(()-> {
                this.lockLook = true;
                Vec3d posSet = target.getPositionVector().subtract(this.getPositionVector()).normalize();
                Vec3d targetedPos = target.getPositionVector().add(posSet.scale(-1.5));
                addEvent(()-> {
                    this.setImmovable(false);
                    double distance = this.getPositionVector().distanceTo(targetedPos);
                    ModUtils.leapTowards(this, targetedPos, (float) (distance * 0.23),0.1F);
                }, 4);
            }, 14);

            addEvent(()-> {
                this.attackEntityWithHitBox("AxeGroup", 6, 3F, ModDamageSource.MOB, false, damageIn, 0.6F, 0.5F);
                this.playSound(SoundsHandler.APATHYR_SWING, 0.8f, 0.7f / (rand.nextFloat() * 0.4f + 0.2f));
            }, 20);

            addEvent(()-> {
                this.setImmovable(true);
                this.lockLook = false;
            }, 30);

            addEvent(()-> {
                this.lockLook = true;
                Vec3d posSet = target.getPositionVector().subtract(this.getPositionVector()).normalize();
                Vec3d targetedPos = target.getPositionVector().add(posSet.scale(-1.5));
                addEvent(()-> {
                    this.setImmovable(false);
                    double distance = this.getPositionVector().distanceTo(targetedPos);
                    ModUtils.leapTowards(this, targetedPos, (float) (distance * 0.23),0.1F);
                }, 4);
            }, 45);

            addEvent(()-> {
                this.attackEntityWithHitBox("AxeGroup", 8, 3F, ModDamageSource.MOB, false, damageIn, 0.6F, 0.5F);
                this.playSound(SoundsHandler.APATHYR_SWING, 0.8f, 0.7f / (rand.nextFloat() * 0.4f + 0.2f));
            }, 50);

            addEvent(()-> {
                this.setImmovable(true);
            }, 60);

            addEvent(()-> {
                this.lockLook = false;
            }, 70);

            addEvent(()-> {
                this.setImmovable(false);
                this.setFightMode(false);
                this.setSwingConnect(false);
                this.setDead();
            }, 85);
        } else {
            this.setSwing(true);
            addEvent(()-> {
                this.lockLook = true;
                Vec3d posSet = target.getPositionVector().subtract(this.getPositionVector()).normalize();
                Vec3d targetedPos = target.getPositionVector().add(posSet.scale(-1.5));
                addEvent(()-> {
                    this.setImmovable(false);
                    double distance = this.getPositionVector().distanceTo(targetedPos);
                    ModUtils.leapTowards(this, targetedPos, (float) (distance * 0.23),0.1F);
                }, 4);
            }, 14);

            addEvent(()-> {
                this.attackEntityWithHitBox("AxeGroup", 6, 3F, ModDamageSource.MOB, false, damageIn, 0.6F, 0.5F);
                this.playSound(SoundsHandler.APATHYR_SWING, 0.8f, 0.7f / (rand.nextFloat() * 0.4f + 0.2f));
            }, 20);


            addEvent(()-> {
                this.setImmovable(true);
                this.lockLook = false;
            }, 30);

            addEvent(()-> {
                this.setImmovable(false);
                this.setFightMode(false);
                this.setSwing(false);
                this.setDead();
            }, 50);
        }
    };


    private final Consumer<EntityLivingBase> jab_attack = (target) -> {
        this.setFightMode(true);
        this.setImmovable(true);
        this.setJab(true);

        addEvent(()-> {
            Vec3d posSet = target.getPositionVector().subtract(this.getPositionVector()).normalize();
            Vec3d targetedPos = target.getPositionVector().add(posSet.scale(-1));
            addEvent(()-> {
                this.lockLook = true;
                this.setImmovable(false);
                double distance = this.getPositionVector().distanceTo(targetedPos);
                ModUtils.leapTowards(this, targetedPos, (float) (distance * 0.33),0.1F);
            }, 4);
        }, 19);

        addEvent(()-> {
            this.attackEntityWithHitBox("AxeGroup", 8, 3F, ModDamageSource.MOB, true, damageIn, 0.4F, 0.7F);
            this.playSound(SoundsHandler.APATHYR_SWING, 0.8f, 0.7f / (rand.nextFloat() * 0.4f + 0.2f));
        }, 25);

        addEvent(()-> this.setImmovable(true), 35);

        addEvent(()-> {
            this.setJab(false);
            this.lockLook = false;
            this.setImmovable(false);
            this.setFightMode(false);
            this.setDead();
        }, 55);
    };

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        nbt.setBoolean("Jab", this.isJab());
        nbt.setBoolean("Swing", this.isSwing());
        nbt.setBoolean("Swing_Connect", this.isSwingConnect());
        nbt.setBoolean("Circle", this.isCircleAttack());
        super.writeEntityToNBT(nbt);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        this.setJab(nbt.getBoolean("Jab"));
        this.setSwing(nbt.getBoolean("Swing"));
        this.setSwingConnect(nbt.getBoolean("Swing_Connect"));
        this.setCircleAttack(nbt.getBoolean("Circle"));
        super.readEntityFromNBT(nbt);
    }

    @Override
    public void entityInit() {
        this.dataManager.register(JAB, Boolean.valueOf(false));
        this.dataManager.register(SWING, Boolean.valueOf(false));
        this.dataManager.register(SWING_CONNECT, Boolean.valueOf(false));
        this.dataManager.register(CIRCLE_ATTACK, Boolean.valueOf(false));
        super.entityInit();
    }


    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }


  @Override
  public void updateAnimations() {
        if(this.isSwing()) {
            animator.setStateAnim(ANIM_SWING);
        }
        if(this.isSwingConnect()) {
            animator.setStateAnim(ANIM_SWING_CONNECT);
        }
        if(this.isJab()) {
            animator.setStateAnim(ANIM_JAB);
        }
        if(this.isCircleAttack()) {
            animator.setStateAnim(ANIM_CIRCLE_ATTACK);
        }
  }

    private static final AzHitboxSet HITBOXES = AzHitboxSet.builder()
            .add("AxeGroup", h -> h.anchor().offset(0, 0, -3).inflate(6.5F))
            .build();

    @Override
    public AzHitboxSet getHitboxSet() {
        return HITBOXES;
    }
}
