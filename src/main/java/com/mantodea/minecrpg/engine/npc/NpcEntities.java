package com.mantodea.minecrpg.engine.npc;

import com.mantodea.minecrpg.common.ModInfo;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NpcEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(
        Registries.ENTITY_TYPE,
        ModInfo.MODID
    );

    public static final DeferredHolder<EntityType<?>, EntityType<NpcEntity>> NPC = ENTITY_TYPES.register(
        "npc",
        () -> EntityType.Builder.of(NpcEntity::new, MobCategory.MISC)
            .sized(0.6F, 1.8F)
            .clientTrackingRange(10)
            .build("minecrpg:npc")
    );

    private NpcEntities() {}

    public static void register(IEventBus bus) {
        ENTITY_TYPES.register(bus);

        bus.addListener(NpcEntities::registerAttributes);
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(NPC.get(), NpcEntity.createAttributes().build());
    }
}
