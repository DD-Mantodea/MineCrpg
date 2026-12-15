package com.mantodea.minecrpg.engine.runtime;

import java.util.ArrayList;
import java.util.Objects;

public final class TurnScheduler<T> {
    private final ArrayList<T> order;

    private int index;

    private int round = 1;

    public TurnScheduler(ArrayList<T> order) {
        Objects.requireNonNull(order, "order cannot be null");

        if (order.isEmpty())
            throw new IllegalArgumentException("order cannot be empty");

        for (var entry : order) {
            if (entry == null)
                throw new IllegalArgumentException("order cannot contain null");
        }

        this.order = new ArrayList<>(order);
    }

    public T current() {
        return order.get(index);
    }

    public int index() {
        return index;
    }

    public int round() {
        return round;
    }

    public boolean advance() {
        index++;

        if (index < order.size())
            return false;

        index = 0;

        round++;

        return true;
    }

    public void reset() {
        index = 0;

        round = 1;
    }

    public ArrayList<T> order() {
        return new ArrayList<>(order);
    }
}
