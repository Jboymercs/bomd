package com.dungeon_additions.da.animation.AzLib.animator_dispatchers;

import com.dungeon_additions.da.animation.AzLib.DaReferenceStrings;
import com.dungeon_additions.da.entity.EntityAbstractBase;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.dispatch.command.sequence.AzSequence;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;

public class ADHighDrake {

    private final EntityAbstractBase mob;

    public ADHighDrake(EntityAbstractBase mob) {
        this.mob = mob;
    }


    public void setCustomUpperIdle(String animationName) {
        AzCommand command = AzCommand.create(DaReferenceStrings.IDLE_UPPER_CTR, animationName, AzPlayBehaviors.LOOP);
        command.sendForEntity(mob);
    }

    public void setCustomKingIdle(String animationName) {
        AzCommand command = AzCommand.create(DaReferenceStrings.WALK_LOWER_CTR, animationName, AzPlayBehaviors.LOOP);
        command.sendForEntity(mob);
    }

    public void setFullIdle(String animationName) {
        AzCommand command = AzCommand.create(DaReferenceStrings.IDLE_FULL_CTR, animationName, AzPlayBehaviors.LOOP);
        command.sendForEntity(mob);
    }

    public void setCustomUpperWalk(String animationName) {
        AzCommand command = AzCommand.create(DaReferenceStrings.IDLE_UPPER_CTR, animationName, AzPlayBehaviors.LOOP);
        command.sendForEntity(mob);
    }

    public void setCustomLowerWalk(String animationName) {
        AzCommand command = AzCommand.create(DaReferenceStrings.IDLE_LOWER_CTR, animationName, AzPlayBehaviors.LOOP);
        command.sendForEntity(mob);
    }

    public void performAttack(String animationName) {
        AzCommand command = AzCommand.create(DaReferenceStrings.ATTACK_CTR, animationName, AzPlayBehaviors.PLAY_ONCE);
        command.sendForEntity(mob);
    }

    public void performAttack(String animationName, boolean loop) {
        AzCommand command = AzCommand.create(DaReferenceStrings.ATTACK_CTR, animationName, loop ? AzPlayBehaviors.LOOP : AzPlayBehaviors.PLAY_ONCE);
        command.sendForEntity(mob);
    }

    public void setStateAnim(String animationName) {
        AzCommand command = AzCommand.create(DaReferenceStrings.STATE_CTR_ONE, animationName, AzPlayBehaviors.PLAY_ONCE);
        command.sendForEntity(mob);
    }

}
