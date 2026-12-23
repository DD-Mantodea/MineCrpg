package com.mantodea.minecrpg.engine.ai.combat;

import static com.mantodea.minecrpg.engine.ai.combat.CombatAiTypes.CombatAiFlags;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.action.ActionResult;
import com.mantodea.minecrpg.engine.action.ActionTargeting;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

class CombatAiPlannerAdvanceTest {
    @Test
    void advancesFromCandidateEvaluationToCommittedAction() {
        var runtime = new FakeRuntime();
        var evaluator = new FakeEvaluator();
        var planner = new CombatAiPlanner(evaluator);
        var data = new CombatAiData(UUID.randomUUID());
        data.runtimes().add(runtime);
        data.setStage(CombatAiTypes.CombatAiStage.EVALUATE_ACTIONS);

        var advanced = planner.advance(null, data, CombatAiArchetype.DEFAULT, 1);

        assertTrue(advanced);
        assertEquals(CombatAiTypes.CombatAiStage.COMMIT, data.stage());
        assertSame(data.actions().get(0), data.plan());
    }

    @Test
    void respectsEvaluationBudgetAcrossTicks() {
        var runtime = new FakeRuntime();
        runtime.targets = List.of(
            new CombatActionTarget("a", new Vec3(1.0, 0.0, 0.0), 1.0),
            new CombatActionTarget("b", new Vec3(2.0, 0.0, 0.0), 1.0)
        );
        var evaluator = new FakeEvaluator();
        var planner = new CombatAiPlanner(evaluator);
        var data = new CombatAiData(UUID.randomUUID());
        data.runtimes().add(runtime);
        data.setStage(CombatAiTypes.CombatAiStage.EVALUATE_ACTIONS);

        planner.advance(null, data, CombatAiArchetype.DEFAULT, 1);

        assertEquals(1, data.actions().size());
        assertEquals(CombatAiTypes.CombatAiStage.EVALUATE_ACTIONS, data.stage());
        assertEquals(1, data.nextTargetIndex());
        assertEquals(0, data.nextRuntimeIndex());

        planner.advance(null, data, CombatAiArchetype.DEFAULT, 1);

        assertEquals(2, data.actions().size());
        assertEquals(CombatAiTypes.CombatAiStage.COMMIT, data.stage());
        assertSame(data.actions().get(0), data.plan());
    }

    private static final class FakeEvaluator extends CombatAiEvaluator {
        @Override
        public List<CombatAiAction> evaluateAll(
            NpcCombatContext context,
            CombatActionRuntime actionRuntime,
            CombatActionTarget target,
            CombatAiArchetype archetype
        ) {
            var score = new CombatAiScore(1.0, 0.0, 0.0);
            score.finish(true);
            return List.of(new CombatAiAction(
                actionRuntime,
                target,
                score,
                CombatAiTypes.CombatAiActionType.SPELL,
                CombatAiFlags.CAN_REACH_TARGET,
                1.0
            ));
        }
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
        private List<CombatActionTarget> targets = List.of(
            new CombatActionTarget("target", new Vec3(1.0, 0.0, 0.0), 1.0)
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
            return targets;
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
