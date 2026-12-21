package com.mantodea.xteamy.ruleset.rules.action;

import com.mantodea.minecrpg.engine.damage.DamageSegment;
import com.mantodea.xteamy.ruleset.rules.action.ResolvedAction;

import java.util.List;


import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;





public record BonusDamageContext(
    ServerPlayer player,
    ItemStack weapon,
    ResolvedAction action,
    List<DamageSegment> baseDamage,
    List<ItemStack> equippedItems
) {}
