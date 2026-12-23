package com.mantodea.minecrpg.engine.turn;

import java.util.List;
import java.util.UUID;

public interface TurnSessionProvider {
    TurnSession<?> forPlayer(UUID playerId);

    TurnSession<?> forCharacter(String characterId);

    boolean isActive();

    default List<TurnSession<?>> sessions() {
        return List.of();
    }
}
