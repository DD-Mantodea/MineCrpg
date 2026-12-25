package com.mantodea.minecrpg.client.render;

import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavigationVoxel;
import com.mantodea.minecrpg.client.debug.ClientDebugState;
import com.mantodea.minecrpg.navigation.surface.Surface;
import com.mantodea.minecrpg.navigation.surface.SurfaceManager;
import com.mantodea.minecrpg.navigation.surface.SurfacePatch;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientNavMeshRenderer {
    private static final double SURFACE_OFFSET = 0.01;

    private SurfaceManager surfaceManager;

    public ClientNavMeshRenderer() {
        NeoForge.EVENT_BUS.register(this);
    }

    public void setSurfaces(SurfaceManager surfaceManager) {
        this.surfaceManager = surfaceManager;
    }

    public void clear() {
        surfaceManager = null;
    }

    @SubscribeEvent
    public void onRenderLevel(RenderLevelStageEvent event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;

        if (!ClientDebugState.showNavMesh)
            return;

        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || surfaceManager == null)
            return;

        var surfaces = surfaceManager.getAllSurfaces();

        if (surfaces.isEmpty())
            return;

        var cameraPosition = event.getCamera().getPosition();
        var poseStack = event.getPoseStack();

        poseStack.pushPose();
        poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);

        var bufferSource = minecraft.renderBuffers().bufferSource();
        var consumer = bufferSource.getBuffer(RenderType.lines());

        for (var surface : surfaces)
            renderSurface(consumer, poseStack, surface);

        bufferSource.endBatch(RenderType.lines());

        poseStack.popPose();
    }

    private void renderSurface(VertexConsumer consumer, PoseStack poseStack, Surface surface) {
        var color = getSurfaceColor(surface.getId());
        var y = NavigationVoxel.toWorld(surface.getVoxelY()) + SURFACE_OFFSET;

        for (SurfacePatch patch : surface.getPatches())
            renderPatch(consumer, poseStack, patch, y, color);
    }

    private void renderPatch(VertexConsumer consumer, PoseStack poseStack, SurfacePatch patch, double y, int color) {
        var bounds = patch.bounds();

        var minX = NavigationVoxel.toWorld(bounds.minX());
        var maxX = NavigationVoxel.toWorld(bounds.maxX());
        var minZ = NavigationVoxel.toWorld(bounds.minZ());
        var maxZ = NavigationVoxel.toWorld(bounds.maxZ());

        var a = new Vec3(minX, y, minZ);
        var b = new Vec3(maxX, y, minZ);
        var c = new Vec3(maxX, y, maxZ);
        var d = new Vec3(minX, y, maxZ);

        renderLine(consumer, poseStack, a, b, color);
        renderLine(consumer, poseStack, b, c, color);
        renderLine(consumer, poseStack, c, d, color);
        renderLine(consumer, poseStack, d, a, color);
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

    private int getSurfaceColor(int surfaceId) {
        var hue = (surfaceId * 0.618033988749895f) % 1.0f;
        return Mth.hsvToRgb(hue, 0.8f, 1.0f);
    }
}

