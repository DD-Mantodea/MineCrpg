package com.mantodea.xteamy.ruleset.rules.character;

import java.util.UUID;

import com.mantodea.minecrpg.common.Localization;
import com.mantodea.minecrpg.engine.character.CharacterProfile;
import com.mantodea.minecrpg.engine.character.CharacterProfileProvider;
import com.mantodea.minecrpg.engine.character.CharacterProfileProviders;

public final class XTeamYCharacterRules implements CharacterProfileProvider {
    public static final String HALF_ELF_ID = "xteamy_ruleset:half_elf";

    private XTeamYCharacterRules() {}

    public static void register() {
        CharacterProfileProviders.register(new XTeamYCharacterRules());
    }

    @Override
    public CharacterProfile fixedProfile(UUID playerId, String playerName) {
        var profile = new CharacterProfile();
        profile.playerId = playerId;
        profile.name = playerName;
        profile.raceId = HALF_ELF_ID;
        profile.level = 3;
        profile.body = 4;
        profile.agility = 3;
        profile.mind = 3;
        profile.will = 4;
        profile.defense = 18;
        return profile;
    }

    @Override
    public String raceName(String raceId) {
        if (HALF_ELF_ID.equals(raceId) || "minecrpg:half_elf".equals(raceId))
            return Localization.string("xteamy_ruleset.race.half_elf");

        return null;
    }
}
