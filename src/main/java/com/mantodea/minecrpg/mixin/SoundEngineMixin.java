package com.mantodea.minecrpg.mixin;

import java.util.Map;

import com.mantodea.minecrpg.client.audio.AudioDistanceProbe;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundEngineExecutor;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {
    @Shadow
    @Final
    private SoundEngineExecutor executor;

    @Shadow
    @Final
    private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;

    @Inject(method = "updateSource", at = @At("TAIL"))
    private void minecrpg$updateDistanceProbe(Camera camera, CallbackInfo callback) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;

        var player = Minecraft.getInstance().player;

        if (!AudioDistanceProbe.update(camera, player))
            return;

        this.executor.execute(() -> {
            for (var entry : this.instanceToChannel.entrySet()) {
                var sound = entry.getKey();

                if (sound.isRelative() || sound.getAttenuation() == SoundInstance.Attenuation.NONE)
                    continue;

                var position = new Vec3(sound.getX(), sound.getY(), sound.getZ());

                entry.getValue().execute(channel -> channel.setSelfPosition(position));
            }
        });
    }
}
