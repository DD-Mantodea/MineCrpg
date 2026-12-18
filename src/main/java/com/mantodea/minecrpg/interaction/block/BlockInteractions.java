package com.mantodea.minecrpg.interaction.block;

import java.util.ArrayList;
import java.util.Comparator;

import com.mantodea.minecrpg.common.ModInfo;
import com.mantodea.minecrpg.tags.MineCrpgBlockTags;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class BlockInteractions {
    public static final ResourceKey<Registry<BlockInteractionHandler>> REGISTRY_KEY = ResourceKey.createRegistryKey(
        ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "block_interaction")
    );

    public static final DeferredRegister<BlockInteractionHandler> HANDLERS = DeferredRegister.create(REGISTRY_KEY, ModInfo.MODID);

    private static volatile ArrayList<BlockInteractionHandler> cachedHandlers;

    private static boolean registered;

    static {
        HANDLERS.register("door", DoorInteractionHandler::new);

        HANDLERS.register("single", () -> new SingleBlockInteractionHandler(BlockInteractions::isVanillaSingleBlock));
    }

    private BlockInteractions() {}

    public static void register(IEventBus bus) {
        if (registered)
            return;

        registered = true;

        HANDLERS.makeRegistry(builder -> {});

        HANDLERS.register(bus);
    }

    public static BlockInteractionHandler find(BlockState state) {
        for (var handler : handlers()) {
            if (handler.matches(state))
                return handler;
        }

        return null;
    }

    public static boolean isInteractable(BlockState state) {
        return find(state) != null;
    }

    private static boolean isVanillaSingleBlock(BlockState state) {
        var block = state.getBlock();

        return state.is(MineCrpgBlockTags.INTERACTABLE)
            || block instanceof TrapDoorBlock
            || block instanceof FenceGateBlock
            || block instanceof AbstractChestBlock
            || block instanceof ButtonBlock
            || block instanceof LeverBlock;
    }

    private static ArrayList<BlockInteractionHandler> handlers() {
        var registry = HANDLERS.getRegistry().get();

        if (registry == null)
            return new ArrayList<>();

        var cache = cachedHandlers;

        if (cache != null && cache.size() == registry.size())
            return cache;

        var result = new ArrayList<>(registry.stream().toList());

        if (result.isEmpty())
            return result;

        result.sort(Comparator.comparingInt(BlockInteractionHandler::priority).reversed());

        cachedHandlers = result;

        return result;
    }
}
