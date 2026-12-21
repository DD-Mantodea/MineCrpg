package com.mantodea.minecrpg.engine.turn;

public interface TurnClientState {
    boolean isTurnModeActive();

    boolean isLocalPlayerTurn();

    double remainingMovement();

    default void reset() {}
}
