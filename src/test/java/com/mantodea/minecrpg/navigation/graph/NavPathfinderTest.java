package com.mantodea.minecrpg.navigation.graph;

import static com.mantodea.minecrpg.navigation.graph.NavPathTestSupport.EPSILON;
import static com.mantodea.minecrpg.navigation.graph.NavPathTestSupport.assertPathValid;
import static com.mantodea.minecrpg.navigation.graph.NavPathTestSupport.bruteForceLength;
import static com.mantodea.minecrpg.navigation.graph.NavPathTestSupport.buildWorld;
import static com.mantodea.minecrpg.navigation.graph.NavPathTestSupport.distance;
import static com.mantodea.minecrpg.navigation.graph.NavPathTestSupport.patch;
import static com.mantodea.minecrpg.navigation.graph.NavPathTestSupport.patchAt;
import static com.mantodea.minecrpg.navigation.graph.NavPathTestSupport.reachable;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.navigation.surface.SurfacePatch;

class NavPathfinderTest {
    private static final CornerValidator PASS_ALL = (x, z, fromVoxelY, toVoxelY) -> true;

    private static final CornerValidator PASS_NONE = (x, z, fromVoxelY, toVoxelY) -> false;

    @Test
    void ringUsesShortestPathAroundHole() {
        var patches = new ArrayList<SurfacePatch>();

        patches.add(patch(0, 0, 48, 16));
        patches.add(patch(0, 32, 48, 48));
        patches.add(patch(0, 16, 16, 32));
        patches.add(patch(32, 16, 48, 32));

        var world = buildWorld(singleLayer(0, patches), PASS_ALL);

        var start = patchAt(world.surfaces(), 8, 24, 0);
        var goal = patchAt(world.surfaces(), 40, 24, 0);

        assertNotNull(start);
        assertNotNull(goal);

        var path = NavPathfinder.findPath(world.graph(), start, 8, 24, goal, 40, 24, 16, 16).orElseThrow();

        assertEquals(16 + 2 * Math.sqrt(128), path.length(), EPSILON);

        assertPathValid(world.surfaces(), path, 8, 24, 40, 24, 16, 16);
    }

    @Test
    void diagonalRequiresCornerPortal() {
        var byY = singleLayer(0, new ArrayList<>(java.util.List.of(
            patch(0, 0, 8, 8),
            patch(8, 8, 16, 16)
        )));

        var openWorld = buildWorld(byY, PASS_ALL);

        var start = patchAt(openWorld.surfaces(), 4, 4, 0);
        var goal = patchAt(openWorld.surfaces(), 12, 12, 0);

        var path = NavPathfinder.findPath(openWorld.graph(), start, 4, 4, goal, 12, 12, 16, 16).orElseThrow();

        assertEquals(Math.sqrt(128), path.length(), EPSILON);

        var closedWorld = buildWorld(singleLayer(0, new ArrayList<>(java.util.List.of(
            patch(0, 0, 8, 8),
            patch(8, 8, 16, 16)
        ))), PASS_NONE);

        var closedStart = patchAt(closedWorld.surfaces(), 4, 4, 0);
        var closedGoal = patchAt(closedWorld.surfaces(), 12, 12, 0);

        assertTrue(NavPathfinder.findPath(closedWorld.graph(), closedStart, 4, 4, closedGoal, 12, 12, 16, 16).isEmpty());
    }

    @Test
    void stepLimitsAreDirectional() {
        var byY = new HashMap<Integer, ArrayList<SurfacePatch>>();

        byY.put(0, new ArrayList<>(java.util.List.of(patch(0, 0, 16, 16))));

        byY.put(16, new ArrayList<>(java.util.List.of(patch(16, 0, 32, 16))));

        var world = buildWorld(byY, PASS_ALL);

        var lower = patchAt(world.surfaces(), 4, 8, 0);
        var upper = patchAt(world.surfaces(), 28, 8, 16);

        assertTrue(NavPathfinder.findPath(world.graph(), lower, 4, 8, upper, 28, 8, 9, 16).isEmpty());

        assertTrue(NavPathfinder.findPath(world.graph(), lower, 4, 8, upper, 28, 8, 16, 16).isPresent());

        assertTrue(NavPathfinder.findPath(world.graph(), upper, 28, 8, lower, 4, 8, 16, 9).isEmpty());

        assertTrue(NavPathfinder.findPath(world.graph(), upper, 28, 8, lower, 4, 8, 16, 16).isPresent());
    }

