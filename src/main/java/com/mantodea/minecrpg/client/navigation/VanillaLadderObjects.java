package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;
import java.util.HashMap;

import com.mantodea.minecrpg.navigation.NavigationVoxel;
import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.derive.NavMeshDeriver;
import com.mantodea.minecrpg.navigation.object.InteractiveNavObject;
import com.mantodea.minecrpg.navigation.object.LadderObject;
import com.mantodea.minecrpg.navigation.query.NavPoint;
import com.mantodea.minecrpg.navigation.world.CollisionSource;

import net.minecraft.core.BlockPos;

public final class VanillaLadderObjects {
    private VanillaLadderObjects() {}

    public static ArrayList<InteractiveNavObject> build(CollisionSource source, AgentProfile profile, ArrayList<BlockPos> ladderPositions) {
        var columns = new HashMap<Long, ArrayList<Integer>>();

        for (var pos : ladderPositions) {
            var key = ((long) pos.getX() << 32) | (pos.getZ() & 0xffffffffL);

            columns.computeIfAbsent(key, ignored -> new ArrayList<>()).add(pos.getY());
        }

        var result = new ArrayList<InteractiveNavObject>();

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
                    var landing = findLanding(source, profile, blockX, blockZ, blockY * NavigationVoxel.SIZE);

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

    private static NavPoint findLanding(CollisionSource source, AgentProfile profile, int ladderX, int ladderZ, int level) {
        NavPoint best = null;

        var bestScore = Double.POSITIVE_INFINITY;

        for (var dx = -1; dx <= 1; dx++) {
            for (var dz = -1; dz <= 1; dz++) {
                var blockX = ladderX + dx;

                var blockZ = ladderZ + dz;

                var x = blockX * 16 + 8;

                var z = blockZ * 16 + 8;

                if (!NavMeshDeriver.isWalkableCenter(source, level, x, z, profile.halfWidthVoxels(), profile.heightVoxels()))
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
