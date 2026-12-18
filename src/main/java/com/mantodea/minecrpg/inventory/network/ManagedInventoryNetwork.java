package com.mantodea.minecrpg.inventory.network;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.animation.AnimationService;
import com.mantodea.minecrpg.inventory.ManagedInventory;
import com.mantodea.minecrpg.inventory.ManagedInventoryService;
import com.mantodea.minecrpg.client.inventory.ManagedInventoryStore;
import com.mantodea.minecrpg.inventory.server.ServerManagedInventoryStore;

import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ManagedInventoryNetwork {
    private ManagedInventoryNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
            ManagedInventorySyncPayload.TYPE,
            ManagedInventorySyncPayload.STREAM_CODEC,
            ManagedInventoryNetwork::handleSync
        );

        event.registrar("1").playToServer(
            ManagedInventoryPickupPayload.TYPE,
            ManagedInventoryPickupPayload.STREAM_CODEC,
            ManagedInventoryNetwork::handlePickup
        );

        event.registrar("1").playToServer(
            ManagedInventoryDropPayload.TYPE,
            ManagedInventoryDropPayload.STREAM_CODEC,
            ManagedInventoryNetwork::handleDrop
        );
    }

    public static void sendSync(ServerPlayer player, ManagedInventory inventory) {
        PacketDistributor.sendToPlayer(
            player,
            new ManagedInventorySyncPayload(inventory.save(player.level().registryAccess()))
        );
    }

    public static void requestPickup(int entityId) {
        PacketDistributor.sendToServer(new ManagedInventoryPickupPayload(entityId));
    }

    public static void requestDrop(int slot) {
        PacketDistributor.sendToServer(new ManagedInventoryDropPayload(slot));
    }

    private static void handleSync(ManagedInventorySyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            var minecraft = Minecraft.getInstance();

            if (minecraft.player == null || minecraft.level == null)
                return;

            ManagedInventoryStore.updateFromTag(
                minecraft.player.getUUID(),
                payload.data(),
                minecraft.level.registryAccess()
            );
        });
    }

    private static void handlePickup(ManagedInventoryPickupPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player))
                return;

            var entity = player.level().getEntity(payload.entityId());

            if (!(entity instanceof ItemEntity itemEntity))
                return;

            if (player.distanceToSqr(itemEntity) > 36.0)
                return;

            var inventory = ServerManagedInventoryStore.getOrCreate(player);
            var stack = itemEntity.getItem().copy();
            var remainder = ManagedInventoryService.addItem(inventory, stack);

            if (remainder.getCount() == stack.getCount())
                return;

            var taken = stack.getCount() - remainder.getCount();
            MineCrpg.LOGGER.info(
                "[MineCrpg-Anim] pickup success player={} itemEntityId={} stackCount={} taken={} remainder={}",
                player.getName().getString(),
                itemEntity.getId(),
                stack.getCount(),
                taken,
                remainder.getCount()
            );
            // Trigger the animation through the animation service; the default
            // backend sends the vanilla take-item packet for Touch'n Motion.
            AnimationService.playPickup(player, itemEntity.getId(), taken);

            if (remainder.isEmpty()) {
                itemEntity.discard();
            } else {
                itemEntity.setItem(remainder);
            }

            ServerManagedInventoryStore.saveAndSync(player);
            player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ITEM_PICKUP,
                SoundSource.PLAYERS,
                0.2F,
                1.4F
            );
        });
    }

    private static void handleDrop(ManagedInventoryDropPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player))
                return;

            var inventory = ServerManagedInventoryStore.getOrCreate(player);
            var stack = ManagedInventoryService.removeStack(inventory, payload.slot());

            if (stack.isEmpty())
                return;

            var itemEntity = new ItemEntity(
                player.level(),
                player.getX(),
                player.getY() + 0.1,
                player.getZ(),
                stack,
                0.0,
                0.0,
                0.0
            );

            itemEntity.setNeverPickUp();
            itemEntity.setUnlimitedLifetime();
            player.level().addFreshEntity(itemEntity);
            ServerManagedInventoryStore.saveAndSync(player);
        });
    }
}
