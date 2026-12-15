package com.mantodea.minecrpg.client.session;

public final class ClientSessionState {
    private boolean active;

    public void activate() {
        active = true;
    }

    public void deactivate() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }
}
