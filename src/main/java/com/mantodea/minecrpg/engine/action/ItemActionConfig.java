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

    private static Data data = load();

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
        return data.items.get(id);
    }

    public static List<Grant> grantsFor(ItemStack stack) {
        var entry = entryFor(stack);
        return entry == null || entry.actions == null ? List.of() : entry.actions;
    }

    public static void reload() {
        data = load();
    }

    private static Data load() {
        try {
            Files.createDirectories(PATH.getParent());

            if (!Files.exists(PATH)) {
                var defaults = new Data();
                defaults.items.put("minecraft:wooden_sword", sword());
                defaults.items.put("minecraft:stone_sword", sword());
                defaults.items.put("minecraft:iron_sword", sword());
                defaults.items.put("minecraft:golden_sword", sword());
                defaults.items.put("minecraft:diamond_sword", sword());
                defaults.items.put("minecraft:netherite_sword", sword());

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

    private static ItemDefinition sword() {
        var grant = new Grant();
        grant.action = ActionDefinitions.SWORD_ATTACK_ID.toString();
        grant.slot = "attack";
        grant.priority = 100;

        var definition = new ItemDefinition();
        definition.actions.add(grant);
        return definition;
    }
}
