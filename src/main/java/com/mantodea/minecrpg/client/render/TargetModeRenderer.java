package com.mantodea.minecrpg.client.render;

import com.mantodea.minecrpg.client.targeting.TargetMode;
import com.mantodea.minecrpg.engine.action.area.ActionArea;
import static com.mantodea.minecrpg.engine.action.area.ActionArea.AreaContext;
import static com.mantodea.minecrpg.engine.action.area.ActionArea.BoxArea;
import static com.mantodea.minecrpg.engine.action.area.ActionArea.ConeArea;
import static com.mantodea.minecrpg.engine.action.area.ActionArea.LineArea;
import static com.mantodea.minecrpg.engine.action.area.ActionArea.SphereArea;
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
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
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
            renderCircle(
                consumer,
                pose,
                new Vec3(player.getX(), player.getY() + Y_OFFSET, player.getZ()),
                TargetMode.range(),
                new Color(255, 255, 255, 230)
            );
        } else if (TargetMode.isAoe() && TargetMode.area() != null) {
            var pointer = TargetMode.pointerGround();

            if (pointer != null) {
                var context = new AreaContext(player.position(), pointer, pointer, TargetMode.range());
                renderArea(consumer, pose, TargetMode.area(), context);
            }
        }

        buffers.endBatch(RenderType.lines());
        pose.popPose();
    }

    private static void renderArea(
        VertexConsumer consumer,
        PoseStack pose,
        ActionArea area,
        AreaContext context
    ) {
        if (area instanceof SphereArea sphere) {
            var center = context.origin(sphere.origin());
            renderCircle(
                consumer,
                pose,
                new Vec3(center.x, center.y + Y_OFFSET, center.z),
                sphere.radius(),
                new Color(255, 245, 225, 235)
            );
            return;
        }

        if (area instanceof ConeArea cone) {
            renderCone(consumer, pose, cone, context);
            return;
        }

        if (area instanceof LineArea line) {
            renderLineArea(consumer, pose, line, context);
            return;
        }

        if (area instanceof BoxArea box) {
            renderBox(consumer, pose, box, context);
        }
    }

    private static void renderCone(
        VertexConsumer consumer,
        PoseStack pose,
        ConeArea cone,
        AreaContext context
    ) {
        var center = context.origin(cone.origin());
        var direction = context.aimPoint().subtract(center);
        direction = new Vec3(direction.x, 0.0, direction.z);

        if (direction.lengthSqr() <= 1.0E-9)
            return;

        direction = direction.normalize();
        var baseAngle = Math.atan2(direction.z, direction.x);
        var halfAngle = Math.toRadians(cone.angleDegrees() * 0.5);
        var y = center.y + Y_OFFSET;
        var origin = new Vec3(center.x, y, center.z);
        var left = new Vec3(
            center.x + Math.cos(baseAngle - halfAngle) * cone.length(),
            y,
            center.z + Math.sin(baseAngle - halfAngle) * cone.length()
        );
        var right = new Vec3(
            center.x + Math.cos(baseAngle + halfAngle) * cone.length(),
            y,
            center.z + Math.sin(baseAngle + halfAngle) * cone.length()
        );

        renderLine(consumer, pose, origin, left, new Color(255, 245, 225, 235));
        renderLine(consumer, pose, origin, right, new Color(255, 245, 225, 235));

        var arcSegments = 32;

        for (var index = 0; index < arcSegments; index++) {
            var angle0 = baseAngle - halfAngle + halfAngle * 2.0 * index / arcSegments;
            var angle1 = baseAngle - halfAngle + halfAngle * 2.0 * (index + 1) / arcSegments;
            var start = new Vec3(
                center.x + Math.cos(angle0) * cone.length(),
                y,
                center.z + Math.sin(angle0) * cone.length()
            );
            var end = new Vec3(
                center.x + Math.cos(angle1) * cone.length(),
                y,
                center.z + Math.sin(angle1) * cone.length()
            );
            renderLine(consumer, pose, start, end, new Color(255, 245, 225, 235));
        }
    }

    private static void renderLineArea(
        VertexConsumer consumer,
        PoseStack pose,
        LineArea line,
        AreaContext context
    ) {
        var center = context.origin(line.origin());
        var direction = context.aimPoint().subtract(center);
        direction = new Vec3(direction.x, 0.0, direction.z);

        if (direction.lengthSqr() <= 1.0E-9)
            return;

        direction = direction.normalize();
        var perpendicular = new Vec3(-direction.z, 0.0, direction.x).scale(line.width() * 0.5);
        var y = center.y + Y_OFFSET;
        var startLeft = new Vec3(center.x, y, center.z).add(perpendicular);
        var startRight = new Vec3(center.x, y, center.z).subtract(perpendicular);
        var endLeft = startLeft.add(direction.scale(line.length()));
        var endRight = startRight.add(direction.scale(line.length()));
        var color = new Color(255, 245, 225, 235);

        renderLine(consumer, pose, startLeft, startRight, color);
        renderLine(consumer, pose, startLeft, endLeft, color);
        renderLine(consumer, pose, startRight, endRight, color);
        renderLine(consumer, pose, endLeft, endRight, color);
    }

    private static void renderBox(
        VertexConsumer consumer,
        PoseStack pose,
        BoxArea box,
        AreaContext context
    ) {
        var center = context.origin(box.origin());
        var minX = center.x - box.halfExtents().x;
        var maxX = center.x + box.halfExtents().x;
        var minY = center.y - box.halfExtents().y + Y_OFFSET;
        var maxY = center.y + box.halfExtents().y + Y_OFFSET;
        var minZ = center.z - box.halfExtents().z;
        var maxZ = center.z + box.halfExtents().z;
        var color = new Color(255, 245, 225, 235);

        for (var y : new double[] { minY, maxY }) {
            renderLine(consumer, pose, new Vec3(minX, y, minZ), new Vec3(maxX, y, minZ), color);
            renderLine(consumer, pose, new Vec3(maxX, y, minZ), new Vec3(maxX, y, maxZ), color);
            renderLine(consumer, pose, new Vec3(maxX, y, maxZ), new Vec3(minX, y, maxZ), color);
            renderLine(consumer, pose, new Vec3(minX, y, maxZ), new Vec3(minX, y, minZ), color);
        }

        for (var x : new double[] { minX, maxX })
            for (var z : new double[] { minZ, maxZ })
                renderLine(consumer, pose, new Vec3(x, minY, z), new Vec3(x, maxY, z), color);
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
        var difference = end.subtract(start);

        if (difference.lengthSqr() <= 1.0E-9)
            return;

        var direction = difference.normalize();

        consumer.addVertex(pose, (float) start.x, (float) start.y, (float) start.z)
            .setColor(color.r(), color.g(), color.b(), color.a())
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);
        consumer.addVertex(pose, (float) end.x, (float) end.y, (float) end.z)
            .setColor(color.r(), color.g(), color.b(), color.a())
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);
    }

    private record Color(int r, int g, int b, int a) {}
}
