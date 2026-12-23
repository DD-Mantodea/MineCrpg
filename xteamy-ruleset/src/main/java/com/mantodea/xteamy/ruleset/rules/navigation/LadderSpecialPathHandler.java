package com.mantodea.xteamy.ruleset.rules.navigation;

import com.mantodea.minecrpg.specialpath.SpecialPathBlock;
import com.mantodea.minecrpg.specialpath.SpecialNavigationHandler;
import com.mantodea.minecrpg.specialpath.SpecialPathBuildContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

import com.mantodea.minecrpg.navigation.derive.NavMeshBuilder;
import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavPoint;
import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavigationVoxel;
import com.mantodea.minecrpg.navigation.object.NavObject;
import com.mantodea.minecrpg.navigation.object.LadderObject;
import com.mantodea.minecrpg.tags.MineCrpgBlockTags;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class LadderSpecialPathHandler implements SpecialNavigationHandler {
    private final Predicate<BlockState> matches;

    private final Function<BlockState, Direction> climbDirection;

    public LadderSpecialPathHandler() {
        this(
            state -> state.getBlock() instanceof LadderBlock || state.is(MineCrpgBlockTags.LADDERS),
            state -> state.hasProperty(LadderBlock.FACING) ? state.getValue(LadderBlock.FACING).getOpposite() : null
        );
    }

    public LadderSpecialPathHandler(Predicate<BlockState> matches, Function<BlockState, Direction> climbDirection) {
        this.matches = Objects.requireNonNull(matches);

        this.climbDirection = Objects.requireNonNull(climbDirection);
    }

    @Override
    public boolean matches(BlockState state) {
        return matches.test(state);
    }

    @Override
    public ArrayList<NavObject> buildObjects(SpecialPathBuildContext context, ArrayList<SpecialPathBlock> blocks) {
        var columns = new HashMap<Long, ArrayList<Integer>>();

        for (var block : blocks) {
            var pos = block.pos();

            var key = ((long) pos.getX() << 32) | (pos.getZ() & 0xffffffffL);

            columns.computeIfAbsent(key, ignored -> new ArrayList<>()).add(pos.getY());
        }

        var result = new ArrayList<NavObject>();

        var id = 0;

        for (var entry : columns.entrySet()) {
            var blockX = (int) (entry.getKey() >> 32);

            var blockZ = (int) entry.getKey().longValue();

            var ys = entry.getValue();

            ys.sort(Integer::compareTo);

            var index = 0;

            while (index < ys.size()) {
                var start = index;

                while (index + 1 < ys.size() && ys.get(index + 1) == ys.get(index) + 1)
                    index++;

                var runStart = ys.get(start);

                var runEnd = ys.get(index);

                NavPoint previous = null;

                for (var blockY = runStart; blockY <= runEnd + 1; blockY++) {
                    var landing = findLanding(context, blockX, blockZ, blockY * NavigationVoxel.SIZE);

                    if (landing == null)
                        continue;

                    if (previous != null)
                        result.add(new LadderObject(id++, previous, landing, Math.abs(landing.y() - previous.y()) / 16.0));

                    previous = landing;
                }

                index++;
            }
        }

        return result;
    }

    @Override
    public Direction getClimbDirection(BlockState state) {
        return climbDirection.apply(state);
    }

    private static NavPoint findLanding(SpecialPathBuildContext context, int ladderX, int ladderZ, int level) {
        NavPoint best = null;

        var bestScore = Double.POSITIVE_INFINITY;

        for (var dx = -1; dx <= 1; dx++) {
            for (var dz = -1; dz <= 1; dz++) {
                var blockX = ladderX + dx;

                var blockZ = ladderZ + dz;

                var x = blockX * 16 + 8;

                var z = blockZ * 16 + 8;

                if (!NavMeshBuilder.isWalkableCenter(context.source(), level, x, z, context.profile().halfWidthVoxels(), context.profile().heightVoxels()))
                    continue;

                var score = dx * dx + dz * dz;

                if (score >= bestScore)
                    continue;

                bestScore = score;

                best = new NavPoint(x, level, z);
            }
        }

        return best;
    }
}

