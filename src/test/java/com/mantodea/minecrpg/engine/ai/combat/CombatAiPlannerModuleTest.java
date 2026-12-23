package com.mantodea.minecrpg.engine.ai.combat;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.action.ActionResult;
import com.mantodea.minecrpg.engine.action.ActionTargeting;
import com.mantodea.minecrpg.engine.combat.CombatSession;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

class CombatAiPlannerModuleTest {
    @Test
    void plansThenExecutesThroughModuleLifecycle() {
        var runtime = new TestRuntime();
        var catalog = (CombatAiActionCatalog) context -> List.of(runtime);
        var module = new CombatAiPlannerModule(
            catalog,
            CombatAiArchetype.DEFAULT,
            new CombatAiPacing(0, 1, 0, 0, 10)
        );
        var context = new PositionedContext(new Vec3(0.0, 0.0, 0.0));

        assertTrue(module.canStart(context));
        module.start(context);

        var done = false;
        for (var tick = 0; tick < 10 && !done; tick++)
            done = module.tick(context);

        assertTrue(done);
        assertTrue(runtime.executed);
    }

    @Test
    void plansAndExecutesFallbackThroughModuleLifecycle() {
        var runtime = new TestRuntime("fallback_spell");
        var catalog = (CombatAiActionCatalog) context -> List.of(runtime);
        var module = new CombatAiPlannerModule(
            catalog,
            CombatAiArchetype.DEFAULT,
            new CombatAiPacing(0, 1, 0, 0, 10)
        );
        var context = new PositionedContext(new Vec3(0.0, 0.0, 0.0));

        module.start(context);
        var done = false;
        for (var tick = 0; tick < 10 && !done; tick++)
            done = module.tick(context);

        assertTrue(done);
        assertTrue(runtime.executed);
    }

    @Test
    void plansAndExecutesSeekThroughModuleLifecycle() {
        var runtime = new TestRuntime("seek_enemy");
        var catalog = (CombatAiActionCatalog) context -> List.of(runtime);
        var module = new CombatAiPlannerModule(
            catalog,
            CombatAiArchetype.DEFAULT,
            new CombatAiPacing(0, 1, 0, 0, 10)
        );
        var context = new PositionedContext(new Vec3(0.0, 0.0, 0.0));

        module.start(context);
        var done = false;
        for (var tick = 0; tick < 10 && !done; tick++)
            done = module.tick(context);

        assertTrue(done);
        assertTrue(runtime.executed);
    }

    private static final class PositionedContext implements NpcCombatContext {
        private final UUID id = UUID.randomUUID();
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
        public UUID actorId() {
            return id;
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

    private static final class TestRuntime implements CombatActionRuntime {
        private final CombatActionDescriptor descriptor = new CombatActionDescriptor(
            ResourceLocation.fromNamespaceAndPath("minecrpg", "module_test"),
            1.5,
            ActionTargeting.singleMelee(),
            0,
            null,
            CombatAiTypes.CombatAiEvaluationType.TARGET
        );
        private final String kind;
        private boolean executed;

        private TestRuntime() {
            this("normal");
        }

        private TestRuntime(String kind) {
            this.kind = kind;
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
            return kind;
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
            return ActionResult.ok();
        }
    }
}
