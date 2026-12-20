package com.dotartmod.network;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class PlaceBlocksPacket {
    private final List<Pair<BlockPos, ResourceLocation>> entries;
    private final boolean sendBackgroundBlocks;
    private final int backgroundColor;

    public PlaceBlocksPacket(List<Pair<BlockPos, ResourceLocation>> entries, boolean sendBackgroundBlocks, int backgroundColor) {
        this.entries = entries;
        this.sendBackgroundBlocks = sendBackgroundBlocks;
        this.backgroundColor = backgroundColor;
    }

    public List<Pair<BlockPos, ResourceLocation>> entries() {
        return entries;
    }

    public boolean sendBackgroundBlocks() {
        return sendBackgroundBlocks;
    }

    public int backgroundColor() {
        return backgroundColor;
    }

    public static void encode(PlaceBlocksPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.entries.size());
        for (Pair<BlockPos, ResourceLocation> entry : packet.entries) {
            BlockPos pos = entry.getFirst();
            ResourceLocation blockId = entry.getSecond();
            if (pos == null) {
                continue;
            }
            buf.writeBlockPos(pos);
            if (blockId == null) {
                buf.writeUtf("");
            } else {
                buf.writeUtf(blockId.toString());
            }
        }
        buf.writeBoolean(packet.sendBackgroundBlocks);
        buf.writeInt(packet.backgroundColor);
    }

    public static PlaceBlocksPacket decode(FriendlyByteBuf buf) {
        int size = buf.readInt();
        List<Pair<BlockPos, ResourceLocation>> entries = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            BlockPos pos = buf.readBlockPos();
            String blockIdStr = buf.readUtf();
            ResourceLocation blockId = null;
            if (!blockIdStr.isEmpty()) {
                blockId = new ResourceLocation(blockIdStr);
            }
            entries.add(Pair.of(pos, blockId));
        }
        boolean sendBackgroundBlocks = buf.readBoolean();
        int backgroundColor = buf.readInt();
        return new PlaceBlocksPacket(entries, sendBackgroundBlocks, backgroundColor);
    }

    public static void handle(PlaceBlocksPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            com.dotartmod.server.ServerPlaceHandler.handlePlaceBlocks(packet, ctx.get());
        });
        ctx.get().setPacketHandled(true);
    }
}