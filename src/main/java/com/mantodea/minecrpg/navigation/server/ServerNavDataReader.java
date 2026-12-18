package com.mantodea.minecrpg.navigation.server;

import java.util.ArrayList;

import com.mantodea.minecrpg.navigation.geometry.NavigationVoxel;
import com.mantodea.minecrpg.navigation.world.CollisionSnapshot;
import com.mantodea.minecrpg.navigation.world.VoxelBox;
import com.mantodea.minecrpg.specialpath.SpecialPathBlock;
import com.mantodea.minecrpg.specialpath.SpecialPathBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Synchronous server-side snapshot reader. Combat requests are infrequent, so
 * building a small local snapshot on demand is simpler and always current.
 */
public final class ServerNavDataReader {
    private ServerNavDataReader() {}

    public static ServerNavData read(Level level, BlockPos min, BlockPos max) {
        var builder = CollisionSnapshot.builder(min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ());
        var specialPathBlocks = new ArrayList<SpecialPathBlock>();

        for (var x = min.getX(); x <= max.getX(); x++) {
            for (var y = min.getY(); y <= max.getY(); y++) {
                for (var z = min.getZ(); z <= max.getZ(); z++) {
                    readBlock(level, builder, specialPathBlocks, new BlockPos(x, y, z));
                }
            }
        }

        return new ServerNavData(builder.build(), specialPathBlocks);
    }

    private static void readBlock(
        Level level,
        CollisionSnapshot.Builder builder,
        ArrayList<SpecialPathBlock> specialPathBlocks,
        BlockPos pos
    ) {
        var state = level.getBlockState(pos);

        if (state.isAir())
            return;

        if (SpecialPathBlocks.find(state) != null)
            specialPathBlocks.add(new SpecialPathBlock(pos, state));

        var boxes = collisionBoxes(level, pos, state);

        if (!boxes.isEmpty())
            builder.addBlock(pos.getX(), pos.getY(), pos.getZ(), boxes);
    }

    private static ArrayList<VoxelBox> collisionBoxes(Level level, BlockPos pos, BlockState state) {
        var shape = state.getCollisionShape(level, pos);
        var boxes = new ArrayList<VoxelBox>();

        for (var aabb : shape.toAabbs()) {
            var minX = NavigationVoxel.floorToVoxel(pos.getX() + aabb.minX);
            var minY = NavigationVoxel.floorToVoxel(pos.getY() + aabb.minY);
            var minZ = NavigationVoxel.floorToVoxel(pos.getZ() + aabb.minZ);
            var maxX = NavigationVoxel.ceilToVoxel(pos.getX() + aabb.maxX);
            var maxY = NavigationVoxel.ceilToVoxel(pos.getY() + aabb.maxY);
            var maxZ = NavigationVoxel.ceilToVoxel(pos.getZ() + aabb.maxZ);

            if (minX >= maxX || minY >= maxY || minZ >= maxZ)
                continue;

            boxes.add(new VoxelBox(minX, minY, minZ, maxX, maxY, maxZ, true));
        }

        return boxes;
    }
}
