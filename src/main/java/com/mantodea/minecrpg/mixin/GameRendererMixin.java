package com.mantodea.minecrpg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mantodea.minecrpg.client.MineCrpgClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void minecrpg$disableViewBobbing(PoseStack poseStack, float partialTick, CallbackInfo ci) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        if (MineCrpgClient.getRuntime().getSessionState().isActive())
            ci.cancel();
    }
}
