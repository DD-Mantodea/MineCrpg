package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import com.mantodea.minecrpg.engine.action.ActionResult;
import com.mantodea.minecrpg.engine.ai.combat.CombatActionDescriptor;
import com.mantodea.minecrpg.engine.ai.combat.CombatActionRuntime;
import com.mantodea.minecrpg.engine.ai.combat.CombatActionTarget;
import com.mantodea.minecrpg.engine.ai.combat.NpcCombatContext;
import com.mantodea.minecrpg.engine.combat.CombatSession;
import com.mantodea.minecrpg.engine.damage.DamageSegment;
import com.mantodea.xteamy.ruleset.rules.action.ActionRuntime;
import com.mantodea.xteamy.ruleset.rules.action.CombatActionContext;
import com.mantodea.xteamy.ruleset.rules.action.DamageComponent;
import com.mantodea.xteamy.ruleset.rules.action.NormalAttackHandler;
import com.mantodea.xteamy.ruleset.rules.action.ResolvedAction;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionDefinition;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionResult;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActions;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class RulesetCombatActionRuntime implements CombatActionRuntime {
    private final XTeamYActionDefinition definition;
    private final ResolvedAction resolved;
    private final CombatActionDescriptor descriptor;

    public RulesetCombatActionRuntime(
        XTeamYActionDefinition definition,
        ResolvedAction resolved,
        CombatActionDescriptor descriptor
    ) {
        this.definition = definition;
        this.resolved = resolved;
        this.descriptor = descriptor;
    }

    @Override
    public CombatActionDescriptor descriptor() {
        return descriptor;
    }

    @Override
    public double expectedDamage() {
        return resolved.damage().stream().mapToDouble(component -> component.evaluate(
            net.minecraft.util.RandomSource.create()
        )).sum();
    }

    @Override
    public String kind() {
        return resolved.kind() == null ? "attack" : resolved.kind();
    }

    @Override
    public boolean isActive(NpcCombatContext context) {
        var session = session(context);
        return session != null && session.isActive()
            && session.findParticipant(context.npc().getStringUUID()).isPresent();
    }

    @Override
    public boolean canAct(NpcCombatContext context) {
        var session = session(context);
        return session != null && session.canActNow(context.npc().getStringUUID());
    }

    @Override
    public double remainingMovement(NpcCombatContext context) {
        var session = session(context);
        return session == null
            ? 0.0
            : session.findParticipant(context.npc().getStringUUID())
                .map(participant -> participant.movementRemaining())
                .orElse(0.0);
    }

    @Override
    public boolean spendMovement(NpcCombatContext context, double distance) {
        var session = session(context);
        return session != null
            && session.findParticipant(context.npc().getStringUUID())
                .map(participant -> participant.spendMovement(distance))
                .orElse(false);
    }

    @Override
    public List<CombatActionTarget> enemyTargets(NpcCombatContext context) {
        var session = session(context);
        if (session == null)
            return List.of();

        var actor = session.findParticipant(context.npc().getStringUUID()).orElse(null);
        if (actor == null)
            return List.of();

        var targets = new ArrayList<CombatActionTarget>();

        for (var combatant : session.order()) {
            if (combatant.side() == actor.side() || combatant.isDead())
                continue;

            var entity = entity(context, combatant.id());
            if (entity == null)
                continue;

            targets.add(new CombatActionTarget(
                combatant.id(),
                entity.position(),
                combatant.maxHp() <= 0 ? 0.0 : (double) combatant.hp() / combatant.maxHp()
            ));
        }

        return targets;
    }

    @Override
    public ActionResult execute(
        NpcCombatContext context,
        CombatActionDescriptor action,
        List<CombatActionTarget> targets,
        Vec3 aimPoint
    ) {
        var session = session(context);
        if (session == null || targets.isEmpty())
            return XTeamYActionResult.failed("No combat session or target");

        var actor = session.findParticipant(context.npc().getStringUUID()).orElse(null);
        var targetId = targets.get(0).id();
        var target = session.findParticipant(targetId).orElse(null);

        if (actor == null || target == null)
            return XTeamYActionResult.failed("Missing combatant");

        var random = context.npc().getRandom();
        var segments = new ArrayList<DamageSegment>();

        for (var component : resolved.damage())
            segments.add(new DamageSegment(component.evaluate(random), component.damageType()));

        var distance = context.actorPosition().distanceTo(targets.get(0).position());
        var combatContext = new CombatActionContext(
            actor,
            target,
            distance,
            random,
            0,
            segments,
            new HashMap<>(),
            true,
            action.range()
        );

        var handler = XTeamYActions.REGISTRY.handler(definition.id()).orElse(NormalAttackHandler::execute);
        return session.executeAction(actor, definition, resolved, handler, combatContext);
    }

    private static XTeamYCombatSession session(NpcCombatContext context) {
        CombatSession<?> session = context.battle();
        return session instanceof XTeamYCombatSession combat ? combat : null;
    }

    private static Entity entity(NpcCombatContext context, String id) {
        try {
            var uuid = UUID.fromString(id);
            var entity = context.npc().level().getPlayerByUUID(uuid);

            if (entity != null)
                return entity;

            if (context.npc().level() instanceof ServerLevel serverLevel)
                return serverLevel.getEntities().get(uuid);

            return null;
        } catch (RuntimeException exception) {
            return null;
        }
    }
}
