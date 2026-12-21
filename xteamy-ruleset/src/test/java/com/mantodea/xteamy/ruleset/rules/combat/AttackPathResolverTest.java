package com.mantodea.xteamy.ruleset.rules.combat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import net.minecraft.world.phys.Vec3;

class AttackPathResolverTest {
    @Test
    void meleeRequiresRangeAndClearPath() {
        var noObstacles = new ArrayList<CombatBox>();

        assertFalse(AttackPathResolver.resolveMelee(
            new Vec3(0, 0, 0),
            new Vec3(5, 0, 0),
            2,
            noObstacles
        ).allowed());

        assertTrue(AttackPathResolver.resolveMelee(
            new Vec3(0, 0, 0),
            new Vec3(2, 0, 0),
            2,
            noObstacles
        ).allowed());

        var wall = new ArrayList<CombatBox>();

        wall.add(new CombatBox(1, -1, -1, 2, 1, 1));

        assertFalse(AttackPathResolver.resolveMelee(
            new Vec3(0, 0, 0),
            new Vec3(3, 0, 0),
            5,
            wall
        ).allowed());
    }

    @Test
    void rangedAttackIsBlockedByObstacle() {
        var wall = new ArrayList<CombatBox>();

        wall.add(new CombatBox(1, -1, -1, 2, 1, 1));

        assertFalse(AttackPathResolver.resolveRanged(
            new Vec3(0, 0, 0),
            new Vec3(3, 0, 0),
            wall
        ).allowed());

        assertTrue(AttackPathResolver.resolveRanged(
            new Vec3(0, 0, 0),
            new Vec3(3, 0, 0),
            new ArrayList<>()
        ).allowed());
    }
}
