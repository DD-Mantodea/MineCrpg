package com.mantodea.minecrpg.navigation.query;

import com.mantodea.minecrpg.navigation.geometry.NavPoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.object.ChestObject;
import com.mantodea.minecrpg.navigation.object.DoorObject;
import com.mantodea.minecrpg.navigation.object.InteractiveNavObject;
import com.mantodea.minecrpg.navigation.object.LadderObject;
import com.mantodea.minecrpg.navigation.world.CollisionSnapshot;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

class NavQueryTest {
    private static final AgentProfile PLAYER = profile(0.3, 1.8, 0.6, 0.0, 1.0, false);

    @Test
    void flatGroundProducesWalkPath() {
        var builder = CollisionSnapshot.builder(0, -1, 0, 4, -1, 4);

        for (var x = 0; x <= 4; x++)
            for (var z = 0; z <= 4; z++)
                fullBlock(builder, x, -1, z);

        var result = NavQuery.findWalkPath(
            builder.build(), PLAYER, new ArrayList<>(),
            new NavPoint(8, 0, 8), new NavPoint(72, 0, 64), NavQueryOptions.DEFAULT
        );

        assertTrue(result.isPresent());
        assertFalse(result.get().flying());
        assertTrue(result.get().length() > 5.0);
        assertTrue(result.get().points().size() >= 2);
    }

    @Test
    void widthBlocksNarrowCorridor() {
        var snapshot = corridorSnapshot();

        var small = NavQuery.findWalkPath(
            snapshot, profile(0.3, 1.8, 0.6, 0.0, 1.0, false), new ArrayList<>(),
            new NavPoint(8, 0, 24), new NavPoint(72, 0, 24), NavQueryOptions.DEFAULT
        );

        assertTrue(small.isPresent());

        var large = NavQuery.findWalkPath(
            snapshot, profile(0.5, 1.8, 0.6, 0.0, 1.0, false), new ArrayList<>(),
            new NavPoint(8, 0, 24), new NavPoint(72, 0, 24), NavQueryOptions.DEFAULT
        );

        assertTrue(large.isEmpty());
    }

    @Test
    void heightBlocksLowCeiling() {
        var builder = CollisionSnapshot.builder(0, -1, 0, 2, 1, 2);

        for (var x = 0; x <= 2; x++)
            for (var z = 0; z <= 2; z++) {
                fullBlock(builder, x, -1, z);
                fullBlock(builder, x, 1, z);
            }

        var snapshot = builder.build();

        var shortAgent = NavQuery.findWalkPath(
            snapshot, profile(0.3, 0.8, 0.6, 0.0, 1.0, false), new ArrayList<>(),
            new NavPoint(8, 0, 8), new NavPoint(40, 0, 40), NavQueryOptions.DEFAULT
        );

        assertTrue(shortAgent.isPresent());

        var tallAgent = NavQuery.findWalkPath(
            snapshot, PLAYER, new ArrayList<>(),
            new NavPoint(8, 0, 8), new NavPoint(40, 0, 40), NavQueryOptions.DEFAULT
        );

        assertTrue(tallAgent.isEmpty());
    }

