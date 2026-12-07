package com.mantodea.minecrpg.movement.navigation;

public record NavigationEdge(NavigationNode from, NavigationNode to, NavigationMovementType movementType, double cost) {
    public NavigationEdge {
        if (from == null || to == null)
            throw new IllegalArgumentException("Edge nodes cannot be null");

        if (movementType == null)
            throw new IllegalArgumentException("Movement type cannot be null");

        if (from.equals(to))
            throw new IllegalArgumentException("Edge endpoints cannot be identical");

        if (!Double.isFinite(cost) || cost <= 0)
            throw new IllegalArgumentException("Edge cost must be finite and non-negative");
    }
}
