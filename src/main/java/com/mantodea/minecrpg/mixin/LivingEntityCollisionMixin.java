package com.mantodea.minecrpg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

@Mixin(LivingEntity.class)
public abstract class LivingEntityCollisionMixin {
    @Inject(method = "isPushable", at = @At("HEAD"), cancellable = true)
    private void minecrpg$disablePlayerPush(CallbackInfoReturnable<Boolean> callback) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        if ((Object) this instanceof Player)
            callback.setReturnValue(false);
    }

    @Inject(method = "push", at = @At("HEAD"), cancellable = true)
    private void minecrpg$disablePlayerPlayerPush(Entity entity, CallbackInfo callback) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        if ((Object) this instanceof Player && entity instanceof Player)
            callback.cancel();
    }
}
