package com.mantodea.minecrpg.engine.ai.combat;

import static com.mantodea.minecrpg.engine.ai.combat.CombatAiTypes.CombatAiActionType;
import static com.mantodea.minecrpg.engine.ai.combat.CombatAiTypes.CombatAiFlags;

import java.util.ArrayList;
import java.util.List;

import static com.mantodea.minecrpg.engine.action.area.ActionArea.AreaContext;

import com.mantodea.minecrpg.engine.action.ActionTargeting;
import com.mantodea.minecrpg.engine.action.area.ActionArea;

public class CombatAiEvaluator {
    public CombatAiAction evaluate(
        NpcCombatContext context,
        CombatActionRuntime runtime,
        CombatActionTarget target,
        CombatAiArchetype archetype
    ) {
        var distance = context.actorPosition().distanceTo(target.position());
        var inRange = distance <= runtime.descriptor().range();
        var reachable = distance <= runtime.remainingMovement(context)
            + runtime.descriptor().range() + 1.0E-6;
        var score = CombatAiScore.score(runtime, target, archetype, distance);
        score.finish(reachable);
        var flags = flags(inRange, reachable);
        return new CombatAiAction(
            runtime,
            target,
            List.of(target),
            score,
            CombatAiActionType.classify(runtime.kind()),
            flags,
            distance,
            target.position(),
            null,
            context.actorPosition(),
            target.position(),
            target.position(),
            0.0,
            runtime.descriptor().range(),
            runtime.descriptor().range(),
            0
        );
    }

    public List<CombatAiAction> evaluateAll(
        NpcCombatContext context,
        CombatActionRuntime runtime,
        CombatActionTarget target,
        CombatAiArchetype archetype
    ) {
        var type = runtime.descriptor().evaluationType();

        return switch (type) {
            case ZONE, SHOUT, STORM, WALL -> {
                var targeting = runtime.descriptor().targeting();

                if (targeting.mode() == ActionTargeting.TargetMode.AREA && targeting.area() != null)
                    yield evaluateArea(context, runtime, target, archetype, targeting.area());

                yield List.of(evaluate(context, runtime, target, archetype));
            }
            case MULTI_STRIKE -> evaluateMultiStrike(context, runtime, target, archetype);
            case PROJECTILE, PROJECTILE_STRIKE, RUSH, TARGET, TELEPORTATION, THROW ->
                List.of(evaluate(context, runtime, target, archetype));
        };
    }

    private List<CombatAiAction> evaluateMultiStrike(
        NpcCombatContext context,
        CombatActionRuntime runtime,
        CombatActionTarget primary,
        CombatAiArchetype archetype
    ) {
        var actorPosition = context.actorPosition();
        var targets = new ArrayList<CombatActionTarget>();

        for (var candidate : runtime.enemyTargets(context))
            if (actorPosition.distanceTo(candidate.position()) <= runtime.descriptor().range() + 1.0E-6)
                targets.add(candidate);

        if (targets.isEmpty())
            return List.of(evaluate(context, runtime, primary, archetype));

        var distance = actorPosition.distanceTo(primary.position());
        var reachable = distance <= runtime.remainingMovement(context)
            + runtime.descriptor().range() + 1.0E-6;
        var base = CombatAiScore.score(runtime, primary, archetype, distance);
        var score = new CombatAiScore(
            base.actionFinalScore() * targets.size(),
            base.positionFinalScore(),
            base.movementFinalScore()
        );
        score.finish(reachable);
        return List.of(new CombatAiAction(
            runtime,
            primary,
            targets,
            score,
            CombatAiActionType.classify(runtime.kind()),
            flags(distance <= runtime.descriptor().range(), reachable),
            distance,
            primary.position(),
            targets.size() > 1 ? targets.get(1).position() : null,
            actorPosition,
            primary.position(),
            primary.position(),
            0.0,
            runtime.descriptor().range(),
            runtime.descriptor().range(),
            0
        ));
    }

    private List<CombatAiAction> evaluateArea(
        NpcCombatContext context,
        CombatActionRuntime runtime,
        CombatActionTarget primary,
        CombatAiArchetype archetype,
        ActionArea area
    ) {
        var actorPosition = context.actorPosition();
        var allTargets = runtime.enemyTargets(context);
        var result = new ArrayList<CombatAiAction>();

        for (var aim : allTargets) {
            var areaContext = new AreaContext(
                actorPosition,
                primary.position(),
                aim.position(),
                runtime.descriptor().range()
            );
            var affected = new ArrayList<CombatActionTarget>();

            for (var candidate : allTargets)
                if (area.contains(areaContext, candidate.position()))
                    affected.add(candidate);

            if (affected.isEmpty())
                continue;

            var distance = actorPosition.distanceTo(primary.position());
            var inRange = distance <= runtime.descriptor().range();
            var reachable = distance <= runtime.remainingMovement(context)
                + runtime.descriptor().range() + 1.0E-6;
            var base = CombatAiScore.score(runtime, primary, archetype, distance);
            var score = new CombatAiScore(
                base.actionFinalScore() * affected.size(),
                base.positionFinalScore(),
                base.movementFinalScore()
            );
            score.finish(reachable);
            var flags = flags(inRange, reachable);

            result.add(new CombatAiAction(
                runtime,
                primary,
                affected,
                score,
                CombatAiActionType.classify(runtime.kind()),
                flags,
                distance,
                primary.position(),
                affected.size() > 1 ? affected.get(1).position() : null,
                actorPosition,
                primary.position(),
                aim.position(),
                0.0,
                runtime.descriptor().range(),
                runtime.descriptor().range(),
                0
            ));
        }

        return result;
    }

    private static int flags(boolean inRange, boolean reachable) {
        return (reachable ? CombatAiFlags.CAN_REACH_TARGET : 0)
            | CombatAiFlags.MOVEMENT_CALCULATED
            | CombatAiFlags.HAS_POSITION_SCORE
            | CombatAiFlags.HAS_POSITION
            | (inRange ? CombatAiFlags.CAN_EXECUTE_THIS_TURN : 0);
    }
}
