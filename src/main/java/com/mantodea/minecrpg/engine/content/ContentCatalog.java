package com.mantodea.minecrpg.engine.content;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

public final class ContentCatalog {
    private static final Gson GSON = new Gson();
    private static final HashMap<UUID, RootTemplate> TEMPLATES = new HashMap<>();
    private static final HashMap<UUID, Placement> PLACEMENTS = new HashMap<>();

    private ContentCatalog() {}

    public static void onServerStarting(ServerStartingEvent event) {
        reload(FMLPaths.CONFIGDIR.get().resolve("minecrpg/content"));
    }

    public static void reload(Path directory) {
        clear();
        loadBundled();

        if (directory != null && Files.isDirectory(directory))
            loadDirectory(directory);

        validatePlacements();
    }

    public static void clear() {
        TEMPLATES.clear();
        PLACEMENTS.clear();
    }

    public static void validatePlacements() {
        var before = PLACEMENTS.size();
        PLACEMENTS.entrySet().removeIf(entry -> !TEMPLATES.containsKey(entry.getValue().rootTemplateGuid()));
        var removed = before - PLACEMENTS.size();

        if (removed > 0)
            MineCrpg.LOGGER.warn("Removed {} placement(s) referencing unknown templates", removed);
    }

    public static void registerTemplate(RootTemplate template) {
        if (template == null)
            return;

        TEMPLATES.put(template.guid(), template);
    }

    public static Optional<RootTemplate> template(UUID guid) {
        return Optional.ofNullable(guid == null ? null : TEMPLATES.get(guid));
    }

    public static Optional<RootTemplate> templateByName(String name) {
        if (name == null || name.isBlank())
            return Optional.empty();

        for (var template : TEMPLATES.values()) {
            var data = template.data();

            if (data.has("name") && name.equals(data.get("name").getAsString()))
                return Optional.of(template);
        }

        return Optional.empty();
    }

    public static Optional<Placement> placement(UUID entityGuid) {
        return Optional.ofNullable(entityGuid == null ? null : PLACEMENTS.get(entityGuid));
    }

    public static List<RootTemplate> templates() {
        return List.copyOf(TEMPLATES.values());
    }

    public static List<Placement> placements() {
        return List.copyOf(PLACEMENTS.values());
    }

    public static List<Placement> placementsForDimension(ResourceLocation dimension) {
        var result = new ArrayList<Placement>();

        for (var placement : PLACEMENTS.values()) {
            if (placement.dimension().equals(dimension))
                result.add(placement);
        }

        return result;
    }

    public static boolean loadSource(String source, String label) {
        try {
            var root = GSON.fromJson(source, JsonObject.class);

            if (root == null)
                return false;

            var templateArray = root.getAsJsonArray("templates");

            if (templateArray != null) {
                for (var element : templateArray) {
                    var json = element.getAsJsonObject();
                    var guid = uuid(json, "guid");
                    var type = ResourceLocation.tryParse(string(json, "type"));
                    var scriptGuid = json.has("scriptGuid") ? uuid(json, "scriptGuid") : null;
                    var data = json.has("data") && json.get("data").isJsonObject()
                        ? json.getAsJsonObject("data")
                        : new JsonObject();

                    if (guid == null || type == null) {
                        MineCrpg.LOGGER.warn("Invalid root template in {}", label);
                        continue;
                    }

                    if (TEMPLATES.put(guid, new RootTemplate(guid, type, scriptGuid, data)) != null)
                        MineCrpg.LOGGER.info("Root template GUID {} overridden by {}", guid, label);
                }
            }

            var placementArray = root.getAsJsonArray("placements");

            if (placementArray != null) {
                for (var element : placementArray) {
                    var json = element.getAsJsonObject();
                    var entityGuid = uuid(json, "entityGuid");
                    var templateGuid = uuid(json, "rootTemplateGuid");
                    var dimension = ResourceLocation.tryParse(string(json, "dimension"));
                    var regionGuid = json.has("regionGuid") ? uuid(json, "regionGuid") : null;

                    if (entityGuid == null || templateGuid == null || dimension == null) {
                        MineCrpg.LOGGER.warn("Invalid placement in {}", label);
                        continue;
                    }

                    var placement = new Placement(
                        entityGuid,
                        templateGuid,
                        dimension,
                        new Vec3(
                            json.get("x").getAsDouble(),
                            json.get("y").getAsDouble(),
                            json.get("z").getAsDouble()
                        ),
                        json.has("yaw") ? json.get("yaw").getAsFloat() : 0.0F,
                        regionGuid
                    );

                    if (PLACEMENTS.put(entityGuid, placement) != null)
                        MineCrpg.LOGGER.info("Placement GUID {} overridden by {}", entityGuid, label);
                }
            }

            return true;
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.error("Failed to load content {}", label, exception);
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
                    directory = modFile.findResource("data", namespace, "content");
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
                .filter(path -> path.getFileName().toString().endsWith(".json"))
                .sorted(Comparator.comparing(Path::toString))
                .forEach(files::add);
        } catch (IOException exception) {
            MineCrpg.LOGGER.error("Failed to list content directory {}", directory, exception);
            return;
        }

        for (var file : files) {
            try {
                loadSource(Files.readString(file), file.toString());
            } catch (IOException | RuntimeException exception) {
                MineCrpg.LOGGER.error("Failed to load content {}", file, exception);
            }
        }
    }

    private static String string(JsonObject json, String key) {
        return json.has(key) ? json.get(key).getAsString() : "";
    }

    private static UUID uuid(JsonObject json, String key) {
        if (!json.has(key))
            return null;

        try {
            return UUID.fromString(json.get(key).getAsString());
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
