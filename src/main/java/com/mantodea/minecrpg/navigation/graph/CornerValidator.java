package com.mantodea.minecrpg.navigation.graph;

@FunctionalInterface
public interface CornerValidator {
    boolean canPass(int voxelX, int voxelZ, int fromVoxelY, int toVoxelY);
}
