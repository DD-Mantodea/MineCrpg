package com.mantodea.minecrpg.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.kosmx.playerAnim.core.data.KeyframeAnimation.AnimationBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.bettercombat.client.animation.PoseSubStack", remap = false)
public abstract class BetterCombatPoseMixin {
    @ModifyExpressionValue(
        method = "setPose",
        at = @At(
            value = "INVOKE",
            target = "Ldev/kosmx/playerAnim/core/data/KeyframeAnimation;mutableCopy()Ldev/kosmx/playerAnim/core/data/KeyframeAnimation$AnimationBuilder;"
        ),
        require = 0
    )
    private AnimationBuilder minecrpg$leaveLegsToResourcePack(AnimationBuilder pose) {
        pose.leftLeg.setEnabled(false);
        pose.rightLeg.setEnabled(false);
        return pose;
    }
}
