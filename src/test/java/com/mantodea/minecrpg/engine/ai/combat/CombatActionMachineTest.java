package com.mantodea.minecrpg.engine.ai.combat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.action.ActionResult;
import com.mantodea.minecrpg.engine.action.ActionTargeting;
import com.mantodea.minecrpg.engine.combat.CombatSession;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

class CombatActionMachineTest {
    @Test
    void executesPlannedSingleTargetActionThroughStateMachine() {
        var runtime = new SingleTargetRuntime(false);
        var context = new PositionedContext(new Vec3(0.0, 0.0, 0.0));
        var pacing = new CombatAiPacing(0, 1, 0, 0, 10);
        var machine = new CombatActionMachine(runtime.descriptor, runtime, pacing, "target");

        assertTrue(machine.canStart(context));
        machine.start(context);
        assertFalse(machine.tick(context));
        assertFalse(machine.tick(context));
        assertFalse(machine.tick(context));
        assertFalse(machine.tick(context));
        assertTrue(machine.tick(context));
        assertTrue(runtime.executed);
    }

    @Test
    void endsStateMachineWhenRuntimeExecutionFails() {
        var runtime = new SingleTargetRuntime(true);
        var context = new PositionedContext(new Vec3(0.0, 0.0, 0.0));
        var pacing = new CombatAiPacing(0, 1, 0, 0, 10);
        var machine = new CombatActionMachine(runtime.descriptor, runtime, pacing, "target");

        machine.start(context);
        assertFalse(machine.tick(context));
        assertFalse(machine.tick(context));
        assertFalse(machine.tick(context));
        assertTrue(machine.tick(context));
        assertTrue(runtime.executed);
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

    private static final class SingleTargetRuntime implements CombatActionRuntime {
        private final CombatActionDescriptor descriptor = new CombatActionDescriptor(
            ResourceLocation.fromNamespaceAndPath("minecrpg", "test_action"),
            1.5,
            ActionTargeting.singleMelee(),
            0,
            null,
            CombatAiTypes.CombatAiEvaluationType.TARGET
        );
        private final boolean failExecution;
        private boolean executed;

        private SingleTargetRuntime(boolean failExecution) {
            this.failExecution = failExecution;
        }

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
            return List.of(new CombatActionTarget("target", new Vec3(0.0, 0.0, 0.0), 1.0));
        }

        @Override
        public ActionResult execute(
            NpcCombatContext context,
            CombatActionDescriptor action,
            List<CombatActionTarget> targets,
            Vec3 aimPoint
        ) {
            executed = true;
            return failExecution ? ActionResult.failed("test failure") : ActionResult.ok();
        }
    }
}
