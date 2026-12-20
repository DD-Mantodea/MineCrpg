package com.mantodea.minecrpg.engine.character;

import java.util.UUID;






public interface CharacterProfileProvider {
    CharacterProfile fixedProfile(UUID playerId, String playerName);

    String raceName(String raceId);
}
