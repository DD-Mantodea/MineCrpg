package com.mantodea.minecrpg.engine.ai.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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

class CombatAiPlannerIntegrationTest {
    @Test
    void createsCommittedPlanFromContextCatalogAndRuntime() {
        var id = UUID.randomUUID();
        var runtime = new FakeRuntime();
        var catalog = (CombatAiActionCatalog) context -> List.of(runtime);
        var context = new PositionedContext(id, new Vec3(0.0, 0.0, 0.0));
        var planner = new CombatAiPlanner();

        var data = planner.plan(context, catalog, CombatAiArchetype.DEFAULT);

        assertEquals(id, data.actorId());
        assertEquals(CombatAiTypes.CombatAiStage.COMMIT, data.stage());
        assertTrue(data.plan() != null);
        assertEquals("target", data.plan().target().id());
        assertEquals(1, data.actions().size());
    }

    @Test
    void finishesWithoutPlanWhenRuntimeHasNoTargets() {
        var runtime = new FakeRuntime(List.of());
        var catalog = (CombatAiActionCatalog) context -> List.of(runtime);
        var context = new PositionedContext(UUID.randomUUID(), new Vec3(0.0, 0.0, 0.0));

        var data = new CombatAiPlanner().plan(context, catalog, CombatAiArchetype.DEFAULT);

        assertEquals(CombatAiTypes.CombatAiStage.DONE, data.stage());
        assertNull(data.plan());
        assertEquals(0, data.actions().size());
    }

    private static final class PositionedContext implements NpcCombatContext {
        private final UUID id;
        private final Vec3 position;

        private PositionedContext(UUID id, Vec3 position) {
            this.id = id;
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

    private static final class FakeRuntime implements CombatActionRuntime {
        private final List<CombatActionTarget> targets;

        private FakeRuntime() {
            this(List.of(new CombatActionTarget("target", new Vec3(1.0, 0.0, 0.0), 1.0)));
        }

        private FakeRuntime(List<CombatActionTarget> targets) {
            this.targets = targets;
        }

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
