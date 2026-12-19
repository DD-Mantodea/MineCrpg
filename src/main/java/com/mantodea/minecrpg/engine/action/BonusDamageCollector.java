package com.mantodea.minecrpg.engine.action;

import java.util.ArrayList;
import java.util.List;

import com.mantodea.minecrpg.engine.combat.DamageSegment;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Collects bonus damage from all equipped item definitions and providers.
 * Bonus damage is never stored on ActionDefinition.
 */
public final class BonusDamageCollector {
    private BonusDamageCollector() {}

    public static List<DamageComponent> collect(
        ServerPlayer player,
        ItemStack weapon,
        ResolvedAction action,
        List<DamageSegment> baseDamage
    ) {
        var equipped = PlayerActionLoadout.equippedStacks(player);
        var context = new BonusDamageContext(player, weapon, action, List.copyOf(baseDamage), equipped);
        var result = new ArrayList<DamageComponent>();

        for (var stack : equipped) {
            var item = ItemActionConfig.entryFor(stack);

            if (item == null)
                continue;

            if (item.bonusDamage != null)
                result.addAll(item.bonusDamage);

            result.addAll(BonusDamageProviders.collect(item.bonusProviders, context));
        }

        return result;
    }
}
