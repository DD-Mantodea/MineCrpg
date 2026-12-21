package com.mantodea.minecrpg.engine.turn;

import java.util.UUID;

public interface TurnSessionProvider {
    TurnSession forPlayer(UUID playerId);

    TurnSession forCharacter(String characterId);

    boolean isActive();
}
