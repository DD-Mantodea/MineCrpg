package com.mantodea.minecrpg.navigation.surface;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Surface {
    private final int id;

    private final int voxelY;

    private final ArrayList<SurfacePatch> patches;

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

    public List<SurfacePatch> getPatches() {
        return Collections.unmodifiableList(patches);
    }

    void addPatch(SurfacePatch patch) {
        patches.add(patch);
    }
}
