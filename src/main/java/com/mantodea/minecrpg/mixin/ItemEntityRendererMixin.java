package com.mantodea.minecrpg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mantodea.minecrpg.client.render.PhysicalItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.world.entity.item.ItemEntity;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
    @Inject(
        method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void minecrpg$renderPhysicalItem(
        ItemEntity entity,
        float entityYaw,
        float partialTicks,
        PoseStack pose,
        MultiBufferSource buffer,
        int packedLight,
        CallbackInfo callback
    ) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;

        if (PhysicalItemRenderer.render(entity, entityYaw, partialTicks, pose, buffer, packedLight))
            callback.cancel();
    }
}
