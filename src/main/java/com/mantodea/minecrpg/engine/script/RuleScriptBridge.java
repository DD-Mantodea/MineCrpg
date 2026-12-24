package com.mantodea.minecrpg.engine.script;

import java.util.UUID;

import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import com.mantodea.minecrpg.engine.content.ContentCatalog;
import com.mantodea.minecrpg.engine.content.RootTemplate;
import com.mantodea.minecrpg.engine.event.RuleEvents;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.neoforged.bus.api.IEventBus;

public final class RuleScriptBridge {
    private RuleScriptBridge() {}

    public static void install(IEventBus events) {
        events.addListener(RuleEvents.CombatStarted.class, RuleScriptBridge::combatStarted);
        events.addListener(RuleEvents.CombatEnded.class, RuleScriptBridge::combatEnded);
        events.addListener(RuleEvents.TurnStarted.class, RuleScriptBridge::turnStarted);
        events.addListener(RuleEvents.TurnEnded.class, RuleScriptBridge::turnEnded);
        events.addListener(RuleEvents.ActionStarted.class, RuleScriptBridge::actionStarted);
        events.addListener(RuleEvents.ActionCompleted.class, RuleScriptBridge::actionCompleted);
        events.addListener(RuleEvents.ActionFailed.class, RuleScriptBridge::actionFailed);
        events.addListener(RuleEvents.AttackHit.class, RuleScriptBridge::attackHit);
        events.addListener(RuleEvents.AttackMiss.class, RuleScriptBridge::attackMiss);
        events.addListener(RuleEvents.DamageApplied.class, RuleScriptBridge::damageApplied);
        events.addListener(RuleEvents.EntityDied.class, RuleScriptBridge::entityDied);
        events.addListener(RuleEvents.StatusAdded.class, RuleScriptBridge::statusAdded);
        events.addListener(RuleEvents.StatusRemoved.class, RuleScriptBridge::statusRemoved);
        events.addListener(RuleEvents.StatusExpired.class, RuleScriptBridge::statusExpired);
    }

    private static void combatStarted(RuleEvents.CombatStarted event) {
        for (var participant : event.participantIds()) {
            var context = context("combat_start", participant);
            context.set("session", event.sessionId());
            dispatch(participant, "on_combat_start", context);
        }
    }

    private static void combatEnded(RuleEvents.CombatEnded event) {
        for (var participant : event.participantIds()) {
            var context = context("combat_end", participant);
            context.set("session", event.sessionId());
            dispatch(participant, "on_combat_end", context);
        }
    }

    private static void turnStarted(RuleEvents.TurnStarted event) {
        var context = context("turn_start", event.participantId());
        context.set("round", event.round());
        dispatch(event.participantId(), "on_turn_start", context);
    }

    private static void turnEnded(RuleEvents.TurnEnded event) {
        var context = context("turn_end", event.participantId());
        context.set("round", event.round());
        dispatch(event.participantId(), "on_turn_end", context);
    }

    private static void actionStarted(RuleEvents.ActionStarted event) {
        var context = context("action_start", event.actorId());
        context.set("action", event.actionId().toString());
        context.set("target", handle(event.targetId()));
        dispatch(event.actorId(), "on_action_start", context);
    }

    private static void actionCompleted(RuleEvents.ActionCompleted event) {
        var context = context("action_complete", event.actorId());
        context.set("action", event.actionId().toString());
        context.set("target", handle(event.targetId()));
        dispatch(event.actorId(), "on_action_complete", context);
    }

    private static void actionFailed(RuleEvents.ActionFailed event) {
        var context = context("action_fail", event.actorId());
        context.set("action", event.actionId().toString());
        context.set("target", handle(event.targetId()));
        context.set("reason", event.reason() == null ? "" : event.reason());
        dispatch(event.actorId(), "on_action_fail", context);
    }

    private static void attackHit(RuleEvents.AttackHit event) {
        var context = context("attack_hit", event.actorId());
        context.set("action", event.actionId().toString());
        context.set("target", handle(event.targetId()));
        dispatch(event.actorId(), "on_attack_hit", context);
    }

    private static void attackMiss(RuleEvents.AttackMiss event) {
        var context = context("attack_miss", event.actorId());
        context.set("action", event.actionId().toString());
        context.set("target", handle(event.targetId()));
        dispatch(event.actorId(), "on_attack_miss", context);
    }

    private static void damageApplied(RuleEvents.DamageApplied event) {
        var context = context("damage", event.targetId());
        context.set("amount", event.amount());
        context.set("target", handle(event.targetId()));
        dispatch(event.targetId(), "on_damage", context);
    }

