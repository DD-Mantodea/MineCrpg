package com.mantodea.minecrpg.engine.npc;

import com.mantodea.minecrpg.common.ModInfo;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registry for extensible NPC types. Addons can register additional types
 * through {@link #TYPES}.
 */
public final class NpcTypes {
    public static final ResourceKey<Registry<NpcType>> REGISTRY_KEY = ResourceKey.createRegistryKey(
        ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "npc_type")
    );

    public static final DeferredRegister<NpcType> TYPES = DeferredRegister.create(REGISTRY_KEY, ModInfo.MODID);

    public static final ResourceLocation BANDIT_ID = ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "bandit");

    public static final ResourceLocation GUARD_ID = ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "guard");

    public static final ResourceLocation VILLAGER_ID = ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "villager");

    public static final DeferredHolder<NpcType, NpcType> BANDIT = TYPES.register(
        "bandit",
        () -> new NpcType(
            BANDIT_ID,
            "minecrpg.npc.bandit",
            NpcAnimationProfile.betterCombat(
                ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_slash_horizontal_right")
            )
        )
    );

    public static final DeferredHolder<NpcType, NpcType> GUARD = TYPES.register(
        "guard",
        () -> new NpcType(
            GUARD_ID,
            "minecrpg.npc.guard",
            NpcAnimationProfile.betterCombat(
                ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_slash_horizontal_right")
            )
        )
    );

    public static final DeferredHolder<NpcType, NpcType> VILLAGER = TYPES.register(
        "villager",
        () -> new NpcType(
            VILLAGER_ID,
            "minecrpg.npc.villager",
            NpcAnimationProfile.vanillaMob(ResourceLocation.withDefaultNamespace("villager"))
        )
    );

    private NpcTypes() {}

    public static void register(IEventBus bus) {
        TYPES.makeRegistry(builder -> {});
        TYPES.register(bus);
    }

    public static NpcType get(ResourceLocation id) {
        if (id == null)
            return null;

        var registry = TYPES.getRegistry().get();
        return registry == null ? null : registry.get(id);
    }
}
