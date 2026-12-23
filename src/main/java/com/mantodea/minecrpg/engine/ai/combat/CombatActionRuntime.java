package com.mantodea.minecrpg.engine.ai.combat;

import java.util.List;

import com.mantodea.minecrpg.engine.action.ActionResult;

import net.minecraft.world.phys.Vec3;

public interface CombatActionRuntime {
    CombatActionDescriptor descriptor();

    double expectedDamage();

    String kind();

    boolean isActive(NpcCombatContext context);

    boolean canAct(NpcCombatContext context);

    double remainingMovement(NpcCombatContext context);

    boolean spendMovement(NpcCombatContext context, double distance);

    List<CombatActionTarget> enemyTargets(NpcCombatContext context);

    ActionResult execute(
        NpcCombatContext context,
        CombatActionDescriptor action,
        List<CombatActionTarget> targets,
        Vec3 aimPoint
    );
}
