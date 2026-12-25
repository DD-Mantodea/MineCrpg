package com.mantodea.minecrpg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mantodea.minecrpg.client.MineCrpgClient;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.Minecraft;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void minecrpg$disableVanillaTurn(double movementTime, CallbackInfo ci) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null)
            return;

        if (minecraft.screen != null)
            return;

        if (!MineCrpgClient.getRuntime().getSessionState().isActive())
            return;

        ci.cancel();
    }
}
