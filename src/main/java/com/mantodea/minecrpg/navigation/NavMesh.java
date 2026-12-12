package com.mantodea.minecrpg.navigation;

import java.util.Objects;

import com.mantodea.minecrpg.navigation.surface.SurfaceAdjacency;
import com.mantodea.minecrpg.navigation.surface.SurfaceManager;

public record NavMesh(SurfaceManager surfaces, SurfaceAdjacency adjacency) {
    public NavMesh {
        Objects.requireNonNull(surfaces, "Surfaces must be non-null");

        Objects.requireNonNull(adjacency, "Adjacency must be non-null");
    }
}
