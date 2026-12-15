package com.mantodea.minecrpg.client.render;

import com.mantodea.minecrpg.client.input.MouseTargetingHandler;
import com.mantodea.minecrpg.interaction.BlockInteractions;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class MouseTargetRenderer {
    private static final double MARKER_SIZE = 0.12;

    private static final double HEIGHT_OFFSET = 0.015;

    private final MouseTargetingHandler targetingHandler;

    public MouseTargetRenderer(MouseTargetingHandler targetingHandler) {
        this.targetingHandler = targetingHandler;

        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent 
    public void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;

        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null)
            return;

        var handler = targetingHandler;

        var cameraPosition = event.getCamera().getPosition();
        var poseStack = event.getPoseStack();

        poseStack.pushPose();
        poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);

        var bufferSource = minecraft.renderBuffers().bufferSource();
        var consumer = bufferSource.getBuffer(RenderType.lines());

        var target = handler.getCurrentTarget(minecraft.level).orElse(null);

        if (target != null) {
            renderMarker(consumer, poseStack, target, new Color(50, 255, 100));

            var state = minecraft.level.getBlockState(target.getBlockPos());

            var interactionHandler = BlockInteractions.find(state);

            if (interactionHandler != null) {
                AABB bounds = null;

                for (var pos : interactionHandler.outlinePositions(minecraft.level, target.getBlockPos(), state)) {
                    var shape = minecraft.level.getBlockState(pos).getShape(minecraft.level, pos);

                    if (shape.isEmpty())
                        continue;

                    var box = shape.bounds().move(pos.getX(), pos.getY(), pos.getZ());

                    if (bounds == null) {
                        bounds = box;
                    } else {
                        bounds = new AABB(
                            Math.min(bounds.minX, box.minX), Math.min(bounds.minY, box.minY), Math.min(bounds.minZ, box.minZ),
                            Math.max(bounds.maxX, box.maxX), Math.max(bounds.maxY, box.maxY), Math.max(bounds.maxZ, box.maxZ)
                        );
                    }
                }

                if (bounds != null)
                    renderOutline(consumer, poseStack, bounds.inflate(0.002), new Color(255, 210, 70));
            }
        }

        var clicked = handler.getClickedTarget(minecraft.level).orElse(null);

        if (clicked != null)
            renderMarker(consumer, poseStack, clicked, new Color(255, 80, 80));

        handler.getGroundTarget(minecraft.level).ifPresent(position -> renderGroundRing(consumer, poseStack, position, new Color(80, 200, 255, 150)));

        bufferSource.endBatch(RenderType.lines());

        poseStack.popPose();
    }

    private void renderMarker(VertexConsumer consumer, PoseStack poseStack, BlockHitResult hit, Color color) {
        var center = hit.getLocation().add(0, HEIGHT_OFFSET, 0);
        var size = MARKER_SIZE;

        renderLine(consumer, poseStack, center.add(-size, 0, 0), center.add(size, 0, 0), color);
    
        renderLine(consumer, poseStack, center.add(0, -size, 0), center.add(0, size, 0), color);

        renderLine(consumer, poseStack, center.add(0, 0, -size), center.add(0, 0, size), color);
    }
    
    private void renderGroundRing(VertexConsumer consumer, PoseStack poseStack, Vec3 center, Color color) {
        var radius = 0.35;

        var segments = 48;

        var y = center.y + HEIGHT_OFFSET;

        for (var i = 0; i < segments; i++) {
            var firstAngle = Math.PI * 2.0 * i / segments;

            var secondAngle = Math.PI * 2.0 * (i + 1) / segments;

            var start = new Vec3(center.x + Math.cos(firstAngle) * radius, y, center.z + Math.sin(firstAngle) * radius);

            var end = new Vec3(center.x + Math.cos(secondAngle) * radius, y, center.z + Math.sin(secondAngle) * radius);

            renderLine(consumer, poseStack, start, end, color);
        }
    }

    private void renderOutline(VertexConsumer consumer, PoseStack poseStack, AABB box, Color color) {
        var minX = box.minX;
        var minY = box.minY;
        var minZ = box.minZ;
        var maxX = box.maxX;
        var maxY = box.maxY;
        var maxZ = box.maxZ;

        renderLine(consumer, poseStack, new Vec3(minX, minY, minZ), new Vec3(maxX, minY, minZ), color);
        renderLine(consumer, poseStack, new Vec3(maxX, minY, minZ), new Vec3(maxX, minY, maxZ), color);
        renderLine(consumer, poseStack, new Vec3(maxX, minY, maxZ), new Vec3(minX, minY, maxZ), color);
        renderLine(consumer, poseStack, new Vec3(minX, minY, maxZ), new Vec3(minX, minY, minZ), color);
        renderLine(consumer, poseStack, new Vec3(minX, maxY, minZ), new Vec3(maxX, maxY, minZ), color);
        renderLine(consumer, poseStack, new Vec3(maxX, maxY, minZ), new Vec3(maxX, maxY, maxZ), color);
        renderLine(consumer, poseStack, new Vec3(maxX, maxY, maxZ), new Vec3(minX, maxY, maxZ), color);
        renderLine(consumer, poseStack, new Vec3(minX, maxY, maxZ), new Vec3(minX, maxY, minZ), color);
        renderLine(consumer, poseStack, new Vec3(minX, minY, minZ), new Vec3(minX, maxY, minZ), color);
        renderLine(consumer, poseStack, new Vec3(maxX, minY, minZ), new Vec3(maxX, maxY, minZ), color);
        renderLine(consumer, poseStack, new Vec3(maxX, minY, maxZ), new Vec3(maxX, maxY, maxZ), color);
        renderLine(consumer, poseStack, new Vec3(minX, minY, maxZ), new Vec3(minX, maxY, maxZ), color);
    }

    private void renderLine(VertexConsumer consumer, PoseStack poseStack, Vec3 start, Vec3 end, Color color) {
        var pose = poseStack.last();

        var direction = end.subtract(start).normalize();

        consumer.addVertex(pose, (float) start.x, (float) start.y, (float) start.z)
            .setColor(color.r(), color.g(), color.b(), color.a())
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);

        consumer.addVertex(pose, (float) end.x, (float) end.y, (float) end.z)
            .setColor(color.r(), color.g(), color.b(), color.a())
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);
    }

    private record Color(int r, int g, int b, int a) {
        public Color(int r, int g, int b) {
            this(r, g, b, 255);
        }
    }
}
