package com.mantodea.minecrpg.engine.ai.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.action.ActionResult;
import com.mantodea.minecrpg.engine.action.ActionTargeting;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

class CombatAiScoreTest {
    @Test
    void aggregatesAndFinishesScore() {
        var score = new CombatAiScore(10.0, 20.0, 30.0);

        assertEquals(15.0, score.aggregate(), 0.0001);
        score.finish(true);
        assertEquals(15.0, score.finalScore(), 0.0001);

        score.setScoreMultiplier(2.0);
        score.setScorePenalty(1.0);
        score.finish(true);
        assertEquals(29.0, score.finalScore(), 0.0001);
    }

    @Test
    void invalidScoreUsesSentinel() {
        var score = new CombatAiScore(100.0, 100.0, 100.0);

        score.finish(false);

        assertEquals(CombatAiScore.INVALID_SCORE, score.finalScore(), 0.0001);
    }

    @Test
    void defaultScoreUsesRuntimeDescriptorAndDamage() {
        var runtime = new FakeRuntime(5.0, 10.0);
        var target = new CombatActionTarget("target", new Vec3(0.0, 0.0, 0.0), 0.5);

        var score = CombatAiScore.score(runtime, target, CombatAiArchetype.DEFAULT, 2.0);

        assertTrue(score.finalScore() > 0.0);
        assertTrue(score.actionFinalScore() > 0.0);
        assertTrue(score.positionFinalScore() > 0.0);
        assertTrue(score.movementFinalScore() < 0.0);
    }

    private static final class FakeRuntime implements CombatActionRuntime {
        private final CombatActionDescriptor descriptor;
        private final double damage;

        private FakeRuntime(double range, double damage) {
            this.descriptor = new CombatActionDescriptor(
                ResourceLocation.fromNamespaceAndPath("minecrpg", "test_action"),
                range,
                ActionTargeting.singleMelee(),
                0,
                null
            );
            this.damage = damage;
        }

        @Override
        public CombatActionDescriptor descriptor() {
            return descriptor;
        }

        @Override
        public double expectedDamage() {
            return damage;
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
