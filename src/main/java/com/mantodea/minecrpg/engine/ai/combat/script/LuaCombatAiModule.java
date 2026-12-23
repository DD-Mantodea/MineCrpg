package com.mantodea.minecrpg.engine.ai.combat.script;

import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.engine.ai.combat.CombatActionMachine;
import com.mantodea.minecrpg.engine.ai.combat.CombatAiAction;
import com.mantodea.minecrpg.engine.ai.combat.CombatAiPacing;
import com.mantodea.minecrpg.engine.ai.combat.NpcCombatContext;
import com.mantodea.minecrpg.engine.ai.combat.NpcCombatModule;

public final class LuaCombatAiModule implements NpcCombatModule {
    private final LuaCombatScript script;

    private final LuaValue canStart;

    private final LuaValue start;

    private final LuaValue tick;

    private final LuaValue stop;

    private final LuaValue canContinue;

    private final int priority;

    private LuaAiContext context;

    private CombatAiAction pendingPlan;

    private CombatActionMachine machine;

    public LuaCombatAiModule(LuaCombatScript script) {
        if (script == null)
            throw new IllegalArgumentException("lua combat script is required");

        this.script = script;
        this.canStart = script.table().get("can_start");
        this.start = script.table().get("start");
        this.tick = script.table().get("tick");
        this.stop = script.table().get("stop");
        this.canContinue = script.table().get("can_continue");
        this.priority = script.table().get("priority").optint(0);
    }

    @Override
    public int priority() {
        return priority;
    }

    @Override
    public boolean canStart(NpcCombatContext context) {
        var luaContext = ensureContext(context);

        if (canStart.isnil())
            return true;

        try {
            return call(canStart, luaContext).toboolean();
        } catch (RuntimeException exception) {
            log("can_start", exception);
            return false;
        }
    }

    @Override
    public void start(NpcCombatContext context) {
        pendingPlan = null;
        machine = null;
        var luaContext = ensureContext(context);

        if (start.isnil())
            return;

        try {
            call(start, luaContext);
        } catch (RuntimeException exception) {
            log("start", exception);
        }
    }

    @Override
    public boolean tick(NpcCombatContext context) {
        if (machine != null)
            return machine.tick(context);

        if (pendingPlan != null) {
            var plan = pendingPlan;
            pendingPlan = null;
            machine = new CombatActionMachine(plan, CombatAiPacing.DEFAULT);

            if (machine.canStart(context))
                machine.start(context);
            else
                machine = null;

            return false;
        }

        var luaContext = ensureContext(context);

        if (tick.isnil())
            return true;

        try {
            var result = call(tick, luaContext);

            if (result.isboolean())
                return result.toboolean();

            if (result.isstring())
                return "done".equalsIgnoreCase(result.tojstring());

            return false;
        } catch (RuntimeException exception) {
            log("tick", exception);
            return true;
        }
    }

    @Override
    public boolean canContinue(NpcCombatContext context) {
        if (canContinue.isnil())
            return true;

        try {
            return call(canContinue, ensureContext(context)).toboolean();
        } catch (RuntimeException exception) {
            log("can_continue", exception);
            return false;
        }
    }

    @Override
    public void stop(NpcCombatContext context) {
        if (machine != null) {
            machine.stop(context);
            machine = null;
        }
        pendingPlan = null;

        if (context == null || stop.isnil()) {
            this.context = null;
            return;
        }

        try {
            call(stop, ensureContext(context));
        } catch (RuntimeException exception) {
            log("stop", exception);
        }

        this.context = null;
    }

    @Override
    public String debugName() {
        return "LuaCombatAiModule(" + script.id() + ")";
    }

    private LuaAiContext ensureContext(NpcCombatContext context) {
        if (this.context == null) {
            this.context = new LuaAiContext(
                context,
                script,
                LuaAiStateStore.state(context.npc().getUUID(), script.id()),
                plan -> pendingPlan = plan
            );
        }

        return this.context;
    }

    private static LuaValue call(LuaValue function, LuaAiContext context) {
        return function.call(CoerceJavaToLua.coerce(context));
    }

    private static void log(String callback, RuntimeException exception) {
        MineCrpg.LOGGER.error("Lua combat AI {} failed", callback, exception);
    }
}
