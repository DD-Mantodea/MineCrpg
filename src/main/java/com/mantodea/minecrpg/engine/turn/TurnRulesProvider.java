package com.mantodea.minecrpg.engine.turn;

public interface TurnRulesProvider {
    double defaultMovement();

    int exitCooldownTicks();

    double localTurnRadius();

    int baseMajorActions();

    int baseMinorActions();
}
