package com.mantodea.minecrpg.animation;

import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.neoforged.fml.ModList;

/**
 * Selects the Better Combat animation for a gameplay action from the player's
 * current weapon. Better Combat weapon attributes are the primary source;
 * vanilla item classes are the fallback when an item has no attributes.
 */
public final class PlayerAnimationSelection {
    private static final ResourceLocation DEFAULT_ATTACK =
        ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_slash_horizontal_right");

    private PlayerAnimationSelection() {}

    public static ResourceLocation normalAttack(ServerPlayer player) {
        var stack = player.getMainHandItem();
        var configured = PlayerAnimationConfig.weaponAnimationFor(stack);

        if (configured.isPresent())
            return configured.get();

        if (ModList.get().isLoaded("bettercombat")) {
            try {
                var attributes = WeaponRegistry.getAttributes(stack);

                if (attributes != null && attributes.attacks() != null) {
                    for (var attack : attributes.attacks()) {
                        if (attack == null || attack.animation() == null || attack.animation().isBlank())
                            continue;

                        var animation = attack.animation();
                        var id = animation.contains(":")
                            ? ResourceLocation.tryParse(animation)
                            : ResourceLocation.fromNamespaceAndPath("bettercombat", animation);

                        if (id != null)
                            return id;
                    }
                }
            } catch (RuntimeException | LinkageError ignored) {
                // Fall through to the vanilla item-class mapping.
            }
        }

        if (stack.isEmpty())
            return ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_punch");

        var item = stack.getItem();

        if (item instanceof BowItem)
            return ResourceLocation.fromNamespaceAndPath("bettercombat", "pose_two_handed_bow");

        if (item instanceof CrossbowItem)
            return ResourceLocation.fromNamespaceAndPath("bettercombat", "pose_two_handed_crossbow");

        if (item instanceof MaceItem)
            return ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_slam_instant");

        if (item instanceof TridentItem)
            return ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_stab");

        if (item instanceof AxeItem)
            return ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_slam");

        if (item instanceof SwordItem)
            return DEFAULT_ATTACK;

        return DEFAULT_ATTACK;
    }
}
