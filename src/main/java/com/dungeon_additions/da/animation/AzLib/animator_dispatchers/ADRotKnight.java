package com.dungeon_additions.da.animation.AzLib.animator_dispatchers;

import com.dungeon_additions.da.animation.AzLib.DaEntityAnimDispatcher;
import com.dungeon_additions.da.animation.AzLib.DaReferenceStrings;
import com.dungeon_additions.da.entity.EntityAbstractBase;
import com.dungeon_additions.da.entity.rot_knights.EntityRotKnight;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;

public class ADRotKnight extends DaEntityAnimDispatcher {

    private final String ANIM_IDLE = "idle";
    private final String ANIM_IDLE_SHIELD = "idle_shield";
    private final String ANIM_WALK_LOWER = "walk";
    private final String ANIM_WALK_UPPER = "walk_upper";
    private final String ANIM_WALK_UPPER_SHIELD = "walk_upper_shield";

    private final AzCommand idleMode = AzCommand.create(DaReferenceStrings.IDLE_UPPER_CTR, ANIM_IDLE, AzPlayBehaviors.LOOP);
    private final AzCommand idleShield = AzCommand.create(DaReferenceStrings.IDLE_UPPER_CTR, ANIM_IDLE_SHIELD, AzPlayBehaviors.LOOP);
    private final AzCommand walkLower = AzCommand.create(DaReferenceStrings.IDLE_LOWER_CTR, ANIM_WALK_LOWER, AzPlayBehaviors.LOOP);
    private final AzCommand walkUpper= AzCommand.create(DaReferenceStrings.IDLE_UPPER_CTR, ANIM_WALK_UPPER, AzPlayBehaviors.LOOP);
    private final AzCommand walkUpperShield = AzCommand.create(DaReferenceStrings.IDLE_UPPER_CTR, ANIM_WALK_UPPER_SHIELD, AzPlayBehaviors.LOOP);

    private final EntityRotKnight mob;
    public ADRotKnight(EntityAbstractBase mob) {
        super(mob, false);
        this.mob = (EntityRotKnight) mob;
    }


    public void handleKnightIdle(boolean isWalking) {
        if(!mob.isIdleMode() && !mob.isFullBodyUsage()) {
            if(isWalking) {
                walkLower.sendForEntity(mob);
                if(!mob.isFightMode()) {
                    if(mob.isShielded() && !mob.isDisabledShield()) {
                        walkUpperShield.sendForEntity(mob);
                    } else {
                        walkUpper.sendForEntity(mob);
                    }
                }
            } else if (!mob.isFightMode()){
                if(mob.isShielded() && !mob.isDisabledShield()) {
                    idleShield.sendForEntity(mob);
                } else {
                    idleMode.sendForEntity(mob);
                }
            }
        }
    }


}
