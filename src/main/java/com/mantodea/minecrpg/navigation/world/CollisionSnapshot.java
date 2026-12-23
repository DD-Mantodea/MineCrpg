package com.mantodea.minecrpg.navigation.world;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Objects;

import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavigationVoxel;

public final class CollisionSnapshot implements CollisionSource {
    private final int minBlockX;

    private final int minBlockY;

    private final int minBlockZ;

    private final int maxBlockX;

    private final int maxBlockY;

    private final int maxBlockZ;

    private final Column[][] columns;

    private CollisionSnapshot(int minBlockX, int minBlockY, int minBlockZ, int maxBlockX, int maxBlockY, int maxBlockZ, Column[][] columns) {
        this.minBlockX = minBlockX;
        this.minBlockY = minBlockY;
        this.minBlockZ = minBlockZ;
        this.maxBlockX = maxBlockX;
        this.maxBlockY = maxBlockY;
        this.maxBlockZ = maxBlockZ;
        this.columns = columns;
    }

    public static Builder builder(int minBlockX, int minBlockY, int minBlockZ, int maxBlockX, int maxBlockY, int maxBlockZ) {
        return new Builder(minBlockX, minBlockY, minBlockZ, maxBlockX, maxBlockY, maxBlockZ);
    }

    @Override
    public int getMinBlockX() {
        return minBlockX;
    }

    @Override
    public int getMinBlockY() {
        return minBlockY;
    }

    @Override
    public int getMinBlockZ() {
        return minBlockZ;
    }

    @Override
    public int getMaxBlockX() {
        return maxBlockX;
    }

    @Override
    public int getMaxBlockY() {
        return maxBlockY;
    }

    @Override
    public int getMaxBlockZ() {
        return maxBlockZ;
    }

    @Override
    public ArrayList<VoxelBox> query(int minX, int minZ, int maxX, int maxZ) {
        var result = new LinkedHashSet<VoxelBox>();

        if (minX >= maxX || minZ >= maxZ)
            return new ArrayList<>();

        var fromBlockX = Math.max(minBlockX, Math.floorDiv(minX, NavigationVoxel.SIZE));

        var toBlockX = Math.min(maxBlockX, Math.floorDiv(maxX - 1, NavigationVoxel.SIZE));

        var fromBlockZ = Math.max(minBlockZ, Math.floorDiv(minZ, NavigationVoxel.SIZE));

        var toBlockZ = Math.min(maxBlockZ, Math.floorDiv(maxZ - 1, NavigationVoxel.SIZE));

        for (var blockX = fromBlockX; blockX <= toBlockX; blockX++) {
            for (var blockZ = fromBlockZ; blockZ <= toBlockZ; blockZ++) {
                var column = columns[blockX - minBlockX][blockZ - minBlockZ];

                if (column == null)
                    continue;

                var originX = blockX * NavigationVoxel.SIZE;

                var originZ = blockZ * NavigationVoxel.SIZE;

                for (var run : column.solidRuns) {
                    var box = new VoxelBox(
                        originX, run.minBlockY() * NavigationVoxel.SIZE, originZ,
                        originX + NavigationVoxel.SIZE, run.maxBlockY() * NavigationVoxel.SIZE, originZ + NavigationVoxel.SIZE
                    );

                    if (box.intersectsXZ(minX, minZ, maxX, maxZ))
                        result.add(box);
                }

                for (var box : column.details)
                    if (box.intersectsXZ(minX, minZ, maxX, maxZ))
                        result.add(box);
            }
        }

        return new ArrayList<>(result);
    }

    public static final class Builder {
        private final int minBlockX;

        private final int minBlockY;

        private final int minBlockZ;

        private final int maxBlockX;

        private final int maxBlockY;

        private final int maxBlockZ;

        private final BuilderColumn[][] columns;

        private Builder(int minBlockX, int minBlockY, int minBlockZ, int maxBlockX, int maxBlockY, int maxBlockZ) {
            if (minBlockX > maxBlockX || minBlockY > maxBlockY || minBlockZ > maxBlockZ)
                throw new IllegalArgumentException("Invalid snapshot block range");

            this.minBlockX = minBlockX;
            this.minBlockY = minBlockY;
            this.minBlockZ = minBlockZ;
            this.maxBlockX = maxBlockX;
            this.maxBlockY = maxBlockY;
            this.maxBlockZ = maxBlockZ;
            this.columns = new BuilderColumn[maxBlockX - minBlockX + 1][maxBlockZ - minBlockZ + 1];
        }

