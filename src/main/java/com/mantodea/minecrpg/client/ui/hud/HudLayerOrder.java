package com.mantodea.minecrpg.client.ui.hud;

public enum HudLayerOrder {
    BACKGROUND(0),
    CONTENT(100),
    OVERLAY(200),
    HOVER(300);

    private final int rank;

    HudLayerOrder(int rank) {
        this.rank = rank;
    }

    public int rank() {
        return rank;
    }
}
