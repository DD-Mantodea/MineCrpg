package com.mantodea.minecrpg.engine.character;

public final class CharacterProfileProviders {
    private static volatile CharacterProfileProvider provider;

    private CharacterProfileProviders() {}

    public static void register(CharacterProfileProvider value) {
        provider = value;
    }

    public static CharacterProfileProvider provider() {
        return provider;
    }
}
