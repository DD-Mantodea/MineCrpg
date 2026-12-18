package com.mantodea.minecrpg.mixin;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class PickupPacketDebugMixin {
    @Inject(method = "handleTakeItemEntity", at = @At("HEAD"))
    private void minecrpg$debugTakeItemPacket(ClientboundTakeItemEntityPacket packet, CallbackInfo callback) {
        var minecraft = Minecraft.getInstance();

        if (!minecraft.isSameThread() || minecraft.level == null)
            return;

        var item = minecraft.level.getEntity(packet.getItemId());

        MineCrpg.LOGGER.info(
            "[MineCrpg-Anim] client received take-item packet itemId={} playerId={} amount={} itemPresent={} localPlayer={} touchNMotionLoaded={}",
            packet.getItemId(),
            packet.getPlayerId(),
            packet.getAmount(),
            item != null,
            minecraft.player == null ? null : minecraft.player.getId(),
            ModList.get().isLoaded("touch_n_motion")
        );
    }
}
