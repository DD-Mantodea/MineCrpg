package com.mantodea.minecrpg.engine.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public final class CombatSessionStore {
    private static final ConcurrentHashMap<String, CombatSession<?>> SESSIONS = new ConcurrentHashMap<>();

    private CombatSessionStore() {}

    public static void register(CombatSession<?> session) {
        if (session == null)
            throw new IllegalArgumentException("combat session is required");

        SESSIONS.put(session.id(), session);
        session.addFinishListener(() -> SESSIONS.remove(session.id(), session));
    }

    public static void remove(String id) {
        if (id != null)
            SESSIONS.remove(id);
    }

    public static CombatSession<?> get(String id) {
        return id == null ? null : SESSIONS.get(id);
    }

    public static List<CombatSession<?>> activeSessions() {
        return new ArrayList<>(SESSIONS.values());
    }

    public static void clear() {
        SESSIONS.clear();
    }
}
