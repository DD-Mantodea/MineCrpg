package com.mantodea.minecrpg.camera;

import net.minecraft.world.phys.Vec3;

public interface CameraTarget {
    Vec3 getPosition();

    default boolean isValid() {
        return true;
    }
}
