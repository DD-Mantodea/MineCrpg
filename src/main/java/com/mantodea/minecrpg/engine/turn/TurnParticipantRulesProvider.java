package com.mantodea.minecrpg.engine.turn;

public interface TurnParticipantRulesProvider {
    double defaultMovement();

    int baseMajorActions();

    int baseMinorActions();
}
