package com.mantodea.minecrpg.engine.ai;

import java.util.Comparator;

import com.mantodea.minecrpg.engine.ai.combat.NpcCombatAiRegistry;
import com.mantodea.minecrpg.engine.ai.combat.NpcCombatContext;
import com.mantodea.minecrpg.engine.ai.combat.script.LuaAiScriptHost;
import com.mantodea.minecrpg.engine.combat.CombatSession;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class NpcAiCommand {
    private NpcAiCommand() {}

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        var combat = Commands.literal("combat")
            .executes(context -> showCombatState(context.getSource()))
            .then(Commands.literal("assign")
                .then(Commands.argument("profile", ResourceLocationArgument.id())
                    .executes(context -> assignCombatProfile(
                        context.getSource(),
                        context.getArgument("profile", ResourceLocation.class)
                    ))))
            .then(Commands.literal("debug_combat").executes(context -> assignCombatProfile(
                context.getSource(),
                ResourceLocation.fromNamespaceAndPath("minecrpg", "debug_combat")
            )))
            .then(Commands.literal("step").executes(context -> stepCombat(context.getSource())));

        var ai = Commands.literal("ai")
            .executes(context -> showState(context.getSource()))
            .then(Commands.literal("assign")
                .then(Commands.argument("profile", ResourceLocationArgument.id())
                    .executes(context -> assignProfile(
                        context.getSource(),
                        context.getArgument("profile", ResourceLocation.class)
                    ))))
            .then(Commands.literal("debug_idle").executes(context -> assignProfile(
                context.getSource(),
                ResourceLocation.fromNamespaceAndPath("minecrpg", "debug_idle")
            )))
            .then(Commands.literal("reload").executes(context -> {
                LuaAiScriptHost.reload();
                context.getSource().sendSuccess(
                    () -> Component.literal("Reloaded Lua combat AI scripts"),
                    false
                );
                return 1;
            }))
            .then(combat);

        event.getDispatcher().register(Commands.literal("minecrpg").then(ai));
    }

    private static int showState(CommandSourceStack source) {
        var npc = findNpc(source);

        if (npc == null) {
            source.sendFailure(Component.literal("No NPC found nearby"));
            return 0;
        }

        source.sendSuccess(() -> Component.literal(npc.getAiMind().debugState()), false);
        return 1;
    }

    private static int assignProfile(CommandSourceStack source, ResourceLocation profileId) {
        var npc = findNpc(source);

        if (npc == null) {
            source.sendFailure(Component.literal("No NPC found nearby"));
            return 0;
        }

        var profile = NpcAiRegistry.get(profileId);

        if (profile == null) {
            source.sendFailure(Component.literal("Unknown AI profile: " + profileId));
            return 0;
        }

        npc.getAiMind().setProfile(profile);
        source.sendSuccess(
            () -> Component.literal("Assigned AI profile " + profileId + " to " + npc.getUUID()),
            false
        );
        return 1;
    }

    private static int showCombatState(CommandSourceStack source) {
        var npc = findNpc(source);

        if (npc == null) {
            source.sendFailure(Component.literal("No NPC found nearby"));
            return 0;
        }

        source.sendSuccess(() -> Component.literal(npc.getCombatAi().debugState()), false);
        return 1;
    }

    private static int assignCombatProfile(CommandSourceStack source, ResourceLocation profileId) {
        var npc = findNpc(source);

        if (npc == null) {
            source.sendFailure(Component.literal("No NPC found nearby"));
            return 0;
        }

        var profile = NpcCombatAiRegistry.get(profileId);

        if (profile == null) {
            source.sendFailure(Component.literal("Unknown combat AI profile: " + profileId));
            return 0;
        }

        npc.getCombatAi().setProfile(profile);
        source.sendSuccess(
            () -> Component.literal("Assigned combat AI profile " + profileId + " to " + npc.getUUID()),
            false
        );
        return 1;
    }

    private static int stepCombat(CommandSourceStack source) {
        var npc = findNpc(source);

        if (npc == null) {
            source.sendFailure(Component.literal("No NPC found nearby"));
            return 0;
        }

        var combatAi = npc.getCombatAi();
        var context = new NpcCombatContext() {
            @Override
            public NpcEntity npc() {
                return npc;
            }

            @Override
            public CombatSession<?> battle() {
                return null;
            }
        };

        combatAi.beginTurn(context);
        combatAi.tick(context);
        source.sendSuccess(() -> Component.literal(combatAi.debugState()), false);
        return 1;
    }

    private static NpcEntity findNpc(CommandSourceStack source) {
        var entity = source.getEntity();

        if (entity == null)
            return null;

        return source.getLevel()
            .getEntitiesOfClass(
                NpcEntity.class,
                entity.getBoundingBox().inflate(16.0),
                NpcEntity::isAlive
            )
            .stream()
            .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(entity)))
            .orElse(null);
    }
}
