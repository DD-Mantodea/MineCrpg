package com.mantodea.minecrpg.movement.navigation;

public record NavigationSettings(
    double halfWidth,
    double halfDepth,
    double height, 
    double maxRise,
    double maxDrop,
    double minSupportRatio,
    double riseCost,
    double dropCost,
    int maxVisitedNodes
) {
    public NavigationSettings {
        if (!Double.isFinite(halfWidth) || halfWidth <= 0.0)
            throw new IllegalArgumentException("Half width must be finite and positive");

        if (!Double.isFinite(halfDepth) || halfDepth <= 0.0)
            throw new IllegalArgumentException("Half depth must be finite and positive");

        if (!Double.isFinite(height) || height <= 0.0)
            throw new IllegalArgumentException("Height must be finite and positive");

        if (!Double.isFinite(maxRise) || maxRise < 0.0)
            throw new IllegalArgumentException("Maximum rise must be finite and non-negative");

        if (!Double.isFinite(maxDrop) || maxDrop < 0.0)
            throw new IllegalArgumentException("Maximum drop must be finite and non-negative");

        if (!Double.isFinite(minSupportRatio)
            || minSupportRatio < 0.0
            || minSupportRatio > 1.0)
            throw new IllegalArgumentException("Minimum support ratio must be between 0 and 1");

        if (!Double.isFinite(riseCost) || riseCost < 0.0)
            throw new IllegalArgumentException("Rise cost must be finite and non-negative");

        if (!Double.isFinite(dropCost) || dropCost < 0.0)
            throw new IllegalArgumentException("Drop cost must be finite and non-negative");

        if (maxVisitedNodes <= 0)
            throw new IllegalArgumentException("Maximum visited nodes must be positive");
    }
}
