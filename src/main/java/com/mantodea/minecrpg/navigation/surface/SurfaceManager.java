package com.mantodea.minecrpg.navigation.surface;

import java.util.ArrayList;
import java.util.HashMap;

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

    public ArrayList<Surface> getSurfacesByY(int voxelY) {
        return new ArrayList<>(surfacesByY.getOrDefault(voxelY, new ArrayList<>()));
    }

    public ArrayList<Surface> getAllSurfaces() {
        return new ArrayList<>(surfaces);
    }

    public void addPatch(int surfaceId, SurfacePatch patch) {
        var surface = surfacesById.get(surfaceId);

        if (surface == null) 
            throw new IllegalArgumentException("Surface with ID " + surfaceId + " does not exist.");

        surface.addPatch(patch);
    }
}
