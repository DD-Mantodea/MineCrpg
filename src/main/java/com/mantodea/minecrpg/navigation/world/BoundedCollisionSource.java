package com.mantodea.minecrpg.navigation.world;

import java.util.ArrayList;

public final class BoundedCollisionSource implements CollisionSource {
    private final CollisionSource delegate;

    private final int minBlockX;

    private final int minBlockY;

    private final int minBlockZ;

    private final int maxBlockX;

    private final int maxBlockY;

    private final int maxBlockZ;

    public BoundedCollisionSource(CollisionSource delegate, int minBlockX, int minBlockY, int minBlockZ, int maxBlockX, int maxBlockY, int maxBlockZ) {
        this.delegate = delegate;

        this.minBlockX = Math.max(delegate.getMinBlockX(), minBlockX);

        this.minBlockY = Math.max(delegate.getMinBlockY(), minBlockY);

        this.minBlockZ = Math.max(delegate.getMinBlockZ(), minBlockZ);

        this.maxBlockX = Math.min(delegate.getMaxBlockX(), maxBlockX);

        this.maxBlockY = Math.min(delegate.getMaxBlockY(), maxBlockY);

        this.maxBlockZ = Math.min(delegate.getMaxBlockZ(), maxBlockZ);

        if (this.minBlockX > this.maxBlockX || this.minBlockY > this.maxBlockY || this.minBlockZ > this.maxBlockZ)
            throw new IllegalArgumentException("Invalid bounds");
    }

    public CollisionSource getDelegate() {
        return delegate;
    }

    @Override
    public int getMinBlockX() {
        return minBlockX;
    }

    @Override
    public int getMinBlockY() {
        return minBlockY;
    }

    @Override
    public int getMinBlockZ() {
        return minBlockZ;
    }

    @Override
    public int getMaxBlockX() {
        return maxBlockX;
    }

    @Override
    public int getMaxBlockY() {
        return maxBlockY;
    }

    @Override
    public int getMaxBlockZ() {
        return maxBlockZ;
    }

    @Override
    public ArrayList<VoxelBox> query(int minX, int minZ, int maxX, int maxZ) {
        return delegate.query(minX, minZ, maxX, maxZ);
    }
}
