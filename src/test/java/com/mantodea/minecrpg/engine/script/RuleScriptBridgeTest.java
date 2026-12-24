package com.mantodea.minecrpg.engine.script;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.combat.CombatSession;
import com.mantodea.minecrpg.engine.content.ContentCatalog;
import com.mantodea.minecrpg.engine.content.RootTemplate;
import com.mantodea.minecrpg.engine.event.RuleEvents;
import com.mantodea.minecrpg.engine.turn.TurnParticipantState;

import net.minecraft.resources.ResourceLocation;

class RuleScriptBridgeTest {
    private static final UUID ENTITY_GUID = UUID.fromString("55555555-5555-5555-5555-555555555555");
    private static final UUID TEMPLATE_GUID = UUID.fromString("66666666-6666-6666-6666-666666666666");
    private static final UUID SCRIPT_GUID = UUID.fromString("77777777-7777-7777-7777-777777777777");

    @AfterEach
    void clear() {
        ContentCatalog.clear();
        ScriptEntityRegistry.clear();
        ScriptStateStore.clear();
        ScriptHost.clear();
    }

    @Test
    void dispatchesRuleEventsThroughRootTemplateScriptGuid() {
        ScriptHost.loadGuidSource(
            SCRIPT_GUID,
            "seen = 0\nfunction on_combat_start(ctx) seen = seen + 1 end\n"
                + "function on_damage(ctx) seen = seen + ctx.amount; "
                + "ctx.state.set('hits', (ctx.state.get('hits') or 0) + 1) end\n",
            "test"
        );
        ContentCatalog.registerTemplate(new RootTemplate(
            TEMPLATE_GUID,
            ResourceLocation.fromNamespaceAndPath("minecrpg", "npc"),
            SCRIPT_GUID
        ));
        ScriptEntityRegistry.register(ENTITY_GUID, TEMPLATE_GUID);

        var participant = new TurnParticipantState(ENTITY_GUID.toString(), 6.0, 1, 0);
        var session = new CombatSession<>(
            "script_bridge_test",
            List.of(participant),
            Map.of(participant.characterId(), participant)
        );

        session.start();
        session.events().post(new RuleEvents.DamageApplied(ENTITY_GUID.toString(), 4));

        assertEquals(5, ScriptHost.getScript(SCRIPT_GUID).get("seen").toint());
        assertEquals(1, ScriptStateStore.copy(ENTITY_GUID).getInt("hits"));
    }
}
