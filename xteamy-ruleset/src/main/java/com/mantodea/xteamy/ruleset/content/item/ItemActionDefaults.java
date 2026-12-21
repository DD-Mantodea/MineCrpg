package com.mantodea.xteamy.ruleset.content.item;

import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionDefinitions;
import com.mantodea.xteamy.ruleset.rules.action.ItemActionConfig;

public final class ItemActionDefaults {
    private ItemActionDefaults() {}

    public static void register() {
        ItemActionConfig.registerDefault(ItemActionDefaults::build);
    }

    private static ItemActionConfig.Data build() {
        var data = new ItemActionConfig.Data();

        for (var item : new String[] {
            "minecraft:wooden_sword",
            "minecraft:stone_sword",
            "minecraft:iron_sword",
            "minecraft:golden_sword",
            "minecraft:diamond_sword",
            "minecraft:netherite_sword"
        }) {
            var grant = new ItemActionConfig.Grant();
            grant.action = XTeamYActionDefinitions.SWORD_ATTACK_ID.toString();
            grant.slot = "attack";
            grant.priority = 100;

            var definition = new ItemActionConfig.ItemDefinition();
            definition.actions.add(grant);
            data.items.put(item, definition);
        }

        return data;
    }
}
