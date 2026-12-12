package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.navigation.NavigationVoxel;
import com.mantodea.minecrpg.navigation.geometry.VoxelRect;
import com.mantodea.minecrpg.navigation.surface.SurfacePatch;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;

public final class ClientNavMeshRenderer {
    private HashMap<Integer, ArrayList<SurfacePatch>> patchesByY = new HashMap<>();

    public ClientNavMeshRenderer() {
        NeoForge.EVENT_BUS.register(this);
    }

    public void setPatches(HashMap<Integer, ArrayList<SurfacePatch>> patchesByY) {
        this.patchesByY = patchesByY;
    }

    public void clear() {
        patchesByY.clear();
    }

    @SubscribeEvent
    public void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;

        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || patchesByY.isEmpty())
            return;

        var cameraPosition = event.getCamera().getPosition();

        var poseStack = event.getPoseStack();

        poseStack.pushPose();

        poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);

        var bufferSource = minecraft.renderBuffers().bufferSource();

        var consumer = bufferSource.getBuffer(RenderType.lines());

        for (var entry : patchesByY.entrySet()) {
            var voxelY = entry.getKey();

            var y = NavigationVoxel.toWorld(voxelY) + 0.01;

            for (SurfacePatch patch : entry.getValue())
                renderPatch(consumer, poseStack, patch.bounds(), y);
        }

        bufferSource.endBatch(RenderType.lines());

        poseStack.popPose();
    }

    private void renderPatch(VertexConsumer consumer, PoseStack poseStack, VoxelRect bounds, double y) {
        var minX = NavigationVoxel.toWorld(bounds.minX());
        var maxX = NavigationVoxel.toWorld(bounds.maxX());
        var minZ = NavigationVoxel.toWorld(bounds.minZ());
        var maxZ = NavigationVoxel.toWorld(bounds.maxZ());

        var a = new Vec3(minX, y, minZ);
        var b = new Vec3(maxX, y, minZ);
        var c = new Vec3(maxX, y, maxZ);
        var d = new Vec3(minX, y, maxZ);

        renderLine(consumer, poseStack, a, b);
        renderLine(consumer, poseStack, b, c);
        renderLine(consumer, poseStack, c, d);
        renderLine(consumer, poseStack, d, a);
    }

    private void renderLine(VertexConsumer consumer, PoseStack poseStack, Vec3 start, Vec3 end) {
        var pose = poseStack.last();

        var direction = end.subtract(start).normalize();

        consumer.addVertex(pose, (float) start.x, (float) start.y, (float) start.z)
            .setColor(50, 255, 100, 255)
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);

        consumer.addVertex(pose, (float) end.x, (float) end.y, (float) end.z)
            .setColor(50, 255, 100, 255)
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);
    }
}
