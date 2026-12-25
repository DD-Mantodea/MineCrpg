package com.mantodea.minecrpg.engine.region;

import java.util.UUID;

import com.mantodea.minecrpg.engine.content.ContentCatalog;
import com.mantodea.minecrpg.engine.content.RootTemplate;
import com.mantodea.minecrpg.engine.script.TriggerScripts;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class RegionTestCommand {
    private static final UUID TEST_TEMPLATE_GUID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    private static final UUID TEST_SCRIPT_GUID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    private RegionTestCommand() {}

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("regiontest")
                .then(Commands.literal("setup").executes(context -> setup(context.getSource())))
                .then(Commands.literal("reset")
                    .then(Commands.argument("trigger", StringArgumentType.string())
                        .executes(context -> reset(
                            context.getSource(),
                            context.getArgument("trigger", String.class)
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

        var regionId = UUID.randomUUID();
        var triggerId = UUID.randomUUID();
        var spawnId = UUID.randomUUID();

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

        var region = new RegionDefinition(regionId, dimension, regionBounds, (UUID) null);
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

    private static int reset(CommandSourceStack source, String value) {
        var level = source.getLevel();
        var triggerId = parseId(value);

        if (triggerId == null) {
            source.sendFailure(Component.literal("Invalid trigger UUID: " + value));
            return 0;
        }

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

    private static UUID parseId(String value) {
        if (value == null)
            return null;
        if (value.startsWith("content:"))
            value = value.substring("content:".length());
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
