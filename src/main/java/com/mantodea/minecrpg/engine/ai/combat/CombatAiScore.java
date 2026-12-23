package com.mantodea.minecrpg.engine.ai.combat;

public final class CombatAiScore {
    public static final double INVALID_SCORE = -1000.0;

    private double actionFinalScore;
    private double positionFinalScore;
    private double movementFinalScore;
    private double scoreMultiplier = 1.0;
    private double scorePenalty;
    private double finalScore = INVALID_SCORE;

    public CombatAiScore(double actionFinalScore, double positionFinalScore, double movementFinalScore) {
        this.actionFinalScore = actionFinalScore;
        this.positionFinalScore = positionFinalScore;
        this.movementFinalScore = movementFinalScore;
    }

    public double actionFinalScore() {
        return actionFinalScore;
    }

    public double positionFinalScore() {
        return positionFinalScore;
    }

    public double movementFinalScore() {
        return movementFinalScore;
    }

    public double scoreMultiplier() {
        return scoreMultiplier;
    }

    public void setScoreMultiplier(double value) {
        scoreMultiplier = value;
    }

    public double scorePenalty() {
        return scorePenalty;
    }

    public void setScorePenalty(double value) {
        scorePenalty = value;
    }

    public double aggregate() {
        return actionFinalScore + positionFinalScore * 0.1 + movementFinalScore * 0.1;
    }

    public double finalScore() {
        return finalScore;
    }

    public void finish(boolean valid) {
        finalScore = valid
            ? aggregate() * scoreMultiplier - scorePenalty
            : INVALID_SCORE;
    }

    public static CombatAiScore score(
        CombatActionRuntime runtime,
        CombatActionTarget target,
        CombatAiArchetype archetype,
        double distance
    ) {
        var descriptor = runtime.descriptor();
        var range = descriptor.range();
        var inRange = distance <= range;
        var actionScore = runtime.expectedDamage()
            * archetype.weight(CombatAiArchetype.DAMAGE, 1.0);
        var lowHealth = (1.0 - target.healthRatio())
            * archetype.weight(CombatAiArchetype.FOCUS_LOW_HEALTH, 0.5);
        var positionScore = (inRange ? range : 0.0)
            * archetype.weight(CombatAiArchetype.RANGE_BONUS, 0.25);
        var movementScore = -distance
            * archetype.weight(CombatAiArchetype.DISTANCE, 0.15);
        var score = new CombatAiScore(actionScore + lowHealth, positionScore, movementScore);
        score.finish(true);
        return score;
    }
}
