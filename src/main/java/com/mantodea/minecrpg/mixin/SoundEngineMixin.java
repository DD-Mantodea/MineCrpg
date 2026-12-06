package com.mantodea.minecrpg.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mantodea.minecrpg.client.MineCrpgClient;
import com.mojang.blaze3d.audio.Listener;
import com.mojang.blaze3d.audio.ListenerTransform;
import net.minecraft.client.Camera;
import net.minecraft.client.sounds.SoundEngine;

@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {
    @Shadow
    @Final 
    private Listener listener;

    @Inject(method = "updateSource", at = @At("TAIL"))
    private void minecrpg$updateListenerPosition(Camera camera, CallbackInfo ci) {
        var state = MineCrpgClient.getRuntime()
            .getCameraSystem()
            .getState()
            .orElse(null);

        if (state == null)
            return;

        var transform = listener.getTransform();

        listener.setTransform(
            new ListenerTransform(
                state.getInterpolatedFocusPosition(1.0f),
                transform.forward(),
                transform.up()
            )
        );
    }
}
