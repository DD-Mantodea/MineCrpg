package com.mantodea.minecrpg.client.debug;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.neoforged.fml.loading.FMLPaths;

public final class ClientDebugConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final class Data {
        boolean windowOpen;
        boolean showNavMesh;
        boolean showRegions;
        boolean showTriggers;
        boolean showSpawns;
    }

    private ClientDebugConfig() {}

    public static void load() {
        var path = FMLPaths.CONFIGDIR.get().resolve("minecrpg-debug.json");

        if (!Files.exists(path))
            return;

        try (var reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            var data = GSON.fromJson(reader, Data.class);

            if (data == null)
                return;

            ClientDebugState.windowOpen = data.windowOpen;
            ClientDebugState.showNavMesh = data.showNavMesh;
            ClientDebugState.showRegions = data.showRegions;
            ClientDebugState.showTriggers = data.showTriggers;
            ClientDebugState.showSpawns = data.showSpawns;
        } catch (Exception exception) {
            com.mantodea.minecrpg.MineCrpg.LOGGER.warn("Failed to load client debug config", exception);
        }
    }

    public static void save() {
        var path = FMLPaths.CONFIGDIR.get().resolve("minecrpg-debug.json");
        var data = new Data();

        data.windowOpen = ClientDebugState.windowOpen;
        data.showNavMesh = ClientDebugState.showNavMesh;
        data.showRegions = ClientDebugState.showRegions;
        data.showTriggers = ClientDebugState.showTriggers;
        data.showSpawns = ClientDebugState.showSpawns;

        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            com.mantodea.minecrpg.MineCrpg.LOGGER.warn("Failed to save client debug config", exception);
        }
    }
}
