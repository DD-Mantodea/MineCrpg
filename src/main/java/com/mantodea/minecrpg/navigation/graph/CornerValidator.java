package com.mantodea.minecrpg.navigation.graph;

import com.mantodea.minecrpg.navigation.geometry.VoxelRect;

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
