package com.mantodea.minecrpg.navigation.derive;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;
import java.util.TreeSet;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.navigation.NavMesh;
import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavigationVoxel;
import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.VoxelRect;
import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.VoxelRectExtractor;
import com.mantodea.minecrpg.navigation.graph.NavGraphBuilder;
import com.mantodea.minecrpg.navigation.surface.SurfaceAssembler;
import com.mantodea.minecrpg.navigation.surface.SurfaceConnectionBuilder;
import com.mantodea.minecrpg.navigation.surface.SurfacePatch;
import com.mantodea.minecrpg.navigation.surface.SurfacePatchMerger;
import com.mantodea.minecrpg.navigation.spatial.PatchSpatialIndex;
import com.mantodea.minecrpg.navigation.world.CollisionSource;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

public final class NavMeshBuilder {
    public static final int DEFAULT_TILE_SIZE = 256;

    private NavMeshBuilder() {}

    public static NavMesh derive(CollisionSource source, int halfWidthVoxels, int heightVoxels) {
        return derive(source, halfWidthVoxels, heightVoxels, DEFAULT_TILE_SIZE);
    }

    public static NavMesh derive(CollisionSource source, int halfWidthVoxels, int heightVoxels, int tileSize) {
        Objects.requireNonNull(source, "source cannot be null.");

        if (halfWidthVoxels < 0)
            throw new IllegalArgumentException("halfWidthVoxels must be non-negative");

        if (heightVoxels <= 0)
            throw new IllegalArgumentException("heightVoxels must be positive");

        if (tileSize <= 0)
            throw new IllegalArgumentException("tileSize must be positive");

        var startedAt = System.nanoTime();

        var patchesByY = new Deriver(source, halfWidthVoxels, heightVoxels, tileSize).derivePatches();

        var patchesAt = System.nanoTime();

        var merged = SurfacePatchMerger.merge(patchesByY);

        var mergedAt = System.nanoTime();

        var surfaces = SurfaceAssembler.build(merged);

        var surfacesAt = System.nanoTime();

        var index = PatchSpatialIndex.build(surfaces);

        var indexAt = System.nanoTime();

        var adjacency = SurfaceConnectionBuilder.build(surfaces, index);

        var adjacencyAt = System.nanoTime();

        var graph = NavGraphBuilder.build(
            surfaces,
            adjacency,
            (x, z, fromVoxelY, toVoxelY, fromPatch, toPatch) ->
                canPassCorner(
                    index,
                    x,
                    z,
                    fromVoxelY,
                    toVoxelY,
                    fromPatch,
                    toPatch,
                    halfWidthVoxels
                ),
            index
        );

        var finishedAt = System.nanoTime();

        MineCrpg.LOGGER.info(
            "[NavPerf] mesh total={}ms patches={}ms merge={}ms surfaces={}ms index={}ms adjacency={}ms graph={}ms surfacesCount={} portals={}",
            ms(finishedAt - startedAt),
            ms(patchesAt - startedAt),
            ms(mergedAt - patchesAt),
            ms(surfacesAt - mergedAt),
            ms(indexAt - surfacesAt),
            ms(adjacencyAt - indexAt),
            ms(finishedAt - adjacencyAt),
            surfaces.getAllSurfaces().size(),
            graph.getPortalCount()
        );

        return new NavMesh(surfaces, adjacency, graph);
    }

    private static double ms(long nanos) {
        return nanos / 1_000_000.0;
    }

    public static boolean isWalkableCenter(CollisionSource source, int level, double x, double z, int halfWidthVoxels, int heightVoxels) {
        var minX = (int) Math.floor(x - halfWidthVoxels) - 1;

        var maxX = (int) Math.ceil(x + halfWidthVoxels) + 1;

        var minZ = (int) Math.floor(z - halfWidthVoxels) - 1;

        var maxZ = (int) Math.ceil(z + halfWidthVoxels) + 1;

        var boxes = source.query(minX, minZ, maxX, maxZ);

        return isWalkableCenter(boxes, level, x, z, halfWidthVoxels, heightVoxels);
    }

    public static boolean isWalkableCenter(ArrayList<VoxelBox> boxes, int level, double x, double z, int halfWidthVoxels, int heightVoxels) {
        var supported = false;

        for (var box : boxes) {
            if (!box.standableTop() || box.maxY() != level)
                continue;

            
            
            
            if (containsPoint(box, x, z)) {
                supported = true;

                break;
            }
        }

        if (!supported)
            return false;

        for (var box : boxes) {
            if (box.minY() >= level + heightVoxels || box.maxY() <= level)
                continue;

            if (overlapsFootprint(box, x, z, halfWidthVoxels))
                return false;
        }

        return true;
    }

