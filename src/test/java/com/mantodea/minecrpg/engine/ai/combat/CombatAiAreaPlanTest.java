package com.mantodea.minecrpg.engine.ai.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.action.ActionResult;
import com.mantodea.minecrpg.engine.action.ActionTargeting;
import com.mantodea.minecrpg.engine.action.area.ActionArea;
import com.mantodea.minecrpg.engine.combat.CombatSession;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

class CombatAiAreaPlanTest {
    @Test
    void areaPlannerEvaluatesPlacementsAndCommitsSelectedPlacement() {
        var runtime = new AreaRuntime();
        var catalog = (CombatAiActionCatalog) context -> List.of(runtime);
        var context = new PositionedContext();
        var planner = new CombatAiPlanner();

        var data = planner.plan(context, catalog, CombatAiArchetype.DEFAULT);

        assertNotNull(data.plan());
        assertEquals(CombatAiTypes.CombatAiStage.COMMIT, data.stage());
        assertEquals(4, data.actions().size());
        assertEquals(2, data.plan().targets().size());
        assertEquals(new Vec3(0.0, 0.0, 0.0), data.plan().castPosition());
        assertTrue(data.plan().finalScore() > 0.0);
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

    private static final class AreaRuntime implements CombatActionRuntime {
        private final CombatActionDescriptor descriptor = new CombatActionDescriptor(
            ResourceLocation.fromNamespaceAndPath("minecrpg", "area_test"),
            10.0,
            ActionTargeting.areaRanged(
                new ActionArea.SphereArea(ActionArea.AreaOrigin.AIM_POINT, 2.0)
            ),
            0,
            null,
            CombatAiTypes.CombatAiEvaluationType.ZONE
        );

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
            return ActionResult.failed("unused");
        }
    }
}
