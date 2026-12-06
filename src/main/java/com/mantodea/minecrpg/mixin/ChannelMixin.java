package com.mantodea.minecrpg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mantodea.minecrpg.client.audio.AudioSpatializer;
import com.mojang.blaze3d.audio.Channel;

import net.minecraft.world.phys.Vec3;

@Mixin(Channel.class)
public abstract class ChannelMixin {
    @Unique 
    private boolean minecrpg$hasAttenuation;

    @Inject(method = "linearAttenuation", at = @At("TAIL"))
    private void minecrpg$enableAttenuation(float attenuation, CallbackInfo ci) {
        minecrpg$hasAttenuation = true;
    }

    @Inject(method = "disableAttenuation", at = @At("TAIL"))
    private void minecrpg$disableAttenuation(CallbackInfo ci) {
        minecrpg$hasAttenuation = false;
    }

    @ModifyVariable(method = "setSelfPosition", at = @At("HEAD"), argsOnly = true)
    private Vec3 minecrpg$flattenSoundPosition(Vec3 position) {
        if (!minecrpg$hasAttenuation)
            return position;

        return AudioSpatializer.flattenPosition(position);
    }
}
