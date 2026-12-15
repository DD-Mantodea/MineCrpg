package com.mantodea.minecrpg.navigation.geometry;

public final class NavigationVoxel {
    public static final int SIZE = 16;

    public static final double VOXEL_SIZE = 1.0 / SIZE;

    private static final double EPSILON = 1.0E-6;

    private NavigationVoxel() {}

    public static int toVoxel(double worldCoordinate) {
        var scaled = worldCoordinate * SIZE;

        var voxel = (int) Math.round(scaled);

        if (Math.abs(scaled - voxel) > EPSILON)
            throw new IllegalArgumentException("World coordinate is not aligned to voxel grid: " + worldCoordinate);

        return voxel;
    }

    public static int floorToVoxel(double worldCoordinate) {
        return (int) Math.floor(worldCoordinate * SIZE + EPSILON);
    }

    public static int ceilToVoxel(double worldCoordinate) {
        return (int) Math.ceil(worldCoordinate * SIZE - EPSILON);
    }

    public static double toWorld(int voxelCoordinate) {
        return (double) voxelCoordinate / SIZE;
    }
}
