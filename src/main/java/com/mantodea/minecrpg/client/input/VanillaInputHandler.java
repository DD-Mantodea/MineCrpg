package com.mantodea.minecrpg.client.input;

import org.lwjgl.glfw.GLFW;

import com.mantodea.minecrpg.client.ClientRuntime;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.common.NeoForge;

public class VanillaInputHandler {

    private final ClientRuntime runtime;
    
    public VanillaInputHandler(ClientRuntime runtime) {
        this.runtime = runtime;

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
    public void onMovementInputUpdate(MovementInputUpdateEvent event) {
        var minecraft = Minecraft.getInstance();

        if (!runtime.getCameraSystem().hasWorld())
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
    }

    @SubscribeEvent 
    public void onKeyInput(InputEvent.Key event) {
        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.screen != null)
            return;

        if (runtime.getCameraSystem().getState().isEmpty())
            return;

        var key = event.getKey();

        if (key != GLFW.GLFW_KEY_Q && key != GLFW.GLFW_KEY_E)
            return;

        suppressVanillaActions(minecraft);
    }
}
