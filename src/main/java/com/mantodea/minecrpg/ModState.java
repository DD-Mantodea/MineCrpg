package com.mantodea.minecrpg;

/**
 * Global runtime switch for every MineCrpg system.
 * The client keybind toggles this flag and sends ModTogglePayload to the server.
 */
public final class ModState {
    private static volatile boolean enabled = true;

    private ModState() {}

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static boolean toggle() {
        enabled = !enabled;
        return enabled;
    }
}
