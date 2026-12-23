package com.mantodea.minecrpg.engine.ai.combat;

import static com.mantodea.minecrpg.engine.ai.combat.CombatAiTypes.CombatAiStage;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class CombatAiPlannerModule implements NpcCombatModule {
    private static final int EVALUATIONS_PER_TICK = 8;

    private final CombatAiActionCatalog catalog;
    private final CombatAiArchetype archetype;
    private final CombatAiPacing pacing;
    private final CombatAiService service;
    private final CombatAiPlanner planner = new CombatAiPlanner();
    private CombatAiData data;
    private CombatActionMachine machine;

    public CombatAiPlannerModule(
        CombatAiActionCatalog catalog,
        CombatAiArchetype archetype,
        CombatAiPacing pacing
    ) {
        this(catalog, archetype, pacing, new CombatAiService());
    }

    public CombatAiPlannerModule(
        CombatAiActionCatalog catalog,
        CombatAiArchetype archetype,
        CombatAiPacing pacing,
        CombatAiService service
    ) {
        if (catalog == null || archetype == null || service == null)
            throw new IllegalArgumentException("catalog, archetype and service are required");
        this.catalog = catalog;
        this.archetype = archetype;
        this.pacing = pacing == null ? CombatAiPacing.DEFAULT : pacing;
        this.service = service;
    }

    @Override
    public int priority() {
        return 0;
    }

    @Override
    public boolean canStart(NpcCombatContext context) {
        for (var runtime : catalog.actions(context)) {
            if (runtime.isActive(context) && runtime.canAct(context)
                && !runtime.enemyTargets(context).isEmpty())
                return true;
        }
        return false;
    }

    @Override
    public void start(NpcCombatContext context) {
        data = planner.begin(context, catalog, archetype);
        service.register(data);
        machine = null;
    }

    @Override
    public boolean tick(NpcCombatContext context) {
        if (machine != null)
            return machine.tick(context);

        if (data == null)
            return true;

        var ready = planner.advance(context, data, archetype, EVALUATIONS_PER_TICK);

        if (!ready) {
            if (data.plan() == null && data.stage() == CombatAiStage.DONE)
                return true;
            return false;
        }

        machine = new CombatActionMachine(data.plan(), pacing);


        if (!machine.canStart(context))
            return true;

        machine.start(context);
        return false;
    }

    @Override
    public boolean canContinue(NpcCombatContext context) {
        return machine == null || machine.canContinue(context);
    }

    @Override
    public void stop(NpcCombatContext context) {
        if (machine != null) {
            machine.stop(context);
            machine = null;
        }
        if (data != null)
            service.remove(data.actorId());
        data = null;
    }

    public CombatAiData data() {
        return data;
    }

    @Override
    public String debugName() {
        if (data == null)
            return "CombatAiPlannerModule(none)";
        if (machine != null)
            return machine.debugName();
        if (data.plan() == null)
            return "CombatAiPlannerModule(" + data.stage() + ")";
        return "CombatAiPlannerModule(" + data.plan().runtime().descriptor().id() + ")";
    }

    public static final class CombatAiService {
        private final Map<UUID, CombatAiData> data = new HashMap<>();

        public CombatAiData begin(UUID actorId) {
            var value = new CombatAiData(actorId);
            data.put(actorId, value);
            return value;
        }

        public CombatAiData get(UUID actorId) {
            return data.get(actorId);
        }

        public void register(CombatAiData value) {
            if (value != null)
                data.put(value.actorId(), value);
        }

        public void remove(UUID actorId) {
            data.remove(actorId);
        }
    }
}
