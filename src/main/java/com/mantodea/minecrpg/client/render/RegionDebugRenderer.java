package com.mantodea.minecrpg.client.render;

import com.mantodea.minecrpg.client.debug.ClientDebugState;
import com.mantodea.minecrpg.engine.region.RegionRegistry;
import com.mantodea.minecrpg.engine.region.RegionSpawnRegistry;
import com.mantodea.minecrpg.engine.region.RegionTriggerRegistry;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class RegionDebugRenderer {
    private static final int REGION_COLOR = 0x55FF55;
    private static final int TRIGGER_COLOR = 0xFFFF55;
    private static final int SPAWN_COLOR = 0xFF5555;

    public RegionDebugRenderer() {
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRenderLevel(RenderLevelStageEvent event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;

        if (!ClientDebugState.showRegions
            && !ClientDebugState.showTriggers
            && !ClientDebugState.showSpawns) {
            return;
        }

        var minecraft = Minecraft.getInstance();
        if (minecraft.level == null)
            return;

        var cameraPosition = event.getCamera().getPosition();
        var poseStack = event.getPoseStack();
        var dimension = minecraft.level.dimension().location();

        poseStack.pushPose();
        poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);

        var bufferSource = minecraft.renderBuffers().bufferSource();
        var consumer = bufferSource.getBuffer(RenderType.lines());

        if (ClientDebugState.showRegions) {
            for (var region : RegionRegistry.all()) {
                if (region.dimension().equals(dimension))
                    renderBox(consumer, poseStack, region.bounds(), REGION_COLOR);
            }
        }

        if (ClientDebugState.showTriggers) {
            for (var trigger : RegionTriggerRegistry.all()) {
                if (trigger.dimension().equals(dimension))
                    renderBox(consumer, poseStack, trigger.bounds(), TRIGGER_COLOR);
            }
        }

        if (ClientDebugState.showSpawns) {
            for (var spawn : RegionSpawnRegistry.all()) {
                if (!spawn.dimension().equals(dimension))
                    continue;

                var position = spawn.position();
                renderBox(
                    consumer,
                    poseStack,
                    new AABB(
                        position.x - 0.25, position.y, position.z - 0.25,
                        position.x + 0.25, position.y + 0.5, position.z + 0.25
                    ),
                    SPAWN_COLOR
                );
            }
        }

        bufferSource.endBatch(RenderType.lines());
        poseStack.popPose();
    }

    private void renderBox(VertexConsumer consumer, PoseStack poseStack, AABB box, int color) {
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

    private void renderLine(VertexConsumer consumer, PoseStack poseStack, Vec3 start, Vec3 end, int color) {
        var pose = poseStack.last();
        var direction = end.subtract(start).normalize();
        var red = (color >> 16) & 0xFF;
        var green = (color >> 8) & 0xFF;
        var blue = color & 0xFF;

        consumer.addVertex(pose, (float) start.x, (float) start.y, (float) start.z)
            .setColor(red, green, blue, 255)
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);

        consumer.addVertex(pose, (float) end.x, (float) end.y, (float) end.z)
            .setColor(red, green, blue, 255)
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);
    }
}
