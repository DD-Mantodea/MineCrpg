package com.mantodea.minecrpg.engine.action;

import java.util.HashMap;

import com.mantodea.minecrpg.common.ModInfo;

import net.minecraft.resources.ResourceLocation;

/**
 * Built-in action catalog. Gameplay content is opt-in through this class
 * instead of being hardcoded into the action executor.
 */
public final class ActionDefinitions {
    public static final ResourceLocation NORMAL_ATTACK_ID =
        ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "normal_attack");

    private ActionDefinitions() {}

    public static ActionDefinition normalAttack() {
        return new ActionDefinition(NORMAL_ATTACK_ID, 1, 0, new HashMap<>());
    }

    public static void register(ActionRegistry registry) {
        registry.register(normalAttack(), NormalAttackHandler::execute);
    }
}
