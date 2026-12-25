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
    private record ScriptEntry(LuaTable table, String owner) {}

    private static final LinkedHashMap<UUID, ScriptEntry> GUID_SCRIPTS = new LinkedHashMap<>();
    private static int loadErrors;

    private ScriptHost() {}

    public static void onServerStarting(ServerStartingEvent event) {
        reload(FMLPaths.CONFIGDIR.get().resolve("minecrpg/scripts"));
    }

    public static void onServerStopping(ServerStoppingEvent event) {
        clear();
    }

    public static void reload(Path directory) {
        var previous = new LinkedHashMap<UUID, ScriptEntry>();
        for (var entry : GUID_SCRIPTS.entrySet()) {
            if ("main".equals(entry.getValue().owner()))
                previous.put(entry.getKey(), entry.getValue());
        }

        clearOwner("main");
        loadErrors = 0;
        loadBundled();

        if (directory != null && Files.isDirectory(directory))
            loadDirectory(directory);

        if (loadErrors > 0) {
            clearOwner("main");
            GUID_SCRIPTS.putAll(previous);
            MineCrpg.LOGGER.warn("Script reload had {} error(s); keeping previous script set", loadErrors);
        }
    }

    public static void reload() {
        reload(FMLPaths.CONFIGDIR.get().resolve("minecrpg/scripts"));
    }

    public static void clear() {
        GUID_SCRIPTS.clear();
    }

    public static void clearOwner(String owner) {
        GUID_SCRIPTS.entrySet().removeIf(entry -> entry.getValue().owner().equals(owner));
    }

    public static LuaTable getScript(UUID scriptGuid) {
        var entry = scriptGuid == null ? null : GUID_SCRIPTS.get(scriptGuid);
        return entry == null ? null : entry.table();
    }

    public static java.util.Set<UUID> scriptGuids() {
        return java.util.Set.copyOf(GUID_SCRIPTS.keySet());
    }

    public static void unregister(UUID scriptGuid) {
        if (scriptGuid != null)
            GUID_SCRIPTS.remove(scriptGuid);
    }

    public static void unregister(UUID scriptGuid, String owner) {
        if (scriptGuid == null)
            return;

        var entry = GUID_SCRIPTS.get(scriptGuid);
        if (entry != null && entry.owner().equals(owner))
            GUID_SCRIPTS.remove(scriptGuid);
    }

    public static void call(UUID scriptGuid, String hook, LuaValue... args) {
        var entry = GUID_SCRIPTS.get(scriptGuid);
        var script = entry == null ? null : entry.table();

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

    public static boolean loadGuidSource(UUID scriptGuid, String source, String label) {
        return loadGuidSource(scriptGuid, source, label, "main");
    }

    public static boolean loadGuidSource(UUID scriptGuid, String source, String label, String owner) {
        if (scriptGuid == null)
            return false;

        var existing = GUID_SCRIPTS.get(scriptGuid);
        if (existing != null) {
            loadErrors++;
            MineCrpg.LOGGER.warn(
                "Duplicate script GUID {}: {} (already owned by {})",
                scriptGuid, label, existing.owner()
            );
            return false;
        }

        try {
            var globals = sandbox();
            globals.load(source, label).call();
            GUID_SCRIPTS.put(scriptGuid, new ScriptEntry(globals, owner));
            MineCrpg.LOGGER.info("[Script] loaded {} from {}", scriptGuid, label);
            return true;
        } catch (RuntimeException exception) {
            loadErrors++;
            MineCrpg.LOGGER.error("Failed to load GUID script {} from {}", scriptGuid, label, exception);
            return false;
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

        try (var stream = Files.walk(directory)) {
            stream.filter(Files::isRegularFile)
                .filter(path -> path.getFileName().toString().endsWith(".lua"))
                .sorted(Comparator.comparing(Path::toString))
                .forEach(files::add);
        } catch (IOException exception) {
            loadErrors++;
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
                loadErrors++;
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
