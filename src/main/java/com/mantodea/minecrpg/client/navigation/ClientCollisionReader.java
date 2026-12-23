package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavigationVoxel;
import com.mantodea.minecrpg.navigation.world.CollisionSnapshot;
import com.mantodea.minecrpg.navigation.world.VoxelBox;
import com.mantodea.minecrpg.specialpath.SpecialPathBlock;
import com.mantodea.minecrpg.specialpath.SpecialNavigationRegistry;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;

public final class ClientCollisionReader {
    private static final long DEFAULT_BUDGET_NANOS = 5_000_000L;

    private final long budgetNanos;

    private ClientLevel level;

    private int minBlockX;

    private int minBlockY;

    private int minBlockZ;

    private int maxBlockX;

    private int maxBlockY;

    private int maxBlockZ;

    private int currentX;

    private int currentY;

    private int currentZ;

    private CollisionSnapshot.Builder builder;

    private boolean active;

    private final HashMap<BlockPos, ArrayList<VoxelBox>> dynamicBlockBoxes = new HashMap<>();

    private final ArrayList<SpecialPathBlock> specialPathBlocks = new ArrayList<>();

    public ClientCollisionReader() {
        this(DEFAULT_BUDGET_NANOS);
    }

    public ClientCollisionReader(long budgetNanos) {
        if (budgetNanos <= 0)
            throw new IllegalArgumentException("budgetNanos must be positive");

        this.budgetNanos = budgetNanos;
    }

    public void start(ClientLevel level, BlockPos min, BlockPos max) {
        Objects.requireNonNull(level, "level cannot be null.");

        Objects.requireNonNull(min, "min cannot be null.");

        Objects.requireNonNull(max, "max cannot be null.");

        if (min.getX() > max.getX() || min.getY() > max.getY() || min.getZ() > max.getZ())
            throw new IllegalArgumentException("Invalid scan range");

        this.level = level;
        minBlockX = min.getX();
        minBlockY = min.getY();
        minBlockZ = min.getZ();
        maxBlockX = max.getX();
        maxBlockY = max.getY();
        maxBlockZ = max.getZ();
        currentX = minBlockX;
        currentY = minBlockY;
        currentZ = minBlockZ;
        builder = CollisionSnapshot.builder(minBlockX, minBlockY, minBlockZ, maxBlockX, maxBlockY, maxBlockZ);
        dynamicBlockBoxes.clear();
        specialPathBlocks.clear();
        active = true;
    }

    public HashMap<BlockPos, ArrayList<VoxelBox>> getDynamicBlockBoxes() {
        var result = new HashMap<BlockPos, ArrayList<VoxelBox>>();

        for (var entry : dynamicBlockBoxes.entrySet())
            result.put(entry.getKey(), new ArrayList<>(entry.getValue()));

        return result;
    }

    public ArrayList<SpecialPathBlock> getSpecialPathBlocks() {
        return new ArrayList<>(specialPathBlocks);
    }

    public Optional<CollisionSnapshot> tick() {
        if (!active)
            return Optional.empty();

        var deadline = System.nanoTime() + budgetNanos;

        var finished = false;

        while (active) {
            readBlock(currentX, currentY, currentZ);

            advanceCursor();

            if (!active) {
                finished = true;

                break;
            }

            if (System.nanoTime() >= deadline)
                break;
        }

        if (!finished)
            return Optional.empty();

        var snapshot = builder.build();

        clearState();

        return Optional.of(snapshot);
    }

    public void cancel() {
        clearState();
    }

    public boolean isActive() {
        return active;
    }

    private void advanceCursor() {
        currentY++;

        if (currentY <= maxBlockY)
            return;

        currentY = minBlockY;

        currentZ++;

        if (currentZ <= maxBlockZ)
            return;

        currentZ = minBlockZ;

        currentX++;

        if (currentX > maxBlockX)
            active = false;
    }

    private void readBlock(int blockX, int blockY, int blockZ) {
        var pos = new BlockPos(blockX, blockY, blockZ);

        var state = level.getBlockState(pos);

        if (SpecialNavigationRegistry.find(state) != null)
            specialPathBlocks.add(new SpecialPathBlock(pos.immutable(), state));

        var stateful = state.getBlock() instanceof DoorBlock || state.getBlock() instanceof FenceGateBlock || state.getBlock() instanceof TrapDoorBlock;

        if (state.isAir() && !stateful)
            return;

        var shape = state.getCollisionShape(level, pos);

        var boxes = new ArrayList<VoxelBox>();

        for (var aabb : shape.toAabbs()) {
            var minX = NavigationVoxel.floorToVoxel(blockX + aabb.minX);

            var minY = NavigationVoxel.floorToVoxel(blockY + aabb.minY);

            var minZ = NavigationVoxel.floorToVoxel(blockZ + aabb.minZ);

            var maxX = NavigationVoxel.ceilToVoxel(blockX + aabb.maxX);

            var maxY = NavigationVoxel.ceilToVoxel(blockY + aabb.maxY);

            var maxZ = NavigationVoxel.ceilToVoxel(blockZ + aabb.maxZ);

            if (minX >= maxX || minY >= maxY || minZ >= maxZ)
                continue;

            boxes.add(new VoxelBox(minX, minY, minZ, maxX, maxY, maxZ, !stateful));
        }

        if (stateful)
            dynamicBlockBoxes.put(pos.immutable(), new ArrayList<>(boxes));

        if (!boxes.isEmpty())
            builder.addBlock(blockX, blockY, blockZ, boxes);
    }

    private void clearState() {
        active = false;

        level = null;

        builder = null;
    }
}

