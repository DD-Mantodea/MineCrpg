package com.mantodea.minecrpg.engine.action;

/**
 * Result contract between action execution and presentation layers.
 */
public record ActionResult(
    boolean success,
    boolean hit,
    int damage,
    String message
) {
    public static ActionResult failed(String message) {
        return new ActionResult(false, false, 0, message);
    }

    public static ActionResult missed() {
        return new ActionResult(true, false, 0, "Missed");
    }

    public static ActionResult hit(int damage) {
        return new ActionResult(true, true, Math.max(0, damage), "Hit");
    }
}
