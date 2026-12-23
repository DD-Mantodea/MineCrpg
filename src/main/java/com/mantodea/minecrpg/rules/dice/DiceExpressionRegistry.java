package com.mantodea.minecrpg.rules.dice;

import static com.mantodea.minecrpg.rules.dice.DiceExpression.DiceExpressionType;
import static com.mantodea.minecrpg.rules.dice.DiceExpression.DiceResult;

import java.util.Optional;

import com.mantodea.minecrpg.common.ModInfo;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DiceExpressionRegistry {
    public static final ResourceKey<Registry<DiceExpressionType>> REGISTRY_KEY = ResourceKey.createRegistryKey(
        ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "dice_expression_type")
    );

    public static final DeferredRegister<DiceExpressionType> TYPES = DeferredRegister.create(REGISTRY_KEY, ModInfo.MODID);

    private static boolean registered;

    static {
        TYPES.register("standard", StandardDiceExpressionType::new);
    }

    private DiceExpressionRegistry() {}

    public static void register(IEventBus bus) {
        if (registered)
            return;

        registered = true;

        TYPES.makeRegistry(builder -> {});

        TYPES.register(bus);
    }

    public static Optional<DiceExpression> parse(String expression) {
        var registry = TYPES.getRegistry().get();

        if (registry == null)
            return Optional.empty();

        for (var type : registry.stream().toList()) {
            var parsed = type.parse(expression);

            if (parsed.isPresent())
                return parsed;
        }

        return Optional.empty();
    }
}
