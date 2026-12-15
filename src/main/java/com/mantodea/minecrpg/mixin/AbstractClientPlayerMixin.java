package com.mantodea.minecrpg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.player.AbstractClientPlayer;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    @Inject(method = "getFieldOfViewModifier", at = @At("HEAD"), cancellable = true)
    private void minecrpg$disableSprintFov(CallbackInfoReturnable<Float> callback) {
        var player = (AbstractClientPlayer) (Object) this;

        if (player.isSprinting() && !player.getAbilities().flying)
            callback.setReturnValue(1.0f);
    }
}
