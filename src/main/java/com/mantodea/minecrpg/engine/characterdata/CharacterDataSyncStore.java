package com.mantodea.minecrpg.engine.characterdata;

import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;

public final class CharacterDataSyncStore {
    private static final Gson GSON = new Gson();

    private static final Map<Integer, CharacterDataSyncModel> BY_ENTITY = new HashMap<>();

    private static long revision;

    private CharacterDataSyncStore() {}

    public static void update(String json) {
        var incoming = GSON.fromJson(json, CharacterDataSyncModel.class);

        if (incoming == null)
            return;

        synchronized (BY_ENTITY) {
            var current = BY_ENTITY.get(incoming.entityId);

            if (incoming.full || current == null) {
                BY_ENTITY.put(incoming.entityId, incoming);
                revision++;
                return;
            }

            current.resources.putAll(incoming.resources);
            current.derived.putAll(incoming.derived);
            current.data.putAll(incoming.data);
            revision++;
        }
    }

    public static long revision() {
        synchronized (BY_ENTITY) {
            return revision;
        }
    }

    public static CharacterDataSyncModel get(int entityId) {
        synchronized (BY_ENTITY) {
            return BY_ENTITY.get(entityId);
        }
    }

    public static CharacterDataSyncModel.ResourceState getResource(int entityId, String id) {
        var model = get(entityId);
        return model == null ? null : model.resources.get(id);
    }

    public static Double getDerived(int entityId, String id) {
        var model = get(entityId);
        return model == null ? null : model.derived.get(id);
    }

    public static Object getData(int entityId, String id) {
        var model = get(entityId);
        return model == null ? null : model.data.get(id);
    }

    public static void clear() {
        synchronized (BY_ENTITY) {
            BY_ENTITY.clear();
            revision++;
        }
    }
}
