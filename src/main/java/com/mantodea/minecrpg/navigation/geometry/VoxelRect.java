package com.mantodea.minecrpg.navigation.geometry;

public record VoxelRect(int minX, int minZ, int maxX, int maxZ) {
    public VoxelRect {
        if (minX >= maxX)
            throw new IllegalArgumentException("minX must be less than maxX.");

        if (minZ >= maxZ)
            throw new IllegalArgumentException("minZ must be less than maxZ.");
    }

    public int width() {
        return maxX - minX;
    }

    public int height() {
        return maxZ - minZ;
    }

    public static VoxelRect clone(VoxelRect rect) {
        return new VoxelRect(rect.minX(), rect.minZ(), rect.maxX(), rect.maxZ());
    }

    public static VoxelRect fromWorldPos(int worldOriginX, int worldOriginZ, VoxelRect rect) {
        return new VoxelRect(
            Math.addExact(worldOriginX, rect.minX()),
            Math.addExact(worldOriginZ, rect.minZ()),
            Math.addExact(worldOriginX, rect.maxX()),
            Math.addExact(worldOriginZ, rect.maxZ())
        );
    }
}
