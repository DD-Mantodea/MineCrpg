package com.mantodea.minecrpg.navigation.surface;

import java.util.Objects;

import com.mantodea.minecrpg.navigation.geometry.VoxelRect;

public record SurfacePatch(VoxelRect bounds) {
    public SurfacePatch {
        Objects.requireNonNull(bounds, "bounds cannot be null.");
    }
}
