package com.mantodea.minecrpg.navigation.graph;

public record PortalCrossing(NavPortal portal, boolean forward) {
    public PatchRef leaving() {
        return forward ? portal.from() : portal.to();
    }

    public PatchRef entering() {
        return forward ? portal.to() : portal.from();
    }
}
