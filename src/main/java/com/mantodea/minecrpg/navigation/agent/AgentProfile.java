package com.mantodea.minecrpg.navigation.agent;

import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavigationVoxel;

public record AgentProfile(
    double halfWidth,
    double height,
    double stepHeight,
    double jumpHeight,
    double maxFallHeight,
    double moveSpeed,
    boolean canFly,
    boolean allowFatalFall,
    boolean canOpenDoors
) {
    public AgentProfile {
        if (halfWidth < 0)
            throw new IllegalArgumentException("halfWidth must be non-negative");

        if (height <= 0)
            throw new IllegalArgumentException("height must be positive");

        if (stepHeight < 0)
            throw new IllegalArgumentException("stepHeight must be non-negative");

        if (jumpHeight < 0)
            throw new IllegalArgumentException("jumpHeight must be non-negative");

        if (maxFallHeight < 0)
            throw new IllegalArgumentException("maxFallHeight must be non-negative");

        if (moveSpeed < 0)
            throw new IllegalArgumentException("moveSpeed must be non-negative");
    }

    public static AgentProfile playerDefault() {
        return new AgentProfile(0.3, 1.8, 1.0, 0.0, 1.0, 4.317, false, false, true);
    }

    public int halfWidthVoxels() {
        return (int) Math.ceil(halfWidth * NavigationVoxel.SIZE);
    }

    public int heightVoxels() {
        return (int) Math.ceil(height * NavigationVoxel.SIZE);
    }

    public int stepHeightVoxels() {
        return (int) Math.floor(stepHeight * NavigationVoxel.SIZE);
    }

    public int jumpHeightVoxels() {
        return (int) Math.floor(jumpHeight * NavigationVoxel.SIZE);
    }

    public int maxFallHeightVoxels() {
        return (int) Math.floor(maxFallHeight * NavigationVoxel.SIZE);
    }
}

