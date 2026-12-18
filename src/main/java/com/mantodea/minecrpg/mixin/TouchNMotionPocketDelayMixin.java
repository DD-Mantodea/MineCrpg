package com.mantodea.minecrpg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Touch'n Motion normally waits 2 seconds after the last pickup before playing
 * its pocket gesture. MineCrpg shortens that startup delay while keeping the
 * authored gesture and its timing intact.
 */
@Mixin(targets = "strm.touchnmotion.pocket.PocketStash")
public abstract class TouchNMotionPocketDelayMixin {
    @ModifyConstant(
        method = "collect",
        constant = @Constant(longValue = 2_000_000_000L)
    )
    private long minecrpg$shortenPocketDelay(long original) {
        return 300_000_000L;
    }
}
