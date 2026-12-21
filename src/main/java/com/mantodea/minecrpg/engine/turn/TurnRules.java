package com.mantodea.minecrpg.engine.turn;

public final class TurnRules {
    private static volatile TurnParticipantRulesProvider participantProvider;

    private static volatile TurnModeConfigProvider modeProvider;

    private TurnRules() {}

    public static void register(TurnParticipantRulesProvider value) {
        if (value == null)
            throw new IllegalArgumentException("turn participant rules provider is required");

        if (participantProvider != null)
            throw new IllegalStateException("turn participant rules provider is already registered");

        participantProvider = value;
    }

    public static void registerMode(TurnModeConfigProvider value) {
        if (value == null)
            throw new IllegalArgumentException("turn mode config provider is required");

        if (modeProvider != null)
            throw new IllegalStateException("turn mode config provider is already registered");

        modeProvider = value;
    }

    public static TurnParticipantRulesProvider participantProvider() {
        var value = participantProvider;

        if (value == null)
            throw new IllegalStateException("turn participant rules provider is not registered");

        return value;
    }

    public static TurnModeConfigProvider modeProvider() {
        var value = modeProvider;

        if (value == null)
            throw new IllegalStateException("turn mode config provider is not registered");

        return value;
    }

    public static double defaultMovement() {
        return participantProvider().defaultMovement();
    }

    public static int exitCooldownTicks() {
        return modeProvider().exitCooldownTicks();
    }

    public static double localTurnRadius() {
        return modeProvider().localTurnRadius();
    }

    public static int baseMajorActions() {
        return participantProvider().baseMajorActions();
    }

    public static int baseMinorActions() {
        return participantProvider().baseMinorActions();
    }
}
