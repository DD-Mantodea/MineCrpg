package com.mantodea.minecrpg.engine.action.area;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.minecraft.world.phys.Vec3;

class ActionAreaTest {
    private static final ActionArea.AreaContext CONTEXT = new ActionArea.AreaContext(
        new Vec3(0.0, 0.0, 0.0),
        new Vec3(0.0, 0.0, 0.0),
        new Vec3(5.0, 0.0, 0.0),
        10.0
    );

    @Test
    void sphereChecksRadius() {
        var area = new ActionArea.SphereArea(ActionArea.AreaOrigin.AIM_POINT, 2.0);

        assertTrue(area.contains(CONTEXT, new Vec3(6.0, 0.0, 0.0)));
        assertFalse(area.contains(CONTEXT, new Vec3(7.5, 0.0, 0.0)));
    }

    @Test
    void boxChecksHalfExtents() {
        var area = new ActionArea.BoxArea(ActionArea.AreaOrigin.AIM_POINT, new Vec3(1.0, 1.0, 1.0));

        assertTrue(area.contains(CONTEXT, new Vec3(5.5, 0.5, 0.5)));
        assertFalse(area.contains(CONTEXT, new Vec3(6.5, 0.0, 0.0)));
    }

    @Test
    void coneChecksAngleAndLength() {
        var area = new ActionArea.ConeArea(ActionArea.AreaOrigin.SELF, 5.0, 60.0);

        assertTrue(area.contains(CONTEXT, new Vec3(3.0, 0.0, 0.0)));
        assertFalse(area.contains(CONTEXT, new Vec3(0.0, 0.0, 3.0)));
        assertFalse(area.contains(CONTEXT, new Vec3(6.0, 0.0, 0.0)));
    }

    @Test
    void lineChecksLengthAndWidth() {
        var area = new ActionArea.LineArea(ActionArea.AreaOrigin.SELF, 5.0, 2.0);

        assertTrue(area.contains(CONTEXT, new Vec3(3.0, 0.0, 0.5)));
        assertFalse(area.contains(CONTEXT, new Vec3(3.0, 0.0, 2.0)));
        assertFalse(area.contains(CONTEXT, new Vec3(6.0, 0.0, 0.0)));
    }
}
