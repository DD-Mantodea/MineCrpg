package com.mantodea.minecrpg.engine.turn;

import com.mantodea.minecrpg.engine.runtime.ActionCounts;

/**
 * Per-turn resources only. Character HP, AC, status and identity live in the
 * character object, not here.
 */
public final class TurnParticipantState {
    private static final double MOVEMENT_EPSILON = 0.25;

    private final String characterId;

    private final double baseMovement;

    private final int baseMajorActions;

    private final int baseMinorActions;

    private final ActionCounts actions;

    private double movementRemaining;

    private boolean ended;

    public TurnParticipantState(
        String characterId,
        double baseMovement,
        int baseMajorActions,
        int baseMinorActions
    ) {
        if (characterId == null || characterId.isBlank())
            throw new IllegalArgumentException("Character id cannot be blank");
        if (baseMovement < 0.0)
            throw new IllegalArgumentException("Base movement cannot be negative");
        if (baseMajorActions < 0 || baseMinorActions < 0)
            throw new IllegalArgumentException("Base actions cannot be negative");

        this.characterId = characterId;
        this.baseMovement = baseMovement;
        this.baseMajorActions = baseMajorActions;
        this.baseMinorActions = baseMinorActions;
        this.actions = new ActionCounts(baseMajorActions, baseMinorActions);
        this.movementRemaining = normalize(baseMovement);
    }

    public String characterId() {
        return characterId;
    }

    public double movementRemaining() {
        return movementRemaining;
    }

    public int majorActions() {
        return actions.majorActions();
    }

    public int minorActions() {
        return actions.minorActions();
    }

    public boolean ended() {
        return ended;
    }

    public boolean canSpendAction(int majorCost, int minorCost) {
        return actions.canSpend(majorCost, minorCost);
    }

    public boolean spendAction(int majorCost, int minorCost) {
        return actions.spend(majorCost, minorCost);
    }

    public boolean spendMovement(double cost) {
        if (cost < 0.0)
            return false;

        if (movementRemaining + 1.0E-6 < cost) {
            movementRemaining = 0.0;
            return false;
        }

        movementRemaining = normalize(movementRemaining - cost);
        return true;
    }

    public void beginTurn() {
        actions.reset(baseMajorActions, baseMinorActions);
        movementRemaining = normalize(baseMovement);
        ended = false;
    }

    public void markEnded() {
        ended = true;
    }

    private static double normalize(double value) {
        return value <= MOVEMENT_EPSILON ? 0.0 : Math.max(0.0, value);
    }
}
