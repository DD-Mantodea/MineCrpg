package com.mantodea.minecrpg.engine.combat;

import java.util.Objects;
import java.util.random.RandomGenerator;

import com.mantodea.minecrpg.engine.runtime.ActionCounts;
import com.mantodea.minecrpg.engine.status.StatusTracker;

public final class CombatantState {
    private static final int DYING_CHECK_DC = 12;

    private final String id;

    private final CombatSide side;

    private final int agility;

    private final int baseMajorActions;

    private final int baseMinorActions;

    private final int willModifier;

    private int hp;

    private final int maxHp;

    private int ac;

    private final ActionCounts actionCounts;

    private final int baseMovement;

    private final MovementBudget movementBudget;

    private final StatusTracker statuses = new StatusTracker();

    private boolean dying;

    private boolean unconscious;

    private boolean dead;

    private int failedDyingChecks;

    public CombatantState(
        String id,
        CombatSide side,
        int agility,
        int maxHp,
        int ac,
        int baseMajorActions,
        int baseMinorActions
    ) {
        this(id, side, agility, maxHp, ac, baseMajorActions, baseMinorActions, 0);
    }

    public CombatantState(
        String id,
        CombatSide side,
        int agility,
        int maxHp,
        int ac,
        int baseMajorActions,
        int baseMinorActions,
        int willModifier
    ) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("id cannot be blank");

        Objects.requireNonNull(side, "side cannot be null");

        if (maxHp <= 0)
            throw new IllegalArgumentException("maxHp must be positive");

        this.id = id;

        this.side = side;

        this.agility = agility;

        this.maxHp = maxHp;

        this.hp = maxHp;

        this.ac = ac;

        this.baseMajorActions = baseMajorActions;

        this.baseMinorActions = baseMinorActions;

        this.willModifier = willModifier;

        this.actionCounts = new ActionCounts(baseMajorActions, baseMinorActions);

        this.baseMovement = 6;

        this.movementBudget = new MovementBudget(baseMovement);
    }

    public String id() {
        return id;
    }

    public CombatSide side() {
        return side;
    }

    public int agility() {
        return agility;
    }

    public int hp() {
        return hp;
    }

    public int maxHp() {
        return maxHp;
    }

    public int ac() {
        return ac;
    }

    public ActionCounts actionCounts() {
        return actionCounts;
    }

    public MovementBudget movementBudget() {
        return movementBudget;
    }

    public int baseMovement() {
        return baseMovement;
    }

    public StatusTracker statuses() {
        return statuses;
    }

    public boolean isDying() {
        return dying;
    }

    public boolean isUnconscious() {
        return unconscious;
    }

    public boolean isDead() {
        return dead;
    }

    public int failedDyingChecks() {
        return failedDyingChecks;
    }

    public boolean canAct() {
        return !dead && !unconscious && !dying;
    }

    public boolean canTakeTurn() {
        return !dead && !unconscious;
    }

    public void startTurn() {
        if (!canTakeTurn())
            return;

        actionCounts.reset(baseMajorActions, baseMinorActions);
        movementBudget.reset();
    }

    public void startRound() {
        statuses.tickRoundStart();
    }

    public void rest() {
        statuses.rest();
    }

    public void applyDamage(int amount) {
        if (amount < 0)
            throw new IllegalArgumentException("damage cannot be negative");

        if (amount == 0 || dead)
            return;

        hp = Math.max(0, hp - amount);

        if (hp == 0)
            markDying();
    }

    public void markUnconscious() {
        if (dead)
            return;

        hp = 0;

        unconscious = true;

        dying = false;
    }

    public void markDying() {
        if (dead || unconscious)
            return;

        hp = 0;

        dying = true;
    }

    public void markDead() {
        hp = 0;

        dead = true;

        dying = false;

        unconscious = false;
    }

    public void revive(int hp) {
        if (hp <= 0)
            throw new IllegalArgumentException("hp must be positive");

        dead = false;

        unconscious = false;

        dying = false;

        failedDyingChecks = 0;

        this.hp = Math.min(maxHp, hp);
    }

    public boolean rollDyingCheck(RandomGenerator random) {
        if (!dying)
            return false;

        Objects.requireNonNull(random, "random cannot be null");

        var roll = random.nextInt(20) + 1;

        var success = roll + willModifier >= DYING_CHECK_DC;

        recordDyingCheck(success);

        return success;
    }

    public void recordDyingCheck(boolean success) {
        if (!success)
            failedDyingChecks++;

        if (failedDyingChecks >= 2)
            markDead();
    }
}
