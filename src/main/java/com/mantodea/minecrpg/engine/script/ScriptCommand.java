package com.mantodea.minecrpg.engine.script;

import com.mantodea.minecrpg.engine.ai.combat.script.LuaAiScriptHost;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class ScriptCommand {
    private ScriptCommand() {}

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("minecrpg")
                .then(Commands.literal("reload")
                    .requires(source -> source.hasPermission(2))
                    .executes(context -> reload(context.getSource())))
                .then(Commands.literal("status")
                    .executes(context -> status(context.getSource())))
        );
    }

    private static int status(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal(
            "scripts=" + ScriptHost.scriptGuids()
        ), false);
        return 1;
    }

    private static int reload(CommandSourceStack source) {
        ScriptHost.reload();
        LuaAiScriptHost.reload();
        source.sendSuccess(() -> Component.literal("MineCrpg scripts reloaded"), false);
        return 1;
    }
}
