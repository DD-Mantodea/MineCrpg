package com.mantodea.minecrpg.navigation.geometry;

import java.util.ArrayList;

public final class NavigationGeometry {
    private NavigationGeometry() {}

    public record NavPoint(double x, double y, double z) {}

    public static final class NavigationVoxel {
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

    public static final class VoxelRectExtractor {
        private VoxelRectExtractor() {}

        public static ArrayList<VoxelRect> extract(boolean[][] faces) {
            var sizeX = faces.length;
            var sizeZ = sizeX == 0 ? 0 : faces[0].length;
            var remaining = new boolean[sizeX][sizeZ];

            for (var x = 0; x < sizeX; x++) {
                if (faces[x].length != sizeZ)
                    throw new IllegalArgumentException("Face grid must be rectangular");

                System.arraycopy(faces[x], 0, remaining[x], 0, sizeZ);
            }

            var rects = new ArrayList<VoxelRect>();

            for (var x = 0; x < sizeX; x++) {
                for (var z = 0; z < sizeZ; z++) {
                    if (!remaining[x][z])
                        continue;

                    var maxZ = z + 1;

                    while (maxZ < sizeZ && remaining[x][maxZ])
                        maxZ++;

                    var maxX = x + 1;

                    while (maxX < sizeX) {
                        var canExpand = true;

                        for (var curZ = z; curZ < maxZ; curZ++) {
                            if (!remaining[maxX][curZ]) {
                                canExpand = false;
                                break;
                            }
                        }

                        if (!canExpand)
                            break;

                        maxX++;
                    }

                    for (var curX = x; curX < maxX; curX++)
                        for (var curZ = z; curZ < maxZ; curZ++)
                            remaining[curX][curZ] = false;

                    rects.add(new VoxelRect(x, z, maxX, maxZ));
                }
            }

            return rects;
        }
    }
}
