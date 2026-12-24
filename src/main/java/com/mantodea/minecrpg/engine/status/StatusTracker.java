package com.mantodea.minecrpg.engine.status;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Objects;
import java.util.Map;

public final class StatusTracker {
    public interface Listener {
        void onAdded(String statusId, StatusState state);

        void onRemoved(String statusId, StatusState state);

        void onExpired(String statusId, StatusState state);
    }

    private final HashMap<String, StatusState> statuses = new HashMap<>();

    private Listener listener;

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void put(StatusState state) {
        Objects.requireNonNull(state, "state cannot be null");

        statuses.put(state.id(), state);

        if (listener != null)
            listener.onAdded(state.id(), state);
    }

    public void remove(String id) {
        Objects.requireNonNull(id, "id cannot be null");

        var removed = statuses.remove(id);

        if (removed != null && listener != null)
            listener.onRemoved(id, removed);
    }

    public boolean has(String id) {
        return statuses.containsKey(id);
    }

    public StatusState get(String id) {
        return statuses.get(id);
    }

    public void addLayers(String id, int amount, int maxLayers) {
        if (amount <= 0 || maxLayers <= 0)
            throw new IllegalArgumentException("layer amounts must be positive");

        var current = statuses.get(id);

        if (current == null)
            throw new IllegalArgumentException("Unknown status: " + id);

        statuses.put(id, current.withLayers(Math.min(maxLayers, current.layers() + amount)));
    }

    public void tickRoundStart() {
        for (Iterator<Map.Entry<String, StatusState>> iterator = statuses.entrySet().iterator(); iterator.hasNext();) {
            var entry = iterator.next();

            var state = entry.getValue();

            if (state.duration() != StatusDuration.ROUNDS)
                continue;

            if (state.remainingRounds() <= 1) {
                iterator.remove();

                if (listener != null)
                    listener.onExpired(state.id(), state);
            } else {
                entry.setValue(new StatusState(
                    state.id(),
                    state.duration(),
                    state.remainingRounds() - 1,
                    state.layers()
                ));
            }
        }
    }

    public void rest() {
        var iterator = statuses.entrySet().iterator();

        while (iterator.hasNext()) {
            var entry = iterator.next();

            if (entry.getValue().duration() != StatusDuration.UNTIL_REST)
                continue;

            iterator.remove();

            if (listener != null)
                listener.onRemoved(entry.getKey(), entry.getValue());
        }
    }

    public int size() {
        return statuses.size();
    }

    public ArrayList<StatusState> all() {
        return new ArrayList<>(statuses.values());
    }
}
