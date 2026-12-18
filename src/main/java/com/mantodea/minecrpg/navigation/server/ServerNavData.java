package com.mantodea.minecrpg.navigation.server;

import java.util.ArrayList;

import com.mantodea.minecrpg.navigation.world.CollisionSnapshot;
import com.mantodea.minecrpg.specialpath.SpecialPathBlock;

public record ServerNavData(
    CollisionSnapshot snapshot,
    ArrayList<SpecialPathBlock> specialPathBlocks
) {}
