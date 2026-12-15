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
public final class NavigationKeyMappings {
    public static final KeyMapping TOGGLE_NAVMESH = new KeyMapping(
        "key.minecrpg.toggle_navmesh",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_N,
        KeyMapping.CATEGORY_MISC
    );

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_NAVMESH);
    }

    private NavigationKeyMappings() {}
}
