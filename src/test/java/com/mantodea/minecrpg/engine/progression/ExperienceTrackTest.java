package com.mantodea.minecrpg.engine.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ExperienceTrackTest {
    @Test
    void experienceDoesNotLevelUpAutomatically() {
        var track = new ExperienceTrack(costs());

        track.addExperience(60);

        assertEquals(1, track.level());

        assertTrue(track.canLevelUp());

        assertTrue(track.levelUp());

        assertEquals(2, track.level());

        assertEquals(10, track.experience());
    }

    @Test
    void levelUpConsumesTheCurrentThreshold() {
        var track = new ExperienceTrack(costs());

        track.addExperience(150);

        assertTrue(track.levelUp());

        assertEquals(100, track.experience());

        assertTrue(track.levelUp());

        assertEquals(0, track.experience());

        assertEquals(3, track.level());
    }

    @Test
    void stopsAtMaximumLevel() {
        var track = new ExperienceTrack(costs());

        track.addExperience(1500);

        while (track.canLevelUp())
            track.levelUp();

        assertEquals(track.maxLevel(), track.level());

        assertEquals(0, track.nextLevelCost());

        assertFalse(track.canLevelUp());
    }

    @Test
    void rejectsNegativeExperience() {
        var track = new ExperienceTrack(costs());

        assertThrows(IllegalArgumentException.class, () -> track.addExperience(-1));
    }

    private ArrayList<Integer> costs() {
        return new ArrayList<>(List.of(50, 100, 150, 200, 250, 300));
    }
}
