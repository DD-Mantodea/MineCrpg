package com.mantodea.minecrpg.client.render;

import com.mantodea.minecrpg.client.targeting.TargetMode;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class TargetModeRenderer {
    private static final int SEGMENTS = 96;
    private static final double Y_OFFSET = 0.025;

    public TargetModeRenderer() {
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || !TargetMode.isActive())
            return;

        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        var level = minecraft.level;

        if (player == null || level == null)
            return;

        var pose = event.getPoseStack();
        var camera = event.getCamera().getPosition();

        pose.pushPose();
        pose.translate(-camera.x, -camera.y, -camera.z);

        var buffers = minecraft.renderBuffers().bufferSource();
        var consumer = buffers.getBuffer(RenderType.lines());

        if (TargetMode.isSingle()) {
            // BG3-style attack range circle around the player.
            renderCircle(
                consumer,
                pose,
                new Vec3(player.getX(), player.getY() + Y_OFFSET, player.getZ()),
                TargetMode.range(),
                new Color(255, 255, 255, 230)
            );
        } else if (TargetMode.isAoe()) {
            var center = TargetMode.pointerGround();

            if (center != null) {
                // AoE footprint at the cursor, no object lock and no path.
                renderCircle(
                    consumer,
                    pose,
                    new Vec3(center.x, center.y + Y_OFFSET, center.z),
                    TargetMode.aoeRadius(),
                    new Color(255, 245, 225, 235)
                );
                renderCircle(
                    consumer,
                    pose,
                    new Vec3(center.x, center.y + Y_OFFSET, center.z),
                    Math.max(0.1, TargetMode.aoeRadius() * 0.42),
                    new Color(255, 170, 120, 150)
                );
            }
        }

        buffers.endBatch(RenderType.lines());
        pose.popPose();
    }

    private static void renderCircle(
        VertexConsumer consumer,
        PoseStack pose,
        Vec3 center,
        double radius,
        Color color
    ) {
        for (var i = 0; i < SEGMENTS; i++) {
            var a0 = Math.PI * 2.0 * i / SEGMENTS;
            var a1 = Math.PI * 2.0 * (i + 1) / SEGMENTS;
            var start = new Vec3(
                center.x + Math.cos(a0) * radius,
                center.y,
                center.z + Math.sin(a0) * radius
            );
            var end = new Vec3(
                center.x + Math.cos(a1) * radius,
                center.y,
                center.z + Math.sin(a1) * radius
            );
            renderLine(consumer, pose, start, end, color);
        }
    }

    private static void renderLine(
        VertexConsumer consumer,
        PoseStack poseStack,
        Vec3 start,
        Vec3 end,
        Color color
    ) {
        var pose = poseStack.last();
        var direction = end.subtract(start).normalize();

        consumer.addVertex(pose, (float) start.x, (float) start.y, (float) start.z)
            .setColor(color.r(), color.g(), color.b(), color.a())
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);
        consumer.addVertex(pose, (float) end.x, (float) end.y, (float) end.z)
            .setColor(color.r(), color.g(), color.b(), color.a())
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);
    }

    private record Color(int r, int g, int b, int a) {}
}
