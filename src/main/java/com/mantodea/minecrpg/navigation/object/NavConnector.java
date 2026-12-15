package com.mantodea.minecrpg.navigation.object;

import com.mantodea.minecrpg.navigation.geometry.NavPoint;

public record NavConnector(int objectId, NavPoint entry, NavPoint exit, double cost) {
    public NavConnector {
        if (entry == null || exit == null)
            throw new IllegalArgumentException("connector endpoints cannot be null");

        if (cost < 0)
            throw new IllegalArgumentException("cost must be non-negative");
    }
}
