package com.mantodea.minecrpg.navigation.world;

import java.util.ArrayList;

public interface CollisionSource {
    int getMinBlockX();

    int getMinBlockY();

    int getMinBlockZ();

    int getMaxBlockX();

    int getMaxBlockY();

    int getMaxBlockZ();

    ArrayList<VoxelBox> query(int minX, int minZ, int maxX, int maxZ);
}
