package com.mantodea.minecrpg.engine.ai.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

class CombatAiPlannerFallbackTest {
    @Test
    void buildsFallbackPlanAndFallbackBucket() {
        var runtime = new FakeRuntime("fallback_spell");
        var catalog = (CombatAiActionCatalog) context -> List.of(runtime);
        var context = new PositionedContext();

        var data = new CombatAiPlanner().plan(context, catalog, CombatAiArchetype.DEFAULT);

        assertNotNull(data.plan());
        assertEquals(CombatAiTypes.CombatAiActionType.FALLBACK, data.plan().type());
        assertEquals(1, data.fallbackActions().size());
        assertTrue(data.seekActions().isEmpty());
    }

    @Test
    void buildsSeekPlanAndSeekBucket() {
        var runtime = new FakeRuntime("seek_enemy");
        var catalog = (CombatAiActionCatalog) context -> List.of(runtime);
        var context = new PositionedContext();

        var data = new CombatAiPlanner().plan(context, catalog, CombatAiArchetype.DEFAULT);

        assertNotNull(data.plan());
        assertEquals(CombatAiTypes.CombatAiActionType.SEEK, data.plan().type());
        assertEquals(1, data.seekActions().size());
        assertTrue(data.fallbackActions().isEmpty());
    }

    private static final class PositionedContext implements NpcCombatContext {
        private final UUID id = UUID.randomUUID();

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
            return new Vec3(0.0, 0.0, 0.0);
        }

        @Override
        public void stopNavigation() {
        }

        @Override
        public void moveTo(Vec3 destination) {
        }
    }

    private static final class FakeRuntime implements CombatActionRuntime {
        private final CombatActionDescriptor descriptor = new CombatActionDescriptor(
            ResourceLocation.fromNamespaceAndPath("minecrpg", "fallback_test"),
            1.5,
            ActionTargeting.singleMelee(),
            0,
            null,
            CombatAiTypes.CombatAiEvaluationType.TARGET
        );
        private final String kind;

        private FakeRuntime(String kind) {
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
            return ActionResult.failed("unused");
        }
    }
}
