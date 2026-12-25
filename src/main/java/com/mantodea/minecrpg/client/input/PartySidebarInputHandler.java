package com.mantodea.minecrpg.client.input;

import org.lwjgl.glfw.GLFW;

import com.mantodea.minecrpg.client.ui.hud.HudInteraction;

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
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null || minecraft.screen != null)
            return;

        var guiX = HudInteraction.toGuiX(minecraft);
        var guiY = HudInteraction.toGuiY(minecraft);
        var action = event.getAction();
        var handled = false;

        if (action == GLFW.GLFW_PRESS) {
            handled = HudInteraction.dispatchMousePressed(guiX, guiY, event.getButton());
        } else if (action == GLFW.GLFW_RELEASE) {
            handled = HudInteraction.dispatchMouseReleased(guiX, guiY, event.getButton());
        }

        if (handled)
            event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null || minecraft.screen != null)
            return;

        if (HudInteraction.dispatchMouseScrolled(
            HudInteraction.toGuiX(minecraft),
            HudInteraction.toGuiY(minecraft),
            event.getScrollDeltaX(),
            event.getScrollDeltaY()
        ))
            event.setCanceled(true);
    }
}
