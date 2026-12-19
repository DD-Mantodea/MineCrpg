package com.mantodea.minecrpg.client.targeting;

import net.minecraft.world.phys.Vec3;

/**
 * Client-side targeting mode state. The server still validates and executes
 * the chosen action; this only controls selection presentation.
 */
public final class TargetMode {
    public enum Kind {
        NONE,
        SINGLE,
        AOE
    }

    private static Kind kind = Kind.NONE;
    private static double range = 1.5;
    private static double aoeRadius = 2.5;
    private static Vec3 pointerGround;

    private TargetMode() {}

    public static void enterSingle(double attackRange) {
        kind = Kind.SINGLE;
        range = Math.max(0.0, attackRange);
        pointerGround = null;
    }

    public static void enterAoe(double radius) {
        kind = Kind.AOE;
        aoeRadius = Math.max(0.5, radius);
        pointerGround = null;
    }

    public static void cancel() {
        kind = Kind.NONE;
        pointerGround = null;
    }

    public static boolean isActive() {
        return kind != Kind.NONE;
    }

    public static boolean isSingle() {
        return kind == Kind.SINGLE;
    }

    public static boolean isAoe() {
        return kind == Kind.AOE;
    }

    public static Kind kind() {
        return kind;
    }

    public static double range() {
        return range;
    }

    public static double aoeRadius() {
        return aoeRadius;
    }

    public static Vec3 pointerGround() {
        return pointerGround;
    }

    public static void setPointerGround(Vec3 position) {
        pointerGround = position;
    }
}
