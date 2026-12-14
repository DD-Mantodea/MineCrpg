package com.mantodea.minecrpg.navigation.world;

import java.util.ArrayList;

public final class OverlayCollision implements CollisionSource {
    private final CollisionSource base;

    private final ArrayList<VoxelBox> extra;

    public OverlayCollision(CollisionSource base, ArrayList<VoxelBox> extra) {
        this.base = base;

        this.extra = new ArrayList<>(extra);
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
        var result = base.query(minX, minZ, maxX, maxZ);

        for (var box : extra)
            if (box.intersectsXZ(minX, minZ, maxX, maxZ))
                result.add(box);

        return result;
    }
}
