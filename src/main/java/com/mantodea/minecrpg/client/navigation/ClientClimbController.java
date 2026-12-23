package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;

import com.mantodea.minecrpg.MineCrpg;
import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavPoint;
import com.mantodea.minecrpg.navigation.query.Path3D;
import com.mantodea.minecrpg.navigation.query.PathEventType;
import com.mantodea.minecrpg.specialpath.SpecialPathBlock;
import com.mantodea.minecrpg.specialpath.SpecialNavigationRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public final class ClientClimbController {
    private final ClientMovementInputDriver inputDriver;

    private ArrayList<ClimbSegment> segments = new ArrayList<>();

    private int cursor;

    private boolean climbing;

    public ClientClimbController(ClientMovementInputDriver inputDriver) {
        this.inputDriver = inputDriver;
    }

    public void load(Path3D path) {
        segments = findSegments(path);

        cursor = 0;

        climbing = false;
    }

    public void reset() {
        segments.clear();

        cursor = 0;

        climbing = false;
    }

    public ClimbSegment next() {
        return cursor < segments.size() ? segments.get(cursor) : null;
    }

    public int count() {
        return segments.size();
    }

    public boolean isActive() {
        return climbing;
    }

    public ClimbOutcome handle(LocalPlayer player, Input input, ClimbSegment segment, int pointIndex, NavPoint entry, NavPoint exit) {
        var level = Minecraft.getInstance().level;

        if (level == null)
            return ClimbOutcome.notHandled(pointIndex);

        var pathBlock = findNearbySpecialPath(player, level);

        if (pathBlock == null && !player.onClimbable()) {
            climbing = false;

            return ClimbOutcome.notHandled(pointIndex);
        }

        var exitY = exit.y() / 16.0;

        var ascending = exitY > entry.y() / 16.0;

        if (climbing || player.onClimbable()) {
            var delta = player.getY() - exitY;

            if (ascending ? delta >= -0.3 : delta <= 0.3) {
                cursor++;

                climbing = false;

                player.setSprinting(false);

                MineCrpg.LOGGER.debug("Nav climb done: pointIndex={} y={}", segment.exitIndex(), player.getY());

                return new ClimbOutcome(true, segment.exitIndex());
            }
        }

        if (!climbing) {
            climbing = true;

            MineCrpg.LOGGER.debug("Nav climb start: pointIndex={} y={}", pointIndex, player.getY());
        }

        if (pathBlock != null)
            rotateTowardSpecialPath(player, pathBlock);

        inputDriver.driveClimb(player, input, ascending || !player.onClimbable());

        return new ClimbOutcome(true, pointIndex);
    }

    private void rotateTowardSpecialPath(LocalPlayer player, SpecialPathBlock pathBlock) {
        var handler = SpecialNavigationRegistry.find(pathBlock.state());

        var center = Vec3.atCenterOf(pathBlock.pos());

        var dx = center.x - player.getX();

        var dz = center.z - player.getZ();

        if (dx * dx + dz * dz < 1.0E-4 && handler != null) {
            var direction = handler.getClimbDirection(pathBlock.state());

            if (direction != null) {
                dx = direction.getStepX();

                dz = direction.getStepZ();
            }
        }

        if (dx * dx + dz * dz < 1.0E-6)
            return;

        inputDriver.setYaw(player, (float) Math.toDegrees(Math.atan2(-dx, dz)));
    }

    private SpecialPathBlock findNearbySpecialPath(LocalPlayer player, ClientLevel level) {
        var box = player.getBoundingBox().inflate(1.0, 1.5, 1.0);

        var min = BlockPos.containing(box.minX, box.minY, box.minZ);

        var max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);

        SpecialPathBlock best = null;

        var bestDistance = Double.POSITIVE_INFINITY;

        for (var pos : BlockPos.betweenClosed(min, max)) {
            var state = level.getBlockState(pos);

            if (SpecialNavigationRegistry.find(state) == null)
                continue;

            var dx = pos.getX() + 0.5 - player.getX();

            var dy = pos.getY() + 0.5 - player.getY();

            var dz = pos.getZ() + 0.5 - player.getZ();

            var distance = dx * dx + dy * dy + dz * dz;

            if (distance >= bestDistance)
                continue;

            bestDistance = distance;

            best = new SpecialPathBlock(pos.immutable(), state);
        }

        return best;
    }

    private ArrayList<ClimbSegment> findSegments(Path3D path) {
        var result = new ArrayList<ClimbSegment>();

        var points = path.points();

        var searchFrom = 0;

        for (var event : path.events()) {
            if (event.type() != PathEventType.CLIMB)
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

    public record ClimbSegment(int entryIndex, int exitIndex) {}

    public record ClimbOutcome(boolean handled, int nextPointIndex) {
        public static ClimbOutcome notHandled(int pointIndex) {
            return new ClimbOutcome(false, pointIndex);
        }
    }
}

