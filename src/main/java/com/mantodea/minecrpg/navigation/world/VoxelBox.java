package com.mantodea.minecrpg.navigation.world;

public record VoxelBox(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, boolean standableTop) {
    public VoxelBox {
        if (minX >= maxX || minY >= maxY || minZ >= maxZ)
            throw new IllegalArgumentException("VoxelBox must have positive volume");
    }

    public VoxelBox(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        this(minX, minY, minZ, maxX, maxY, maxZ, true);
    }

    public boolean intersectsXZ(int minX, int minZ, int maxX, int maxZ) {
        return this.minX < maxX && this.maxX > minX && this.minZ < maxZ && this.maxZ > minZ;
    }
}
