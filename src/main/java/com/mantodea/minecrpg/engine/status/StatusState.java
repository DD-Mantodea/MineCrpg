package com.mantodea.minecrpg.engine.status;

public record StatusState(String id, StatusDuration duration, int remainingRounds, int layers) {
    public StatusState {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("status id cannot be blank");

        if (duration == null)
            throw new IllegalArgumentException("duration cannot be null");

        if (duration == StatusDuration.ROUNDS && remainingRounds <= 0)
            throw new IllegalArgumentException("round status needs a positive duration");

        if (layers <= 0)
            throw new IllegalArgumentException("layers must be positive");
    }

    public StatusState withLayers(int layers) {
        return new StatusState(id, duration, remainingRounds, layers);
    }
}
