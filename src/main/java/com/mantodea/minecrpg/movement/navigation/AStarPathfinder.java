package com.mantodea.minecrpg.movement.navigation;

import com.mantodea.minecrpg.movement.GroundDetector;

import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.Vec3;

public final class AStarPathfinder {
    private final GroundDetector groundDetector;

    public AStarPathfinder(GroundDetector groundDetector) {
        this.groundDetector = groundDetector;
    }

    public NavigationPath findPath(CollisionGetter level, Vec3 start, Vec3 target, NavigationSettings settings) {
        return null;
    }
}
