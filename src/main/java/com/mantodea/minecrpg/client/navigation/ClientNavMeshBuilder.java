package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.navigation.core.compact.CompactHeightfieldBuilder;
import com.mantodea.minecrpg.navigation.core.compact.ErosionBuilder;
import com.mantodea.minecrpg.navigation.core.contour.ContourBuilder;
import com.mantodea.minecrpg.navigation.core.detail.DetailMeshBuilder;
import com.mantodea.minecrpg.navigation.core.distance.DistanceFieldBuilder;
import com.mantodea.minecrpg.navigation.core.heightfield.Heightfield;
import com.mantodea.minecrpg.navigation.core.heightfield.HeightfieldFilter;
import com.mantodea.minecrpg.navigation.core.heightfield.HeightfieldRasterizer;
import com.mantodea.minecrpg.navigation.core.heightfield.NavigationAreas;
import com.mantodea.minecrpg.navigation.core.navmesh.NavMesh;
import com.mantodea.minecrpg.navigation.core.navmesh.NavMeshBuilder;
import com.mantodea.minecrpg.navigation.core.polymesh.PolyMeshBuilder;
import com.mantodea.minecrpg.navigation.core.region.RegionFilter;
import com.mantodea.minecrpg.navigation.core.region.WatershedRegionBuilder;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;

public final class ClientNavMeshBuilder {
    private ClientNavMeshBuilder() {}

