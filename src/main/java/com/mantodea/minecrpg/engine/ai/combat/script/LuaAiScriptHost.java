package com.mantodea.minecrpg.engine.ai.combat.script;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.engine.ai.combat.NpcCombatAiRegistry;
import com.mantodea.minecrpg.engine.ai.combat.NpcCombatProfile;
import com.mantodea.minecrpg.engine.script.ScriptHost;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

public final class LuaAiScriptHost {
    private static final LinkedHashMap<UUID, NpcCombatProfile> LOADED = new LinkedHashMap<>();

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
        for (var guid : new HashSet<>(LOADED.keySet())) {
            var profile = LOADED.get(guid);

            NpcCombatAiRegistry.unregister(guid);
            if (profile != null)
                NpcCombatAiRegistry.unregister(profile.id());
            ScriptHost.unregister(guid, "ai");
        }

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

                    try (var stream = Files.walk(directory)) {
                        stream.filter(Files::isRegularFile)
                            .filter(path -> path.getFileName().toString().endsWith(".lua"))
                            .sorted(Comparator.comparing(Path::toString))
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

        try (var stream = Files.walk(directory)) {
            stream.filter(Files::isRegularFile)
                .filter(path -> path.getFileName().toString().endsWith(".lua"))
                .sorted(Comparator.comparing(Path::toString))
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
        UUID scriptGuid;

        try {
            var fileName = Path.of(label).getFileName().toString();
            var stem = fileName.endsWith(".lua")
                ? fileName.substring(0, fileName.length() - 4)
                : fileName;
            scriptGuid = UUID.fromString(stem);
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.warn("Lua AI script {} must be named by script GUID", label);
            return;
        }

        if (!ScriptHost.loadGuidSource(scriptGuid, source, label, "ai"))
            return;

        var table = ScriptHost.getScript(scriptGuid);

        if (table == null)
            return;

        var profileId = ResourceLocation.fromNamespaceAndPath("minecrpg", "ai/" + scriptGuid);
        var script = new LuaCombatScript(profileId, table, actionResolver);
        var profile = new NpcCombatProfile(profileId, List.of(() -> new LuaCombatAiModule(script)));

        try {
            NpcCombatAiRegistry.register(scriptGuid, profile);
            LOADED.put(scriptGuid, profile);
        } catch (IllegalArgumentException exception) {
            ScriptHost.unregister(scriptGuid, "ai");
            MineCrpg.LOGGER.warn("Lua AI profile {} already exists", scriptGuid);
        }
    }
}
