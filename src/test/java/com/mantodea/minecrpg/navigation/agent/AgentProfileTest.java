package com.mantodea.minecrpg.navigation.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AgentProfileTest {
    @Test
    void convertsWorldUnitsToQueryVoxels() {
        var profile = AgentProfile.playerDefault();

        assertEquals(5, profile.halfWidthVoxels());

        assertEquals(29, profile.heightVoxels());

        assertEquals(9, profile.stepHeightVoxels());

        assertEquals(16, profile.maxFallHeightVoxels());
    }
}
