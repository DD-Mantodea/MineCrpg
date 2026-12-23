package com.mantodea.minecrpg.navigation.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;

import net.minecraft.core.BlockPos;

public final class ReplacingCollisionSource implements CollisionSource {
    private final CollisionSource base;

    private final HashMap<BlockPos, ArrayList<VoxelBox>> initialBoxes;

    private final HashMap<BlockPos, ArrayList<VoxelBox>> currentBoxes;

    public ReplacingCollisionSource(
        CollisionSource base,
        HashMap<BlockPos, ArrayList<VoxelBox>> initialBoxes,
        HashMap<BlockPos, ArrayList<VoxelBox>> currentBoxes
    ) {
        this.base = base;

        this.initialBoxes = copy(initialBoxes);

        this.currentBoxes = copy(currentBoxes);
    }

    public int currentBoxesSignature() {
        return currentBoxes.hashCode();
    }

    @Override
    public int getMinBlockX() {
        return base.getMinBlockX();
    }

    @Override
    public int getMinBlockY() {
        return base.getMinBlockY();
    }

    @Override
    public int getMinBlockZ() {
        return base.getMinBlockZ();
    }

    @Override
    public int getMaxBlockX() {
        return base.getMaxBlockX();
    }

    @Override
    public int getMaxBlockY() {
        return base.getMaxBlockY();
    }

    @Override
    public int getMaxBlockZ() {
        return base.getMaxBlockZ();
    }

    @Override
    public ArrayList<VoxelBox> query(int minX, int minZ, int maxX, int maxZ) {
        var removed = new HashSet<VoxelBox>();

        var added = new LinkedHashSet<VoxelBox>();

        var positions = new HashSet<BlockPos>();

        positions.addAll(initialBoxes.keySet());

        positions.addAll(currentBoxes.keySet());

        for (var pos : positions) {
            if (!intersects(pos, minX, minZ, maxX, maxZ))
                continue;

            var initial = initialBoxes.get(pos);

            if (initial != null)
                removed.addAll(initial);

            var current = currentBoxes.get(pos);

            if (current != null)
                for (var box : current)
                    if (box.intersectsXZ(minX, minZ, maxX, maxZ))
                        added.add(box);
        }

        var result = new ArrayList<VoxelBox>();

        for (var box : base.query(minX, minZ, maxX, maxZ))
            if (!removed.contains(box))
                result.add(box);

        result.addAll(added);

        return result;
    }

    private static boolean intersects(BlockPos pos, int minX, int minZ, int maxX, int maxZ) {
        var originX = pos.getX() * 16;

        var originZ = pos.getZ() * 16;

        return originX < maxX && originX + 16 > minX && originZ < maxZ && originZ + 16 > minZ;
    }

    private static HashMap<BlockPos, ArrayList<VoxelBox>> copy(HashMap<BlockPos, ArrayList<VoxelBox>> source) {
        var result = new HashMap<BlockPos, ArrayList<VoxelBox>>();

        for (var entry : source.entrySet())
            result.put(entry.getKey(), new ArrayList<>(entry.getValue()));

        return result;
    }
}
