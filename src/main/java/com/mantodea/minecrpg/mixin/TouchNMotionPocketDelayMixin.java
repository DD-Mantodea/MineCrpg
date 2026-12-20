package com.mantodea.minecrpg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;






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
