package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;
import java.util.HashMap;

import com.mantodea.minecrpg.navigation.world.CollisionSnapshot;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

import net.minecraft.core.BlockPos;

public record ClientNavData(
    CollisionSnapshot snapshot,
    HashMap<BlockPos, ArrayList<VoxelBox>> dynamicBlockBoxes,
    ArrayList<BlockPos> ladderPositions
) {}
