package com.mantodea.xteamy.ruleset.rules.combat.network;

import com.mantodea.xteamy.ruleset.XTeamYRuleset;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CombatHudPayload(String json) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CombatHudPayload> TYPE = new CustomPacketPayload.Type<>(
        ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "combat_hud")
    );

    public static final StreamCodec<FriendlyByteBuf, CombatHudPayload> STREAM_CODEC = StreamCodec.ofMember(
        CombatHudPayload::write,
        CombatHudPayload::read
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(json, 262144);
    }

    private static CombatHudPayload read(FriendlyByteBuf buffer) {
        return new CombatHudPayload(buffer.readUtf(262144));
    }
}
