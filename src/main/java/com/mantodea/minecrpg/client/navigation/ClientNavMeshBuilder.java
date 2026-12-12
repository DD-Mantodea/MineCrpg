
package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.navigation.NavMesh;
import com.mantodea.minecrpg.navigation.graph.NavGraphBuilder;
import com.mantodea.minecrpg.navigation.surface.SurfaceBuilder;
import com.mantodea.minecrpg.navigation.surface.SurfaceConnectionBuilder;
import com.mantodea.minecrpg.navigation.surface.SurfaceManager;
import com.mantodea.minecrpg.navigation.surface.SurfacePatch;
import com.mantodea.minecrpg.navigation.surface.SurfacePatchBuilder;
import com.mantodea.minecrpg.navigation.surface.SurfacePatchMerger;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.HashMap;

public final class ClientNavMeshBuilder {
    public NavMesh build(ClientLevel level, BlockPos min, BlockPos max) {
        var minBlockX = min.getX();
        var minBlockY = min.getY();
        var minBlockZ = min.getZ();

        var maxBlockX = max.getX();
        var maxBlockY = max.getY();
        var maxBlockZ = max.getZ();

        if (maxBlockY < minBlockY)
            throw new IllegalArgumentException("Invalid vertical range");

        var result = new HashMap<Integer, ArrayList<SurfacePatch>>();

        for (var blockX = minBlockX; blockX <= maxBlockX; blockX++) {
            for (var blockZ = minBlockZ; blockZ <= maxBlockZ; blockZ++) {
                var builder = new SurfacePatchBuilder(blockX, blockZ);

                for (var blockY = minBlockY; blockY <= maxBlockY; blockY++) {

                    var blockPos = new BlockPos(blockX, blockY, blockZ);

                    var state = level.getBlockState(blockPos);

                    var shape = state.getCollisionShape(level, blockPos);

                    for (var aabb : shape.toAabbs())
                        builder.addAABB(aabb, blockY);
                }

                var columnPatches = builder.buildPatches();

                for (var entry : columnPatches.entrySet())
                    result.computeIfAbsent(entry.getKey(), ignored -> new ArrayList<>()).addAll(entry.getValue());
            }
        }

        var merged = SurfacePatchMerger.merge(result);

        var surfaces = SurfaceBuilder.build(merged);

        var adjacency = SurfaceConnectionBuilder.build(surfaces);

        var graph = NavGraphBuilder.build(surfaces, adjacency);

        return new NavMesh(surfaces, adjacency, graph);
    }
}
