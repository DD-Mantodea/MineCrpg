package com.mantodea.minecrpg.client.debug;

import com.mantodea.minecrpg.MineCrpg;

import imgui.ImGui;
import imgui.flag.ImGuiConfigFlags;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

public final class ImGuiClient {
    private static ImGuiImplGlfw imGuiGlfw;
    private static ImGuiImplGl3 imGuiGl3;
    private static boolean initialized;
    private static boolean failed;

    private ImGuiClient() {}

    public static boolean isMouseCaptured() {
        return com.mantodea.minecrpg.ModState.isEnabled() && initialized && ClientDebugState.windowOpen && ImGui.getIO().getWantCaptureMouse();
    }

    public static void onMouseButton(InputEvent.MouseButton.Pre event) {
        if (isMouseCaptured())
            event.setCanceled(true);
    }

    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (isMouseCaptured())
            event.setCanceled(true);
    }

    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (isMouseCaptured()) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;

        if (failed || !ClientDebugState.windowOpen)
            return;

        if (!initialized)
            initialize();

        if (failed || imGuiGlfw == null || imGuiGl3 == null)
            return;

        imGuiGlfw.newFrame();
        ImGui.newFrame();

        DebugWindow.render();

        ImGui.render();
        imGuiGl3.renderDrawData(ImGui.getDrawData());
    }

    private static void initialize() {
        try {
            var minecraft = Minecraft.getInstance();
            var windowHandle = minecraft.getWindow().getWindow();

            ImGui.createContext();
            ImGui.getIO().setFontGlobalScale(1.75F);
            ImGui.getIO().addConfigFlags(ImGuiConfigFlags.NoMouseCursorChange);
            ImGui.getIO().setMouseDrawCursor(false);

            imGuiGlfw = new ImGuiImplGlfw();
            imGuiGlfw.init(windowHandle, true);

            imGuiGl3 = new ImGuiImplGl3();
            imGuiGl3.init("#version 150");

            initialized = true;
        } catch (Throwable throwable) {
            failed = true;
            MineCrpg.LOGGER.error("Failed to initialize ImGui", throwable);
        }
    }
}
