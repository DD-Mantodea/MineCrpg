package com.mantodea.minecrpg.engine.combat;

import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class CombatCommands {
    private CombatCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("minecrpg")
                .then(Commands.literal("combat")
                    .then(Commands.literal("start")
                        .executes(context -> {
                            var source = context.getSource();
                            var player = source.getPlayer();

                            if (player == null) {
                                source.sendFailure(Component.literal("Combat start must be executed by a player"));
                                return 0;
                            }

                            var nearby = player.level().getEntitiesOfClass(
                                NpcEntity.class,
                                player.getBoundingBox().inflate(10.0),
                                entity -> entity.isAlive()
                            );

                            if (nearby.isEmpty()) {
                                source.sendFailure(Component.literal("No NPC within 10 blocks"));
                                return 0;
                            }

                            if (!MinecraftCombatBridge.startEncounter(nearby.get(0), player)) {
                                source.sendFailure(Component.literal("Combat could not be started"));
                                return 0;
                            }

                            return 1;
                        })
                    )
                    .then(Commands.literal("status")
                        .executes(context -> {
                            context.getSource().sendSystemMessage(
                                Component.literal("Active combat sessions: " + MinecraftCombatBridge.activeSessionCount())
                            );

                            return 1;
                        })
                    )
                    .then(Commands.literal("stop")
                        .executes(context -> {
                            MinecraftCombatBridge.finishAllSessions();

                            context.getSource().sendSystemMessage(Component.literal("All combat sessions stopped"));

                            return 1;
                        })
                    )
                )
        );
    }
}
