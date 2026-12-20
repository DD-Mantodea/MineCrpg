package com.mantodea.minecrpg.inventory;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Framework adapter for Curios inventory access. Ruleset UI and action code
 * consume slot handlers without importing Curios API types directly.
 */
public final class CurioSlotAccess {
    private CurioSlotAccess() {}

    public static IItemHandlerModifiable stacks(LivingEntity entity, String slotId) {
        if (entity == null || slotId == null)
            return null;

        return CuriosApi.getCuriosInventory(entity)
            .flatMap(inventory -> inventory.getStacksHandler(slotId))
            .map(handler -> handler.getStacks())
            .orElse(null);
    }

    public static IItemHandler equipped(LivingEntity entity) {
        if (entity == null)
            return null;

        return CuriosApi.getCuriosInventory(entity)
            .map(inventory -> inventory.getEquippedCurios())
            .orElse(null);
    }
}