    @Test
    void stepOutputsTwoHeightsAtSameXZ() {
        var byY = new HashMap<Integer, ArrayList<SurfacePatch>>();

        byY.put(0, new ArrayList<>(java.util.List.of(patch(0, 0, 16, 16))));

        byY.put(8, new ArrayList<>(java.util.List.of(patch(16, 0, 32, 16))));

        var world = buildWorld(byY, PASS_ALL);

        var start = patchAt(world.surfaces(), 4, 8, 0);
        var goal = patchAt(world.surfaces(), 28, 8, 8);

        var path = NavPathfinder.findPath(world.graph(), start, 4, 8, goal, 28, 8, 16, 16).orElseThrow();

        assertEquals(24.0, path.length(), EPSILON);

        assertEquals(4, path.points().size());

        assertPoint(path.points().get(0), 4, 8, 0);
        assertPoint(path.points().get(1), 16, 8, 0);
        assertPoint(path.points().get(2), 16, 8, 8);
        assertPoint(path.points().get(3), 28, 8, 8);

        assertPathValid(world.surfaces(), path, 4, 8, 28, 8, 16, 16);
    }

    @Test
    void samePatchReturnsTwoPoints() {
        var world = buildWorld(singleLayer(0, new ArrayList<>(java.util.List.of(patch(0, 0, 16, 16)))), PASS_ALL);

        var start = patchAt(world.surfaces(), 4, 4, 0);
        var goal = patchAt(world.surfaces(), 12, 12, 0);

        var path = NavPathfinder.findPath(world.graph(), start, 4, 4, goal, 12, 12, 16, 16).orElseThrow();

        assertEquals(2, path.points().size());

        assertEquals(distance(4, 4, 12, 12), path.length(), EPSILON);

        assertPoint(path.points().get(0), 4, 4, 0);
        assertPoint(path.points().get(1), 12, 12, 0);
    }

    @Test
    void singleLayerRandomMatchesBruteForce() {
        var random = new Random(20261214L);

        var checked = 0;

        for (var worldIndex = 0; worldIndex < 120; worldIndex++) {
            var cells = new ArrayList<int[]>();

            var patches = new ArrayList<SurfacePatch>();

            for (var row = 0; row < 4; row++) {
                for (var column = 0; column < 4; column++) {
                    if (random.nextDouble() > 0.72)
                        continue;

                    cells.add(new int[] { column, row });

                    patches.add(patch(column * 16, row * 16, (column + 1) * 16, (row + 1) * 16));
                }
            }

            if (cells.size() < 2)
                continue;

            var startCell = cells.get(random.nextInt(cells.size()));

            var goalCell = cells.get(random.nextInt(cells.size()));

            if (startCell[0] == goalCell[0] && startCell[1] == goalCell[1])
                continue;

            var world = buildWorld(singleLayer(0, patches), PASS_ALL);

            var startX = startCell[0] * 16 + 8;

            var startZ = startCell[1] * 16 + 8;

            var goalX = goalCell[0] * 16 + 8;

            var goalZ = goalCell[1] * 16 + 8;

            var start = patchAt(world.surfaces(), startX, startZ, 0);

            var goal = patchAt(world.surfaces(), goalX, goalZ, 0);

            var expected = bruteForceLength(world.surfaces(), 0, new NavPathTestSupport.Point(startX, startZ), new NavPathTestSupport.Point(goalX, goalZ));

            var path = NavPathfinder.findPath(world.graph(), start, startX, startZ, goal, goalX, goalZ, 16, 16);

            if (Double.isFinite(expected)) {
                assertTrue(path.isPresent(), "path missing for world " + worldIndex);

                assertEquals(expected, path.get().length(), EPSILON);

                assertPathValid(world.surfaces(), path.get(), startX, startZ, goalX, goalZ, 16, 16);
            } else {
                assertTrue(path.isEmpty(), "unexpected path for world " + worldIndex);
            }

            checked++;
        }

        assertTrue(checked >= 80);
    }

