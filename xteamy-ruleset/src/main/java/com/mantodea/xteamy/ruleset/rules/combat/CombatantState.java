package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntConsumer;
import java.util.random.RandomGenerator;

import com.mantodea.minecrpg.engine.action.ActionResource;
import com.mantodea.minecrpg.engine.runtime.ActionCounts;
import com.mantodea.minecrpg.engine.status.StatusTracker;
import com.mantodea.minecrpg.engine.turn.TurnParticipantState;
import com.mantodea.minecrpg.engine.turn.TurnRules;

import net.minecraft.resources.ResourceLocation;

public final class CombatantState extends TurnParticipantState {
    private static final int DYING_CHECK_DC = 12;

    private final CombatSide side;

    private final int agility;

    private final int willModifier;

    private int hp;

    private final int maxHp;

    private int ac;

    private final StatusTracker statuses = new StatusTracker();

    private Map<ResourceLocation, ActionResource> resources = new HashMap<>();

    private boolean dying;

    private boolean unconscious;

    private boolean dead;

    private int failedDyingChecks;

    private IntConsumer damageListener = amount -> {};

    private Runnable deathListener = () -> {};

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
        super(id, TurnRules.defaultMovement(), baseMajorActions, baseMinorActions);

        Objects.requireNonNull(side, "side cannot be null");

        if (maxHp <= 0)
            throw new IllegalArgumentException("maxHp must be positive");

        this.side = side;

        this.agility = agility;

        this.maxHp = maxHp;

        this.hp = maxHp;

        this.ac = ac;

        this.willModifier = willModifier;
    }

    public String id() {
        return characterId();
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
        return super.actionCounts();
    }

    public StatusTracker statuses() {
        return statuses;
    }

    public void setDamageListener(IntConsumer listener) {
        damageListener = listener == null ? amount -> {} : listener;
    }

    public void setDeathListener(Runnable listener) {
        deathListener = listener == null ? () -> {} : listener;
    }

    public Map<ResourceLocation, ActionResource> resources() {
        return Collections.unmodifiableMap(resources);
    }

    void bindResources(Map<ResourceLocation, ? extends ActionResource> resources) {
        Objects.requireNonNull(resources, "resources cannot be null");

        this.resources = new HashMap<>();

        this.resources.putAll(resources);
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

        beginTurn();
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
        damageListener.accept(amount);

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
        if (dead)
            return;

        hp = 0;

        dead = true;

        dying = false;

        unconscious = false;
        deathListener.run();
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
