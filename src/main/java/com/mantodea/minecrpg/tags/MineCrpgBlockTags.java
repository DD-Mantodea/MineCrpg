package com.mantodea.minecrpg.tags;

import com.mantodea.minecrpg.common.ModInfo;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class MineCrpgBlockTags {
    public static final TagKey<Block> INTERACTABLE = TagKey.create(
        Registries.BLOCK,
        ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "interactable")
    );

    public static final TagKey<Block> INTERACTABLE_DOORS = TagKey.create(
        Registries.BLOCK,
        ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "interactable_doors")
    );

    public static final TagKey<Block> LADDERS = TagKey.create(
        Registries.BLOCK,
        ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "ladders")
    );

    private MineCrpgBlockTags() {}
}
