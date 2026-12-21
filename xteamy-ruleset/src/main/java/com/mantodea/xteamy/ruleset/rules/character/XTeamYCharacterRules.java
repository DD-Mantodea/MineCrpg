package com.mantodea.xteamy.ruleset.rules.character;

import com.mantodea.minecrpg.common.Localization;

public final class XTeamYCharacterRules {
    public static final String HALF_ELF_ID = "xteamy_ruleset:half_elf";

    private XTeamYCharacterRules() {}

    public static String raceNameFor(String raceId) {
        if (HALF_ELF_ID.equals(raceId) || "minecrpg:half_elf".equals(raceId))
            return Localization.string("xteamy_ruleset.race.half_elf");

        return null;
    }
}
