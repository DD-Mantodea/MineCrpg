package com.mantodea.minecrpg.navigation.surface;

import java.util.Objects;

import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.VoxelRect;

public record SurfacePatch(VoxelRect bounds) {
    public SurfacePatch {
        Objects.requireNonNull(bounds, "bounds cannot be null.");
    }
}

