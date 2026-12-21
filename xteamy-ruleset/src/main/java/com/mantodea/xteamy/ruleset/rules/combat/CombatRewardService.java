package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.ArrayList;

import com.mantodea.minecrpg.engine.progression.ExperienceTrack;

public final class CombatRewardService {
    private CombatRewardService() {}

    public static void shareExperience(int experience, ArrayList<ExperienceTrack> tracks) {
        if (experience < 0)
            throw new IllegalArgumentException("experience cannot be negative");

        if (tracks == null)
            throw new IllegalArgumentException("tracks cannot be null");

        for (var track : tracks) {
            if (track == null)
                throw new IllegalArgumentException("track cannot be null");

            track.addExperience(experience);
        }
    }
}
