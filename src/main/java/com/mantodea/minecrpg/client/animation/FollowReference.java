package com.mantodea.minecrpg.client.animation;

import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.Nullable;

/**
 * Captures the driven torso pose before the pack writes and keeps it stable
 * while non-driven parts follow the torso.
 */
public final class FollowReference {
    private final ModelPart torso;

    private final boolean recordsPackPose;

    private boolean captured;

    @Nullable
    private SavedPartPose beforePackWrite;

    float x;
    float y;
    float z;
    float xRot;
    float yRot;
    float zRot;
    float xScale;
    float yScale;
    float zScale;

    FollowReference(ModelPart torso, boolean recordsPackPose) {
        this.torso = torso;
        this.recordsPackPose = recordsPackPose;
    }

    void capture() {
        if (captured)
            return;

        captured = true;
        x = torso.x;
        y = torso.y;
        z = torso.z;
        xRot = torso.xRot;
        yRot = torso.yRot;
        zRot = torso.zRot;
        xScale = torso.xScale;
        yScale = torso.yScale;
        zScale = torso.zScale;
    }

    boolean isCaptured() {
        return captured;
    }

    boolean recordsPackPose() {
        return recordsPackPose;
    }

    boolean recordsPackPoseOf(Object part) {
        return recordsPackPose && captured && part == torso;
    }

    void beginPackWrite() {
        beforePackWrite = SavedPartPose.of(torso);
    }

    void endPackWrite() {
        var before = beforePackWrite;

        if (before == null)
            return;

        if (torso.x != before.x()) x = torso.x;
        if (torso.y != before.y()) y = torso.y;
        if (torso.z != before.z()) z = torso.z;
        if (torso.xRot != before.xRot()) xRot = torso.xRot;
        if (torso.yRot != before.yRot()) yRot = torso.yRot;
        if (torso.zRot != before.zRot()) zRot = torso.zRot;
        if (torso.xScale != before.xScale()) xScale = torso.xScale;
        if (torso.yScale != before.yScale()) yScale = torso.yScale;
        if (torso.zScale != before.zScale()) zScale = torso.zScale;

        before.restore();
        beforePackWrite = null;
    }
}
