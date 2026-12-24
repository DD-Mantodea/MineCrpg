package com.mantodea.minecrpg.client.input;

import org.lwjgl.glfw.GLFW;

import com.mantodea.minecrpg.MineCrpg;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

@EventBusSubscriber(modid = MineCrpg.MODID, value = Dist.CLIENT)
public final class DebugWindowKeyMappings {
    public static final KeyMapping TOGGLE_DEBUG_WINDOW = new KeyMapping(
        "key.minecrpg.toggle_debug_window",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_J,
        KeyMapping.CATEGORY_MISC
    );

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_DEBUG_WINDOW);
    }

    private DebugWindowKeyMappings() {}
}
