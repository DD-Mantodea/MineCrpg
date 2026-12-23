package com.mantodea.minecrpg.mixin;

import com.mantodea.minecrpg.client.audio.AudioDistanceProbe;
import com.mojang.blaze3d.audio.Channel;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.openal.AL10;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Channel.class)
public abstract class ChannelMixin {
    @Shadow
    @Final
    private int source;

    @Unique
    private Vec3 minecrpg$originalPosition;

    @Unique
    private boolean minecrpg$relative;

    @Unique
    private boolean minecrpg$attenuated;

    @Inject(method = "setSelfPosition", at = @At("HEAD"), cancellable = true)
    private void minecrpg$setSelfPosition(Vec3 source, CallbackInfo callback) {
        this.minecrpg$originalPosition = source;

        this.minecrpg$applyPosition();

        callback.cancel();
    }

    @Inject(method = "linearAttenuation", at = @At("TAIL"))
    private void minecrpg$linearAttenuation(float linearAttenuation, CallbackInfo callback) {
        this.minecrpg$attenuated = true;

        this.minecrpg$applyPosition();
    }

    @Inject(method = "disableAttenuation", at = @At("TAIL"))
    private void minecrpg$disableAttenuation(CallbackInfo callback) {
        this.minecrpg$attenuated = false;

        this.minecrpg$applyPosition();
    }

    @Inject(method = "setRelative", at = @At("TAIL"))
    private void minecrpg$setRelative(boolean relative, CallbackInfo callback) {
        this.minecrpg$relative = relative;

        this.minecrpg$applyPosition();
    }

    @Unique
    private void minecrpg$applyPosition() {
        if (this.minecrpg$originalPosition == null)
            return;

        var position = this.minecrpg$relative || !this.minecrpg$attenuated
            ? this.minecrpg$originalPosition
            : AudioDistanceProbe.transform(this.minecrpg$originalPosition);

        AL10.alSourcefv(
            this.source,
            AL10.AL_POSITION,
            new float[] { (float) position.x, (float) position.y, (float) position.z }
        );
    }
}
