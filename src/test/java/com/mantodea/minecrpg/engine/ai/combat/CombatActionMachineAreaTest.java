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

class CombatActionMachineAreaTest {
    @Test
    void executesPlannedAreaTargetsAndAimPoint() {
        var runtime = new AreaRuntime();
        var a = new CombatActionTarget("a", new Vec3(5.0, 0.0, 0.0), 1.0);
        var b = new CombatActionTarget("b", new Vec3(6.0, 0.0, 0.0), 1.0);
        var cast = new Vec3(0.0, 0.0, 0.0);
        var aim = new Vec3(5.0, 0.0, 0.0);
        var score = new CombatAiScore(2.0, 0.0, 0.0);
        score.finish(true);
        var plan = new CombatAiAction(
            runtime,
            a,
            List.of(a, b),
            score,
            CombatAiTypes.CombatAiActionType.SPELL,
            0,
            5.0,
            a.position(),
            b.position(),
            cast,
            a.position(),
            aim,
            0.0,
            10.0,
            10.0,
            0
        );
        var context = new PositionedContext(cast);
        var machine = new CombatActionMachine(plan, new CombatAiPacing(0, 1, 0, 0, 10));

        assertTrue(machine.canStart(context));
        machine.start(context);
        assertFalse(machine.tick(context));
        assertFalse(machine.tick(context));
        assertFalse(machine.tick(context));
        assertFalse(machine.tick(context));
        assertTrue(machine.tick(context));

        assertEquals(2, runtime.lastTargets.size());
        assertEquals(aim, runtime.lastAim);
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
            ResourceLocation.fromNamespaceAndPath("minecrpg", "area_action_test"),
            10.0,
            ActionTargeting.areaRanged(
                new ActionArea.SphereArea(ActionArea.AreaOrigin.AIM_POINT, 2.0)
            ),
            0,
            null,
            CombatAiTypes.CombatAiEvaluationType.ZONE
        );
        private List<CombatActionTarget> lastTargets = List.of();
        private Vec3 lastAim;

        @Override
        public CombatActionDescriptor descriptor() {
            return descriptor;
        }

        @Override
        public double expectedDamage() {
            return 2.0;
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
            return List.of(
                new CombatActionTarget("a", new Vec3(5.0, 0.0, 0.0), 1.0),
                new CombatActionTarget("b", new Vec3(6.0, 0.0, 0.0), 1.0)
            );
        }

        @Override
        public ActionResult execute(
            NpcCombatContext context,
            CombatActionDescriptor action,
            List<CombatActionTarget> targets,
            Vec3 aimPoint
        ) {
            lastTargets = targets;
            lastAim = aimPoint;
            return ActionResult.ok();
        }
    }
}
