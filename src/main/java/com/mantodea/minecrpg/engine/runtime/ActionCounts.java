package com.mantodea.minecrpg.engine.runtime;

public final class ActionCounts {
    private int majorActions;

    private int minorActions;

    public ActionCounts(int majorActions, int minorActions) {
        reset(majorActions, minorActions);
    }

    public boolean canSpend(int majorCost, int minorCost) {
        validateCost(majorCost, minorCost);

        return majorActions >= majorCost && minorActions >= minorCost;
    }

    public boolean spend(int majorCost, int minorCost) {
        validateCost(majorCost, minorCost);

        if (!canSpend(majorCost, minorCost))
            return false;

        majorActions -= majorCost;

        minorActions -= minorCost;

        return true;
    }

    public void add(int majorActions, int minorActions) {
        validateAmount(majorActions, minorActions);

        this.majorActions += majorActions;

        this.minorActions += minorActions;
    }

    public void reset(int majorActions, int minorActions) {
        validateAmount(majorActions, minorActions);

        this.majorActions = majorActions;

        this.minorActions = minorActions;
    }

    public int majorActions() {
        return majorActions;
    }

    public int minorActions() {
        return minorActions;
    }

    private void validateCost(int majorCost, int minorCost) {
        validateAmount(majorCost, minorCost);
    }

    private void validateAmount(int majorAmount, int minorAmount) {
        if (majorAmount < 0 || minorAmount < 0)
            throw new IllegalArgumentException("Action counts cannot be negative");
    }
}
