package com.mantodea.minecrpg.engine.lifecycle;

import java.util.ArrayList;
import java.util.Objects;

public final class ResetCoordinator {
    private final ArrayList<Resettable> components = new ArrayList<>();

    public void register(Resettable component) {
        Objects.requireNonNull(component, "component cannot be null");

        components.add(component);
    }

    public void resetAll() {
        for (var component : components)
            component.reset();
    }

    public int size() {
        return components.size();
    }
}
