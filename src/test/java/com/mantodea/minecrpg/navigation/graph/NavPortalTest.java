package com.mantodea.minecrpg.navigation.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.navigation.surface.ContactRegion;
import com.mantodea.minecrpg.navigation.surface.ContactType;

class NavPortalTest {
    @Test
    void midpointKeepsHalfVoxelPrecision() {
        var region = new ContactRegion(ContactType.EDGE, 1, 0, 4, 0, 0, 1);

        var portal = new NavPortal(0, new PatchRef(0, 0), new PatchRef(0, 1), 0, 0, region);

        assertEquals(2.5, portal.midX());

        assertEquals(0.0, portal.midZ());
    }

    @Test
    void midpointKeepsNegativeHalfVoxelPrecision() {
        var region = new ContactRegion(ContactType.EDGE, -3, -4, -2, -4, 0, 1);

        var portal = new NavPortal(0, new PatchRef(0, 0), new PatchRef(0, 1), 0, 0, region);

        assertEquals(-2.5, portal.midX());

        assertEquals(-4.0, portal.midZ());
    }

    @Test
    void cornerRegionCreatesPointPortal() {
        var region = new ContactRegion(ContactType.CORNER, 8, 8, 8, 8, 0, 1);

        var portal = new NavPortal(0, new PatchRef(0, 0), new PatchRef(1, 0), 0, 0, region);

        assertTrue(portal.isPoint());
    }

    @Test
    void overlapRegionIsRejected() {
        var region = new ContactRegion(ContactType.OVERLAP, 0, 0, 8, 8, 0, 1);

        assertThrows(
            IllegalArgumentException.class,
            () -> new NavPortal(0, new PatchRef(0, 0), new PatchRef(1, 0), 0, 0, region)
        );
    }
}
