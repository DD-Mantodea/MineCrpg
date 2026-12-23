package com.mantodea.xteamy.ruleset.rules.action;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.engine.characterdata.CharacterDataManager;
import com.mantodea.xteamy.ruleset.content.character.XTeamYCharacterFields;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionRegistry;
import com.mantodea.xteamy.ruleset.rules.action.ItemActionConfig;
import com.mantodea.xteamy.ruleset.rules.action.ResolvedAction;
import com.mantodea.minecrpg.inventory.CurioSlotAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class PlayerActionLoadout {
    private PlayerActionLoadout() {}

    public static List<ResolvedAction> resolve(ServerPlayer player) {
        var registry = XTeamYActions.REGISTRY;
        var defaults = new ArrayList<ResolvedAction>();
        var defaultAttackId = defaultAttackId(player);

        try {
            defaults.add(registry.resolve(defaultAttackId));
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.warn("[MineCrpg-Action] missing default action {}", defaultAttackId, exception);
        }

        var itemActions = new LinkedHashMap<ResourceLocation, ResolvedAction>();

        for (var stack : equippedStacks(player)) {
            for (var grant : ItemActionConfig.grantsFor(stack)) {
                if (grant.action == null || grant.action.isBlank())
                    continue;

                var id = ResourceLocation.tryParse(grant.action);

                if (id == null || itemActions.containsKey(id))
                    continue;

                try {
                    var resolved = registry.resolve(id);
                    var icon = grant.icon == null || grant.icon.isBlank() ? resolved.icon() : grant.icon;
                    var animation = grant.animation == null || grant.animation.isBlank()
                        ? resolved.animation()
                        : ResourceLocation.tryParse(grant.animation);
                    var range = grant.range == null ? resolved.range() : Math.max(0.0, grant.range);
                    var majorCost = grant.majorCost == null ? resolved.majorCost() : Math.max(0, grant.majorCost);
                    var minorCost = grant.minorCost == null ? resolved.minorCost() : Math.max(0, grant.minorCost);
                    var hitTick = grant.hitTick == null ? resolved.hitTick() : Math.max(0, grant.hitTick);

                    resolved = new ResolvedAction(
                        resolved.id(),
                        resolved.kind(),
                        icon,
                        animation,
                        range,
                        resolved.damage(),
                        majorCost,
                        minorCost,
                        resolved.resourceCosts(),
                        hitTick,
                        resolved.targeting()
                    );

                    itemActions.put(id, resolved);
                } catch (RuntimeException exception) {
                    MineCrpg.LOGGER.warn("[MineCrpg-Action] unknown granted action {}", id, exception);
                }
            }
        }

        var hasItemNormalAttack = itemActions.values().stream()
            .anyMatch(action -> "normal_attack".equals(action.kind()));
        var result = new ArrayList<ResolvedAction>();

        if (!hasItemNormalAttack)
            result.addAll(defaults);

        result.addAll(itemActions.values());
        return result;
    }

    private static ResourceLocation defaultAttackId(ServerPlayer player) {
        var race = CharacterDataManager.getText(player, XTeamYCharacterFields.RACE);

        if ("xteamy_ruleset:werewolf".equals(race))
            return XTeamYActionDefinitions.CLAW_ATTACK_ID;

        return XTeamYActionDefinitions.UNARMED_ATTACK_ID;
    }

    public static ResolvedAction primaryNormalAttack(ServerPlayer player) {
        for (var action : resolve(player)) {
            if ("normal_attack".equals(action.kind()))
                return action;
        }

        return XTeamYActions.REGISTRY.resolve(XTeamYActionDefinitions.NORMAL_ATTACK_ID);
    }

    public static List<ItemStack> equippedStacks(ServerPlayer player) {
        var stacks = new ArrayList<ItemStack>();

        stacks.add(player.getMainHandItem());
        stacks.add(player.getOffhandItem());

        var handler = CurioSlotAccess.equipped(player);

        if (handler != null) {
            for (var index = 0; index < handler.getSlots(); index++) {
                var stack = handler.getStackInSlot(index);

                if (!stack.isEmpty())
                    stacks.add(stack);
            }
        }

        return stacks;
    }
}