    private static boolean canPassCorner(
        PatchSpatialIndex index,
        int cornerX,
        int cornerZ,
        int fromVoxelY,
        int toVoxelY,
        VoxelRect fromPatch,
        VoxelRect toPatch,
        int halfWidthVoxels
    ) {
        if (halfWidthVoxels == 0)
            return true;

        var fromX = cornerCell(fromPatch.minX(), fromPatch.maxX(), cornerX);

        var fromZ = cornerCell(fromPatch.minZ(), fromPatch.maxZ(), cornerZ);

        var toX = cornerCell(toPatch.minX(), toPatch.maxX(), cornerX);

        var toZ = cornerCell(toPatch.minZ(), toPatch.maxZ(), cornerZ);

        return isWalkableCell(index, fromX, toZ, fromVoxelY)
            || isWalkableCell(index, fromX, toZ, toVoxelY)
            || isWalkableCell(index, toX, fromZ, fromVoxelY)
            || isWalkableCell(index, toX, fromZ, toVoxelY);
    }

    private static int cornerCell(int min, int max, int corner) {
        if (max == corner)
            return corner - 1;

        if (min == corner)
            return corner;

        return corner;
    }

    private static boolean isWalkableCell(PatchSpatialIndex index, int x, int z, int voxelY) {
        for (var entry : index.entriesInCell(
            PatchSpatialIndex.cellX(x),
            PatchSpatialIndex.cellZ(z)
        )) {
            if (entry.voxelY() != voxelY)
                continue;

            var bounds = entry.bounds();

            if (x >= bounds.minX() && x < bounds.maxX()
                && z >= bounds.minZ() && z < bounds.maxZ())
                return true;
        }

        return false;
    }

    private static boolean containsPoint(VoxelBox box, double x, double z) {
        return x >= box.minX() && x < box.maxX()
            && z >= box.minZ() && z < box.maxZ();
    }

    private static boolean overlapsFootprint(VoxelBox box, double x, double z, int halfWidthVoxels) {
        if (halfWidthVoxels == 0)
            return x >= box.minX() && x <= box.maxX() && z >= box.minZ() && z <= box.maxZ();

        return box.minX() < x + halfWidthVoxels && box.maxX() > x - halfWidthVoxels
            && box.minZ() < z + halfWidthVoxels && box.maxZ() > z - halfWidthVoxels;
    }

    private static final class Deriver {
        private final CollisionSource source;

        private final int halfWidth;

        private final int height;

        private final int tileSize;

        private final int expandedSize;

        private final int minVoxelX;

        private final int maxVoxelX;

        private final int minVoxelZ;

        private final int maxVoxelZ;

        private final HashMap<Integer, ArrayList<SurfacePatch>> patchesByY = new HashMap<>();

        private Deriver(CollisionSource source, int halfWidthVoxels, int heightVoxels, int tileSize) {
            this.source = source;
            this.halfWidth = halfWidthVoxels;
            this.height = heightVoxels;
            this.tileSize = tileSize;
            this.expandedSize = tileSize + halfWidth * 2;
            this.minVoxelX = source.getMinBlockX() * NavigationVoxel.SIZE;
            this.maxVoxelX = (source.getMaxBlockX() + 1) * NavigationVoxel.SIZE;
            this.minVoxelZ = source.getMinBlockZ() * NavigationVoxel.SIZE;
            this.maxVoxelZ = (source.getMaxBlockZ() + 1) * NavigationVoxel.SIZE;
        }

        private HashMap<Integer, ArrayList<SurfacePatch>> derivePatches() {
            var gridMinX = Math.floorDiv(minVoxelX, tileSize) * tileSize;

            var gridMaxX = Math.ceilDiv(maxVoxelX, tileSize) * tileSize;

            var gridMinZ = Math.floorDiv(minVoxelZ, tileSize) * tileSize;

            var gridMaxZ = Math.ceilDiv(maxVoxelZ, tileSize) * tileSize;

            for (var tileMinX = gridMinX; tileMinX < gridMaxX; tileMinX += tileSize) {
                for (var tileMinZ = gridMinZ; tileMinZ < gridMaxZ; tileMinZ += tileSize)
                    deriveTile(tileMinX, tileMinZ);
            }

            return patchesByY;
        }

        private void deriveTile(int tileMinX, int tileMinZ) {
            var coreMinX = Math.max(tileMinX, minVoxelX);

            var coreMaxX = Math.min(tileMinX + tileSize, maxVoxelX);

            var coreMinZ = Math.max(tileMinZ, minVoxelZ);

            var coreMaxZ = Math.min(tileMinZ + tileSize, maxVoxelZ);

            if (coreMinX >= coreMaxX || coreMinZ >= coreMaxZ)
                return;

            var expandedMinX = tileMinX - halfWidth;

            var expandedMinZ = tileMinZ - halfWidth;

            var boxes = source.query(
                expandedMinX,
                expandedMinZ,
                tileMinX + tileSize + halfWidth,
                tileMinZ + tileSize + halfWidth
            );

            if (boxes.isEmpty())
                return;

            var levels = new TreeSet<Integer>();

            for (var box : boxes)
                if (box.standableTop())
                    levels.add(box.maxY());

            for (var level : levels)
                deriveLayer(coreMinX, coreMaxX, coreMinZ, coreMaxZ, expandedMinX, expandedMinZ, level, boxes);
        }

