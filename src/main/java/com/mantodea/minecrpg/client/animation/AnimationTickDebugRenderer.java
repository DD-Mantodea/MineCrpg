package com.mantodea.minecrpg.client.animation;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/**
 * Temporary in-world debug label showing the current Player Animator tick.
 * Used while tuning action hitTick values.
 */
public final class AnimationTickDebugRenderer {
    private static long lastRenderLogAt;

    private AnimationTickDebugRenderer() {}

    public static void onRenderLiving(RenderLivingEvent.Post<?, ?> event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer player))
            return;

        var tick = ClientAnimationDispatcher.currentAnimationTick(player.getUUID());

        if (tick < 0)
            return;

        var stopTick = ClientAnimationDispatcher.currentAnimationStopTick(player.getUUID());
        var text = "tick " + tick + " / " + stopTick;
        var minecraft = Minecraft.getInstance();
        var now = System.currentTimeMillis();

        if (minecraft.player != null
            && minecraft.player.getUUID().equals(player.getUUID())
            && now - lastRenderLogAt > 500) {
            lastRenderLogAt = now;
            var armPose = "n/a";

            if (event.getRenderer().getModel() instanceof HumanoidModel<?> model)
                armPose = String.format("rightArm(x=%.3f,y=%.3f,z=%.3f) leftArm(x=%.3f,y=%.3f,z=%.3f)",
                    model.rightArm.xRot, model.rightArm.yRot, model.rightArm.zRot,
                    model.leftArm.xRot, model.leftArm.yRot, model.leftArm.zRot);

            MineCrpg.LOGGER.info(
                "[MineCrpg-AnimDebug] render label player={} tick={} stop={} color=FFFFFFFF55 pos=({},{},{}) {}",
                player.getName().getString(),
                tick,
                stopTick,
                player.getX(),
                player.getY() + player.getBbHeight() + 0.45,
                player.getZ(),
                armPose
            );
        }

        var camera = minecraft.gameRenderer.getMainCamera();
        var pose = event.getPoseStack();
        var font = minecraft.font;

        pose.pushPose();
        pose.translate(
            player.getX() - camera.getPosition().x,
            player.getY() + player.getBbHeight() + 0.45 - camera.getPosition().y,
            player.getZ() - camera.getPosition().z
        );
        pose.mulPose(camera.rotation());
        pose.scale(-0.025F, -0.025F, 0.025F);

        font.drawInBatch(
            text,
            -font.width(text) / 2.0F,
            0.0F,
            0xFFFFFF55,
            false,
            pose.last().pose(),
            event.getMultiBufferSource(),
            Font.DisplayMode.NORMAL,
            0,
            event.getPackedLight()
        );

        pose.popPose();
    }
}
