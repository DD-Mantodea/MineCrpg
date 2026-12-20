package com.mantodea.minecrpg.engine.attribute;

import java.util.Locale;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.RegisterCommandsEvent;





public final class AttributeCommands {
    private AttributeCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("minecrpg")
                .then(Commands.literal("attribute")
                    .then(Commands.literal("list")
                        .executes(context -> {
                            var definitions = AttributeRegistry.definitions();

                            if (definitions.isEmpty()) {
                                context.getSource().sendSuccess(
                                    () -> Component.literal("No attribute definitions"),
                                    false
                                );
                                return 0;
                            }

                            for (var definition : definitions) {
                                context.getSource().sendSuccess(
                                    () -> Component.literal(
                                        definition.id() + " | " + definition.nameKey()
                                    ),
                                    false
                                );
                            }
                            return 1;
                        })
                    )
                    .then(Commands.literal("get")
                        .then(Commands.argument("id", ResourceLocationArgument.id())
                            .executes(context -> {
                                var id = ResourceLocationArgument.getId(context, "id");
                                var definition = AttributeRegistry.get(id).orElse(null);

                                if (definition == null) {
                                    context.getSource().sendFailure(
                                        Component.literal("Unknown attribute definition: " + id)
                                    );
                                    return 0;
                                }

                                context.getSource().sendSuccess(
                                    () -> Component.literal(
                                        definition.id()
                                            + " | name=" + definition.nameKey()
                                            + " | description=" + definition.descriptionKey()
                                            + " | default=" + definition.defaultValue()
                                            + " | range=" + definition.minValue() + ".." + definition.maxValue()
                                            + " | syncable=" + definition.syncable()
                                            + " | registered=" + AttributeRegistry.isRegistered(id)
                                    ),
                                    false
                                );
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("read")
                        .then(Commands.argument("id", ResourceLocationArgument.id())
                            .executes(context -> {
                                var player = context.getSource().getPlayer();

                                if (player == null) {
                                    context.getSource().sendFailure(
                                        Component.literal("Attribute read must be executed by a player")
                                    );
                                    return 0;
                                }

                                var id = ResourceLocationArgument.getId(context, "id");

                                try {
                                    var base = AttributeAccess.getBaseValue(player, id);
                                    var value = AttributeAccess.getValue(player, id);

                                    context.getSource().sendSuccess(
                                        () -> Component.literal(
                                            id + " | base=" + base + " | current=" + value
                                        ),
                                        false
                                    );
                                    return 1;
                                } catch (IllegalArgumentException | IllegalStateException exception) {
                                    context.getSource().sendFailure(Component.literal(exception.getMessage()));
                                    return 0;
                                }
                            })
                        )
                    )
                    .then(Commands.literal("set")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("id", ResourceLocationArgument.id())
                            .then(Commands.argument("value", DoubleArgumentType.doubleArg())
                                .executes(context -> {
                                    var player = context.getSource().getPlayer();

                                    if (player == null) {
                                        context.getSource().sendFailure(
                                            Component.literal("Attribute set must be executed by a player")
                                        );
                                        return 0;
                                    }

                                    var id = ResourceLocationArgument.getId(context, "id");

                                    try {
                                        AttributeAccess.setBaseValue(
                                            player,
                                            id,
                                            DoubleArgumentType.getDouble(context, "value")
                                        );
                                    } catch (IllegalArgumentException | IllegalStateException exception) {
                                        context.getSource().sendFailure(Component.literal(exception.getMessage()));
                                        return 0;
                                    }

                                    context.getSource().sendSuccess(
                                        () -> Component.literal(
                                            "Set " + id + " base=" + AttributeAccess.getBaseValue(player, id)
                                                + " current=" + AttributeAccess.getValue(player, id)
                                        ),
                                        false
                                    );
                                    return 1;
                                })
                            )
                        )
                    )
                    .then(Commands.literal("modifier")
                        .then(Commands.literal("list")
                            .then(Commands.argument("id", ResourceLocationArgument.id())
                                .executes(context -> listModifiers(context))
                            )
                        )
                        .then(Commands.literal("add")
                            .requires(source -> source.hasPermission(2))
                            .then(Commands.argument("attribute", ResourceLocationArgument.id())
                                .then(Commands.argument("source", ResourceLocationArgument.id())
                                    .then(Commands.argument("amount", DoubleArgumentType.doubleArg())
                                        .then(Commands.argument("operation", StringArgumentType.word())
                                            .then(Commands.argument("lifetime", StringArgumentType.word())
                                                .executes(context -> addModifier(context, false))
                                            )
                                        )
                                    )
                                )
                            )
                        )
                        .then(Commands.literal("add-explicit")
                            .requires(source -> source.hasPermission(2))
                            .then(Commands.argument("attribute", ResourceLocationArgument.id())
                                .then(Commands.argument("source", ResourceLocationArgument.id())
                                    .then(Commands.argument("modifier", ResourceLocationArgument.id())
                                        .then(Commands.argument("amount", DoubleArgumentType.doubleArg())
                                            .then(Commands.argument("operation", StringArgumentType.word())
                                                .then(Commands.argument("lifetime", StringArgumentType.word())
                                                    .executes(context -> addModifier(context, true))
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                        .then(Commands.literal("remove")
                            .requires(source -> source.hasPermission(2))
                            .then(Commands.argument("attribute", ResourceLocationArgument.id())
                                .then(Commands.argument("modifier", ResourceLocationArgument.id())
                                    .executes(context -> {
                                        var player = context.getSource().getPlayer();

                                        if (player == null) {
                                            context.getSource().sendFailure(
                                                Component.literal("Modifier remove must be executed by a player")
                                            );
                                            return 0;
                                        }

                                        var attribute = ResourceLocationArgument.getId(context, "attribute");
                                        var modifier = ResourceLocationArgument.getId(context, "modifier");
                                        var removed = AttributeModifiers.remove(player, attribute, modifier);

                                        if (!removed) {
                                            context.getSource().sendFailure(
                                                Component.literal("Modifier not found: " + modifier)
                                            );
                                            return 0;
                                        }

                                        context.getSource().sendSuccess(
                                            () -> Component.literal("Removed modifier " + modifier),
                                            false
                                        );
                                        return 1;
                                    })
                                )
                            )
                        )
                        .then(Commands.literal("remove-source")
                            .requires(source -> source.hasPermission(2))
                            .then(Commands.argument("source", ResourceLocationArgument.id())
                                .executes(context -> {
                                    var player = context.getSource().getPlayer();

                                    if (player == null) {
                                        context.getSource().sendFailure(
                                            Component.literal("Modifier remove-source must be executed by a player")
                                        );
                                        return 0;
                                    }

                                    var source = ResourceLocationArgument.getId(context, "source");
                                    var removed = AttributeModifiers.removeSource(player, source);

                                    context.getSource().sendSuccess(
                                        () -> Component.literal(
                                            "Removed " + removed + " modifiers from source " + source
                                        ),
                                        false
                                    );
                                    return removed > 0 ? 1 : 0;
                                })
                            )
                        )
                    )
                )
        );
    }

    private static int addModifier(CommandContext<CommandSourceStack> context, boolean explicit) {
        var player = context.getSource().getPlayer();

        if (player == null) {
            context.getSource().sendFailure(Component.literal("Modifier add must be executed by a player"));
            return 0;
        }

        var attribute = ResourceLocationArgument.getId(context, "attribute");
        var source = ResourceLocationArgument.getId(context, "source");
        var amount = DoubleArgumentType.getDouble(context, "amount");

        try {
            var operation = AttributeModifierOperation.valueOf(
                StringArgumentType.getString(context, "operation").toUpperCase(Locale.ROOT)
            );
            var lifetime = AttributeModifierLifetime.valueOf(
                StringArgumentType.getString(context, "lifetime").toUpperCase(Locale.ROOT)
            );
            var modifier = explicit
                ? ResourceLocationArgument.getId(context, "modifier")
                : AttributeModifiers.generatedId(source, attribute);

            AttributeModifiers.add(player, attribute, source, modifier, amount, operation, lifetime);

            context.getSource().sendSuccess(
                () -> Component.literal(
                    "Added " + modifier + " to " + attribute
                        + " amount=" + amount
                        + " operation=" + operation
                        + " lifetime=" + lifetime
                        + " current=" + AttributeAccess.getValue(player, attribute)
                ),
                false
            );
            return 1;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            context.getSource().sendFailure(Component.literal(exception.getMessage()));
            return 0;
        }
    }

    private static int listModifiers(CommandContext<CommandSourceStack> context) {
        var player = context.getSource().getPlayer();

        if (player == null) {
            context.getSource().sendFailure(Component.literal("Modifier list must be executed by a player"));
            return 0;
        }

        var attribute = ResourceLocationArgument.getId(context, "id");
        var modifiers = AttributeModifiers.list(player, attribute);

        if (modifiers.isEmpty()) {
            context.getSource().sendSuccess(() -> Component.literal("No modifiers"), false);
            return 0;
        }

        for (var modifier : modifiers) {
            context.getSource().sendSuccess(
                () -> Component.literal(
                    modifier.id() + " | amount=" + modifier.amount()
                        + " | operation=" + modifier.operation()
                ),
                false
            );
        }
        return 1;
    }
}
