package com.mantodea.minecrpg.navigation.query;

public record NavQueryOptions(
    double maxActionPoints,
    double actionCostPerBlock,
    double upCostPerVoxel,
    double downCostPerVoxel
) {
    public static final double DEFAULT_UP_COST_PER_VOXEL = 2.0;

    public static final double DEFAULT_DOWN_COST_PER_VOXEL = 1.0;

    public static final NavQueryOptions DEFAULT = new NavQueryOptions(
        Double.POSITIVE_INFINITY, 1.0, DEFAULT_UP_COST_PER_VOXEL, DEFAULT_DOWN_COST_PER_VOXEL
    );

    public NavQueryOptions(double maxActionPoints, double actionCostPerBlock) {
        this(maxActionPoints, actionCostPerBlock, DEFAULT_UP_COST_PER_VOXEL, DEFAULT_DOWN_COST_PER_VOXEL);
    }

    public NavQueryOptions {
        if (maxActionPoints < 0)
            throw new IllegalArgumentException("maxActionPoints must be non-negative");

        if (actionCostPerBlock < 0)
            throw new IllegalArgumentException("actionCostPerBlock must be non-negative");

        if (upCostPerVoxel < 0)
            throw new IllegalArgumentException("upCostPerVoxel must be non-negative");

        if (downCostPerVoxel < 0)
            throw new IllegalArgumentException("downCostPerVoxel must be non-negative");
    }
}
