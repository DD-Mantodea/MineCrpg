package com.mantodea.minecrpg.navigation.spatial;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavigationVoxel;
import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.VoxelRect;
import com.mantodea.minecrpg.navigation.surface.Surface;
import com.mantodea.minecrpg.navigation.surface.SurfaceManager;

public final class PatchSpatialIndex {
    public static final int CELL_SIZE = NavigationVoxel.SIZE * NavigationVoxel.SIZE;

    private final ArrayList<Entry> entries = new ArrayList<>();

    private final HashMap<Cell, ArrayList<Entry>> cells = new HashMap<>();

    private PatchSpatialIndex(SurfaceManager manager) {
        for (var surface : manager.getAllSurfaces()) {
            var patches = surface.getPatches();

            for (var index = 0; index < patches.size(); index++) {
                var entry = new Entry(surface.getId(), index, surface.getVoxelY(), patches.get(index).bounds());

                entries.add(entry);

                for (var cellX = cellX(entry.bounds().minX()); cellX <= cellX(entry.bounds().maxX()); cellX++)
                    for (var cellZ = cellZ(entry.bounds().minZ()); cellZ <= cellZ(entry.bounds().maxZ()); cellZ++)
                        cells.computeIfAbsent(new Cell(cellX, cellZ), ignored -> new ArrayList<>()).add(entry);
            }
        }
    }

    public static PatchSpatialIndex build(SurfaceManager manager) {
        return new PatchSpatialIndex(manager);
    }

    public List<Entry> entries() {
        return Collections.unmodifiableList(entries);
    }

    public Set<Cell> cells() {
        return Collections.unmodifiableSet(cells.keySet());
    }

    public List<Entry> entriesInCell(int cellX, int cellZ) {
        var entriesInCell = cells.get(new Cell(cellX, cellZ));

        return entriesInCell == null ? List.of() : entriesInCell;
    }

    public static int cellX(int coordinate) {
        return Math.floorDiv(coordinate, CELL_SIZE);
    }

    public static int cellZ(int coordinate) {
        return Math.floorDiv(coordinate, CELL_SIZE);
    }

    public record Entry(int surfaceId, int patchIndex, int voxelY, VoxelRect bounds) {}

    public record Cell(int x, int z) {}
}

