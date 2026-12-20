package com.mantodea.minecrpg.engine.character;

import java.util.UUID;

/**
 * Ruleset hook for the fixed character template and race display names.
 * The framework provides the profile storage/formulas; a ruleset addon
 * supplies the campaign-specific values.
 */
public interface CharacterProfileProvider {
    CharacterProfile fixedProfile(UUID playerId, String playerName);

    String raceName(String raceId);
}
