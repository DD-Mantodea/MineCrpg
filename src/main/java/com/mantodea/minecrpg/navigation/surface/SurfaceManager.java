package com.mantodea.minecrpg.navigation.surface;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class SurfaceManager {
    private final ArrayList<Surface> surfaces = new ArrayList<>();

    private final HashMap<Integer, Surface> surfacesById = new HashMap<>();

    private final HashMap<Integer, ArrayList<Surface>> surfacesByY = new HashMap<>();

    private int nextSurfaceId = 0;

    public Surface createSurface(int voxelY) {
        var surface = new Surface(nextSurfaceId++, voxelY);

        surfaces.add(surface);

        surfacesById.put(surface.getId(), surface);

        surfacesByY.computeIfAbsent(voxelY, k -> new ArrayList<>()).add(surface);

        return surface;
    }

    public Surface getSurfaceById(int id) {
        return surfacesById.get(id);
    }

    public List<Surface> getSurfacesByY(int voxelY) {
        var surfacesAtY = surfacesByY.get(voxelY);

        return surfacesAtY == null ? List.of() : Collections.unmodifiableList(surfacesAtY);
    }

    public List<Surface> getAllSurfaces() {
        return Collections.unmodifiableList(surfaces);
    }

    public void addPatch(int surfaceId, SurfacePatch patch) {
        var surface = surfacesById.get(surfaceId);

        if (surface == null) 
            throw new IllegalArgumentException("Surface with ID " + surfaceId + " does not exist.");

        surface.addPatch(patch);
    }
}
