package com.mantodea.minecrpg.client.render;

import com.mantodea.minecrpg.client.navigation.ClientPathState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientPathRenderer {
    private final ClientPathState pathState;

    public ClientPathRenderer(ClientPathState pathState) {
        this.pathState = pathState;

        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;

        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null)
            return;

        var player = minecraft.player;

        var points = pathState.getDisplayPoints(player == null ? null : player.position());

        if (points.size() < 2)
            return;

        var cameraPosition = event.getCamera().getPosition();
        var poseStack = event.getPoseStack();

        poseStack.pushPose();
        poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);

        var bufferSource = minecraft.renderBuffers().bufferSource();
        var consumer = bufferSource.getBuffer(RenderType.lines());

        for (var i = 0; i < points.size() - 1; i++)
            renderLine(consumer, poseStack, points.get(i), points.get(i + 1), 40, 220, 255);

        renderMarker(consumer, poseStack, points.get(0), 50, 255, 100);
        renderMarker(consumer, poseStack, points.get(points.size() - 1), 255, 70, 70);

        bufferSource.endBatch(RenderType.lines());

        poseStack.popPose();
    }

    private void renderMarker(VertexConsumer consumer, PoseStack poseStack, Vec3 point, int red, int green, int blue) {
        var size = 0.12;

        renderLine(consumer, poseStack, point.add(-size, 0, 0), point.add(size, 0, 0), red, green, blue);
        renderLine(consumer, poseStack, point.add(0, 0, -size), point.add(0, 0, size), red, green, blue);
        renderLine(consumer, poseStack, point.add(0, -size, 0), point.add(0, size, 0), red, green, blue);
    }

    private void renderLine(VertexConsumer consumer, PoseStack poseStack, Vec3 start, Vec3 end, int red, int green, int blue) {
        var pose = poseStack.last();

        var direction = end.subtract(start).normalize();

        consumer.addVertex(pose, (float) start.x, (float) start.y, (float) start.z)
            .setColor(red, green, blue, 255)
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);

        consumer.addVertex(pose, (float) end.x, (float) end.y, (float) end.z)
            .setColor(red, green, blue, 255)
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);
    }
}
