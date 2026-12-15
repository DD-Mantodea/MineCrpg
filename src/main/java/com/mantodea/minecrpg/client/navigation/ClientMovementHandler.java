package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.client.ClientRuntime;
import com.mantodea.minecrpg.navigation.query.Path3D;
import com.mantodea.minecrpg.navigation.query.PathEvent;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientMovementHandler {
    private static final double ARRIVAL_HORIZONTAL_SQR = 0.04;

    private final ClientRuntime runtime;

    private Path3D activePath;

    private long consumedRevision = -1;

    private int pointIndex;

    private Double originalStepHeight;

    private float lastYaw;

    private boolean hasLastYaw;

    private ArrayList<ClimbSegment> climbSegments = new ArrayList<>();

    private int climbCursor;

    private boolean climbing;

    public ClientMovementHandler(ClientRuntime runtime) {
        this.runtime = runtime;

        NeoForge.EVENT_BUS.register(this);
    }

    public void clear() {
        var player = Minecraft.getInstance().player;

        if (player != null)
            endMovement(player);

        activePath = null;

        consumedRevision = -1;

        pointIndex = 0;

        climbing = false;

        climbCursor = 0;

        climbSegments.clear();
    }

    private void beginMovement(LocalPlayer player) {
        if (originalStepHeight != null)
            return;

        player.setSprinting(true);

        var attribute = player.getAttribute(Attributes.STEP_HEIGHT);

        if (attribute == null)
            return;

        originalStepHeight = attribute.getBaseValue();

        if (originalStepHeight < 1.0)
            attribute.setBaseValue(1.0);
    }

    private void endMovement(LocalPlayer player) {
        player.setSprinting(false);

        hasLastYaw = false;

        climbing = false;

        climbCursor = 0;

        climbSegments.clear();

        if (originalStepHeight == null)
            return;

        var attribute = player.getAttribute(Attributes.STEP_HEIGHT);

        if (attribute != null)
            attribute.setBaseValue(originalStepHeight);

        originalStepHeight = null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onMovementInput(MovementInputUpdateEvent event) {
        var minecraft = Minecraft.getInstance();

        var player = minecraft.player;

        if (player == null || event.getEntity() != player)
            return;

        if (!runtime.getCameraSystem().hasWorld())
            return;

        var pathfinding = runtime.getPathfindingHandler();

        var optional = pathfinding.getPath();

        if (optional.isEmpty()) {
            if (activePath != null)
                endMovement(player);

            activePath = null;

            return;
        }

        var path = optional.get();

        var revision = pathfinding.getPathRevision();

        if (revision != consumedRevision) {
            if (activePath != null)
                endMovement(player);

            activePath = path;

            consumedRevision = revision;

            pointIndex = 0;

            climbing = false;

            climbCursor = 0;

            climbSegments = findClimbSegments(path);

            MineCrpg.LOGGER.debug("Nav move start: revision={} points={} flying={} climbs={}", revision, path.points().size(), path.flying(), climbSegments.size());
        }

        if (activePath == null)
            return;

        if (player.isDeadOrDying() || !player.isAlive()) {
            endMovement(player);

            activePath = null;

            return;
        }

        if (activePath.flying()) {
            if (originalStepHeight != null)
                endMovement(player);

            followFlight(player, event.getInput());
        } else {
            beginMovement(player);

            followWalk(player, event.getInput());
        }
    }

    private void followWalk(LocalPlayer player, Input input) {
        var points = activePath.points();

        if (points.size() < 2) {
            endMovement(player);

            activePath = null;

            return;
        }

        var lastIndex = points.size() - 1;

        var nextClimb = climbCursor < climbSegments.size() ? climbSegments.get(climbCursor) : null;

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

        runtime.getPathfindingHandler().trimPathTo(pointIndex);

        if (pointIndex >= lastIndex) {
            var point = points.get(lastIndex);

            var dx = point.x() / 16.0 - player.getX();

            var dz = point.z() / 16.0 - player.getZ();

            if (dx * dx + dz * dz <= ARRIVAL_HORIZONTAL_SQR) {
                runtime.getPathfindingHandler().trimPathTo(points.size());

                endMovement(player);

                activePath = null;

                MineCrpg.LOGGER.debug("Nav move done: pointIndex={}", pointIndex);
            }

            if (activePath == null)
                return;
        }

        if (nextClimb != null && pointIndex == nextClimb.entryIndex()) {
            var entry = points.get(nextClimb.entryIndex());

            var exit = points.get(nextClimb.exitIndex());

            var entryDx = entry.x() / 16.0 - player.getX();

            var entryDz = entry.z() / 16.0 - player.getZ();

            if (climbing || player.onClimbable() || entryDx * entryDx + entryDz * entryDz <= 0.64) {
                if (handleClimb(player, input, nextClimb, entry, exit))
                    return;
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

            if (hasLastYaw) {
                var delta = yaw - lastYaw;

                delta = (delta % 360.0f + 540.0f) % 360.0f - 180.0f;

                if (Math.abs(delta) > 60.0f) {
                    var nextPoint = points.get(Math.min(pointIndex + 1, lastIndex));

                    MineCrpg.LOGGER.debug("Nav move turn: pointIndex={} yaw={}->{} delta={} player=({},{},{}) target=({},{},{}) next=({},{},{}) direction=({},{},{})", pointIndex, lastYaw, yaw, delta, player.getX(), player.getY(), player.getZ(), target.x(), target.y(), target.z(), nextPoint.x(), nextPoint.y(), nextPoint.z(), directionPoint.x(), directionPoint.y(), directionPoint.z());
                }
            }

            lastYaw = yaw;

            hasLastYaw = true;

            player.setYRot(yaw);

            player.setYHeadRot(yaw);
        }

        player.setSprinting(true);

        input.forwardImpulse = 1.0f;

        input.leftImpulse = 0.0f;

        input.jumping = false;
    }

    private ArrayList<ClimbSegment> findClimbSegments(Path3D path) {
        var result = new ArrayList<ClimbSegment>();

        var points = path.points();

        var searchFrom = 0;

        for (var event : path.events()) {
            if (!"CLIMB".equals(event.type()))
                continue;

            var target = event.position();

            for (var i = searchFrom; i < points.size() - 1; i++) {
                var point = points.get(i);

                if (Math.abs(point.x() - target.x()) > 1.0E-4 || Math.abs(point.y() - target.y()) > 1.0E-4 || Math.abs(point.z() - target.z()) > 1.0E-4)
                    continue;

                result.add(new ClimbSegment(i, i + 1));

                searchFrom = i + 1;

                break;
            }
        }

        return result;
    }

    private boolean handleClimb(LocalPlayer player, Input input, ClimbSegment segment, com.mantodea.minecrpg.navigation.query.NavPoint entry, com.mantodea.minecrpg.navigation.query.NavPoint exit) {
        var level = Minecraft.getInstance().level;

        if (level == null)
            return false;

        var ladderPos = findNearbyLadder(player, level);

        if (ladderPos == null && !player.onClimbable()) {
            climbing = false;

            return false;
        }

        var exitY = exit.y() / 16.0;

        var ascending = exitY > entry.y() / 16.0;

        if (climbing || player.onClimbable()) {
            var delta = player.getY() - exitY;

            if (ascending ? delta >= -0.3 : delta <= 0.3) {
                pointIndex = segment.exitIndex();

                climbCursor++;

                climbing = false;

                player.setSprinting(false);

                runtime.getPathfindingHandler().trimPathTo(pointIndex);

                MineCrpg.LOGGER.debug("Nav climb done: pointIndex={} y={}", pointIndex, player.getY());

                return true;
            }
        }

        if (!climbing) {
            climbing = true;

            MineCrpg.LOGGER.debug("Nav climb start: pointIndex={} y={}", pointIndex, player.getY());
        }

        if (ladderPos != null) {
            var center = Vec3.atCenterOf(ladderPos);

            var dx = center.x - player.getX();

            var dz = center.z - player.getZ();

            if (dx * dx + dz * dz < 1.0E-4) {
                var state = level.getBlockState(ladderPos);

                var direction = state.getValue(LadderBlock.FACING).getOpposite();

                dx = direction.getStepX();

                dz = direction.getStepZ();
            }

            var yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));

            player.setYRot(yaw);

            player.setYHeadRot(yaw);

            lastYaw = yaw;

            hasLastYaw = true;
        }

        player.setSprinting(false);

        input.leftImpulse = 0.0f;

        input.jumping = false;

        input.shiftKeyDown = false;

        input.forwardImpulse = ascending || !player.onClimbable() ? 1.0f : 0.0f;

        return true;
    }

    private BlockPos findNearbyLadder(LocalPlayer player, net.minecraft.client.multiplayer.ClientLevel level) {
        var box = player.getBoundingBox().inflate(1.0, 1.5, 1.0);

        var min = BlockPos.containing(box.minX, box.minY, box.minZ);

        var max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);

        BlockPos best = null;

        var bestDistance = Double.POSITIVE_INFINITY;

        for (var pos : BlockPos.betweenClosed(min, max)) {
            if (!(level.getBlockState(pos).getBlock() instanceof LadderBlock))
                continue;

            var dx = pos.getX() + 0.5 - player.getX();

            var dy = pos.getY() + 0.5 - player.getY();

            var dz = pos.getZ() + 0.5 - player.getZ();

            var distance = dx * dx + dy * dy + dz * dz;

            if (distance >= bestDistance)
                continue;

            bestDistance = distance;

            best = pos.immutable();
        }

        return best;
    }

    private void followFlight(LocalPlayer player, Input input) {
        if (player.isSpectator())
            return;

        var points = activePath.points();

        var lastIndex = points.size() - 1;

        while (pointIndex < lastIndex) {
            var point = points.get(pointIndex);

            var dx = point.x() / 16.0 - player.getX();

            var dy = point.y() / 16.0 - player.getY();

            var dz = point.z() / 16.0 - player.getZ();

            if (dx * dx + dy * dy + dz * dz <= 0.09)
                pointIndex++;
            else
                break;
        }

        runtime.getPathfindingHandler().trimPathTo(pointIndex);

        var target = points.get(pointIndex);

        var dx = target.x() / 16.0 - player.getX();

        var dy = target.y() / 16.0 - player.getY();

        var dz = target.z() / 16.0 - player.getZ();

        if (dx * dx + dy * dy + dz * dz <= 0.09) {
            runtime.getPathfindingHandler().trimPathTo(points.size());

            activePath = null;

            return;
        }

        var horizontal = Math.sqrt(dx * dx + dz * dz);

        if (horizontal > 1.0E-6) {
            var yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));

            player.setYRot(yaw);

            player.setYHeadRot(yaw);
        }

        input.forwardImpulse = 1.0f;

        input.leftImpulse = 0.0f;

        input.jumping = dy > 0.1;

        input.shiftKeyDown = dy < -0.1;
    }

    private record ClimbSegment(int entryIndex, int exitIndex) {}
}
