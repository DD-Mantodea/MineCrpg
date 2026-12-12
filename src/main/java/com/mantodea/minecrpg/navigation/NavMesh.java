package com.mantodea.minecrpg.navigation;

import java.util.Objects;

import com.mantodea.minecrpg.navigation.graph.NavGraph;
import com.mantodea.minecrpg.navigation.surface.SurfaceAdjacency;
import com.mantodea.minecrpg.navigation.surface.SurfaceManager;

public record NavMesh(SurfaceManager surfaces, SurfaceAdjacency adjacency, NavGraph graph) {
    public NavMesh {
        Objects.requireNonNull(surfaces, "Surfaces must be non-null");

        Objects.requireNonNull(adjacency, "Adjacency must be non-null");
        
        Objects.requireNonNull(graph, "Graph must be non-null");
    }
}
