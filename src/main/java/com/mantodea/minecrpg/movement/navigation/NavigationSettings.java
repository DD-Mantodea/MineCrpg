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
) {}
