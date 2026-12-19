package com.mantodea.minecrpg.engine.action;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;

/**
 * Registry for code-defined bonus-damage providers. Item configs reference
 * these providers instead of embedding per-action bonus damage copies.
 */
public final class BonusDamageProviders {
    private static final Map<ResourceLocation, BonusDamageProvider> PROVIDERS = new HashMap<>();

    static {
        register(ResourceLocation.fromNamespaceAndPath("minecrpg", "slashing_trait"), new SlashingBonusDamageProvider());
    }

    private BonusDamageProviders() {}

    public static void register(ResourceLocation id, BonusDamageProvider provider) {
        if (id != null && provider != null)
            PROVIDERS.put(id, provider);
    }

    public static List<DamageComponent> collect(List<String> providerIds, BonusDamageContext context) {
        if (providerIds == null || providerIds.isEmpty())
            return List.of();

        var result = new ArrayList<DamageComponent>();

        for (var raw : providerIds) {
            var id = ResourceLocation.tryParse(raw);

            if (id == null)
                continue;

            var provider = PROVIDERS.get(id);

            if (provider == null)
                continue;

            var bonus = provider.bonusDamage(context);

            if (bonus != null)
                result.addAll(bonus);
        }

        return result;
    }
}
