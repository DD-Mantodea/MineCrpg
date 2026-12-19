package com.mantodea.minecrpg.mixin;

import com.mantodea.minecrpg.client.animation.EmfPausedParts;

import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import traben.entity_model_features.models.animation.EMFAnimationHandler;

@Mixin(value = EMFAnimationHandler.class, remap = false)
public abstract class EmfAnimationHandlerPauseMixin {
    @Inject(method = "animate", at = @At("HEAD"))
    private void minecrpg$beginPausedAnimation(ModelPart[] pausedParts, CallbackInfo ci) {
        EmfPausedParts.begin(pausedParts);
    }
}
