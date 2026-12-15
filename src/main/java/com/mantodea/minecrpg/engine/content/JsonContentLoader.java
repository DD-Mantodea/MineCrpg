package com.mantodea.minecrpg.engine.content;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.resources.ResourceLocation;

public final class JsonContentLoader<T> {
    private final Function<JsonObject, T> parser;

    public JsonContentLoader(Function<JsonObject, T> parser) {
        this.parser = Objects.requireNonNull(parser, "parser cannot be null");
    }

    public ContentRegistry<T> load(Path dataRoot, String directory) throws IOException {
        Objects.requireNonNull(dataRoot, "dataRoot cannot be null");

        if (directory == null || directory.isBlank())
            throw new IllegalArgumentException("directory cannot be blank");

        Path directoryPath = Path.of(directory).normalize();

        if (directoryPath.isAbsolute() || directoryPath.startsWith(".."))
            throw new IllegalArgumentException("directory must be relative");

        Path root = dataRoot.toAbsolutePath().normalize();

        if (!Files.isDirectory(root))
            throw new IOException("Content root is not a directory: " + root);

        var registry = new ContentRegistry<T>();

        var files = new ArrayList<Path>();

        try (Stream<Path> stream = Files.walk(root)) {
            stream.filter(Files::isRegularFile)
                .filter(path -> path.getFileName().toString().endsWith(".json"))
                .forEach(files::add);
        }

        files.sort(Comparator.comparing(Path::toString));

        for (var file : files) {
            var relative = root.relativize(file);

            if (relative.getNameCount() < 2)
                continue;

            var namespace = relative.getName(0).toString();

            var namespaceRelative = relative.subpath(1, relative.getNameCount());

            if (!namespaceRelative.startsWith(directoryPath))
                continue;

            var contentPath = directoryPath.relativize(namespaceRelative);

            var fileName = contentPath.getFileName().toString();

            var idPath = contentPath.toString().replace('\\', '/');

            idPath = idPath.substring(0, idPath.length() - ".json".length());

            ResourceLocation id;

            try {
                id = ResourceLocation.fromNamespaceAndPath(namespace, idPath);
            } catch (RuntimeException exception) {
                throw new IllegalArgumentException("Invalid content path: " + relative, exception);
            }

            var value = parse(file);

            registry.register(id, value);
        }

        return registry;
    }

    private T parse(Path file) throws IOException {
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            var json = JsonParser.parseReader(reader);

            if (!json.isJsonObject())
                throw new IllegalArgumentException("Content file must contain a JSON object: " + file);

            return parser.apply(json.getAsJsonObject());
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Failed to parse content file: " + file, exception);
        }
    }
}
