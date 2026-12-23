package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;
import java.util.HashMap;

import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavigationVoxel;
import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.object.NavObject;
import com.mantodea.minecrpg.navigation.world.CollisionSource;
import com.mantodea.minecrpg.navigation.world.ReplacingCollisionSource;
import com.mantodea.minecrpg.navigation.world.VoxelBox;
import com.mantodea.minecrpg.specialpath.SpecialNavigationRegistry;
import com.mantodea.minecrpg.specialpath.SpecialPathBuildContext;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;

public final class ClientNavWorldAdapter {
    private ClientNavWorldAdapter() {}

    public static ReplacingCollisionSource createQuerySource(ClientLevel level, ClientNavData navData) {
        return new ReplacingCollisionSource(navData.snapshot(), navData.dynamicBlockBoxes(), currentDynamicBlockBoxes(level, navData));
    }

    public static ArrayList<NavObject> createSpecialPathObjects(CollisionSource source, AgentProfile profile, ClientNavData navData) {
        return SpecialNavigationRegistry.buildObjects(new SpecialPathBuildContext(source, profile), navData.specialPathBlocks());
    }

    public static int dynamicBlockSignature(ClientLevel level, ClientNavData navData) {
        return currentDynamicBlockBoxes(level, navData).hashCode();
    }

    private static HashMap<BlockPos, ArrayList<VoxelBox>> currentDynamicBlockBoxes(ClientLevel level, ClientNavData navData) {
        var result = new HashMap<BlockPos, ArrayList<VoxelBox>>();

        for (var pos : navData.dynamicBlockBoxes().keySet()) {
            var state = level.getBlockState(pos);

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

                boxes.add(new VoxelBox(minX, minY, minZ, maxX, maxY, maxZ, false));
            }

            result.put(pos, boxes);
        }

        return result;
    }
}

