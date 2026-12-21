package com.mantodea.minecrpg.engine.action;

public class ActionResult {
    private final boolean success;

    private final String message;

    public ActionResult(boolean success, String message) {
        this.success = success;
        this.message = message == null ? "" : message;
    }

    public boolean success() {
        return success;
    }

    public String message() {
        return message;
    }

    public static ActionResult ok() {
        return new ActionResult(true, "");
    }

    public static ActionResult failed(String message) {
        return new ActionResult(false, message);
    }
}
