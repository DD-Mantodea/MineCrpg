package com.mantodea.minecrpg.engine.npc;

import com.mantodea.minecrpg.common.ModInfo;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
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

    public static final ResourceLocation FALLBACK_ID = ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "fallback");

    private static final NpcType FALLBACK = new NpcType(
        FALLBACK_ID,
        "minecrpg.npc.default",
        NpcAnimationProfile.betterCombat(
            ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_slash_horizontal_right")
        )
    );

    private NpcTypes() {}

    public static NpcType fallback() {
        return FALLBACK;
    }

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
