package com.mantodea.minecrpg.engine.ai.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.action.ActionResult;
import com.mantodea.minecrpg.engine.action.ActionTargeting;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

class CombatAiPlannerTest {
    @Test
    void prefersPositiveNormalActionOverHigherScoringFallback() {
        var normal = action(CombatAiTypes.CombatAiActionType.SPELL, 5.0, true);
        var fallback = action(CombatAiTypes.CombatAiActionType.FALLBACK, 10.0, true);

        assertSame(normal, CombatAiPlanner.selectBest(List.of(fallback, normal)));
    }

    @Test
    void usesHighestScoreWithinSamePriority() {
        var low = action(CombatAiTypes.CombatAiActionType.SPELL, 3.0, true);
        var high = action(CombatAiTypes.CombatAiActionType.SPELL, 7.0, true);

        assertSame(high, CombatAiPlanner.selectBest(List.of(low, high)));
    }

    @Test
    void fallsBackToBestActionWhenAllScoresAreNegative() {
        var lower = action(CombatAiTypes.CombatAiActionType.SPELL, -9.0, true);
        var higher = action(CombatAiTypes.CombatAiActionType.SPELL, -2.0, true);

        assertSame(higher, CombatAiPlanner.selectBest(List.of(lower, higher)));
    }

    @Test
    void ignoresPositiveActionsWhenTypePriorityDiffers() {
        var seek = action(CombatAiTypes.CombatAiActionType.SEEK, 100.0, true);
        var normal = action(CombatAiTypes.CombatAiActionType.SPELL, 1.0, true);

        assertSame(normal, CombatAiPlanner.selectBest(List.of(seek, normal)));
    }

    @Test
    void prefersFallbackOverSeekWhenNoNormalActionExists() {
        var seek = action(CombatAiTypes.CombatAiActionType.SEEK, 100.0, true);
        var fallback = action(CombatAiTypes.CombatAiActionType.FALLBACK, 1.0, true);

        assertSame(fallback, CombatAiPlanner.selectBest(List.of(seek, fallback)));
    }

    @Test
    void picksHighestFallbackWhenMultipleFallbacksExist() {
        var low = action(CombatAiTypes.CombatAiActionType.FALLBACK, 2.0, true);
        var high = action(CombatAiTypes.CombatAiActionType.FALLBACK, 8.0, true);

        assertSame(high, CombatAiPlanner.selectBest(List.of(low, high)));
    }

    @Test
    void picksHighestSeekWhenMultipleSeekCandidatesExist() {
        var low = action(CombatAiTypes.CombatAiActionType.SEEK, 2.0, true);
        var high = action(CombatAiTypes.CombatAiActionType.SEEK, 8.0, true);

        assertSame(high, CombatAiPlanner.selectBest(List.of(low, high)));
    }

    private static CombatAiAction action(CombatAiTypes.CombatAiActionType type, double score, boolean valid) {
        var runtime = new FakeRuntime();
        var target = new CombatActionTarget("target", new Vec3(1.0, 0.0, 0.0), 0.5);
        var value = new CombatAiScore(score, 0.0, 0.0);
        value.finish(valid);
        return new CombatAiAction(runtime, target, value, type, 0, 1.0);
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
            return 1.0;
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
