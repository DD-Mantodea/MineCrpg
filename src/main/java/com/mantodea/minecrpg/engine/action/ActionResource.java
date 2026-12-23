package com.mantodea.minecrpg.engine.action;

public interface ActionResource {
    boolean canSpend(double amount);

    boolean spend(double amount);

    void restore(double amount);
}
