package com.mantodea.xteamy.ruleset.rules.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.progression.ExperienceTrack;

class CombatRewardServiceTest {
    @Test
    void sharesExperienceWithEveryPartyTrackWithoutAutoLeveling() {
        var first = new ExperienceTrack(new ArrayList<>(List.of(50, 100)));

        var second = new ExperienceTrack(new ArrayList<>(List.of(50, 100)));

        var tracks = new ArrayList<ExperienceTrack>();

        tracks.add(first);

        tracks.add(second);

        CombatRewardService.shareExperience(60, tracks);

        assertEquals(60, first.experience());

        assertEquals(60, second.experience());

        assertEquals(1, first.level());

        assertEquals(1, second.level());
    }

    @Test
    void emptyTrackListIsAllowed() {
        CombatRewardService.shareExperience(0, new ArrayList<>());
    }
}
