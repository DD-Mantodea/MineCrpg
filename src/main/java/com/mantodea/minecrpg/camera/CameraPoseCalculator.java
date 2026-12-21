package com.mantodea.minecrpg.camera;

import net.minecraft.world.phys.Vec3;

public final class CameraPoseCalculator {
    private CameraPoseCalculator() {}

    public static Vec3 calculate(Vec3 focus, float yaw, float pitch, float distance) {
        var yawRadians = Math.toRadians(yaw);
        var pitchRadians = Math.toRadians(pitch);

        var horizontalDistance = distance * Math.cos(pitchRadians);

        var cameraPosition = new Vec3(
            focus.x + horizontalDistance * Math.sin(yawRadians),
            focus.y + distance * Math.sin(pitchRadians),
            focus.z - horizontalDistance * Math.cos(yawRadians)
        );

        return cameraPosition;
    }
}
