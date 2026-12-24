package com.mantodea.minecrpg.engine.region;

import com.mantodea.minecrpg.common.ModInfo;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class RegionTriggerAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(
        NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
        ModInfo.MODID
    );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<RegionTriggerState>> STATE =
        ATTACHMENT_TYPES.register(
            "region_trigger_state",
            () -> AttachmentType.serializable(RegionTriggerState::new).build()
        );

    private RegionTriggerAttachments() {}

    public static void register(IEventBus bus) {
        ATTACHMENT_TYPES.register(bus);
    }
}
