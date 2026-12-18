package com.mantodea.minecrpg.client.ui.party;

import com.mantodea.minecrpg.client.ui.character.CharacterSheetUi;
import com.mantodea.minecrpg.client.ui.combat.ActionBarHud;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

public final class PartySidebarCommands {
    private PartySidebarCommands() {}

    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("minecrpg")
                .then(Commands.literal("ui")
                    .then(Commands.literal("reload")
                        .executes(context -> {
                            PartySidebarHud.reload();
                            CharacterSheetUi.reload();
                            ActionBarHud.reload();

                            context.getSource().sendSystemMessage(
                                Component.literal("UI reloaded")
                            );

                            return 1;
                        })
                    )
                )
        );
    }
}
