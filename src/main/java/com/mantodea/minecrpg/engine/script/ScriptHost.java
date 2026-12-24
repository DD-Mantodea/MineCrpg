package com.mantodea.minecrpg.engine.script;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.UUID;

import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.jse.JsePlatform;

import com.mantodea.minecrpg.MineCrpg;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

public final class ScriptHost {
    private static final LinkedHashMap<UUID, LuaTable> GUID_SCRIPTS = new LinkedHashMap<>();

    private ScriptHost() {}

    public static void onServerStarting(ServerStartingEvent event) {
        reload(FMLPaths.CONFIGDIR.get().resolve("minecrpg/scripts"));
    }

    public static void onServerStopping(ServerStoppingEvent event) {
        clear();
    }

    public static void reload(Path directory) {
        clear();
        loadBundled();

        if (directory != null && Files.isDirectory(directory))
            loadDirectory(directory);
    }

    public static void reload() {
        reload(FMLPaths.CONFIGDIR.get().resolve("minecrpg/scripts"));
    }

    public static void clear() {
        GUID_SCRIPTS.clear();
    }

    public static LuaTable getScript(UUID scriptGuid) {
        return scriptGuid == null ? null : GUID_SCRIPTS.get(scriptGuid);
    }

    public static java.util.Set<UUID> scriptGuids() {
        return java.util.Set.copyOf(GUID_SCRIPTS.keySet());
    }

    public static void unregister(UUID scriptGuid) {
        if (scriptGuid != null)
            GUID_SCRIPTS.remove(scriptGuid);
    }

    public static void call(UUID scriptGuid, String hook, LuaValue... args) {
        var script = GUID_SCRIPTS.get(scriptGuid);

        if (script == null)
            return;

        var function = script.get(hook);

        if (!function.isfunction())
            return;

        try {
            function.invoke(LuaValue.varargsOf(args));
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.error("Script {} failed in hook {}", scriptGuid, hook, exception);
        }
    }

    public static void loadGuidSource(UUID scriptGuid, String source, String label) {
        if (scriptGuid == null)
            return;

        try {
            var globals = sandbox();
            globals.load(source, label).call();
            GUID_SCRIPTS.put(scriptGuid, globals);
            MineCrpg.LOGGER.info("[Script] loaded {} from {}", scriptGuid, label);
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.error("Failed to load GUID script {} from {}", scriptGuid, label, exception);
        }
    }

    private static void loadBundled() {
        for (var modFileInfo : ModList.get().getModFiles()) {
            var modFile = modFileInfo.getFile();

            if (modFile == null)
                continue;

            for (var modInfo : modFile.getModInfos()) {
                var namespace = modInfo.getModId();
                Path directory;

                try {
                    directory = modFile.findResource("data", namespace, "scripts");
                } catch (RuntimeException exception) {
                    continue;
                }

                if (directory != null && Files.isDirectory(directory))
                    loadDirectory(directory);
            }
        }
    }

    private static void loadDirectory(Path directory) {
        var files = new ArrayList<Path>();

        try (var stream = Files.list(directory)) {
            stream.filter(path -> path.getFileName().toString().endsWith(".lua"))
                .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                .forEach(files::add);
        } catch (IOException exception) {
            MineCrpg.LOGGER.error("Failed to list script directory {}", directory, exception);
            return;
        }

        for (var file : files) {
            var name = file.getFileName().toString();
            var stem = name.substring(0, name.length() - ".lua".length());

            try {
                var guid = UUID.fromString(stem);
                loadGuidSource(guid, Files.readString(file), file.toString());
            } catch (IOException | RuntimeException exception) {
                MineCrpg.LOGGER.error("Failed to load GUID script {}", file, exception);
            }
        }
    }

    private static Globals sandbox() {
        var globals = JsePlatform.standardGlobals();
        globals.set("luajava", LuaValue.NIL);
        globals.set("package", LuaValue.NIL);
        globals.set("io", LuaValue.NIL);
        globals.set("os", LuaValue.NIL);
        globals.set("debug", LuaValue.NIL);
        return globals;
    }
}
