package com.mantodea.xteamy.ruleset.rules.action;

import java.util.List;

import com.mantodea.minecrpg.engine.action.ActionResult;
import com.mantodea.minecrpg.engine.damage.DamageSegment;

public final class XTeamYActionResult extends ActionResult {
    private final boolean hit;

    private final int damage;

    private final List<DamageSegment> damageSegments;

    public XTeamYActionResult(boolean success, boolean hit, int damage, String message, List<DamageSegment> damageSegments) {
        super(success, message);
        this.hit = hit;
        this.damage = damage;
        this.damageSegments = damageSegments == null ? List.of() : List.copyOf(damageSegments);
    }

    public XTeamYActionResult(boolean success, boolean hit, int damage, String message) {
        this(success, hit, damage, message, List.of());
    }

    public boolean hit() {
        return hit;
    }

    public int damage() {
        return damage;
    }

    public List<DamageSegment> damageSegments() {
        return damageSegments;
    }

    public static XTeamYActionResult failed(String message) {
        return new XTeamYActionResult(false, false, 0, message, List.of());
    }

    public static XTeamYActionResult missed() {
        return new XTeamYActionResult(true, false, 0, "Missed", List.of());
    }

    public static XTeamYActionResult hit(int damage) {
        return hit(damage, List.of(new DamageSegment(Math.max(0, damage), "physical")));
    }

    public static XTeamYActionResult hit(int damage, List<DamageSegment> segments) {
        return new XTeamYActionResult(true, true, Math.max(0, damage), "Hit", segments);
    }
}
