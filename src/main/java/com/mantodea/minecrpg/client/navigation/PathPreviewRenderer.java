package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.movement.navigation.NavigationEdge;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class PathPreviewRenderer {
    private static final double HEIGHT_OFFSET = 0.04;

    private static final double NODE_MARKER_SIZE = 0.08;

    private final PathPreviewState state;

    public PathPreviewRenderer(PathPreviewState state) {
        if (state == null)
            throw new IllegalArgumentException("Path preview state cannot be null");

        this.state = state;

        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent 
    public void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;

        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null)
            return;

        var path = state.getPath(minecraft.level);

        if (path == null || path.nodes().isEmpty())
            return;

        var cameraPosition = event.getCamera().getPosition();

        var poseStack = event.getPoseStack();

        poseStack.pushPose();
        poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);

        var bufferSource = minecraft.renderBuffers().bufferSource();

        var vertexConsumer = bufferSource.getBuffer(RenderType.lines());

        for (var edge : path.edges())
            renderEdge(vertexConsumer, poseStack, edge);

        for (var node : path.nodes())
            renderNode(vertexConsumer, poseStack, node.position());

        renderEndpoint(vertexConsumer, poseStack, path.nodes().getLast().position(), path.reached());
            
        bufferSource.endBatch(RenderType.lines());

        poseStack.popPose();
    }

    private void renderEdge(VertexConsumer consumer, PoseStack poseStack, NavigationEdge edge) {
        var color = switch (edge.movementType()) {
            case WALK -> new Color(40, 220, 190);
            case RISE -> new Color(255, 200, 60);
            case DROP -> new Color(80, 160, 255);
        };

        var start = offsetPosition(edge.from().position());
        var end = offsetPosition(edge.to().position());

        renderLine(consumer, poseStack, start, end, color);
    }

    private void renderNode(VertexConsumer consumer, PoseStack poseStack, Vec3 position) {
        var center = offsetPosition(position);

        var size = NODE_MARKER_SIZE;

        renderLine(consumer, poseStack, center.add(-size, 0, 0), center.add(size, 0, 0), new Color(255, 255, 255, 220));

        renderLine(consumer, poseStack, center.add(0, 0, -size), center.add(0, 0, size), new Color(255, 255, 255, 220));
    }

    private void renderEndpoint(VertexConsumer consumer, PoseStack poseStack, Vec3 position, boolean reached) {
        var center = offsetPosition(position);

        var color = reached 
            ? new Color(70, 255, 100)
            : new Color(255, 70, 70);

        var size = NODE_MARKER_SIZE;

        renderLine(consumer, poseStack, center.add(-size, 0, -size), center.add(size, 0, size), color);
        
        renderLine(consumer, poseStack, center.add(-size, 0, size), center.add(size, 0, -size), color);
    }

    private void renderLine(VertexConsumer consumer, PoseStack poseStack, Vec3 start, Vec3 end, Color color) {
        var pose = poseStack.last();

        consumer.addVertex(pose, (float) start.x, (float) start.y, (float) start.z)
            .setColor(color.r(), color.g(), color.b(), color.a())
            .setNormal(pose, 0, 1, 0);

        consumer.addVertex(pose, (float) end.x, (float) end.y, (float) end.z)
            .setColor(color.r(), color.g(), color.b(), color.a())
            .setNormal(pose, 0, 1, 0);
    }
    
    private Vec3 offsetPosition(Vec3 position) {
        return position.add(0, HEIGHT_OFFSET, 0);
    }

    private record Color(int r, int g, int b, int a) {
        public Color(int r, int g, int b) {
            this(r, g, b, 255);
        }
    }
}
