package com.mantodea.minecrpg.engine.ai.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.action.ActionResult;
import com.mantodea.minecrpg.engine.action.ActionTargeting;
import com.mantodea.minecrpg.engine.action.area.ActionArea;
import com.mantodea.minecrpg.engine.combat.CombatSession;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

class CombatAiEvaluatorAreaTest {
    @Test
    void zoneEvaluatorCreatesPlacementsAndTracksAffectedTargets() {
        var prime = new CombatActionTarget("a", new Vec3(5.0, 0.0, 0.0), 1.0);
        var second = new CombatActionTarget("b", new Vec3(6.0, 0.0, 0.0), 1.0);
        var runtime = new AreaRuntime(List.of(prime, second));
        var context = new PositionedContext(new Vec3(0.0, 0.0, 0.0));
        var evaluator = new CombatAiEvaluator();

        var actions = evaluator.evaluateAll(context, runtime, prime, CombatAiArchetype.DEFAULT);

        assertEquals(2, actions.size());

        for (var action : actions) {
            assertEquals(2, action.targets().size());
            assertEquals(new Vec3(0.0, 0.0, 0.0), action.castPosition());
            assertEquals(10.0, action.maxRange(), 0.0001);
            assertTrue((action.flags() & CombatAiTypes.CombatAiFlags.CAN_REACH_TARGET) != 0);
            assertTrue((action.flags() & CombatAiTypes.CombatAiFlags.CAN_EXECUTE_THIS_TURN) != 0);
            assertFalse(action.endPosition() == null);
        }
    }

    private static final class PositionedContext implements NpcCombatContext {
        private final Vec3 position;

        private PositionedContext(Vec3 position) {
            this.position = position;
        }

        @Override
        public NpcEntity npc() {
            return null;
        }

        @Override
        public CombatSession<?> battle() {
            return null;
        }

        @Override
        public Vec3 actorPosition() {
            return position;
        }

        @Override
        public void stopNavigation() {
        }

        @Override
        public void moveTo(Vec3 destination) {
        }
    }

    private static final class AreaRuntime implements CombatActionRuntime {
        private final CombatActionDescriptor descriptor = new CombatActionDescriptor(
            ResourceLocation.fromNamespaceAndPath("minecrpg", "zone_test"),
            10.0,
            ActionTargeting.areaRanged(new ActionArea.SphereArea(ActionArea.AreaOrigin.AIM_POINT, 2.0)),
            0,
            null,
            CombatAiTypes.CombatAiEvaluationType.ZONE
        );
        private final List<CombatActionTarget> targets;

        private AreaRuntime(List<CombatActionTarget> targets) {
            this.targets = targets;
        }

        @Override
        public CombatActionDescriptor descriptor() {
            return descriptor;
        }

        @Override
        public double expectedDamage() {
            return 4.0;
        }

        @Override
        public String kind() {
            return "zone";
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