    public static NavMesh build(ClientLevel level, BlockPos minInclusive, BlockPos maxExclusive, Settings settings) {
        if (level == null || minInclusive == null || maxExclusive == null || settings == null)
            throw new IllegalArgumentException("Arguments must be non-null");

        var minX = minInclusive.getX();
        var minY = minInclusive.getY();
        var minZ = minInclusive.getZ();

        var maxX = maxExclusive.getX();
        var maxY = maxExclusive.getY();
        var maxZ = maxExclusive.getZ();

        if (maxX <= minX || maxY <= minY || maxZ <= minZ)
            throw new IllegalArgumentException("Invalid build bounds");

        if (minY < level.getMinBuildHeight() || maxY > level.getMaxBuildHeight())
            throw new IllegalArgumentException("Build bounds exceed world height");

        var stats = new NavMeshBuildStats();

        stats.addBuildInfo("Bounds", (maxX - minX) + " x " + (maxY - minY) + " x " + (maxZ - minZ));
        stats.addBuildInfo("Cell Size", settings.cellSize());
        stats.addBuildInfo("Cell Height", settings.cellHeight());

        try {
            var width = (int) Math.ceil((maxX - minX) / settings.cellSize());

            var depth = (int) Math.ceil((maxZ - minZ) / settings.cellSize());

            stats.addBuildInfo("Grid", width + " x " + depth);
            stats.addBuildInfo("Grid Cells", (long) width * depth);

            var heightfield = new Heightfield(minX, minZ, width, depth, minY, maxY, settings.cellSize(), settings.cellHeight());
            
            var rasterization = stats.measure("World Rasterization", () ->
                rasterizeWorld(level, minX, minY, minZ, maxX, maxY, maxZ, heightfield)
            );

            stats.addMetric("Blocks Scanned", rasterization.blocksScanned());
            stats.addMetric("Non-empty Collision Shapes", rasterization.nonEmptyShapes());
            
            stats.measure("Heightfield Filter", () -> {
                HeightfieldFilter.filter(heightfield, settings.walkableHeight(), settings.walkableClimb());
                return null;
            });

            var compactHeightfield = stats.measure("CompactHeightfield", () ->
                CompactHeightfieldBuilder.build(heightfield, settings.walkableHeight(), settings.walkableClimb())
            );

            stats.addMetric("Cells", (long) width * depth);
            stats.addMetric("Spans", compactHeightfield.getSpanCount());

            if (compactHeightfield.getSpanCount() == 0)
                return null;

            stats.measure("Erosion", () -> {
                ErosionBuilder.erode(compactHeightfield, settings.erosionRadius());
                return null;
            });

            var distanceField = stats.measure("DistanceField", () ->
                DistanceFieldBuilder.build(compactHeightfield)
            );

            stats.addMetric("Spans", distanceField.getSpanCount());
            stats.addMetric("Maximum Distance", distanceField.getMaxDistance());
            
            var regionSet = stats.measure("Watershed Regions", () ->
                WatershedRegionBuilder.build(compactHeightfield, distanceField)
            );

            stats.addMetric("Regions", regionSet.getRegionCount());
            stats.addMetric("Spans", regionSet.getSpanCount());

            var regionsBeforeFilter = regionSet.getRegionCount();

            var filteredRegionSet = stats.measure("RegionFilter", () ->
                RegionFilter.filter(
                    compactHeightfield,
                    regionSet,
                    settings.minRegionSize(),
                    settings.mergeRegionSize()
                )
            );

            stats.addMetric("Regions Before", regionsBeforeFilter);
            stats.addMetric("Regions After", filteredRegionSet.getRegionCount());

            if (filteredRegionSet.getRegionCount() == 0)
                return null;

            var contourSet = stats.measure("Contours", () ->
                ContourBuilder.build(
                    compactHeightfield,
                    filteredRegionSet,
                    settings.maxSimplificationError(),
                    settings.maxEdgeLength(),
                    settings.contourBuildFlags()
                )
            );

            var contourVertexCount = 0;
            var rawContourVertexCount = 0;

            for (var i = 0; i < contourSet.getContourCount(); i++) {
                var contour = contourSet.getContour(i);
                contourVertexCount += contour.getVertexCount();
                rawContourVertexCount += contour.getRawVertexCount();
            }

            stats.addMetric("Contours", contourSet.getContourCount());
            stats.addMetric("Simplified Vertices", contourVertexCount);
            stats.addMetric("Raw Vertices", rawContourVertexCount);

            if (contourSet.isEmpty())
                return null;

            var polyMesh = stats.measure("PolyMesh", () ->
                PolyMeshBuilder.build(contourSet, settings.maxVerticesPerPolygon())
            );

            stats.addMetric("Vertices", polyMesh.getVertexCount());
            stats.addMetric("Polygons", polyMesh.getPolygonCount());

            if (polyMesh.getPolygonCount() == 0)
                return null;

            var detailMetrics = new DetailMeshBuilder.BuildMetrics();

            var detailMesh = stats.measure("DetailMesh", () ->
                DetailMeshBuilder.buildPolyMeshDetail(
                    polyMesh,
                    compactHeightfield,
                    filteredRegionSet,
                    settings.detailSampleDistance(),
                    settings.detailSampleMaxError(),
                    detailMetrics
                )
            );

            stats.addMetric("Bounds Time (ms)", detailMetrics.getBoundsNanos() / 1_000_000);
            stats.addMetric("Height Data Time (ms)", detailMetrics.getHeightDataNanos() / 1_000_000);
            stats.addMetric("Poly Detail Time (ms)", detailMetrics.getPolyDetailNanos() / 1_000_000);
            stats.addMetric("Output Time (ms)", detailMetrics.getOutputNanos() / 1_000_000);
            stats.addMetric("Finalize Time (ms)", detailMetrics.getFinalizeNanos() / 1_000_000);
            stats.addMetric("Patch Cell Positions", detailMetrics.getPatchCellPositions());
            stats.addMetric("Polygons Processed", detailMetrics.getPolygonsProcessed());

            stats.addMetric("Boundary Sampling Time (ms)", detailMetrics.getBoundarySamplingNanos() / 1_000_000.0);
            stats.addMetric("Initial Hull Time (ms)", detailMetrics.getInitialHullNanos() / 1_000_000.0);
            stats.addMetric("Interior Sampling Time (ms)", detailMetrics.getInteriorSamplingNanos() / 1_000_000.0);
            stats.addMetric("Distance Evaluation Time (ms)", detailMetrics.getDistanceEvaluationNanos() / 1_000_000.0);
            stats.addMetric("Delaunay Update Time (ms)", detailMetrics.getDelaunayUpdateNanos() / 1_000_000.0);

            stats.addMetric("Boundary Sample Points", detailMetrics.getBoundarySamplePoints());
            stats.addMetric("Interior Grid Positions", detailMetrics.getInteriorGridPositions());
            stats.addMetric("Interior Candidate Points", detailMetrics.getInteriorCandidatePoints());

            stats.addMetric("Distance Evaluation Calls", detailMetrics.getDistanceEvaluationCalls());
            stats.addMetric("Triangle Tests", detailMetrics.getTriangleTests());

            stats.addMetric("Refinement Iterations", detailMetrics.getRefinementIterations());
            stats.addMetric("Delaunay Calls", detailMetrics.getDelaunayCalls());
            stats.addMetric("Inserted Vertices", detailMetrics.getInsertedVertices());

            if (detailMesh == null)
                return null;

            stats.addMetric("Meshes", detailMesh.getMeshCount());
            stats.addMetric("Vertices", detailMesh.getVertexCount());
            stats.addMetric("Triangles", detailMesh.getTriangleCount());

            var navMesh = stats.measure("NavMesh Assembly", () ->
                NavMeshBuilder.build(polyMesh, detailMesh)
            );

            stats.addMetric("Final Polygons", navMesh.getPolygonCount());

            return navMesh;
        }
        finally {
            stats.finish();
        }
    }

