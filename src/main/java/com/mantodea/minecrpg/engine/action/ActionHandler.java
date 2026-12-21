package com.mantodea.minecrpg.engine.action;

import net.minecraft.resources.ResourceLocation;

@FunctionalInterface
public interface ActionHandler {
    ActionResult execute(ResourceLocation actionId, ActionContext context);
}
