package com.mantodea.minecrpg.engine.turn;

public interface TurnModeConfigProvider {
    int exitCooldownTicks();

    double localTurnRadius();
}
