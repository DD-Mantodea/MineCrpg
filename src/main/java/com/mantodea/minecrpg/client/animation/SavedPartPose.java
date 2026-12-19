package com.mantodea.minecrpg.client.animation;

import net.minecraft.client.model.geom.ModelPart;

public record SavedPartPose(
    ModelPart part,
    float x,
    float y,
    float z,
    float xRot,
    float yRot,
    float zRot,
    float xScale,
    float yScale,
    float zScale
) {
    public static SavedPartPose of(ModelPart part) {
        return new SavedPartPose(
            part,
            part.x, part.y, part.z,
            part.xRot, part.yRot, part.zRot,
            part.xScale, part.yScale, part.zScale
        );
    }

    public void restore() {
        part.x = x;
        part.y = y;
        part.z = z;
        part.xRot = xRot;
        part.yRot = yRot;
        part.zRot = zRot;
        part.xScale = xScale;
        part.yScale = yScale;
        part.zScale = zScale;
    }
}
