package com.mantodea.minecrpg.navigation.query;

public record NavQueryOptions(double maxActionPoints, double actionCostPerBlock) {
    public static final NavQueryOptions DEFAULT = new NavQueryOptions(Double.POSITIVE_INFINITY, 1.0);

    public NavQueryOptions {
        if (maxActionPoints < 0)
            throw new IllegalArgumentException("maxActionPoints must be non-negative");

        if (actionCostPerBlock < 0)
            throw new IllegalArgumentException("actionCostPerBlock must be non-negative");
    }
}
