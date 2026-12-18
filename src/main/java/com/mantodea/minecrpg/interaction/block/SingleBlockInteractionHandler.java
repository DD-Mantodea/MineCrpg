package com.mantodea.minecrpg.interaction.block;

import java.util.ArrayList;
import java.util.Objects;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public final class SingleBlockInteractionHandler implements BlockInteractionHandler {
    private final Predicate<BlockState> matches;

    public SingleBlockInteractionHandler(Predicate<BlockState> matches) {
        this.matches = Objects.requireNonNull(matches);
    }

    @Override
    public boolean matches(BlockState state) {
        return matches.test(state);
    }

    @Override
    public ArrayList<BlockPos> connectedTargets(BlockGetter level, BlockPos pos, BlockState state) {
        return new ArrayList<>();
    }

    @Override
    public ArrayList<BlockPos> outlinePositions(BlockGetter level, BlockPos pos, BlockState state) {
        var result = new ArrayList<BlockPos>();

        result.add(pos);

        return result;
    }
}
