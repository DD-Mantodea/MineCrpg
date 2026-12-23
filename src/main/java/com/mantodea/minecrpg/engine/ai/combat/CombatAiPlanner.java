package com.mantodea.minecrpg.engine.ai.combat;

import static com.mantodea.minecrpg.engine.ai.combat.CombatAiTypes.CombatAiActionType;
import static com.mantodea.minecrpg.engine.ai.combat.CombatAiTypes.CombatAiFlags;
import static com.mantodea.minecrpg.engine.ai.combat.CombatAiTypes.CombatAiStage;

import java.util.ArrayList;
import java.util.List;

public final class CombatAiPlanner {
    private final CombatAiEvaluator evaluator;

    public CombatAiPlanner() {
        this(new CombatAiEvaluator());
    }

    public CombatAiPlanner(CombatAiEvaluator evaluator) {
        if (evaluator == null)
            throw new IllegalArgumentException("combat AI evaluator is required");
        this.evaluator = evaluator;
    }

    public CombatAiData begin(
        NpcCombatContext context,
        CombatAiActionCatalog catalog,
        CombatAiArchetype archetype
    ) {
        var data = new CombatAiData(context.actorId());
        data.setStage(CombatAiStage.COLLECT_ACTIONS);

        for (var runtime : catalog.actions(context)) {
            if (runtime.isActive(context) && runtime.canAct(context))
                data.runtimes().add(runtime);
        }

        data.setStage(CombatAiStage.EVALUATE_ACTIONS);
        return data;
    }

    public CombatAiData plan(
        NpcCombatContext context,
        CombatAiActionCatalog catalog,
        CombatAiArchetype archetype
    ) {
        var data = begin(context, catalog, archetype);

        while (data.plan() == null && data.stage() != CombatAiStage.DONE)
            advance(context, data, archetype, Integer.MAX_VALUE);

        return data;
    }

    public boolean advance(
        NpcCombatContext context,
        CombatAiData data,
        CombatAiArchetype archetype,
        int maxEvaluations
    ) {
        if (data == null || data.plan() != null || data.stage() == CombatAiStage.DONE)
            return data != null && data.plan() != null;

        if (data.stage() == CombatAiStage.COLLECT_ACTIONS) {
            data.setStage(CombatAiStage.EVALUATE_ACTIONS);
            return false;
        }

        if (data.stage() == CombatAiStage.EVALUATE_ACTIONS) {
            var consumed = 0;

            while (data.nextRuntimeIndex() < data.runtimes().size()) {
                var runtime = data.runtimes().get(data.nextRuntimeIndex());
                var targets = new ArrayList<>(runtime.enemyTargets(context));

                while (data.nextTargetIndex() < targets.size()) {
                    if (maxEvaluations > 0 && consumed >= maxEvaluations)
                        return false;

                    var target = targets.get(data.nextTargetIndex());

                    for (var action : evaluator.evaluateAll(context, runtime, target, archetype))
                        data.addAction(action);

                    data.setNextTargetIndex(data.nextTargetIndex() + 1);
                    consumed++;
                }

                data.setNextRuntimeIndex(data.nextRuntimeIndex() + 1);
                data.setNextTargetIndex(0);
            }

            data.setStage(CombatAiStage.EVALUATE_MOVEMENT);
        }

        if (data.stage() == CombatAiStage.EVALUATE_MOVEMENT) {
            data.setStage(CombatAiStage.EVALUATE_FALLBACK);
        }

        if (data.stage() == CombatAiStage.EVALUATE_FALLBACK) {
            for (var action : data.actions()) {
                if (action.type() == CombatAiActionType.FALLBACK)
                    data.fallbackActions().add(action);
            }
            data.setStage(CombatAiStage.EVALUATE_SEEK);
        }

        if (data.stage() == CombatAiStage.EVALUATE_SEEK) {
            for (var action : data.actions()) {
                if (action.type() == CombatAiActionType.SEEK)
                    data.seekActions().add(action);
            }
            data.setStage(CombatAiStage.FINALIZE_SCORES);
        }

        if (data.stage() == CombatAiStage.FINALIZE_SCORES) {
            var best = selectBest(data.actions());

            if (best == null) {
                data.setStage(CombatAiStage.DONE);
                return false;
            }

            data.setPlan(best);
            data.setStage(CombatAiStage.COMMIT);
            return true;
        }

        return false;
    }

    static CombatAiAction selectBest(List<CombatAiAction> actions) {
        CombatAiAction best = null;

        for (var action : actions) {
            if (action.finalScore() <= 0.0)
                continue;

            if (best == null
                || priority(action.type()) > priority(best.type())
                || priority(action.type()) == priority(best.type())
                    && action.finalScore() > best.finalScore()) {
                best = action;
            }
        }

        if (best != null)
            return best;

        for (var action : actions) {
            if (best == null || action.finalScore() > best.finalScore())
                best = action;
        }

        return best;
    }

    private static int priority(CombatAiActionType type) {
        return switch (type) {
            case SPELL, USE_ITEM, CONSUME -> 3;
            case FALLBACK -> 2;
            case SEEK -> 1;
            case WEAPON_PICKUP, NONE -> 0;
        };
    }
}
