package com.mantodea.minecrpg.navigation.query;

import com.mantodea.minecrpg.navigation.geometry.NavPoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.derive.NavMeshBuilder;
import com.mantodea.minecrpg.navigation.graph.NavPath;
import com.mantodea.minecrpg.navigation.graph.PathPoint;
import com.mantodea.minecrpg.navigation.world.CollisionSnapshot;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

class PathSmootherTest {
    @Test
    void usesFullStraightRunsForLargeTurn() {
        var builder = CollisionSnapshot.builder(0, -1, 0, 5, -1, 5);

        for (var x = 0; x <= 5; x++)
            for (var z = 0; z <= 5; z++)
                builder.addBlock(x, -1, z, new ArrayList<>(java.util.List.of(new VoxelBox(
                    x * 16, -16, z * 16,
                    x * 16 + 16, 0, z * 16 + 16
                ))));

        var snapshot = builder.build();

        var profile = new AgentProfile(0.3, 1.8, 0.6, 0.0, 1.0, 4.317, false, false, true);

        var points = new ArrayList<PathPoint>();

        points.add(new PathPoint(8, 8, 0));
        points.add(new PathPoint(24, 8, 0));
        points.add(new PathPoint(40, 8, 0));
        points.add(new PathPoint(56, 8, 0));
        points.add(new PathPoint(56, 24, 0));
        points.add(new PathPoint(56, 40, 0));
        points.add(new PathPoint(56, 56, 0));
        points.add(new PathPoint(56, 72, 0));

        var smoothed = PathSmoother.smooth(snapshot, profile, new NavPath(points, 0.0));

        assertTrue(smoothed.points().stream().anyMatch(point -> point.z() > 9.5 && point.x() < 47.0));
    }

    @Test
    void obstacleDetourDoesNotKeepSharpCorners() {
        var builder = CollisionSnapshot.builder(0, -1, 0, 5, 1, 5);

        for (var x = 0; x <= 5; x++)
            for (var z = 0; z <= 5; z++)
                builder.addBlock(x, -1, z, new ArrayList<>(java.util.List.of(new VoxelBox(
                    x * 16, -16, z * 16,
                    x * 16 + 16, 0, z * 16 + 16
                ))));

        builder.addBlock(2, 0, 2, new ArrayList<>(java.util.List.of(new VoxelBox(32, 0, 32, 48, 16, 48))));

        var snapshot = builder.build();

        var profile = new AgentProfile(0.3, 1.8, 0.6, 0.0, 1.0, 4.317, false, false, true);

        var result = NavQuery.findWalkPath(snapshot, profile, new ArrayList<>(), new NavPoint(8, 0, 40), new NavPoint(72, 0, 40), NavQueryOptions.DEFAULT);

        assertTrue(result.isPresent());

        var points = result.get().points();

        var maxTurn = 0.0;

        for (var i = 2; i < points.size(); i++) {
            var a = points.get(i - 2);

            var b = points.get(i - 1);

            var c = points.get(i);

            var firstX = b.x() - a.x();

            var firstZ = b.z() - a.z();

            var secondX = c.x() - b.x();

            var secondZ = c.z() - b.z();

            var firstLength = Math.hypot(firstX, firstZ);

            var secondLength = Math.hypot(secondX, secondZ);

            if (firstLength < 1.0E-6 || secondLength < 1.0E-6)
                continue;

            var dot = (firstX * secondX + firstZ * secondZ) / (firstLength * secondLength);

            maxTurn = Math.max(maxTurn, Math.acos(Math.max(-1.0, Math.min(1.0, dot))));
        }

        assertTrue(maxTurn < Math.toRadians(45.0));
    }

    @Test
    void roundsCornerIntoValidContinuousCurve() {
        var builder = CollisionSnapshot.builder(0, -1, 0, 4, -1, 4);

        for (var x = 0; x <= 4; x++)
            for (var z = 0; z <= 4; z++)
                builder.addBlock(x, -1, z, new ArrayList<>(java.util.List.of(new VoxelBox(
                    x * 16, -16, z * 16,
                    x * 16 + 16, 0, z * 16 + 16
                ))));

        var snapshot = builder.build();

        var profile = new AgentProfile(0.3, 1.8, 0.6, 0.0, 1.0, 4.317, false, false, true);

        var points = new ArrayList<PathPoint>();

        points.add(new PathPoint(8, 8, 0));
        points.add(new PathPoint(40, 8, 0));
        points.add(new PathPoint(40, 40, 0));
        points.add(new PathPoint(72, 40, 0));

        var raw = new NavPath(points, 96.0);

        var smoothed = PathSmoother.smooth(snapshot, profile, raw);

        assertTrue(smoothed.points().size() > raw.points().size());

        assertEquals(raw.points().get(0), smoothed.points().get(0));

        assertEquals(raw.points().get(raw.points().size() - 1), smoothed.points().get(smoothed.points().size() - 1));

        for (var point : smoothed.points())
            assertTrue(NavMeshBuilder.isWalkableCenter(snapshot, point.voxelY(), point.x(), point.z(), profile.halfWidthVoxels(), profile.heightVoxels()));
    }
}
