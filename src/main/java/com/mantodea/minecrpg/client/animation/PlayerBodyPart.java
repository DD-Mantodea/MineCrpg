package com.mantodea.minecrpg.client.animation;

import org.jetbrains.annotations.Nullable;

public enum PlayerBodyPart {
    HEAD("head"),
    TORSO("body"),
    LEFT_ARM("leftArm"),
    RIGHT_ARM("rightArm"),
    LEFT_LEG("leftLeg"),
    RIGHT_LEG("rightLeg");

    private static final PlayerBodyPart[] VALUES = values();

    private final String animatorPartName;

    PlayerBodyPart(String animatorPartName) {
        this.animatorPartName = animatorPartName;
    }

    public boolean isLeg() {
        return this == LEFT_LEG || this == RIGHT_LEG;
    }

    @Nullable
    public static PlayerBodyPart byAnimatorPartName(String name) {
        for (var part : VALUES) {
            if (part.animatorPartName.equals(name))
                return part;
        }

        return null;
    }
}
