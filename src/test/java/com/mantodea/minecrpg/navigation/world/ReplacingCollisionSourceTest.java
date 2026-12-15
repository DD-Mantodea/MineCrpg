package com.mantodea.minecrpg.navigation.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;

import org.junit.jupiter.api.Test;

import net.minecraft.core.BlockPos;

class ReplacingCollisionSourceTest {
    @Test
    void replacesInitialBlockBoxesWithCurrentBoxes() {
        var initialBox = new VoxelBox(0, 0, 0, 8, 16, 16, false);

        var currentBox = new VoxelBox(8, 0, 0, 16, 16, 16, false);

        var builder = CollisionSnapshot.builder(0, 0, 0, 0, 0, 0);

        builder.addBlock(0, 0, 0, new ArrayList<>(java.util.List.of(initialBox)));

        var snapshot = builder.build();

        var pos = new BlockPos(0, 0, 0);

        var initial = new HashMap<BlockPos, ArrayList<VoxelBox>>();

        initial.put(pos, new ArrayList<>(java.util.List.of(initialBox)));

        var current = new HashMap<BlockPos, ArrayList<VoxelBox>>();

        current.put(pos, new ArrayList<>(java.util.List.of(currentBox)));

        var source = new ReplacingCollisionSource(snapshot, initial, current);

        var result = source.query(0, 0, 16, 16);

        assertEquals(1, result.size());

        assertTrue(result.contains(currentBox));

        assertFalse(result.contains(initialBox));
    }

    @Test
    void openStateRemovesInitialDoorBlocks() {
        var initialBox = new VoxelBox(0, 0, 0, 4, 16, 16, false);

        var builder = CollisionSnapshot.builder(0, 0, 0, 0, 0, 0);

        builder.addBlock(0, 0, 0, new ArrayList<>(java.util.List.of(initialBox)));

        var snapshot = builder.build();

        var pos = new BlockPos(0, 0, 0);

        var initial = new HashMap<BlockPos, ArrayList<VoxelBox>>();

        initial.put(pos, new ArrayList<>(java.util.List.of(initialBox)));

        var current = new HashMap<BlockPos, ArrayList<VoxelBox>>();

        current.put(pos, new ArrayList<>());

        var source = new ReplacingCollisionSource(snapshot, initial, current);

        assertTrue(source.query(0, 0, 16, 16).isEmpty());
    }
}
