package com.mantodea.minecrpg.animation;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;

/**
 * User-editable player animation overrides. The file is created at
 * config/minecrpg-animations.json. Missing entries fall through to Better
 * Combat weapon attributes and built-in item-type defaults.
 */
public final class PlayerAnimationConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final Path PATH = FMLPaths.CONFIGDIR.get().resolve("minecrpg-animations.json");

    private static Data data = load();

    private PlayerAnimationConfig() {}

    public static final class Data {
        public Map<String, String> weaponAnimations = new LinkedHashMap<>();
    }

    /**
     * Normal attacks are weapon-specific. The action type only tells the
     * renderer that an attack is happening; it must never override the weapon
     * animation with one shared ATTACK animation.
     */
    public static Optional<ResourceLocation> weaponAnimationFor(ItemStack stack) {
        if (stack == null || stack.isEmpty())
            return Optional.empty();

        var itemId = stack.getItemHolder().getKey().location().toString();
        var weapon = data.weaponAnimations.get(itemId);

        if (weapon == null || weapon.isBlank())
            return Optional.empty();

        return Optional.ofNullable(ResourceLocation.tryParse(weapon));
    }

    public static void reload() {
        data = load();
    }

    private static Data load() {
        try {
            Files.createDirectories(PATH.getParent());

            if (!Files.exists(PATH)) {
                var defaults = new Data();
                defaults.weaponAnimations.put("minecraft:wooden_sword", "bettercombat:one_handed_slash_horizontal_right");
                try (Writer writer = Files.newBufferedWriter(PATH)) {
                    GSON.toJson(defaults, writer);
                }
                return defaults;
            }

            try (Reader reader = Files.newBufferedReader(PATH)) {
                var loaded = GSON.fromJson(reader, Data.class);

                if (loaded == null)
                    return new Data();

                if (loaded.weaponAnimations == null)
                    loaded.weaponAnimations = new LinkedHashMap<>();

                return loaded;
            }
        } catch (IOException | RuntimeException exception) {
            MineCrpg.LOGGER.warn("[MineCrpg-Anim] failed to load {}", PATH, exception);
            return new Data();
        }
    }
}