    private static void entityDied(RuleEvents.EntityDied event) {
        var context = context("death", event.entityId());
        dispatch(event.entityId(), "on_death", context);
    }

    private static void statusAdded(RuleEvents.StatusAdded event) {
        var context = context("status_add", event.entityId());
        context.set("status", event.statusId());
        dispatch(event.entityId(), "on_status_add", context);
    }

    private static void statusRemoved(RuleEvents.StatusRemoved event) {
        var context = context("status_remove", event.entityId());
        context.set("status", event.statusId());
        dispatch(event.entityId(), "on_status_remove", context);
    }

    private static void statusExpired(RuleEvents.StatusExpired event) {
        var context = context("status_expire", event.entityId());
        context.set("status", event.statusId());
        dispatch(event.entityId(), "on_status_expire", context);
    }

    private static LuaTable context(String eventName, String entityGuid) {
        var table = new LuaTable();
        table.set("event", eventName);
        table.set("self", handle(entityGuid));
        table.set("actor", handle(entityGuid));
        table.set("target", handle(entityGuid));
        table.set("state", stateTable(entityGuid));
        ScriptContexts.installLookup(table);
        ScriptContexts.installActions(table, new ScriptActionContext(
            ScriptEntityRegistry.level(uuid(entityGuid)),
            uuid(entityGuid),
            null,
            eventName
        ));
        return table;
    }

    private static LuaTable stateTable(String entityGuid) {
        var table = new LuaTable();
        var state = state(entityGuid);

        table.set("get", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                var key = args.arg(1).optjstring("");
                var tag = state.get(key);

                if (tag == null)
                    return LuaValue.NIL;

                return switch (tag.getId()) {
                    case Tag.TAG_STRING -> LuaValue.valueOf(tag.getAsString());
                    case Tag.TAG_BYTE -> LuaValue.valueOf(((NumericTag) tag).getAsByte());
                    case Tag.TAG_SHORT -> LuaValue.valueOf(((NumericTag) tag).getAsShort());
                    case Tag.TAG_INT -> LuaValue.valueOf(((NumericTag) tag).getAsInt());
                    case Tag.TAG_LONG -> LuaValue.valueOf(((NumericTag) tag).getAsLong());
                    case Tag.TAG_FLOAT -> LuaValue.valueOf(((NumericTag) tag).getAsFloat());
                    case Tag.TAG_DOUBLE -> LuaValue.valueOf(((NumericTag) tag).getAsDouble());
                    default -> LuaValue.NIL;
                };
            }
        });

        table.set("set", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                var key = args.arg(1).optjstring("");
                var value = args.arg(2);

                if (key.isEmpty())
                    return LuaValue.FALSE;

                if (value.isboolean())
                    state.putBoolean(key, value.toboolean());
                else if (value.isint())
                    state.putInt(key, value.toint());
                else if (value.isnumber())
                    state.putDouble(key, value.todouble());
                else if (value.isstring())
                    state.putString(key, value.tojstring());
                else
                    return LuaValue.FALSE;

                return LuaValue.TRUE;
            }
        });

        table.set("remove", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                state.remove(args.arg(1).optjstring(""));
                return LuaValue.TRUE;
            }
        });

        return table;
    }

    private static CompoundTag state(String entityGuid) {
        try {
            return ScriptStateStore.state(UUID.fromString(entityGuid));
        } catch (RuntimeException exception) {
            return new CompoundTag();
        }
    }

    private static void dispatch(String entityId, String hook, LuaTable context) {
        var scriptGuid = scriptGuid(entityId);

        if (scriptGuid != null)
            ScriptHost.call(scriptGuid, hook, context);
    }

    private static UUID scriptGuid(String entityId) {
        UUID entityGuid;

        try {
            entityGuid = UUID.fromString(entityId);
        } catch (RuntimeException exception) {
            return null;
        }

        var rootTemplateGuid = ScriptEntityRegistry.rootTemplate(entityGuid);
        if (rootTemplateGuid == null)
            return null;

        return ContentCatalog.template(rootTemplateGuid)
            .map(RootTemplate::scriptGuid)
            .orElse(null);
    }

    private static UUID uuid(String value) {
        try {
            return value == null ? null : UUID.fromString(value);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private static LuaValue handle(String entityId) {
        var guid = uuid(entityId);
        return guid == null ? LuaValue.NIL : ScriptHandle.entity(guid).toLua();
    }

    private static UUID rootTemplateGuid(String entityId) {
        try {
            return ScriptEntityRegistry.rootTemplate(UUID.fromString(entityId));
        } catch (RuntimeException exception) {
            return null;
        }
    }
}
