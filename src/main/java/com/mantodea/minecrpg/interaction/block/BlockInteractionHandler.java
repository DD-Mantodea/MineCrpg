package com.mantodea.minecrpg.interaction.block;

import java.util.ArrayList;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public interface BlockInteractionHandler {
    boolean matches(BlockState state);

    default int priority() {
        return 0;
    }

    ArrayList<BlockPos> connectedTargets(BlockGetter level, BlockPos pos, BlockState state);

    ArrayList<BlockPos> outlinePositions(BlockGetter level, BlockPos pos, BlockState state);
}
