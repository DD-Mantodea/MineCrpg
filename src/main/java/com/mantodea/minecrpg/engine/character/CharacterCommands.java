package com.mantodea.minecrpg.engine.character;

import com.mantodea.minecrpg.inventory.ManagedInventoryService;
import com.mantodea.minecrpg.inventory.server.ServerManagedInventoryStore;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Collection;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;

public final class CharacterCommands {
    private CharacterCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("minecrpg")
                .then(Commands.literal("character")
                    .then(Commands.literal("show")
                        .executes(context -> {
                            var source = context.getSource();
                            var player = source.getPlayer();

                            if (player == null)
                                return 0;

                            var profile = CharacterService.get(player);

                            if (profile == null) {
                                source.sendFailure(Component.literal("No character data"));
                                return 0;
                            }

                            source.sendSystemMessage(Component.literal(
                                profile.name + " | " + profile.raceId
                                    + " | Lv." + profile.level
                                    + " | body=" + profile.body
                                    + " agility=" + profile.agility
                                    + " mind=" + profile.mind
                                    + " will=" + profile.will
                                    + " | defense=" + profile.defense
                            ));
                            return 1;
                        })
                    )
                )
        );

        registerGive(event.getDispatcher(), event.getBuildContext());
    }

    private static void registerGive(
        CommandDispatcher<CommandSourceStack> dispatcher,
        CommandBuildContext buildContext
    ) {
        dispatcher.register(
            Commands.literal("minecrpg")
                .then(Commands.literal("give")
                    .requires(source -> source.hasPermission(2))
                    .then(Commands.argument("targets", EntityArgument.players())
                        .then(Commands.argument("item", ItemArgument.item(buildContext))
                            .executes(context -> give(
                                context.getSource(),
                                ItemArgument.getItem(context, "item"),
                                EntityArgument.getPlayers(context, "targets"),
                                1
                            ))
                            .then(Commands.argument("count", IntegerArgumentType.integer(1))
                                .executes(context -> give(
                                    context.getSource(),
                                    ItemArgument.getItem(context, "item"),
                                    EntityArgument.getPlayers(context, "targets"),
                                    IntegerArgumentType.getInteger(context, "count")
                                ))
                            )
                        )
                    )
                )
        );
    }

    private static int give(
        CommandSourceStack source,
        ItemInput item,
        Collection<ServerPlayer> targets,
        int count
    ) throws CommandSyntaxException {
        var stack = item.createItemStack(1, false);
        var maxStack = stack.getMaxStackSize();

        for (var player : targets) {
            var inventory = ServerManagedInventoryStore.getOrCreate(player);
            var remaining = count;

            while (remaining > 0) {
                var batch = Math.min(maxStack, remaining);
                remaining -= batch;

                var batchStack = item.createItemStack(batch, false);
                var leftover = ManagedInventoryService.addItem(inventory, batchStack);

                if (!leftover.isEmpty()) {
                    source.sendFailure(Component.literal(
                        "Custom inventory full for " + player.getGameProfile().getName()
                    ));
                    break;
                }
            }

            ServerManagedInventoryStore.saveAndSync(player);
        }

        source.sendSuccess(
            () -> Component.literal("Added " + count + " x " + stack.getHoverName().getString()),
            true
        );
        return targets.size();
    }
}
