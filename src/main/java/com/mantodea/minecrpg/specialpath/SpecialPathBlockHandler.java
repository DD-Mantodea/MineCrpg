package com.mantodea.minecrpg.specialpath;

import java.util.ArrayList;

import com.mantodea.minecrpg.navigation.object.InteractiveNavObject;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public interface SpecialPathBlockHandler {
    boolean matches(BlockState state);

    default int priority() {
        return 0;
    }

    ArrayList<InteractiveNavObject> buildObjects(SpecialPathBuildContext context, ArrayList<SpecialPathBlock> blocks);

    Direction getClimbDirection(BlockState state);
}
