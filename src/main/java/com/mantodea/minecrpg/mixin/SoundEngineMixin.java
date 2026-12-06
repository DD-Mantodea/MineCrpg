package com.mantodea.minecrpg.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import com.mantodea.minecrpg.client.MineCrpgClient;
import com.mantodea.minecrpg.client.audio.AudioSpatializer;
import com.mojang.blaze3d.audio.Listener;
import com.mojang.blaze3d.audio.ListenerTransform;
import net.minecraft.client.sounds.SoundEngine;

@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {
    @Shadow
    @Final 
    private Listener listener;

    @ModifyArg(method = "updateSource", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/SoundEngineExecutor;execute(Ljava/lang/Runnable;)V"), index = 0)
    private Runnable minecrpg$updateListenerPosition(Runnable task) {
        return () -> {
            task.run();

            var state = MineCrpgClient.getRuntime()
                .getCameraSystem()
                .getState()
                .orElse(null);

            if (state == null) {
                AudioSpatializer.clear();
                
                return;
            }

            var transform = listener.getTransform();

            var newTransform = new ListenerTransform(
                state.getInterpolatedFocusPosition(1.0f),
                transform.forward(),
                transform.up()
            );

            listener.setTransform(newTransform);

            AudioSpatializer.setListenerTransform(newTransform);
        };
    }
}
