package com.mantodea.minecrpg.engine.script;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class ScriptHandleTest {
    @Test
    void roundTripsLuaUserdata() {
        var guid = UUID.fromString("12345678-1234-1234-1234-1234567890ab");
        var lua = ScriptHandle.entity(guid).toLua();
        var result = ScriptHandle.from(lua, ScriptHandle.Kind.ENTITY);

        assertNotNull(result);
        assertEquals(guid, result.guid());
    }
}
