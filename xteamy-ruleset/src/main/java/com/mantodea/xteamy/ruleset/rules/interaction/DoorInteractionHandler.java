package com.mantodea.xteamy.ruleset.rules.interaction;

import com.mantodea.minecrpg.interaction.block.BlockInteractionHandler;

import java.util.ArrayList;

import com.mantodea.minecrpg.tags.MineCrpgBlockTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public final class DoorInteractionHandler implements BlockInteractionHandler {
    @Override
    public boolean matches(BlockState state) {
        return state.getBlock() instanceof DoorBlock || state.is(MineCrpgBlockTags.INTERACTABLE_DOORS);
    }

    @Override
    public ArrayList<BlockPos> connectedTargets(BlockGetter level, BlockPos pos, BlockState state) {
        var result = new ArrayList<BlockPos>();

        if (!state.hasProperty(DoorBlock.HALF))
            return result;

        var partner = findDoorPartner(level, pos, state);

        if (partner != null)
            result.add(partner);

        return result;
    }

    @Override
    public ArrayList<BlockPos> outlinePositions(BlockGetter level, BlockPos pos, BlockState state) {
        var result = new ArrayList<BlockPos>();

        if (!state.hasProperty(DoorBlock.HALF)) {
            result.add(pos);

            return result;
        }

        var lower = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();

        var lowerState = level.getBlockState(lower);

        if (!lowerState.hasProperty(DoorBlock.HALF))
            return result;

        result.add(lower);

        result.add(lower.above());

        var partner = findDoorPartner(level, lower, lowerState);

        if (partner != null) {
            result.add(partner);

            result.add(partner.above());
        }

        return result;
    }

    private BlockPos findDoorPartner(BlockGetter level, BlockPos pos, BlockState state) {
        for (var direction : Direction.Plane.HORIZONTAL) {
            var neighbor = pos.relative(direction);

            var other = level.getBlockState(neighbor);

            if (other.getBlock() != state.getBlock())
                continue;

            if (!other.hasProperty(DoorBlock.HALF) || !state.hasProperty(DoorBlock.HALF))
                continue;

            if (other.getValue(DoorBlock.HALF) != state.getValue(DoorBlock.HALF))
                continue;

            if (other.getValue(DoorBlock.FACING) != state.getValue(DoorBlock.FACING))
                continue;

            if (other.getValue(DoorBlock.HINGE) == state.getValue(DoorBlock.HINGE))
                continue;

            return neighbor;
        }

        return null;
    }
}
