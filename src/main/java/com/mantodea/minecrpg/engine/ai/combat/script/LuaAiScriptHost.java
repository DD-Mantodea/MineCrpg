package com.mantodea.minecrpg.engine.ai.combat.script;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;

import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.JsePlatform;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.engine.ai.combat.NpcCombatAiRegistry;
import com.mantodea.minecrpg.engine.ai.combat.NpcCombatProfile;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

public final class LuaAiScriptHost {
    private static final LinkedHashMap<ResourceLocation, NpcCombatProfile> LOADED = new LinkedHashMap<>();

    private static volatile CombatActionBindingResolver resolver;

    private static Path lastDirectory;

    private LuaAiScriptHost() {}

    public static void registerResolver(CombatActionBindingResolver value) {
        resolver = value;
    }

    public static void onServerStarting(ServerStartingEvent event) {
        reload(FMLPaths.CONFIGDIR.get().resolve("minecrpg/ai"));
    }

    public static void onServerStopping(ServerStoppingEvent event) {
        clear();
    }

    public static void reload(Path directory) {
        clear();
        lastDirectory = directory;

        var actionResolver = resolver;

        if (actionResolver == null) {
            MineCrpg.LOGGER.warn("Lua AI scripts are disabled: no combat action resolver registered");
            return;
        }

        loadBundled(actionResolver);

        if (directory != null && Files.isDirectory(directory))
            loadDirectory(directory, actionResolver);
    }

    public static void reload() {
        if (lastDirectory != null)
            reload(lastDirectory);
    }

    public static void clear() {
        for (var id : new HashSet<>(LOADED.keySet()))
            NpcCombatAiRegistry.unregister(id);

        LOADED.clear();
    }

    private static void loadBundled(CombatActionBindingResolver actionResolver) {
        for (var modFileInfo : ModList.get().getModFiles()) {
            var modFile = modFileInfo.getFile();

            if (modFile == null)
                continue;

            for (var modInfo : modFile.getModInfos()) {
                var namespace = modInfo.getModId();
                Path directory;

                try {
                    directory = modFile.findResource("data", namespace, "ai");
                } catch (RuntimeException exception) {
                    continue;
                }

                if (directory == null)
                    continue;

                var files = new ArrayList<Path>();

                try {
                    if (!Files.isDirectory(directory))
                        continue;

                    try (var stream = Files.walk(directory, 1)) {
                        stream.filter(path -> path.getFileName().toString().endsWith(".lua"))
                            .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                            .forEach(files::add);
                    }
                } catch (IOException | RuntimeException exception) {
                    MineCrpg.LOGGER.error("Failed to list bundled Lua AI scripts in {}", directory, exception);
                    continue;
                }

                for (var file : files) {
                    try {
                        loadSource(Files.readString(file), file.toString(), actionResolver);
                    } catch (IOException | RuntimeException exception) {
                        MineCrpg.LOGGER.error("Failed to load bundled Lua AI script {}", file, exception);
                    }
                }
            }
        }
    }

    private static void loadDirectory(Path directory, CombatActionBindingResolver actionResolver) {
        var files = new ArrayList<Path>();

        try (var stream = Files.list(directory)) {
            stream.filter(path -> path.getFileName().toString().endsWith(".lua"))
                .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                .forEach(files::add);
        } catch (IOException exception) {
            MineCrpg.LOGGER.error("Failed to list Lua AI scripts in {}", directory, exception);
            return;
        }

        for (var file : files) {
            try {
                loadSource(Files.readString(file), file.toString(), actionResolver);
            } catch (IOException | RuntimeException exception) {
                MineCrpg.LOGGER.error("Failed to load Lua AI script {}", file, exception);
            }
        }
    }

    private static void loadSource(String source, String label, CombatActionBindingResolver actionResolver) {
        try {
            var globals = JsePlatform.standardGlobals();
            globals.set("luajava", LuaValue.NIL);
            globals.set("package", LuaValue.NIL);
            var result = globals.load(source, label).call();

            if (!result.istable()) {
                MineCrpg.LOGGER.warn("Lua AI script {} must return a table", label);
                return;
            }

            var table = result.checktable();
            var idValue = table.get("id");

            if (idValue.isnil()) {
                MineCrpg.LOGGER.warn("Lua AI script {} needs id", label);
                return;
            }

            var id = ResourceLocation.tryParse(idValue.tojstring());

            if (id == null) {
                MineCrpg.LOGGER.warn("Lua AI script {} has an invalid id", label);
                return;
            }

            var script = new LuaCombatScript(id, table, actionResolver);
            var profile = new NpcCombatProfile(id, List.of(() -> new LuaCombatAiModule(script)));

            try {
                NpcCombatAiRegistry.register(profile);
                LOADED.put(id, profile);
            } catch (IllegalArgumentException exception) {
                MineCrpg.LOGGER.warn("Lua AI profile {} already exists", id);
            }
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.error("Failed to load Lua AI script {}", label, exception);
        }
    }
}
