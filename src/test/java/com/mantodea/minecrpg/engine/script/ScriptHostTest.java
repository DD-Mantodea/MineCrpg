package com.mantodea.minecrpg.engine.script;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ScriptHostTest {
    @AfterEach
    void clearScripts() {
        ScriptHost.clear();
    }

    @Test
    void loadsGuidScriptWithoutReturningHookTable() {
        var guid = UUID.fromString("abcdefab-cdef-abcd-efab-cdefabcdefab");

        ScriptHost.loadGuidSource(
            guid,
            "function on_trigger_enter(ctx) return 'ok' end",
            "test"
        );

        var script = ScriptHost.getScript(guid);

        assertTrue(script.get("on_trigger_enter").isfunction());
    }
}
