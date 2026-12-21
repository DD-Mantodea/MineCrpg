package com.mantodea.minecrpg.engine.characterdata;

import java.util.LinkedHashMap;
import java.util.Map;

public final class CharacterDataSyncModel {
    public int entityId;

    public boolean full;

    public Map<String, ResourceState> resources = new LinkedHashMap<>();

    public Map<String, Double> derived = new LinkedHashMap<>();

    public Map<String, Object> data = new LinkedHashMap<>();

    public static final class ResourceState {
        public double current;

        public double max;

        public double remaining;
    }
}
