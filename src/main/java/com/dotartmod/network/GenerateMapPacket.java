package com.dotartmod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class GenerateMapPacket {
    private final byte[] colors;

    public GenerateMapPacket(byte[] colors) {
        this.colors = colors;
    }

    public byte[] colors() {
        return colors;
    }

    public static void encode(GenerateMapPacket packet, FriendlyByteBuf buf) {
        buf.writeByteArray(packet.colors);
    }

    public static GenerateMapPacket decode(FriendlyByteBuf buf) {
        return new GenerateMapPacket(buf.readByteArray());
    }

    public static void handle(GenerateMapPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) {
                return;
            }
            ServerLevel level = player.serverLevel();

            ItemStack mapStack = MapItem.create(level, player.getBlockX(), player.getBlockZ(), (byte) 0, false, false);

            // lockMap creates a locked copy under a NEW map id and rewrites the stack's map id.
            // Colors must be written to the data fetched AFTER locking, not to the original data.
            MapItem.lockMap(level, mapStack);
            System.out.println("[DotArt][Server] Map locked via MapItem.lockMap");

            MapItemSavedData mapData = MapItem.getSavedData(mapStack, level);
            if (mapData == null) {
                System.out.println("[DotArt][Server] ERROR: mapData is null!");
                return;
            }

            byte[] colors = packet.colors();
            System.arraycopy(colors, 0, mapData.colors, 0, Math.min(colors.length, mapData.colors.length));
            mapData.setDirty(true);

            System.out.println("[DotArt][Server] colors written successfully");

            if (!player.getInventory().add(mapStack)) {
                ItemEntity itemEntity = new ItemEntity(level, player.getX(), player.getY(), player.getZ(), mapStack);
                itemEntity.setPickUpDelay(0);
                level.addFreshEntity(itemEntity);
                System.out.println("[DotArt][Server] Inventory full, dropped to world");
            } else {
                System.out.println("[DotArt][Server] Map added to inventory successfully!");
            }
        });
        ctx.get().setPacketHandled(true);
    }
}