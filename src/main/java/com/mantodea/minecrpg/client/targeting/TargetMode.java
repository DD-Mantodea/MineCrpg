package com.mantodea.minecrpg.client.targeting;

import com.mantodea.minecrpg.engine.action.area.ActionArea;
import com.mantodea.minecrpg.engine.turn.TurnClientStateStore;

import net.minecraft.world.phys.Vec3;

public final class TargetMode {
    public enum Kind {
        NONE,
        SINGLE,
        AOE
    }

    private static Kind kind = Kind.NONE;
    private static double range = 1.5;
    private static ActionArea area;
    private static Vec3 pointerGround;

    private TargetMode() {}

    public static void enterSingle(double attackRange) {
        if (!canEnter())
            return;

        kind = Kind.SINGLE;
        range = Math.max(0.0, attackRange);
        area = null;
        pointerGround = null;
    }

    public static void enterArea(ActionArea actionArea, double attackRange) {
        if (!canEnter() || actionArea == null)
            return;

        kind = Kind.AOE;
        range = Math.max(0.0, attackRange);
        area = actionArea;
        pointerGround = null;
    }

    private static boolean canEnter() {
        return !TurnClientStateStore.isTurnModeActive() || TurnClientStateStore.isLocalPlayerTurn();
    }

    public static void cancel() {
        kind = Kind.NONE;
        area = null;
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

    public static ActionArea area() {
        return area;
    }

    public static Vec3 pointerGround() {
        return pointerGround;
    }

    public static void setPointerGround(Vec3 position) {
        pointerGround = position;
    }
}
