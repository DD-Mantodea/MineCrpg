package com.mantodea.minecrpg.client.input;

import com.mantodea.minecrpg.client.ClientRuntime;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class MouseTargetRenderer {
    private static final double MARKER_SIZE = 0.12;

    private static final double HEIGHT_OFFSET = 0.015;

    private final ClientRuntime runtime;

    public MouseTargetRenderer(ClientRuntime runtime) {
        this.runtime = runtime;

        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent 
    public void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;

        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null)
            return;

        var handler = runtime.getMouseTargetingHandler();

        var start = handler.getRayStart();
        var end = handler.getRayEnd();

        if (start == null || end == null)
            return;

        var cameraPosition = event.getCamera().getPosition();
        var poseStack = event.getPoseStack();

        poseStack.pushPose();
        poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);

        var bufferSource = minecraft.renderBuffers().bufferSource();
        var consumer = bufferSource.getBuffer(RenderType.lines());

        var target = handler.getCurrentTarget(minecraft.level).orElse(null);

        renderLine(consumer, poseStack, start, end, new Color(255, 220, 50));

        if (target != null)
            renderMarker(consumer, poseStack, target, new Color(50, 255, 100));

        var clicked = handler.getClickedTarget(minecraft.level).orElse(null);

        if (clicked != null)
            renderMarker(consumer, poseStack, clicked, new Color(255, 80, 80));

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
    
    private void renderLine(VertexConsumer consumer, PoseStack poseStack, Vec3 start, Vec3 end, Color color) {
        var pose = poseStack.last();

        consumer.addVertex(pose, (float) start.x, (float) start.y, (float) start.z)
            .setColor(color.r(), color.g(), color.b(), 255)
            .setNormal(pose, 0, 1, 0);

        consumer.addVertex(pose, (float) end.x, (float) end.y, (float) end.z)
            .setColor(color.r(), color.g(), color.b(), 255)
            .setNormal(pose, 0, 1, 0);
    }

    private record Color(int r, int g, int b, int a) {
        public Color(int r, int g, int b) {
            this(r, g, b, 255);
        }
    }
}
