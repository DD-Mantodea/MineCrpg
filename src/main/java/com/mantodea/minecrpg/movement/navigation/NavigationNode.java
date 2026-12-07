package com.mantodea.minecrpg.movement.navigation;

import net.minecraft.world.phys.Vec3;

public record NavigationNode(Vec3 position) {
    public NavigationNode {
        if (position == null)
            throw new IllegalArgumentException("Node position cannot be null");
    }
    
    public double x() {
        return position.x;
    }

    public double y() {
        return position.y;
    }

    public double z() {
        return position.z;
    }
}