        public void addBlock(int blockX, int blockY, int blockZ, ArrayList<VoxelBox> boxes) {
            Objects.requireNonNull(boxes, "boxes cannot be null.");

            if (blockX < minBlockX || blockX > maxBlockX || blockY < minBlockY || blockY > maxBlockY || blockZ < minBlockZ || blockZ > maxBlockZ)
                throw new IllegalArgumentException("Block is outside the snapshot range");

            if (boxes.isEmpty())
                return;

            var originX = blockX * NavigationVoxel.SIZE;

            var originY = blockY * NavigationVoxel.SIZE;

            var originZ = blockZ * NavigationVoxel.SIZE;

            var fullBlock = new VoxelBox(
                originX, originY, originZ,
                originX + NavigationVoxel.SIZE, originY + NavigationVoxel.SIZE, originZ + NavigationVoxel.SIZE,
                true
            );

            if (boxes.size() == 1 && boxes.get(0).equals(fullBlock)) {
                var column = getOrCreateColumn(blockX, blockZ);

                column.solidBlockYs.add(blockY);

                return;
            }

            for (var box : boxes) {
                var fromColumnX = Math.max(minBlockX, Math.floorDiv(box.minX(), NavigationVoxel.SIZE));

                var toColumnX = Math.min(maxBlockX, Math.floorDiv(box.maxX() - 1, NavigationVoxel.SIZE));

                var fromColumnZ = Math.max(minBlockZ, Math.floorDiv(box.minZ(), NavigationVoxel.SIZE));

                var toColumnZ = Math.min(maxBlockZ, Math.floorDiv(box.maxZ() - 1, NavigationVoxel.SIZE));

                for (var columnX = fromColumnX; columnX <= toColumnX; columnX++)
                    for (var columnZ = fromColumnZ; columnZ <= toColumnZ; columnZ++)
                        getOrCreateColumn(columnX, columnZ).details.add(box);
            }
        }

        private BuilderColumn getOrCreateColumn(int blockX, int blockZ) {
            var column = columns[blockX - minBlockX][blockZ - minBlockZ];

            if (column == null) {
                column = new BuilderColumn();

                columns[blockX - minBlockX][blockZ - minBlockZ] = column;
            }

            return column;
        }

        public CollisionSnapshot build() {
            var resultColumns = new Column[columns.length][columns[0].length];

            for (var x = 0; x < columns.length; x++) {
                for (var z = 0; z < columns[x].length; z++) {
                    var builderColumn = columns[x][z];

                    if (builderColumn == null)
                        continue;

                    builderColumn.solidBlockYs.sort(Integer::compareTo);

                    var runs = new ArrayList<YRun>();

                    for (var blockY : builderColumn.solidBlockYs) {
                        if (!runs.isEmpty()) {
                            var last = runs.get(runs.size() - 1);

                            if (blockY < last.maxBlockY())
                                continue;

                            if (blockY == last.maxBlockY()) {
                                runs.set(runs.size() - 1, new YRun(last.minBlockY(), blockY + 1));

                                continue;
                            }
                        }

                        runs.add(new YRun(blockY, blockY + 1));
                    }

                    resultColumns[x][z] = new Column(runs, builderColumn.details);
                }
            }

            return new CollisionSnapshot(minBlockX, minBlockY, minBlockZ, maxBlockX, maxBlockY, maxBlockZ, resultColumns);
        }
    }

    private static final class BuilderColumn {
        private final ArrayList<Integer> solidBlockYs = new ArrayList<>();

        private final ArrayList<VoxelBox> details = new ArrayList<>();
    }

    private static final class Column {
        private final ArrayList<YRun> solidRuns;

        private final ArrayList<VoxelBox> details;

        private Column(ArrayList<YRun> solidRuns, ArrayList<VoxelBox> details) {
            this.solidRuns = new ArrayList<>(solidRuns);

            this.details = new ArrayList<>(details);
        }
    }

    private record YRun(int minBlockY, int maxBlockY) {}
}

