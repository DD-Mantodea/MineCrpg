package com.mantodea.minecrpg.navigation.server;

import java.util.Optional;

import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.geometry.NavPoint;
import com.mantodea.minecrpg.navigation.query.NavQuery;
import com.mantodea.minecrpg.navigation.query.NavQueryOptions;
import com.mantodea.minecrpg.navigation.query.Path3D;
import com.mantodea.minecrpg.specialpath.SpecialPathBlocks;
import com.mantodea.minecrpg.specialpath.SpecialPathBuildContext;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import com.mantodea.minecrpg.MineCrpg;

/**
 * Server-authoritative walk path calculation for combat approach.
 */
public final class ServerCombatNavigation {
    private static final int HORIZONTAL_RADIUS = 24;

    private static final int VERTICAL_UP = 8;

    private static final int VERTICAL_DOWN = 8;

    private ServerCombatNavigation() {}

    public record Result(Path3D path, int movementCost) {}

    public static Optional<Result> findPath(Level level, ServerPlayer player, Entity target) {
        if (level == null || player == null || target == null || !target.isAlive())
            return Optional.empty();

        var playerPos = player.blockPosition();
        var targetPos = target.blockPosition();

        var minX = Math.min(playerPos.getX(), targetPos.getX()) - HORIZONTAL_RADIUS;
        var maxX = Math.max(playerPos.getX(), targetPos.getX()) + HORIZONTAL_RADIUS;
        var minZ = Math.min(playerPos.getZ(), targetPos.getZ()) - HORIZONTAL_RADIUS;
        var maxZ = Math.max(playerPos.getZ(), targetPos.getZ()) + HORIZONTAL_RADIUS;
        var minY = Math.max(level.getMinBuildHeight(), Math.min(playerPos.getY(), targetPos.getY()) - VERTICAL_DOWN);
        var maxY = Math.min(level.getMaxBuildHeight() - 1, Math.max(playerPos.getY(), targetPos.getY()) + VERTICAL_UP);

        var data = ServerNavDataReader.read(level, new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
        var profile = AgentProfile.playerDefault();
        var objects = SpecialPathBlocks.buildObjects(
            new SpecialPathBuildContext(data.snapshot(), profile),
            data.specialPathBlocks()
        );
        var start = new NavPoint(player.getX() * 16.0, player.getY() * 16.0, player.getZ() * 16.0);
        var goal = new NavPoint(target.getX() * 16.0, target.getY() * 16.0, target.getZ() * 16.0);

        var started = System.nanoTime();
        var path = NavQuery.findWalkPath(
            data.snapshot(),
            profile,
            objects,
            start,
            goal,
            NavQueryOptions.DEFAULT
        );

        if (path.isEmpty())
            return Optional.empty();

        var result = path.get();
        var cost = Math.max(0, (int) Math.ceil(result.actionPoints()));

        MineCrpg.LOGGER.info(
            "[MineCrpg-CombatNav] path player={} target={} points={} length={} cost={} ms={}",
            player.getUUID(),
            target.getUUID(),
            result.points().size(),
            result.length(),
            cost,
            (System.nanoTime() - started) / 1_000_000.0
        );

        return Optional.of(new Result(result, cost));
    }
}