    @Test
    void multiLayerRandomMatchesBfsAndKeepsSegmentsValid() {
        var random = new Random(20261215L);

        var checked = 0;

        for (var worldIndex = 0; worldIndex < 80; worldIndex++) {
            var cells = new ArrayList<int[]>();

            var byY = new HashMap<Integer, ArrayList<SurfacePatch>>();

            for (var row = 0; row < 3; row++) {
                for (var column = 0; column < 3; column++) {
                    if (random.nextDouble() > 0.8)
                        continue;

                    var voxelY = random.nextInt(3) * 8;

                    cells.add(new int[] { column, row, voxelY });

                    byY.computeIfAbsent(voxelY, ignored -> new ArrayList<>())
                        .add(patch(column * 16, row * 16, (column + 1) * 16, (row + 1) * 16));
                }
            }

            if (cells.size() < 2)
                continue;

            var startCell = cells.get(random.nextInt(cells.size()));

            var goalCell = cells.get(random.nextInt(cells.size()));

            if (startCell[0] == goalCell[0] && startCell[1] == goalCell[1])
                continue;

            var world = buildWorld(byY, PASS_ALL);

            var startX = startCell[0] * 16 + 8;

            var startZ = startCell[1] * 16 + 8;

            var goalX = goalCell[0] * 16 + 8;

            var goalZ = goalCell[1] * 16 + 8;

            var start = patchAt(world.surfaces(), startX, startZ, startCell[2]);

            var goal = patchAt(world.surfaces(), goalX, goalZ, goalCell[2]);

            var expectedReachable = reachable(world.graph(), start, goal, 16, 16);

            var path = NavPathfinder.findPath(world.graph(), start, startX, startZ, goal, goalX, goalZ, 16, 16);

            assertEquals(expectedReachable, path.isPresent(), "reachability mismatch for world " + worldIndex);

            if (path.isPresent())
                assertPathValid(world.surfaces(), path.get(), startX, startZ, goalX, goalZ, 16, 16);

            checked++;
        }

        assertTrue(checked >= 50);
    }

    @Test
    void cornerPortalIsRecordedInGraph() {
        var world = buildWorld(singleLayer(0, new ArrayList<>(java.util.List.of(
            patch(0, 0, 8, 8),
            patch(8, 8, 16, 16)
        ))), PASS_ALL);

        NavPortal cornerPortal = null;

        var cornerCount = 0;

        for (var portal : world.graph().getPortals()) {
            if (!portal.isPoint())
                continue;

            cornerPortal = portal;

            cornerCount++;
        }

        assertEquals(1, cornerCount);

        assertNotNull(cornerPortal);

        assertEquals(8.0, cornerPortal.midX());

        assertEquals(8.0, cornerPortal.midZ());
    }

    @Test
    void graphStoresVoxelYPerPatch() {
        var byY = new HashMap<Integer, ArrayList<SurfacePatch>>();

        byY.put(8, new ArrayList<>(java.util.List.of(patch(0, 0, 16, 16))));

        var world = buildWorld(byY, PASS_ALL);

        var patchRef = patchAt(world.surfaces(), 8, 8, 8);

        assertEquals(8, world.graph().getVoxelY(patchRef));

        assertThrows(IllegalArgumentException.class, () -> world.graph().getVoxelY(new PatchRef(99, 0)));
    }

    private static HashMap<Integer, ArrayList<SurfacePatch>> singleLayer(int voxelY, ArrayList<SurfacePatch> patches) {
        var result = new HashMap<Integer, ArrayList<SurfacePatch>>();

        result.put(voxelY, patches);

        return result;
    }

    private static void assertPoint(PathPoint point, double x, double z, int voxelY) {
        assertEquals(x, point.x(), EPSILON);

        assertEquals(z, point.z(), EPSILON);

        assertEquals(voxelY, point.voxelY());
    }
}
