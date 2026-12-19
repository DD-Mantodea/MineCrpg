package com.mantodea.minecrpg.engine.action;

import java.util.List;

import com.mantodea.minecrpg.engine.combat.DamageSegment;

/**
 * Result contract between action execution and presentation layers.
 */
public record ActionResult(
    boolean success,
    boolean hit,
    int damage,
    String message,
    List<DamageSegment> damageSegments
) {
    public ActionResult {
        damageSegments = damageSegments == null ? List.of() : List.copyOf(damageSegments);
    }

    public ActionResult(boolean success, boolean hit, int damage, String message) {
        this(success, hit, damage, message, List.of());
    }

    public static ActionResult failed(String message) {
        return new ActionResult(false, false, 0, message, List.of());
    }

    public static ActionResult missed() {
        return new ActionResult(true, false, 0, "Missed", List.of());
    }

    public static ActionResult hit(int damage) {
        return hit(damage, List.of(new DamageSegment(Math.max(0, damage), "physical")));
    }

    public static ActionResult hit(int damage, List<DamageSegment> segments) {
        return new ActionResult(true, true, Math.max(0, damage), "Hit", segments);
    }
}
