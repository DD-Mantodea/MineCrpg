package com.mantodea.minecrpg.client.input;

import org.lwjgl.glfw.GLFW;

import com.mantodea.minecrpg.client.ui.party.PartySidebarHud;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class PartySidebarInputHandler {
    public PartySidebarInputHandler() {
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMouseButton(InputEvent.MouseButton.Pre event) {
        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null || minecraft.screen != null)
            return;

        if (!PartySidebarHud.isMouseOverHud())
            return;

        var guiX = toGuiX(minecraft);
        var guiY = toGuiY(minecraft);
        var action = event.getAction();

        if (action == GLFW.GLFW_PRESS) {
            PartySidebarHud.INSTANCE.handleMousePressed(guiX, guiY, event.getButton());
        } else if (action == GLFW.GLFW_RELEASE) {
            PartySidebarHud.INSTANCE.handleMouseReleased(guiX, guiY, event.getButton());
        }

        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null || minecraft.screen != null)
            return;

        if (!PartySidebarHud.isMouseOverHud())
            return;

        PartySidebarHud.INSTANCE.handleMouseScrolled(
            toGuiX(minecraft),
            toGuiY(minecraft),
            event.getScrollDeltaX(),
            event.getScrollDeltaY()
        );

        event.setCanceled(true);
    }

    private static double toGuiX(Minecraft minecraft) {
        var window = minecraft.getWindow();

        return minecraft.mouseHandler.xpos()
            * window.getGuiScaledWidth()
            / window.getScreenWidth();
    }

    private static double toGuiY(Minecraft minecraft) {
        var window = minecraft.getWindow();

        return minecraft.mouseHandler.ypos()
            * window.getGuiScaledHeight()
            / window.getScreenHeight();
    }
}
