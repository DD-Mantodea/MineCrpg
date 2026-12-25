package com.mantodea.minecrpg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mantodea.minecrpg.client.MineCrpgClient;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Shadow
    public ModelPart head;

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void minecrpg$lockHeadRot(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        if (!(entity instanceof LocalPlayer))
            return;

        if (!MineCrpgClient.getRuntime().getSessionState().isActive())
            return;

        head.xRot = 0;
        head.yRot = 0;
    }
}
