package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;
import java.util.Optional;

import com.mantodea.minecrpg.navigation.query.Path3D;

import net.minecraft.world.phys.Vec3;

public final class ClientPathState {
    private static final double PATH_OFFSET = 0.025;

    private Path3D path;

    private long revision;

    private ArrayList<Vec3> points = new ArrayList<>();

    private int trimOffset;

    public void apply(Path3D path) {
        this.path = path;

        revision++;

        trimOffset = 0;

        points.clear();

        for (var point : path.points())
            points.add(new Vec3(point.x() / 16.0, point.y() / 16.0 + PATH_OFFSET, point.z() / 16.0));
    }

    public void clear() {
        path = null;

        revision++;

        trimOffset = 0;

        points.clear();
    }

    public Optional<Path3D> getPath() {
        return Optional.ofNullable(path);
    }

    public long getRevision() {
        return revision;
    }

    public void trimTo(int absoluteIndex) {
        var remove = absoluteIndex - trimOffset;

        if (remove <= 0)
            return;

        if (remove >= points.size()) {
            points.clear();

            trimOffset = absoluteIndex;

            return;
        }

        points = new ArrayList<>(points.subList(remove, points.size()));

        trimOffset = absoluteIndex;
    }

    public ArrayList<Vec3> getDisplayPoints(Vec3 playerPosition) {
        var result = new ArrayList<Vec3>();

        if (points.isEmpty())
            return result;

        if (playerPosition != null) {
            var current = new Vec3(playerPosition.x, playerPosition.y + PATH_OFFSET, playerPosition.z);

            if (current.distanceToSqr(points.get(0)) > 1.0E-6)
                result.add(current);
        }

        result.addAll(points);

        return result;
    }
}
