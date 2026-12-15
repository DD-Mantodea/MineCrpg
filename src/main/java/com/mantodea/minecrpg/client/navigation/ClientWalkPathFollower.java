package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.navigation.query.Path3D;

import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;

public final class ClientWalkPathFollower {
    private static final double ARRIVAL_HORIZONTAL_SQR = 0.04;

    private final ClientPathState pathState;

    private final ClientMovementInputDriver inputDriver;

    private final ClientClimbController climbController;

    private int pointIndex;

    public ClientWalkPathFollower(ClientPathState pathState, ClientMovementInputDriver inputDriver, ClientClimbController climbController) {
        this.pathState = pathState;

        this.inputDriver = inputDriver;

        this.climbController = climbController;
    }

    public void start(Path3D path) {
        pointIndex = 0;

        climbController.load(path);
    }

    public void reset() {
        pointIndex = 0;

        climbController.reset();
    }

    public int climbCount() {
        return climbController.count();
    }

    public boolean follow(LocalPlayer player, Input input, Path3D path) {
        var points = path.points();

        if (points.size() < 2)
            return true;

        var lastIndex = points.size() - 1;

        var nextClimb = climbController.next();

        var limit = nextClimb != null ? nextClimb.entryIndex() : lastIndex;

        while (pointIndex < lastIndex && pointIndex < limit) {
            var point = points.get(pointIndex);

            var next = points.get(pointIndex + 1);

            var dx = point.x() / 16.0 - player.getX();

            var dz = point.z() / 16.0 - player.getZ();

            var nextDx = next.x() / 16.0 - player.getX();

            var nextDz = next.z() / 16.0 - player.getZ();

            var currentHorizontal = dx * dx + dz * dz;

            var nextHorizontal = nextDx * nextDx + nextDz * nextDz;

            var segmentX = next.x() / 16.0 - point.x() / 16.0;

            var segmentZ = next.z() / 16.0 - point.z() / 16.0;

            var segmentLengthSqr = segmentX * segmentX + segmentZ * segmentZ;

            if (currentHorizontal <= ARRIVAL_HORIZONTAL_SQR) {
                pointIndex++;

                continue;
            }

            if (nextHorizontal < currentHorizontal - 1.0E-6) {
                pointIndex++;

                continue;
            }

            if (segmentLengthSqr > 1.0E-6 && currentHorizontal <= 1.0) {
                var relativeX = player.getX() - point.x() / 16.0;

                var relativeZ = player.getZ() - point.z() / 16.0;

                var projection = (relativeX * segmentX + relativeZ * segmentZ) / segmentLengthSqr;

                if (projection > 0.05) {
                    pointIndex++;

                    continue;
                }
            }

            break;
        }

        pathState.trimTo(pointIndex);

        if (pointIndex >= lastIndex) {
            var point = points.get(lastIndex);

            var dx = point.x() / 16.0 - player.getX();

            var dz = point.z() / 16.0 - player.getZ();

            if (dx * dx + dz * dz <= ARRIVAL_HORIZONTAL_SQR) {
                pathState.trimTo(points.size());

                MineCrpg.LOGGER.debug("Nav move done: pointIndex={}", pointIndex);

                return true;
            }
        }

        if (nextClimb != null && pointIndex == nextClimb.entryIndex()) {
            var entry = points.get(nextClimb.entryIndex());

            var exit = points.get(nextClimb.exitIndex());

            var entryDx = entry.x() / 16.0 - player.getX();

            var entryDz = entry.z() / 16.0 - player.getZ();

            if (climbController.isActive() || player.onClimbable() || entryDx * entryDx + entryDz * entryDz <= 0.64) {
                var outcome = climbController.handle(player, input, nextClimb, pointIndex, entry, exit);

                if (outcome.handled()) {
                    if (outcome.nextPointIndex() != pointIndex) {
                        pointIndex = outcome.nextPointIndex();

                        pathState.trimTo(pointIndex);
                    }

                    return false;
                }
            }
        }

        var target = points.get(pointIndex);

        var directionIndex = pointIndex;

        while (directionIndex < lastIndex) {
            var candidate = points.get(directionIndex);

            var dx = candidate.x() / 16.0 - player.getX();

            var dz = candidate.z() / 16.0 - player.getZ();

            if (dx * dx + dz * dz > 0.0225)
                break;

            directionIndex++;
        }

        var directionPoint = points.get(directionIndex);

        var directionX = directionPoint.x() / 16.0 - player.getX();

        var directionZ = directionPoint.z() / 16.0 - player.getZ();

        var horizontal = Math.sqrt(directionX * directionX + directionZ * directionZ);

        if (horizontal > 1.0E-6) {
            var yaw = (float) Math.toDegrees(Math.atan2(-directionX, directionZ));

            if (inputDriver.hasLastYaw()) {
                var delta = yaw - inputDriver.getLastYaw();

                delta = (delta % 360.0f + 540.0f) % 360.0f - 180.0f;

                if (Math.abs(delta) > 60.0f) {
                    var nextPoint = points.get(Math.min(pointIndex + 1, lastIndex));

                    MineCrpg.LOGGER.debug("Nav move turn: pointIndex={} yaw={}->{} delta={} player=({},{},{}) target=({},{},{}) next=({},{},{}) direction=({},{},{})", pointIndex, inputDriver.getLastYaw(), yaw, delta, player.getX(), player.getY(), player.getZ(), target.x(), target.y(), target.z(), nextPoint.x(), nextPoint.y(), nextPoint.z(), directionPoint.x(), directionPoint.y(), directionPoint.z());
                }
            }

            inputDriver.setYaw(player, yaw);
        }

        inputDriver.driveWalk(player, input);

        return false;
    }
}
