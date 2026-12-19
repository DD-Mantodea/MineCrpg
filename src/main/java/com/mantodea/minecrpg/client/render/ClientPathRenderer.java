package com.mantodea.minecrpg.client.render;

import com.mantodea.minecrpg.client.navigation.ClientPathState;
import com.mantodea.minecrpg.client.navigation.PathCost;
import com.mantodea.minecrpg.client.navigation.TurnMovementRules;
import com.mantodea.minecrpg.client.targeting.TargetMode;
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

        var active = pathState.getPath();
        var showPreview = TargetMode.isSingle()
            || (TurnMovementRules.isTurnModeActive() && active.isEmpty());
        var previewPoints = pathState.getPreviewDisplayPoints(player == null ? null : player.position());
        var points = showPreview
            ? previewPoints
            : pathState.getDisplayPoints(player == null ? null : player.position());
        var path = showPreview
            ? pathState.getPreviewPath().orElse(null)
            : active.orElse(null);
        var overMovementLimit = TurnMovementRules.exceedsMovementLimit(path);
        var movementRemaining = TurnMovementRules.remainingMovement();
        var costPerBlock = path != null && path.length() > 0.0
            ? path.actionPoints() / path.length()
            : 1.0;

        if (points.isEmpty() || TargetMode.isAoe())
            return;

        var cameraPosition = event.getCamera().getPosition();
        var poseStack = event.getPoseStack();

        poseStack.pushPose();
        poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);

        var bufferSource = minecraft.renderBuffers().bufferSource();
        var consumer = bufferSource.getBuffer(RenderType.lines());

        if (TargetMode.isSingle() || TurnMovementRules.isTurnModeActive()) {
            // Target mode and turn mode both show the actual navigation route;
            // over-budget routes are red.
            var spent = 0.0;

            for (var i = 0; i < points.size() - 1; i++) {
                var start = points.get(i);
                var end = points.get(i + 1);
                var length = start.distanceTo(end);
                var segmentCost = length * costPerBlock;
                var remainingOnSegment = movementRemaining - spent;

                if (!overMovementLimit && spent + segmentCost <= movementRemaining + 1.0E-6) {
                    renderLine(consumer, poseStack, start, end, 245, 245, 245);
                } else if (remainingOnSegment <= 0.0) {
                    renderLine(consumer, poseStack, start, end, 230, 55, 55);
                } else if (segmentCost > 0.0) {
                    // Split at the movement boundary: reachable prefix stays
                    // white, the over-budget suffix becomes red.
                    var fraction = Math.min(1.0, remainingOnSegment / segmentCost);
                    var split = start.add(end.subtract(start).scale(fraction));
                    renderLine(consumer, poseStack, start, split, 245, 245, 245);
                    renderLine(consumer, poseStack, split, end, 230, 55, 55);
                } else {
                    renderLine(consumer, poseStack, start, end, 230, 55, 55);
                }

                spent += segmentCost;
            }
        } else {
            // Free mode: no start marker, no path lines. Only the endpoint is
            // marked with the same white ring as the mouse cursor target.
            var endpoint = points.get(points.size() - 1);
            renderEndpointRing(consumer, poseStack, endpoint, overMovementLimit ? 230 : 245, overMovementLimit ? 55 : 245, overMovementLimit ? 55 : 245);
        }

        bufferSource.endBatch(RenderType.lines());

        poseStack.popPose();
    }

    private void renderEndpointRing(VertexConsumer consumer, PoseStack poseStack, Vec3 center, int red, int green, int blue) {
        var radius = 0.35;
        var segments = 48;

        for (var i = 0; i < segments; i++) {
            var a0 = Math.PI * 2.0 * i / segments;
            var a1 = Math.PI * 2.0 * (i + 1) / segments;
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
            renderLine(consumer, poseStack, start, end, red, green, blue);
        }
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
