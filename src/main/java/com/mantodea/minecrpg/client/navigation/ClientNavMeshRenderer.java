package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.client.ClientRuntime;
import com.mantodea.minecrpg.navigation.core.NavigationVoxel;
import com.mantodea.minecrpg.navigation.core.heightfield.NavigationArea;
import com.mantodea.minecrpg.navigation.core.heightfield.NavigationAreas;
import com.mantodea.minecrpg.navigation.core.navmesh.NavMesh;
import com.mantodea.minecrpg.navigation.core.polymesh.PolyMesh;
import com.mantodea.minecrpg.navigation.core.polymesh.PolyMeshVertex;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientNavMeshRenderer {
    private static final double SURFACE_OFFSET = 0.025;

    private static final double EDGE_OFFSET = 0.04;

    private final ClientRuntime runtime;

    public ClientNavMeshRenderer(ClientRuntime runtime) {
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

        var navMesh = runtime.getNavMesh();

        if (navMesh == null)
            return;

        var cameraPosition = event.getCamera().getPosition();

        var poseStack = event.getPoseStack();

        poseStack.pushPose();
        
        poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);

        var bufferSource = minecraft.renderBuffers().bufferSource();

        renderSurfaces(navMesh, poseStack, bufferSource.getBuffer(RenderType.debugQuads()));
        
        bufferSource.endBatch(RenderType.debugQuads());

        renderBoundaries(navMesh.getPolyMesh(), poseStack, bufferSource.getBuffer(RenderType.lines()));

        bufferSource.endBatch(RenderType.lines());

        poseStack.popPose();
    }

    private void renderSurfaces(NavMesh navMesh, PoseStack poseStack, VertexConsumer consumer) {
        var polyMesh = navMesh.getPolyMesh();

        var detailMesh = navMesh.getDetailMesh();

        var pose = poseStack.last();

        for (var polygonIndex = 0; polygonIndex < polyMesh.getPolygonCount(); ++polygonIndex) {
            var polygon = polyMesh.getPolygon(polygonIndex);

            var color = getAreaColor(polygon.getArea());

            var vertexBase = detailMesh.getMeshVertexBase(polygonIndex);

            var triangleBase = detailMesh.getMeshTriangleBase(polygonIndex);

            var triangleCount = detailMesh.getMeshTriangleCount(polygonIndex);

            for (var i = 0; i < triangleCount; ++i) {
                var triangleIndex = triangleBase + i;
                
                var a = vertexBase + detailMesh.getTriangleVertexA(triangleIndex);
                var b = vertexBase + detailMesh.getTriangleVertexB(triangleIndex);
                var c = vertexBase + detailMesh.getTriangleVertexC(triangleIndex);

                var ax = detailMesh.getVertexX(a);
                var ay = detailMesh.getVertexY(a) + SURFACE_OFFSET;
                var az = detailMesh.getVertexZ(a);

                var bx = detailMesh.getVertexX(b);
                var by = detailMesh.getVertexY(b) + SURFACE_OFFSET;
                var bz = detailMesh.getVertexZ(b);

                var cx = detailMesh.getVertexX(c);
                var cy = detailMesh.getVertexY(c) + SURFACE_OFFSET;
                var cz = detailMesh.getVertexZ(c);

                var normal = calculateNormal(ax, ay, az, bx, by, bz, cx, cy, cz);

                addSurfaceVertex(consumer, pose, ax, ay, az, normal, color);
                addSurfaceVertex(consumer, pose, bx, by, bz, normal, color);
                addSurfaceVertex(consumer, pose, cx, cy, cz, normal, color);
                addSurfaceVertex(consumer, pose, cx, cy, cz, normal, color);
            }
        }
    }

    private void renderBoundaries(PolyMesh polyMesh, PoseStack poseStack, VertexConsumer consumer) {
        var pose = poseStack.last();

        for (var i = 0; i < polyMesh.getPolygonCount(); ++i) {
            var polygon = polyMesh.getPolygon(i);

            var color = getBoundaryColor(polygon.getArea());

            var indices = polygon.getVertexIndices();

            for (var j = 0; j < indices.size(); ++j) {
                var vertexA = polyMesh.getVertex(indices.get(j));

                var vertexB = polyMesh.getVertex(indices.get((j + 1) % indices.size()));

                var a = toWorldPosition(polyMesh, vertexA, EDGE_OFFSET);
                var b = toWorldPosition(polyMesh, vertexB, EDGE_OFFSET);

                renderLine(consumer, pose, a, b, color);
            }
        }
    }

    private Vec3 toWorldPosition(PolyMesh mesh, PolyMeshVertex vertex, double offset) {
        return new Vec3(
            mesh.getOriginX() + vertex.x() * NavigationVoxel.SIZE,
            mesh.getMinY() + vertex.y() * NavigationVoxel.SIZE + offset,
            mesh.getOriginZ() + vertex.z() * NavigationVoxel.SIZE
        );
    }

    private void addSurfaceVertex(VertexConsumer consumer, PoseStack.Pose pose, double x, double y, double z, Vec3 normal, Color color) {
        consumer.addVertex(pose, (float) x, (float) y, (float) z)
            .setColor(color.r(), color.g(), color.b(), color.a())
            .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
    }

    private Vec3 calculateNormal(double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz) {
        var ab = new Vec3(bx - ax, by - ay, bz - az);

        var ac = new Vec3(cx - ax, cy - ay, cz - az);

        var normal = ab.cross(ac);

        if (normal.lengthSqr() < 1.0e-12)
            return new Vec3(0, 1, 0);

        return normal.normalize();
    }

    private void renderLine(VertexConsumer consumer, PoseStack.Pose pose, Vec3 start, Vec3 end, Color color) {
        var direction = end.subtract(start).normalize();

        consumer.addVertex(pose, (float) start.x, (float) start.y, (float) start.z)
            .setColor(color.r(), color.g(), color.b(), color.a())
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);

        consumer.addVertex(pose, (float) end.x, (float) end.y, (float) end.z)
            .setColor(color.r(), color.g(), color.b(), color.a())
            .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);
    }

    private Color getAreaColor(NavigationArea area) {
        if (area == NavigationAreas.WATER.get())
            return new Color(55, 135, 255, 105);

        if (area == NavigationAreas.GROUND.get())
            return new Color(70, 220, 115, 105);

        return new Color(190, 115, 255, 105);
    }

    private Color getBoundaryColor(NavigationArea area) {
        if (area == NavigationAreas.WATER.get())
            return new Color(80, 160, 255, 230);

        if (area == NavigationAreas.GROUND.get())
            return new Color(90, 255, 135, 230);

        return new Color(210, 145, 255, 230);
    }

    private record Color(int r, int g, int b, int a) {}
}
