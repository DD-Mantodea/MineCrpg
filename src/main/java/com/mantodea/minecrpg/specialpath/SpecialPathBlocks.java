package com.mantodea.minecrpg.specialpath;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

import com.mantodea.minecrpg.common.ModInfo;
import com.mantodea.minecrpg.navigation.object.InteractiveNavObject;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SpecialPathBlocks {
    public static final ResourceKey<Registry<SpecialPathBlockHandler>> REGISTRY_KEY = ResourceKey.createRegistryKey(
        ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "special_path_block")
    );

    public static final DeferredRegister<SpecialPathBlockHandler> HANDLERS = DeferredRegister.create(REGISTRY_KEY, ModInfo.MODID);

    private static volatile ArrayList<SpecialPathBlockHandler> cachedHandlers;

    private static boolean registered;

    static {
        HANDLERS.register("ladder", LadderSpecialPathHandler::new);
    }

    private SpecialPathBlocks() {}

    public static void register(IEventBus bus) {
        if (registered)
            return;

        registered = true;

        HANDLERS.makeRegistry(builder -> {});

        HANDLERS.register(bus);
    }

    public static SpecialPathBlockHandler find(BlockState state) {
        for (var handler : handlers()) {
            if (handler.matches(state))
                return handler;
        }

        return null;
    }

    public static ArrayList<InteractiveNavObject> buildObjects(SpecialPathBuildContext context, ArrayList<SpecialPathBlock> blocks) {
        var result = new ArrayList<InteractiveNavObject>();

        var groups = new HashMap<SpecialPathBlockHandler, ArrayList<SpecialPathBlock>>();

        for (var block : blocks) {
            var handler = find(block.state());

            if (handler == null)
                continue;

            groups.computeIfAbsent(handler, ignored -> new ArrayList<>()).add(block);
        }

        for (var entry : groups.entrySet())
            result.addAll(entry.getKey().buildObjects(context, entry.getValue()));

        return result;
    }

    private static ArrayList<SpecialPathBlockHandler> handlers() {
        var registry = HANDLERS.getRegistry().get();

        if (registry == null)
            return new ArrayList<>();

        var cache = cachedHandlers;

        if (cache != null && cache.size() == registry.size())
            return cache;

        var result = new ArrayList<>(registry.stream().toList());

        if (result.isEmpty())
            return result;

        result.sort(Comparator.comparingInt(SpecialPathBlockHandler::priority).reversed());

        cachedHandlers = result;

        return result;
    }
}