    private static RasterizationStats rasterizeWorld(ClientLevel level, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, Heightfield heightfield) {
        var position = new BlockPos.MutableBlockPos();

        var blocksScanned = 0L;
        var nonEmptyShapes = 0L;

        for (var z = minZ; z < maxZ; z++) {
            for (var x = minX; x < maxX; x++) {
                position.set(x, minY, z);

                if (!level.hasChunk(x >> 4, z >> 4))
                    throw new IllegalStateException("Cannot build NavMesh from an unloaded chunk at " + position);

                for (var y = minY; y < maxY; y++) {
                    blocksScanned++;

                    position.set(x, y, z);

                    var state = level.getBlockState(position);

                    var collisionShape = state.getCollisionShape(level, position);

                    if (collisionShape.isEmpty())
                        continue;

                    nonEmptyShapes++;

                    HeightfieldRasterizer.rasterize(collisionShape, x, y, z, heightfield, NavigationAreas.GROUND.get());
                }
            }
        }

        return new RasterizationStats(blocksScanned, nonEmptyShapes);
    }
    
    public record Settings(
        double cellSize,
        double cellHeight,
        int walkableHeight,
        int walkableClimb,
        int erosionRadius,
        int minRegionSize,
        int mergeRegionSize,
        double maxSimplificationError,
        int maxEdgeLength,
        int contourBuildFlags,
        int maxVerticesPerPolygon,
        float detailSampleDistance,
        float detailSampleMaxError
    ) {
        public Settings {
            if (!Double.isFinite(cellSize) || cellSize <= 0)
                throw new IllegalArgumentException("Cell size must be positive and finite");

            if (!Double.isFinite(cellHeight) || cellHeight <= 0)
                throw new IllegalArgumentException("Cell height must be positive and finite");

            if (walkableHeight <= 0 || walkableClimb < 0 || erosionRadius < 0)
                throw new IllegalArgumentException("Invalid walkable dimensions");

            if (minRegionSize < 0 || mergeRegionSize < 0)
                throw new IllegalArgumentException("Invalid region sizes");

            if (!Double.isFinite(maxSimplificationError) || maxSimplificationError < 0)
                throw new IllegalArgumentException("Invalid simplification error");

            if (maxEdgeLength < 0 || maxVerticesPerPolygon < 3)
                throw new IllegalArgumentException("Invalid polygon settings");

            if (!Float.isFinite(detailSampleDistance) || detailSampleDistance < 0)
                throw new IllegalArgumentException("Invalid detail sample distance");

            if (!Float.isFinite(detailSampleMaxError) || detailSampleMaxError < 0)
                throw new IllegalArgumentException("Invalid detail sample max error");
        }
    }

    private record RasterizationStats(long blocksScanned, long nonEmptyShapes) {}
}
