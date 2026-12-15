package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.navigation.query.Path3D;

import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;

public final class ClientFlightPathFollower {
    private final ClientPathState pathState;

    private final ClientMovementInputDriver inputDriver;

    private int pointIndex;

    public ClientFlightPathFollower(ClientPathState pathState, ClientMovementInputDriver inputDriver) {
        this.pathState = pathState;

        this.inputDriver = inputDriver;
    }

    public void start(Path3D path) {
        pointIndex = 0;
    }

    public void reset() {
        pointIndex = 0;
    }

    public boolean follow(LocalPlayer player, Input input, Path3D path) {
        if (player.isSpectator())
            return false;

        var points = path.points();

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

        pathState.trimTo(pointIndex);

        var target = points.get(pointIndex);

        var dx = target.x() / 16.0 - player.getX();

        var dy = target.y() / 16.0 - player.getY();

        var dz = target.z() / 16.0 - player.getZ();

        if (dx * dx + dy * dy + dz * dz <= 0.09) {
            pathState.trimTo(points.size());

            return true;
        }

        var horizontal = Math.sqrt(dx * dx + dz * dz);

        if (horizontal > 1.0E-6)
            inputDriver.setYaw(player, (float) Math.toDegrees(Math.atan2(-dx, dz)));

        inputDriver.driveFlight(input, dy);

        return false;
    }
}
