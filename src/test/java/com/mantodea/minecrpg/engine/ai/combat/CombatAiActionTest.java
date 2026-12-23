package com.mantodea.minecrpg.engine.ai.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.action.ActionResult;
import com.mantodea.minecrpg.engine.action.ActionTargeting;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

class CombatAiActionTest {
    @Test
    void simpleActionKeepsTargetAndDistanceData() {
        var runtime = new FakeRuntime();
        var target = new CombatActionTarget("target", new Vec3(3.0, 0.0, 0.0), 1.0);
        var score = new CombatAiScore(4.0, 2.0, -1.0);
        score.finish(true);

        var action = new CombatAiAction(
            runtime,
            target,
            score,
            CombatAiTypes.CombatAiActionType.SPELL,
            CombatAiTypes.CombatAiFlags.CAN_REACH_TARGET,
            3.0
        );

        assertSame(runtime, action.runtime());
        assertSame(target, action.target());
        assertEquals(List.of(target), action.targets());
        assertEquals(9.0, action.distanceSquared(), 0.0001);
        assertEquals(5.0, action.maxRange(), 0.0001);
        assertNull(action.castPosition());
    }

    @Test
    void fullActionKeepsPlacementSnapshot() {
        var runtime = new FakeRuntime();
        var target = new CombatActionTarget("a", new Vec3(1.0, 0.0, 0.0), 1.0);
        var second = new CombatActionTarget("b", new Vec3(2.0, 0.0, 0.0), 1.0);
        var score = new CombatAiScore(1.0, 2.0, 3.0);
        score.finish(true);

        var action = new CombatAiAction(
            runtime,
            target,
            List.of(target, second),
            score,
            CombatAiTypes.CombatAiActionType.SPELL,
            0,
            2.0,
            new Vec3(1.0, 0.0, 0.0),
            new Vec3(2.0, 0.0, 0.0),
            new Vec3(4.0, 0.0, 0.0),
            new Vec3(1.0, 0.0, 0.0),
            new Vec3(3.0, 0.0, 0.0),
            1.0,
            2.0,
            5.0,
            7
        );

        assertEquals(2, action.targets().size());
        assertEquals(new Vec3(3.0, 0.0, 0.0), action.endPosition());
        assertEquals(7, action.targeting());
        assertEquals(1.0, action.minRange(), 0.0001);
        assertEquals(2.0, action.preferredRange(), 0.0001);
        assertEquals(5.0, action.maxRange(), 0.0001);
    }

    private static final class FakeRuntime implements CombatActionRuntime {
        private final CombatActionDescriptor descriptor = new CombatActionDescriptor(
            ResourceLocation.fromNamespaceAndPath("minecrpg", "test_action"),
            5.0,
            ActionTargeting.singleMelee(),
            0,
            null,
            CombatAiTypes.CombatAiEvaluationType.TARGET
        );

        @Override
        public CombatActionDescriptor descriptor() {
            return descriptor;
        }

        @Override
        public double expectedDamage() {
            return 3.0;
        }

        @Override
        public String kind() {
            return "normal";
        }

        @Override
        public boolean isActive(NpcCombatContext context) {
            return true;
        }

        @Override
        public boolean canAct(NpcCombatContext context) {
            return true;
        }

        @Override
        public double remainingMovement(NpcCombatContext context) {
            return 10.0;
        }

        @Override
        public boolean spendMovement(NpcCombatContext context, double distance) {
            return true;
        }

        @Override
        public List<CombatActionTarget> enemyTargets(NpcCombatContext context) {
            return List.of();
        }

        @Override
        public ActionResult execute(
            NpcCombatContext context,
            CombatActionDescriptor action,
            List<CombatActionTarget> targets,
            Vec3 aimPoint
        ) {
            return ActionResult.failed("unused");
        }
    }
}