    @Test
    void stepAndJumpHeightDoNotAddUp() {
        var builder = CollisionSnapshot.builder(0, -1, 0, 3, 2, 3);

        for (var x = 0; x <= 3; x++)
            for (var z = 0; z <= 3; z++)
                fullBlock(builder, x, -1, z);

        builder.addBlock(2, 0, 1, new ArrayList<>(java.util.List.of(new VoxelBox(32, 0, 16, 48, 24, 32, true))));

        var snapshot = builder.build();

        var result = NavQuery.findWalkPath(
            snapshot, profile(0.3, 1.8, 1.0, 1.1025, 1.0, false), new ArrayList<>(),
            new NavPoint(8, 0, 24), new NavPoint(40, 24, 24), NavQueryOptions.DEFAULT
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void verticalCostPrefersFlatDetour() {
        var builder = CollisionSnapshot.builder(0, -1, 0, 10, 1, 10);

        for (var x = 0; x <= 10; x++)
            for (var z = 0; z <= 10; z++)
                fullBlock(builder, x, -1, z);

        for (var x = 4; x <= 6; x++)
            for (var z = 4; z <= 6; z++)
                fullBlock(builder, x, 0, z);

        var snapshot = builder.build();

        var agent = profile(0.3, 1.8, 1.0, 1.1025, 1.0, false);

        var start = new NavPoint(24, 0, 88);

        var goal = new NavPoint(152, 0, 88);

        var free = NavQuery.findWalkPath(snapshot, agent, new ArrayList<>(), start, goal, new NavQueryOptions(Double.POSITIVE_INFINITY, 1.0, 0.0, 0.0));

        assertTrue(free.isPresent());
        assertTrue(free.get().points().stream().anyMatch(point -> point.y() > 8.0));

        var penalized = NavQuery.findWalkPath(snapshot, agent, new ArrayList<>(), start, goal, new NavQueryOptions(Double.POSITIVE_INFINITY, 1.0, 10.0, 10.0));

        assertTrue(penalized.isPresent());
        assertFalse(penalized.get().points().stream().anyMatch(point -> point.y() > 0.1));
    }

    @Test
    void ladderConnectsSeparatedPlatforms() {
        var builder = CollisionSnapshot.builder(0, -1, 0, 6, 1, 2);

        for (var x = 0; x <= 2; x++)
            for (var z = 0; z <= 2; z++)
                fullBlock(builder, x, -1, z);

        for (var x = 4; x <= 6; x++)
            for (var z = 0; z <= 2; z++)
                fullBlock(builder, x, 0, z);

        var snapshot = builder.build();

        var objects = new ArrayList<InteractiveNavObject>();

        objects.add(new LadderObject(1, new NavPoint(40, 0, 24), new NavPoint(72, 16, 24), 0.0));

        var start = new NavPoint(16, 0, 24);

        var goal = new NavPoint(96, 16, 24);

        assertTrue(NavQuery.findWalkPath(snapshot, PLAYER, new ArrayList<>(), start, goal, NavQueryOptions.DEFAULT).isEmpty());

        var result = NavQuery.findWalkPath(snapshot, PLAYER, objects, start, goal, NavQueryOptions.DEFAULT);

        assertTrue(result.isPresent());
        assertTrue(result.get().events().stream().anyMatch(event -> event.type() == PathEventType.CLIMB));

        var points = result.get().points();

        assertTrue(points.stream().anyMatch(point -> Math.abs(point.x() - 40) <= 1.0 && Math.abs(point.y()) <= 1.0));

        assertTrue(points.stream().anyMatch(point -> Math.abs(point.x() - 72) <= 1.0 && Math.abs(point.y() - 16) <= 1.0));
    }

    @Test
    void doorBlocksAndOpenStateAllows() {
        var snapshot = corridorSnapshot();

        var closedBoxes = new ArrayList<VoxelBox>();

        closedBoxes.add(new VoxelBox(32, 0, 16, 48, 29, 32, false));

        var door = new DoorObject(1, closedBoxes, new ArrayList<>(), false);

        var objects = new ArrayList<InteractiveNavObject>();

        objects.add(door);

        var start = new NavPoint(8, 0, 24);

        var goal = new NavPoint(72, 0, 24);

        assertTrue(NavQuery.findWalkPath(snapshot, PLAYER, objects, start, goal, NavQueryOptions.DEFAULT).isEmpty());

        door.setOpen(true);

        var result = NavQuery.findWalkPath(snapshot, PLAYER, objects, start, goal, NavQueryOptions.DEFAULT);

        assertTrue(result.isPresent());
    }

    @Test
    void chestStandableTopBecomesWalkable() {
        var builder = CollisionSnapshot.builder(0, -1, 0, 2, 1, 2);

        for (var x = 0; x <= 2; x++)
            for (var z = 0; z <= 2; z++)
                fullBlock(builder, x, -1, z);

        var snapshot = builder.build();

        var objects = new ArrayList<InteractiveNavObject>();

        objects.add(new ChestObject(1, new VoxelBox(16, 0, 16, 32, 8, 32, true), new NavPoint(24, 0, 24)));

        var result = NavQuery.findWalkPath(
            snapshot, PLAYER, objects,
            new NavPoint(8, 0, 24), new NavPoint(24, 8, 24), NavQueryOptions.DEFAULT
        );

        assertTrue(result.isPresent());
        assertTrue(result.get().points().stream().anyMatch(point -> Math.abs(point.y() - 8) <= 1.0));
    }

    @Test
    void localQueryExpandsWhenDetourLeavesMargin() {
        var builder = CollisionSnapshot.builder(0, -1, 0, 63, 2, 63);

        for (var x = 0; x <= 63; x++)
            for (var z = 0; z <= 63; z++)
                fullBlock(builder, x, -1, z);

        for (var x = 31; x <= 33; x++)
            for (var y = 0; y <= 2; y++)
                for (var z = 10; z <= 54; z++)
                    fullBlock(builder, x, y, z);

        var result = NavQuery.findWalkPath(
            builder.build(), PLAYER, new ArrayList<>(),
            new NavPoint(256, 0, 512), new NavPoint(768, 0, 512), NavQueryOptions.DEFAULT
        );

        assertTrue(result.isPresent());
    }

    @Test
    void flightRoutesAroundObstacleAndChecksActionPoints() {
        var builder = CollisionSnapshot.builder(0, 0, 0, 4, 2, 4);

        for (var x = 0; x <= 4; x++)
            for (var z = 0; z <= 4; z++)
                fullBlock(builder, x, 0, z);

        for (var z = 1; z <= 3; z++) {
            fullBlock(builder, 2, 1, z);
            fullBlock(builder, 2, 2, z);
        }

        var snapshot = builder.build();

        var flying = profile(0.3, 1.8, 0.6, 0.0, 1.0, true);

        var start = new NavPoint(8, 24, 8);

        var goal = new NavPoint(72, 24, 72);

        var result = NavQuery.findFlightPath(snapshot, flying, new ArrayList<>(), start, goal, NavQueryOptions.DEFAULT);

        assertTrue(result.isPresent());
        assertTrue(result.get().flying());
        assertTrue(result.get().points().size() > 2);
        assertEquals(start, result.get().points().get(0));
        assertEquals(goal, result.get().points().get(result.get().points().size() - 1));

        var tight = new NavQueryOptions(0.1, 1.0);

        assertTrue(NavQuery.findFlightPath(snapshot, flying, new ArrayList<>(), start, goal, tight).isEmpty());
    }

    private static CollisionSnapshot corridorSnapshot() {
        var builder = CollisionSnapshot.builder(0, -1, 0, 4, 1, 3);

        for (var x = 0; x <= 4; x++)
            for (var z = 0; z <= 3; z++)
                fullBlock(builder, x, -1, z);

        for (var x = 0; x <= 4; x++) {
            for (var y = 0; y <= 1; y++) {
                fullBlock(builder, x, y, 0);
                fullBlock(builder, x, y, 2);
                fullBlock(builder, x, y, 3);
            }
        }

        return builder.build();
    }

    private static AgentProfile profile(double halfWidth, double height, double step, double jump, double maxFall, boolean canFly) {
        return new AgentProfile(halfWidth, height, step, jump, maxFall, 4.317, canFly, false, true);
    }

    private static void fullBlock(CollisionSnapshot.Builder builder, int blockX, int blockY, int blockZ) {
        var originX = blockX * 16;

        var originY = blockY * 16;

        var originZ = blockZ * 16;

        builder.addBlock(blockX, blockY, blockZ, new ArrayList<>(java.util.List.of(new VoxelBox(
            originX, originY, originZ,
            originX + 16, originY + 16, originZ + 16, true
        ))));
    }
}
