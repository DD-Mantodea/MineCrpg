package com.mantodea.minecrpg.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * Adapted from CreativeMD's ItemPhysic client renderer.
 * Keeps ground items flat while giving airborne items their physical rotation.
 */
public final class PhysicalItemRenderer {
    private static long lastFrameNanos = System.nanoTime();

    private PhysicalItemRenderer() {}

    public static boolean render(
        ItemEntity entity,
        float entityYaw,
        float partialTicks,
        PoseStack pose,
        MultiBufferSource buffer,
        int packedLight
    ) {
        if (entity.getAge() == 0)
            return false;

        var minecraft = Minecraft.getInstance();
        var stack = entity.getItem();

        if (stack.isEmpty())
            return false;

        var itemRenderer = minecraft.getItemRenderer();
        var model = itemRenderer.getModel(stack, entity.level(), null, entity.getId());
        var isGui3d = model.isGui3d();

        var now = System.nanoTime();
        var deltaSeconds = Math.min(0.1, (now - lastFrameNanos) / 1_000_000_000.0);
        lastFrameNanos = now;
        var rotationSpeed = 140.0f;
        var rotateBy = (float) (deltaSeconds * rotationSpeed * 2.0f);

        if (minecraft.isPaused())
            rotateBy = 0.0f;

        pose.pushPose();
        pose.mulPose(Axis.XP.rotation((float) Math.PI / 2.0f));
        pose.mulPose(Axis.ZP.rotation(entity.getYRot()));

        if (!entity.onGround()) {
            entity.setXRot(entity.getXRot() + rotateBy * 2.0f);
        } else if (isGui3d) {
            entity.setXRot(0.0f);
        }

        // Equivalent to ItemPhysic's ground-item offset.
        pose.translate(0.0f, 0.0f, -0.04f);

        if (isGui3d) {
            pose.translate(0.0f, 0.2f, 0.0f);
            pose.mulPose(Axis.YP.rotation(entity.getXRot()));
            pose.translate(0.0f, -0.2f, 0.0f);
        }

        itemRenderer.render(
            stack,
            ItemDisplayContext.GROUND,
            false,
            pose,
            buffer,
            packedLight,
            OverlayTexture.NO_OVERLAY,
            model
        );

        pose.popPose();
        return true;
    }
}
