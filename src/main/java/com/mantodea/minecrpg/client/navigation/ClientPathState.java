package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;
import java.util.Optional;

import com.mantodea.minecrpg.navigation.query.Path3D;

import net.minecraft.world.phys.Vec3;

public final class ClientPathState {
    private static final double PATH_OFFSET = 0.025;

    private Path3D path;

    private boolean serverIssued;

    private long revision;

    private ArrayList<Vec3> points = new ArrayList<>();

    private int trimOffset;

    private Path3D previewPath;

    private long previewRevision;

    private ArrayList<Vec3> previewPoints = new ArrayList<>();

    public void applyPreview(Path3D path) {
        previewPath = path;
        previewRevision++;
        previewPoints.clear();

        for (var point : path.points())
            previewPoints.add(new Vec3(point.x() / 16.0, point.y() / 16.0 + PATH_OFFSET, point.z() / 16.0));
    }

    public void clearPreview() {
        previewPath = null;
        previewRevision++;
        previewPoints.clear();
    }

    public long getPreviewRevision() {
        return previewRevision;
    }

    public Optional<Path3D> getPreviewPath() {
        return Optional.ofNullable(previewPath);
    }

    public ArrayList<Vec3> getPreviewDisplayPoints(Vec3 playerPosition) {
        var result = new ArrayList<Vec3>();

        if (previewPoints.isEmpty())
            return result;

        if (playerPosition != null) {
            var current = new Vec3(playerPosition.x, playerPosition.y + PATH_OFFSET, playerPosition.z);

            if (current.distanceToSqr(previewPoints.get(0)) > 1.0E-6)
                result.add(current);
        }

        result.addAll(previewPoints);
        return result;
    }

    public boolean isServerIssued() {
        return serverIssued;
    }

    public void applyServerPath(Path3D path) {
        apply(path);
        serverIssued = true;
    }

    public void apply(Path3D path) {
        this.path = path;
        serverIssued = false;

        revision++;

        trimOffset = 0;

        points.clear();

        for (var point : path.points())
            points.add(new Vec3(point.x() / 16.0, point.y() / 16.0 + PATH_OFFSET, point.z() / 16.0));
    }

    public void clearPath() {
        path = null;
        serverIssued = false;

        revision++;

        trimOffset = 0;

        points.clear();
    }

    public void clear() {
        clearPath();
        clearPreview();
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
