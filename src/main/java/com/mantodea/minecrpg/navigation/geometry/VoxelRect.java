package com.mantodea.minecrpg.navigation.geometry;

public record VoxelRect(int minX, int minZ, int maxX, int maxZ) {
    public int width() {
        return maxX - minX;
    }

    public int height() {
        return maxZ - minZ;
    }

    public boolean isEmpty() {
        return minX >= maxX || minZ >= maxZ;
    }
}
