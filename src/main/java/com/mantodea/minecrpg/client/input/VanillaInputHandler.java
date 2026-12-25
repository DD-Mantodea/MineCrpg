package com.mantodea.minecrpg.client.input;

import org.lwjgl.glfw.GLFW;
import com.mantodea.minecrpg.client.debug.ImGuiClient;
import com.mantodea.minecrpg.client.session.ClientSessionState;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

public final class VanillaInputHandler {

    private final ClientSessionState session;

    public VanillaInputHandler(ClientSessionState session) {
        this.session = session;

        NeoForge.EVENT_BUS.register(this);
    }

    private void suppressVanillaActions(Minecraft minecraft) {
        var options = minecraft.options;

        var keys = new KeyMapping[] {
            options.keyDrop,
            options.keyInventory,
            options.keyJump
        };

        for (var key : keys) {
            key.setDown(false);

            while (key.consumeClick()) {
                
            }
        }
    }

    @SubscribeEvent 
    public void onMouseButton(InputEvent.MouseButton.Pre event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;

        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null)
            return;

        if (minecraft.screen != null)
            return;

        if (ImGuiClient.isMouseCaptured())
            return;

        if (!session.isActive())
            return;

        var button = event.getButton();

        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT || button == GLFW.GLFW_MOUSE_BUTTON_RIGHT)
            event.setCanceled(true);
    }

    @SubscribeEvent
    public void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;

        if (session.isActive() && VanillaGuiLayers.HOTBAR.equals(event.getName()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;

        var minecraft = Minecraft.getInstance();

        if (!session.isActive() || minecraft.player == null)
            return;

        minecraft.player.setShiftKeyDown(false);
        minecraft.options.keyShift.setDown(false);
    }

    @SubscribeEvent 
    public void onMovementInputUpdate(MovementInputUpdateEvent event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;

        var minecraft = Minecraft.getInstance();

        if (!session.isActive())
            return;

        if (event.getEntity() != minecraft.player)
            return;

        var input = event.getInput();

        input.forwardImpulse = 0.0f;
        input.leftImpulse = 0.0f;

        input.up = false;
        input.down = false;
        input.left = false;
        input.right = false;
        input.jumping = false;
        input.shiftKeyDown = false;
    }

    @SubscribeEvent 
    public void onKeyInput(InputEvent.Key event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;

        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.screen != null)
            return;

        if (!session.isActive())
            return;

        var key = event.getKey();

        if (key != GLFW.GLFW_KEY_Q && key != GLFW.GLFW_KEY_E)
            return;

        suppressVanillaActions(minecraft);
    }
}
