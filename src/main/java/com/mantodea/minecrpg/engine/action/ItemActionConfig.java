package com.mantodea.minecrpg.engine.action;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;

/**
 * Item definitions: granted actions plus item-level bonus damage. Bonus damage
 * belongs to the item/effect, never to the action definition.
 */
public final class ItemActionConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final Path PATH = FMLPaths.CONFIGDIR.get().resolve("minecrpg-item-actions.json");

    private static Supplier<Data> defaultSupplier = Data::new;

    private static Data data;

    public static void registerDefault(Supplier<Data> supplier) {
        if (supplier != null)
            defaultSupplier = supplier;
    }

    private static Data data() {
        if (data == null)
            data = load();

        return data;
    }

    private ItemActionConfig() {}

    public static final class Data {
        public Map<String, ItemDefinition> items = new LinkedHashMap<>();
    }

    public static final class ItemDefinition {
        public List<Grant> actions = new ArrayList<>();

        /** Item/equipment/trait bonus damage applied to every qualifying action. */
        public List<DamageComponent> bonusDamage = new ArrayList<>();

        /** Code providers evaluated against the attack context. */
        public List<String> bonusProviders = new ArrayList<>();
    }

    public static final class Grant {
        public String action = "";

        public String slot = "";

        public int priority;

        public String icon = "";

        public String animation = "";

        public Double range;

        public Integer majorCost;

        public Integer minorCost;

        /** Animation-relative tick at which this action resolves damage. */
        public Integer hitTick;
    }

    public static ItemDefinition entryFor(ItemStack stack) {
        if (stack == null || stack.isEmpty())
            return null;

        var id = stack.getItemHolder().getKey().location().toString();
        return data().items.get(id);
    }

    public static List<Grant> grantsFor(ItemStack stack) {
        var entry = entryFor(stack);
        return entry == null || entry.actions == null ? List.of() : entry.actions;
    }

    public static void reload() {
        data = null;
    }

    private static Data load() {
        try {
            Files.createDirectories(PATH.getParent());

            if (!Files.exists(PATH)) {
                var defaults = defaultSupplier.get();

                try (Writer writer = Files.newBufferedWriter(PATH)) {
                    GSON.toJson(defaults, writer);
                }

                return defaults;
            }

            try (Reader reader = Files.newBufferedReader(PATH)) {
                var loaded = GSON.fromJson(reader, Data.class);

                if (loaded == null)
                    return new Data();

                if (loaded.items == null)
                    loaded.items = new LinkedHashMap<>();

                return loaded;
            }
        } catch (IOException | RuntimeException exception) {
            MineCrpg.LOGGER.warn("[MineCrpg-Action] failed to load item actions {}", PATH, exception);
            return new Data();
        }
    }

}
