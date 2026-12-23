package com.mantodea.minecrpg.engine.ai.combat.script;

import static com.mantodea.minecrpg.engine.ai.combat.CombatAiTypes.CombatAiActionType;
import static com.mantodea.minecrpg.engine.ai.combat.CombatAiTypes.CombatAiFlags;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;

import com.mantodea.minecrpg.engine.ai.combat.CombatActionRuntime;
import com.mantodea.minecrpg.engine.ai.combat.CombatActionTarget;
import com.mantodea.minecrpg.engine.ai.combat.CombatAiAction;
import com.mantodea.minecrpg.engine.ai.combat.CombatAiScore;
import com.mantodea.minecrpg.engine.ai.combat.NpcCombatContext;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public final class LuaAiContext {
    private final NpcCombatContext context;

    private final LuaCombatScript script;

    private final LuaAiState state;

    private final Consumer<CombatAiAction> planSink;

    public LuaAiContext(NpcCombatContext context, LuaCombatScript script, LuaAiState state) {
        this(context, script, state, plan -> {});
    }

    public LuaAiContext(
        NpcCombatContext context,
        LuaCombatScript script,
        LuaAiState state,
        Consumer<CombatAiAction> planSink
    ) {
        this.context = context;
        this.script = script;
        this.state = state;
        this.planSink = planSink == null ? plan -> {} : planSink;
    }

    public String profileId() {
        return script.id().toString();
    }

    public String npcId() {
        return context.npc().getStringUUID();
    }

    public LuaTable position() {
        return positionTable(context.npc().position());
    }

    public boolean active() {
        var runtime = runtime();
        return runtime != null && runtime.isActive(context);
    }

    public boolean canAct() {
        var runtime = runtime();
        return runtime != null && runtime.canAct(context);
    }

    public double remainingMovement() {
        var runtime = runtime();
        return runtime == null ? 0.0 : runtime.remainingMovement(context);
    }

    public double actionRange(String actionId) {
        var binding = binding(actionId);
        if (binding == null)
            return 0.0;

        var range = binding.descriptor().range();
        return range > 0.0 ? range : 1.5;
    }

    public boolean spendMovement(double distance) {
        var runtime = runtime();
        return runtime != null && runtime.spendMovement(context, distance);
    }

    public LuaTable actions() {
        var result = new LuaTable();
        var index = 1;

        for (var actionId : script.resolver().actionIds())
            result.set(index++, LuaValue.valueOf(actionId.toString()));

        return result;
    }

    public LuaTable enemyTargets() {
        var result = new LuaTable();
        var runtime = runtime();
        var targets = runtime == null ? List.<CombatActionTarget>of() : runtime.enemyTargets(context);
        var index = 1;

        for (var target : targets)
            result.set(index++, targetTable(target));

        return result;
    }

    public LuaTable nearestEnemy() {
        var targets = runtimeEnemyTargets();

        if (targets.isEmpty())
            return null;

        var nearest = targets.get(0);

        for (var target : targets)
            if (distance(target) < distance(nearest))
                nearest = target;

        return targetTable(nearest);
    }

    public double distanceTo(String targetId) {
        for (var target : runtimeEnemyTargets())
            if (target.id().equals(targetId))
                return distance(target);

        return Double.POSITIVE_INFINITY;
    }

    public boolean moveTo(double x, double y, double z) {
        context.npc().getNavigation().moveTo(x, y, z, 1.0D);
        return true;
    }

    public boolean moveToTarget(String targetId) {
        for (var target : runtimeEnemyTargets()) {
            if (target.id().equals(targetId)) {
                context.npc().getNavigation().moveTo(
                    target.position().x,
                    target.position().y,
                    target.position().z,
                    1.0D
                );
                return true;
            }
        }

        return false;
    }

    public boolean setPlan(String actionId, LuaValue targetIds) {
        var binding = binding(actionId);
        if (binding == null)
            return false;

        var selected = selectTargets(targetIds);
        if (selected.isEmpty())
            return false;

        var target = selected.get(0);
        var score = new CombatAiScore(0.0, 0.0, 0.0);
        score.finish(true);
        var action = new CombatAiAction(
            binding.runtime(),
            target,
            score,
            CombatAiActionType.SPELL,
            CombatAiFlags.CAN_EXECUTE_THIS_TURN | CombatAiFlags.HAS_POSITION,
            context.npc().position().distanceTo(target.position())
        );
        planSink.accept(action);
        return true;
    }

    public boolean executeAction(String actionId, LuaValue targetIds) {
        return executeAction(
            actionId,
            targetIds,
            context.npc().getX(),
            context.npc().getY(),
            context.npc().getZ()
        );
    }

    public boolean executeAction(String actionId, LuaValue targetIds, double aimX, double aimY, double aimZ) {
        var binding = binding(actionId);
        if (binding == null)
            return false;

        var selected = selectTargets(targetIds);
        if (selected.isEmpty())
            return false;

        var result = binding.runtime().execute(
            context,
            binding.descriptor(),
            selected,
            new Vec3(aimX, aimY, aimZ)
        );

        return result != null && result.success();
    }

    public LuaValue stateGet(String key) {
        var value = state.value(key);

        if (value == null)
            return LuaValue.NIL;

        if (value instanceof String text)
            return LuaValue.valueOf(text);

        if (value instanceof Boolean bool)
            return LuaValue.valueOf(bool);

        if (value instanceof Number number)
            return LuaValue.valueOf(number.doubleValue());

        return LuaValue.valueOf(value.toString());
    }

    public boolean stateHas(String key) {
        return state.contains(key);
    }

    public void stateSet(String key, LuaValue value) {
        if (value == null || value.isnil()) {
            state.remove(key);
            return;
        }

        if (value.isboolean()) {
            state.setBoolean(key, value.toboolean());
            return;
        }

        if (value.isnumber()) {
            state.setNumber(key, value.todouble());
            return;
        }

        state.setString(key, value.tojstring());
    }

    public void stateRemove(String key) {
        state.remove(key);
    }

    private List<CombatActionTarget> runtimeEnemyTargets() {
        var runtime = runtime();
        return runtime == null ? List.of() : runtime.enemyTargets(context);
    }

    private CombatActionRuntime runtime() {
        for (var actionId : script.resolver().actionIds()) {
            var binding = script.resolver().resolve(actionId).orElse(null);

            if (binding != null)
                return binding.runtime();
        }

        return null;
    }

    private CombatActionBinding binding(String actionId) {
        if (actionId == null)
            return null;

        var id = ResourceLocation.tryParse(actionId);
        return id == null ? null : script.resolver().resolve(id).orElse(null);
    }

    private List<CombatActionTarget> selectTargets(LuaValue targetIds) {
        var known = runtimeEnemyTargets();
        var ids = new ArrayList<String>();

        if (targetIds == null || targetIds.isnil())
            return List.of();

        if (targetIds.istable()) {
            var table = targetIds.checktable();

            for (var index = 1; index <= table.length(); index++) {
                var value = table.get(index);

                if (!value.isnil())
                    ids.add(value.tojstring());
            }
        } else {
            ids.add(targetIds.tojstring());
        }

        var result = new ArrayList<CombatActionTarget>();

        for (var id : ids)
            for (var target : known)
                if (target.id().equals(id))
                    result.add(target);

        return result;
    }

    private LuaTable targetTable(CombatActionTarget target) {
        var row = new LuaTable();
        row.set("id", LuaValue.valueOf(target.id()));
        row.set("x", LuaValue.valueOf(target.position().x));
        row.set("y", LuaValue.valueOf(target.position().y));
        row.set("z", LuaValue.valueOf(target.position().z));
        row.set("distance", LuaValue.valueOf(distance(target)));
        return row;
    }

    private double distance(CombatActionTarget target) {
        return context.npc().position().distanceTo(target.position());
    }

    private static LuaTable positionTable(Vec3 position) {
        var table = new LuaTable();
        table.set("x", LuaValue.valueOf(position.x));
        table.set("y", LuaValue.valueOf(position.y));
        table.set("z", LuaValue.valueOf(position.z));
        return table;
    }
}
