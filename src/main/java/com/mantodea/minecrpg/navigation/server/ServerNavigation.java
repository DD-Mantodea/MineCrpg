package com.mantodea.minecrpg.navigation.server;

import java.util.Optional;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavPoint;
import com.mantodea.minecrpg.navigation.query.NavQuery;
import com.mantodea.minecrpg.navigation.query.NavQueryOptions;
import com.mantodea.minecrpg.navigation.query.Path3D;
import com.mantodea.minecrpg.specialpath.SpecialNavigationRegistry;
import com.mantodea.minecrpg.specialpath.SpecialPathBuildContext;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class ServerNavigation {
    private static final int HORIZONTAL_RADIUS = 24;

    private static final int VERTICAL_UP = 8;

    private static final int VERTICAL_DOWN = 8;

    private ServerNavigation() {}

    public static Optional<Path3D> findPath(
        Level level,
        Entity startEntity,
        Entity targetEntity,
        AgentProfile profile
    ) {
        if (level == null || startEntity == null || targetEntity == null || profile == null)
            return Optional.empty();

        var startedAt = System.nanoTime();

        var startPos = startEntity.blockPosition();
        var targetPos = targetEntity.blockPosition();

        var minX = Math.min(startPos.getX(), targetPos.getX()) - HORIZONTAL_RADIUS;
        var maxX = Math.max(startPos.getX(), targetPos.getX()) + HORIZONTAL_RADIUS;
        var minZ = Math.min(startPos.getZ(), targetPos.getZ()) - HORIZONTAL_RADIUS;
        var maxZ = Math.max(startPos.getZ(), targetPos.getZ()) + HORIZONTAL_RADIUS;
        var minY = Math.max(level.getMinBuildHeight(), Math.min(startPos.getY(), targetPos.getY()) - VERTICAL_DOWN);
        var maxY = Math.min(level.getMaxBuildHeight() - 1, Math.max(startPos.getY(), targetPos.getY()) + VERTICAL_UP);

        var data = ServerNavDataReader.read(level, new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));

        var readAt = System.nanoTime();

        var objects = SpecialNavigationRegistry.buildObjects(
            new SpecialPathBuildContext(data.snapshot(), profile),
            data.specialPathBlocks()
        );

        var objectsAt = System.nanoTime();

        var start = new NavPoint(startEntity.getX() * 16.0, startEntity.getY() * 16.0, startEntity.getZ() * 16.0);
        var goal = new NavPoint(targetEntity.getX() * 16.0, targetEntity.getY() * 16.0, targetEntity.getZ() * 16.0);

        var path = NavQuery.findWalkPath(
            data.snapshot(),
            profile,
            objects,
            start,
            goal,
            NavQueryOptions.DEFAULT
        );

        var queryAt = System.nanoTime();

        MineCrpg.LOGGER.info(
            "[NavPerf] server read={}ms objects={}ms query={}ms total={}ms points={}",
            (readAt - startedAt) / 1_000_000.0,
            (objectsAt - readAt) / 1_000_000.0,
            (queryAt - objectsAt) / 1_000_000.0,
            (queryAt - startedAt) / 1_000_000.0,
            path.map(value -> value.points().size()).orElse(0)
        );

        return path;
    }
}

