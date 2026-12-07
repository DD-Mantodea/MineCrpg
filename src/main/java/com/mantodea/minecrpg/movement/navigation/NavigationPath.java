package com.mantodea.minecrpg.movement.navigation;

import java.util.ArrayList;

public record NavigationPath(
    ArrayList<NavigationNode> nodes,
    ArrayList<NavigationEdge> edges,
    boolean reached, 
    int visitedNodes
) {
    public NavigationPath {
        if (nodes == null || edges == null)
            throw new IllegalArgumentException("Path data cannot be null");

        if (visitedNodes < 0)
            throw new IllegalArgumentException("Visited node count cannot be negative");

        nodes = new ArrayList<>(nodes);
        edges = new ArrayList<>(edges);
        
        if (edges.size() != Math.max(0, nodes.size() - 1))
            throw new IllegalArgumentException("Path edge count must be one less than node count");

        for (var node : nodes)
            if (node == null)
                throw new IllegalArgumentException("Path cannot contain null nodes");

        for (var i = 0; i < edges.size(); i++) {
            var edge = edges.get(i);

            if (edge == null
                || !edge.from().equals(nodes.get(i))
                || !edge.to().equals(nodes.get(i + 1))
            )
                throw new IllegalArgumentException("Path edge does not match adjacent nodes");
        }
    }
}
