package com.mantodea.minecrpg.common;

import net.minecraft.network.chat.Component;

public final class Localization {
    private Localization() {}

    public static Component component(String key, Object... args) {
        return Component.translatable(key, args);
    }

    public static String string(String key, Object... args) {
        return component(key, args).getString();
    }
}