        private void deriveLayer(
            int coreMinX, int coreMaxX, int coreMinZ, int coreMaxZ,
            int expandedMinX, int expandedMinZ,
            int level, ArrayList<VoxelBox> boxes
        ) {
            if (!hasSupportNearCore(boxes, level, coreMinX, coreMaxX, coreMinZ, coreMaxZ))
                return;

            var support = new boolean[expandedSize][expandedSize];

            var blocked = new boolean[expandedSize][expandedSize];

            var hasSupport = false;

            var bodyTop = level + height;

            for (var box : boxes) {
                var isSupport = box.standableTop() && box.maxY() == level;

                var isBlocked = box.minY() < bodyTop && box.maxY() > level;

                if (!isSupport && !isBlocked)
                    continue;

                var minX = Math.max(box.minX() - expandedMinX, 0);

                var maxX = Math.min(box.maxX() - expandedMinX, expandedSize);

                var minZ = Math.max(box.minZ() - expandedMinZ, 0);

                var maxZ = Math.min(box.maxZ() - expandedMinZ, expandedSize);

                if (minX >= maxX || minZ >= maxZ)
                    continue;

                if (isSupport) {
                    markRect(support, minX, maxX, minZ, maxZ);

                    hasSupport = true;
                }

                if (isBlocked)
                    markRect(blocked, minX, maxX, minZ, maxZ);
            }

            if (!hasSupport)
                return;

            var supportPrefix = prefixSum(support);

            var blockedPrefix = prefixSum(blocked);

            var coreWidth = coreMaxX - coreMinX;

            var coreDepth = coreMaxZ - coreMinZ;

            var walkable = new boolean[coreWidth][coreDepth];

            var hasWalkable = false;

            for (var x = 0; x < coreWidth; x++) {
                var gridX = coreMinX + x - expandedMinX;

                var minGridX = gridX - halfWidth;

                var maxGridX = gridX + halfWidth;

                for (var z = 0; z < coreDepth; z++) {
                    var gridZ = coreMinZ + z - expandedMinZ;

                    var minGridZ = gridZ - halfWidth;

                    var maxGridZ = gridZ + halfWidth;

                    if (windowSum(supportPrefix, minGridX, maxGridX, minGridZ, maxGridZ) > 0
                        && windowSum(blockedPrefix, minGridX, maxGridX, minGridZ, maxGridZ) == 0) {
                        walkable[x][z] = true;

                        hasWalkable = true;
                    }
                }
            }

            if (!hasWalkable)
                return;

            var patches = patchesByY.computeIfAbsent(level, ignored -> new ArrayList<>());

            for (var rect : VoxelRectExtractor.extract(walkable))
                patches.add(new SurfacePatch(VoxelRect.fromWorldPos(coreMinX, coreMinZ, rect)));
        }

        private boolean hasSupportNearCore(
            ArrayList<VoxelBox> boxes,
            int level,
            int coreMinX,
            int coreMaxX,
            int coreMinZ,
            int coreMaxZ
        ) {
            var minX = coreMinX - halfWidth;

            var maxX = coreMaxX + halfWidth;

            var minZ = coreMinZ - halfWidth;

            var maxZ = coreMaxZ + halfWidth;

            for (var box : boxes) {
                if (!box.standableTop() || box.maxY() != level)
                    continue;

                if (box.maxX() > minX && box.minX() < maxX
                    && box.maxZ() > minZ && box.minZ() < maxZ)
                    return true;
            }

            return false;
        }

        private static void markRect(boolean[][] grid, int minX, int maxX, int minZ, int maxZ) {
            for (var x = minX; x < maxX; x++)
                Arrays.fill(grid[x], minZ, maxZ, true);
        }

        private static int[][] prefixSum(boolean[][] grid) {
            var size = grid.length;

            var prefix = new int[size + 1][size + 1];

            for (var x = 0; x < size; x++) {
                var rowSum = 0;

                for (var z = 0; z < size; z++) {
                    if (grid[x][z])
                        rowSum++;

                    prefix[x + 1][z + 1] = prefix[x][z + 1] + rowSum;
                }
            }

            return prefix;
        }

        private static int windowSum(int[][] prefix, int minX, int maxX, int minZ, int maxZ) {
            return prefix[maxX + 1][maxZ + 1] - prefix[minX][maxZ + 1] - prefix[maxX + 1][minZ] + prefix[minX][minZ];
        }
    }
}

