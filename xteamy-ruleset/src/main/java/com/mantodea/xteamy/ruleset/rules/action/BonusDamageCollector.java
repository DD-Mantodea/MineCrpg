package com.mantodea.xteamy.ruleset.rules.action;

import com.mantodea.minecrpg.engine.damage.DamageSegment;
import com.mantodea.xteamy.ruleset.rules.action.DamageComponent;
import com.mantodea.xteamy.ruleset.rules.action.ItemActionConfig;
import com.mantodea.xteamy.ruleset.rules.action.ResolvedAction;

import java.util.ArrayList;
import java.util.List;


import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;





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
