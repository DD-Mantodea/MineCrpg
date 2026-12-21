package com.mantodea.minecrpg.engine.action;

public record ActionResult(boolean success, String message) {
    public static ActionResult ok() {
        return new ActionResult(true, "");
    }

    public static ActionResult failed(String message) {
        return new ActionResult(false, message == null ? "" : message);
    }
}
