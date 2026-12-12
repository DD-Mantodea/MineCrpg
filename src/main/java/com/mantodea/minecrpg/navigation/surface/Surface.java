package com.mantodea.minecrpg.navigation.surface;

import java.util.ArrayList;

public class Surface {
    private final int id;

    private final int voxelY;

    private final ArrayList<SurfacePatch> patches;

    private final ArrayList<Integer> neighbors = new ArrayList<>();

    public Surface(int id, int voxelY) {
        this.id = id;

        this.voxelY = voxelY;

        this.patches = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public int getVoxelY() {
        return voxelY;
    }

    public ArrayList<SurfacePatch> getPatches() {
        return new ArrayList<>(patches);
    }

    void addPatch(SurfacePatch patch) {
        patches.add(patch);
    }

    public ArrayList<Integer> getNeighbors() {
        return new ArrayList<>(neighbors);
    }

    void addNeighbor(int surfaceId) {
        if (surfaceId == id || neighbors.contains(surfaceId))
            return;
        
        neighbors.add(surfaceId);
    }
}
