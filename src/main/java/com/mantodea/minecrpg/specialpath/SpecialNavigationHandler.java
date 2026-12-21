package com.mantodea.minecrpg.specialpath;

import java.util.ArrayList;

import com.mantodea.minecrpg.navigation.object.NavObject;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public interface SpecialNavigationHandler {
    boolean matches(BlockState state);

    default int priority() {
        return 0;
    }

    ArrayList<NavObject> buildObjects(SpecialPathBuildContext context, ArrayList<SpecialPathBlock> blocks);

    Direction getClimbDirection(BlockState state);
}
