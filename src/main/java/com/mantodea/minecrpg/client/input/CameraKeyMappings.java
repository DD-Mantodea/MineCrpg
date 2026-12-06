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
public final class CameraKeyMappings {
    public static final KeyMapping RESET_ZOOM = new KeyMapping(
        "key.minecrpg.reset_zoom",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_HOME,
        KeyMapping.CATEGORY_MISC
    );

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(RESET_ZOOM);
    }

    private CameraKeyMappings() {}
}
