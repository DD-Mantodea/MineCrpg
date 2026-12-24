package com.mantodea.minecrpg.engine.region;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import com.mantodea.minecrpg.engine.content.ContentCatalog;
import com.mantodea.minecrpg.engine.content.RootTemplate;
import com.mantodea.minecrpg.engine.script.TriggerScripts;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class RegionTestCommand {
    private static final AtomicLong NEXT_ID = new AtomicLong();
    private static final UUID TEST_TEMPLATE_GUID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    private static final UUID TEST_SCRIPT_GUID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    private RegionTestCommand() {}

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("regiontest")
                .then(Commands.literal("setup").executes(context -> setup(context.getSource())))
                .then(Commands.literal("reset")
                    .then(Commands.argument("trigger", ResourceLocationArgument.id())
                        .executes(context -> reset(
                            context.getSource(),
                            context.getArgument("trigger", ResourceLocation.class)
                        ))))
        );
    }

    private static int setup(CommandSourceStack source) {
        var player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("Player required"));
            return 0;
        }

        var level = source.getLevel();
        var pos = player.blockPosition();
        var dimension = level.dimension().location();

        var suffix = nextSuffix();
        var regionId = id("test_region", suffix);
        var triggerId = id("test_trigger", suffix);
        var spawnId = id("test_spawn", suffix);

        var regionBounds = new AABB(
            pos.getX() - 8, pos.getY() - 4, pos.getZ() - 8,
            pos.getX() + 8, pos.getY() + 8, pos.getZ() + 8
        );
        var triggerBounds = new AABB(
            pos.getX() - 2, pos.getY() - 2, pos.getZ() - 2,
            pos.getX() + 2, pos.getY() + 4, pos.getZ() + 2
        );
        var spawnPosition = new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);

        var triggerEntityGuid = UUID.randomUUID();
        ContentCatalog.registerTemplate(new RootTemplate(
            TEST_TEMPLATE_GUID,
            ResourceLocation.fromNamespaceAndPath("minecrpg", "trigger"),
            TEST_SCRIPT_GUID
        ));

        var region = new RegionDefinition(regionId, dimension, regionBounds, null);
        var trigger = new TriggerDefinition(
            triggerId,
            regionId,
            dimension,
            triggerBounds,
            false,
            TEST_TEMPLATE_GUID,
            triggerEntityGuid
        );
        var spawn = new SpawnDefinition(
            spawnId,
            regionId,
            dimension,
            spawnPosition,
            0.0F,
            ResourceLocation.fromNamespaceAndPath("xteamy_ruleset", "bandit")
        );

        RegionRegistry.register(region);
        RegionTriggerRegistry.register(trigger);
        RegionSpawnRegistry.register(spawn);
        TriggerScripts.install(level);

        source.sendSuccess(
            () -> Component.literal(
                "Test trigger " + triggerId
                    + " ready at " + pos.toShortString()
                    + ". Enter the 5x7x5 area to spawn a bandit."
                    + " Reset with /regiontest reset " + triggerId
            ),
            false
        );
        return 1;
    }

    private static int reset(CommandSourceStack source, ResourceLocation triggerId) {
        var level = source.getLevel();

        if (RegionTriggerRegistry.get(triggerId).isEmpty()) {
            source.sendFailure(Component.literal("Unknown trigger: " + triggerId));
            return 0;
        }

        RegionSpawnService.get(level).despawnByOwner(triggerId);
        RegionTriggerService.get(level).reset(triggerId);
        source.sendSuccess(
            () -> Component.literal("Reset trigger " + triggerId + "; leave and re-enter to retrigger"),
            false
        );
        return 1;
    }

    private static long nextSuffix() {
        while (true) {
            var suffix = NEXT_ID.incrementAndGet();

            if (RegionRegistry.get(id("test_region", suffix)).isEmpty()
                && RegionTriggerRegistry.get(id("test_trigger", suffix)).isEmpty()
                && RegionSpawnRegistry.get(id("test_spawn", suffix)).isEmpty()) {
                return suffix;
            }
        }
    }

    private static ResourceLocation id(String prefix, long suffix) {
        return ResourceLocation.fromNamespaceAndPath("minecrpg", prefix + "_" + suffix);
    }
}
