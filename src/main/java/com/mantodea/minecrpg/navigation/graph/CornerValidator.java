package com.mantodea.minecrpg.navigation.graph;

import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.VoxelRect;

@FunctionalInterface
public interface CornerValidator {
    boolean canPass(
        int voxelX,
        int voxelZ,
        int fromVoxelY,
        int toVoxelY,
        VoxelRect fromPatch,
        VoxelRect toPatch
    );
}

