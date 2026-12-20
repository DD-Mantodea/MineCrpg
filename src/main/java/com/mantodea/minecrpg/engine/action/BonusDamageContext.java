package com.mantodea.minecrpg.engine.action;

import java.util.List;

import com.mantodea.minecrpg.engine.combat.DamageSegment;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;





public record BonusDamageContext(
    ServerPlayer player,
    ItemStack weapon,
    ResolvedAction action,
    List<DamageSegment> baseDamage,
    List<ItemStack> equippedItems
) {}
