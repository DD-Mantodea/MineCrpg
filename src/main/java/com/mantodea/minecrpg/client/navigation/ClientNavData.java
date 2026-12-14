package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;

import com.mantodea.minecrpg.navigation.world.CollisionSnapshot;

import net.minecraft.core.BlockPos;

public record ClientNavData(CollisionSnapshot snapshot, ArrayList<BlockPos> dynamicBlockPositions) {}
