package com.mantodea.minecrpg.client.debug;

import imgui.ImGui;
import imgui.type.ImBoolean;

public final class DebugWindow {
    private DebugWindow() {}

    public static void render() {
        var wasOpen = ClientDebugState.windowOpen;
        var open = new ImBoolean(wasOpen);

        if (ImGui.begin("MineCrpg Debug", open)) {
            ImGui.text("Client debug overlays");
            ImGui.separator();

            var changed = false;

            changed |= set("Nav Mesh", ClientDebugState.showNavMesh, value -> ClientDebugState.showNavMesh = value);
            changed |= set("Regions", ClientDebugState.showRegions, value -> ClientDebugState.showRegions = value);
            changed |= set("Triggers", ClientDebugState.showTriggers, value -> ClientDebugState.showTriggers = value);
            changed |= set("Spawn Points", ClientDebugState.showSpawns, value -> ClientDebugState.showSpawns = value);

            if (changed)
                ClientDebugConfig.save();

            ImGui.separator();
            ImGui.text("Shortcut: J");
        }

        ImGui.end();
        ClientDebugState.windowOpen = open.get();

        if (wasOpen != ClientDebugState.windowOpen)
            ClientDebugConfig.save();
    }

    private static boolean set(String label, boolean value, java.util.function.Consumer<Boolean> setter) {
        var state = new ImBoolean(value);
        var changed = ImGui.checkbox(label, state);
        setter.accept(state.get());
        return changed;
    }
}
