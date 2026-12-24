package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.UUID;

import org.luaj.vm2.LuaValue;

import com.mantodea.minecrpg.engine.npc.NpcEntity;
import com.mantodea.minecrpg.engine.script.ScriptActions;
import com.mantodea.minecrpg.engine.script.ScriptHandle;
import com.mantodea.minecrpg.engine.status.StatusDuration;
import com.mantodea.minecrpg.engine.status.StatusState;
import com.mantodea.minecrpg.engine.turn.TurnSessionStore;

import net.minecraft.server.level.ServerPlayer;

public final class ScriptCombatActions {
    private ScriptCombatActions() {}

    public static void register() {
        ScriptActions.register("start_combat", (context, args) -> {
            if (context.level() == null)
                return LuaValue.FALSE;

            var playerHandle = ScriptHandle.from(args.arg(1), ScriptHandle.Kind.ENTITY);
            var npcHandle = ScriptHandle.from(args.arg(2), ScriptHandle.Kind.ENTITY);

            if (playerHandle == null || npcHandle == null)
                return LuaValue.FALSE;

            var player = context.level().getPlayerByUUID(playerHandle.guid());
            var entity = context.level().getEntities().get(npcHandle.guid());

            if (!(player instanceof ServerPlayer serverPlayer) || !(entity instanceof NpcEntity npc))
                return LuaValue.FALSE;

            return LuaValue.valueOf(XTeamYCombatController.startEncounter(npc, serverPlayer));
        });

        ScriptActions.register("finish_combat", (context, args) -> {
            return LuaValue.valueOf(XTeamYCombatController.finishSession(args.arg(1).optjstring("")));
        });

        ScriptActions.register("apply_damage", (context, args) -> {
            var entity = ScriptHandle.from(args.arg(1), ScriptHandle.Kind.ENTITY);
            var amount = args.arg(2).optint(0);

            if (entity == null || amount < 0)
                return LuaValue.FALSE;

            var combatant = combatant(entity.guid().toString());

            if (combatant == null)
                return LuaValue.FALSE;

            combatant.applyDamage(amount);
            return LuaValue.TRUE;
        });

        ScriptActions.register("add_status", (context, args) -> {
            var entity = ScriptHandle.from(args.arg(1), ScriptHandle.Kind.ENTITY);
            var statusId = args.arg(2).optjstring("");
            var rounds = Math.max(1, args.arg(3).optint(3));
            var layers = Math.max(1, args.arg(4).optint(1));
            var combatant = entity == null ? null : combatant(entity.guid().toString());

            if (combatant == null || statusId.isBlank())
                return LuaValue.FALSE;

            combatant.statuses().put(new StatusState(statusId, StatusDuration.ROUNDS, rounds, layers));
            return LuaValue.TRUE;
        });

        ScriptActions.register("remove_status", (context, args) -> {
            var entity = ScriptHandle.from(args.arg(1), ScriptHandle.Kind.ENTITY);
            var combatant = entity == null ? null : combatant(entity.guid().toString());
            var statusId = args.arg(2).optjstring("");

            if (combatant == null || statusId.isBlank())
                return LuaValue.FALSE;

            combatant.statuses().remove(statusId);
            return LuaValue.TRUE;
        });
    }

    private static CombatantState combatant(String entityId) {
        var session = TurnSessionStore.forCharacter(entityId);

        if (!(session instanceof XTeamYCombatSession combat))
            return null;

        return combat.findParticipant(entityId).orElse(null);
    }
}
