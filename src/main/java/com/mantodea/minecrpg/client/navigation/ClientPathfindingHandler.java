
package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;
import java.util.Optional;

import com.mantodea.minecrpg.client.ClientRuntime;
import com.mantodea.minecrpg.navigation.NavigationVoxel;
import com.mantodea.minecrpg.navigation.graph.NavCorridor;
import com.mantodea.minecrpg.navigation.graph.NavPathfinder;
import com.mantodea.minecrpg.navigation.graph.PatchRef;
import com.mantodea.minecrpg.navigation.graph.PortalCrossing;
import com.mantodea.minecrpg.navigation.surface.Surface;
import com.mantodea.minecrpg.navigation.surface.SurfaceManager;
import com.mantodea.minecrpg.navigation.surface.SurfacePatch;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class ClientPathfindingHandler {
    private static final int MAX_STEP_UP = NavigationVoxel.SIZE;
    private static final int MAX_STEP_DOWN = NavigationVoxel.SIZE;

    private static final double MAX_HORIZONTAL_DISTANCE = 0.75;
    private static final double MAX_VERTICAL_DISTANCE = 2.0;
    private static final double PATH_OFFSET = 0.025;

    private final ClientRuntime runtime;

    private ArrayList<Vec3> pathPoints = new ArrayList<>();

    private NavCorridor corridor;

    public ClientPathfindingHandler(ClientRuntime runtime) {
        this.runtime = runtime;
    }

    public void onTargetClicked(ClientLevel level, BlockHitResult target) {
        clear();

        if (target == null)
            return;

        var minecraft = Minecraft.getInstance();

        var player = minecraft.player;

        if (player == null || minecraft.level != level)
            return;

        var navMesh = runtime.getNavMesh().orElse(null);

        if (navMesh == null)
            return;

        var surfaces = navMesh.surfaces();

        var start = locatePatch(surfaces, player.getX(), player.getY(), player.getZ());

        var hit = target.getLocation();

        var goal = locatePatch(surfaces, hit.x, hit.y, hit.z);

        if (start.isEmpty() || goal.isEmpty())
            return;

        var startLocation = start.get();
        var goalLocation = goal.get();

        var result = NavPathfinder.findCorridor(
            navMesh.graph(),
            startLocation.patch(),
            startLocation.x() * NavigationVoxel.SIZE,
            startLocation.z() * NavigationVoxel.SIZE,
            goalLocation.patch(),
            goalLocation.x() * NavigationVoxel.SIZE,
            goalLocation.z() * NavigationVoxel.SIZE,
            MAX_STEP_UP,
            MAX_STEP_DOWN
        );

        if (result.isEmpty())
            return;

        corridor = result.get();

        buildPathPoints(
            player,
            startLocation,
            goalLocation,
            corridor
        );
    }

    private Optional<LocatedPatch> locatePatch(SurfaceManager manager, double x, double y, double z) {
        var voxelX = x * NavigationVoxel.SIZE;
        var voxelZ = z * NavigationVoxel.SIZE;

        LocatedPatch best = null;
        var bestScore = Double.POSITIVE_INFINITY;

        var surfaces = manager.getAllSurfaces();

        for (var surface : surfaces) {
            var surfaceY = NavigationVoxel.toWorld(surface.getVoxelY());
            var verticalDistance = Math.abs(surfaceY - y);

            if (verticalDistance > MAX_VERTICAL_DISTANCE)
                continue;

            var patches = surface.getPatches();

            for (var i = 0; i < patches.size(); i++) {
                var bounds = patches.get(i).bounds();

                var nearestX = clamp(voxelX, bounds.minX() + 0.001, bounds.maxX() - 0.001);
                var nearestZ = clamp(voxelZ, bounds.minZ() + 0.001, bounds.maxZ() - 0.001);

                var dx = voxelX - nearestX;
                var dz = voxelZ - nearestZ;

                var horizontalDistance = Math.sqrt(dx * dx + dz * dz) / NavigationVoxel.SIZE;

                if (horizontalDistance > MAX_HORIZONTAL_DISTANCE)
                    continue;

                var score = horizontalDistance + verticalDistance * 2.0;

                if (score >= bestScore)
                    continue;

                bestScore = score;

                best = new LocatedPatch(
                    new PatchRef(surface.getId(), i),
                    nearestX / NavigationVoxel.SIZE,
                    nearestZ / NavigationVoxel.SIZE,
                    surfaceY
                );
            }
        }

        return Optional.ofNullable(best);
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private void buildPathPoints(Player player, LocatedPatch start, LocatedPatch goal, NavCorridor corridor) {
        pathPoints = new ArrayList<>();

        pathPoints.add(new Vec3(player.getX(), start.y() + PATH_OFFSET, player.getZ()));

        for (PortalCrossing crossing : corridor.crossings()) {
            var portal = crossing.portal();

            var x = NavigationVoxel.toWorld(portal.midX());
            var z = NavigationVoxel.toWorld(portal.midZ());

            var fromY = crossing.forward() ? portal.fromVoxelY() : portal.toVoxelY();
            var toY = crossing.forward() ? portal.toVoxelY() : portal.fromVoxelY();

            var entry = new Vec3(x, NavigationVoxel.toWorld(fromY) + PATH_OFFSET, z);
            var exit = new Vec3(x, NavigationVoxel.toWorld(toY) + PATH_OFFSET, z);

            addPathPoint(entry);

            addPathPoint(exit);
        }

        addPathPoint(new Vec3(goal.x(), goal.y() + PATH_OFFSET, goal.z()));
    }

    private void addPathPoint(Vec3 point) {
        if (pathPoints.isEmpty() || pathPoints.get(pathPoints.size() - 1).distanceToSqr(point) > 1.0E-8)
            pathPoints.add(point);
    }

    public ArrayList<Vec3> getPathPoints() {
        return new ArrayList<>(pathPoints);
    }

    public Optional<NavCorridor> getCorridor() {
        return Optional.ofNullable(corridor);
    }

    public void clear() {
        pathPoints.clear();
        corridor = null;
    }

    private record LocatedPatch(PatchRef patch, double x, double z, double y) {}
}
