package com.dotartmod.server;

import com.dotartmod.network.PlaceBlocksPacket;
import com.dotartmod.util.BackgroundPalette;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

public class ServerPlaceHandler {

    public static void handlePlaceBlocks(PlaceBlocksPacket packet, NetworkEvent.Context ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null)
                return;

            Level level = player.level();
            if (!level.isLoaded(player.blockPosition()))
                return;

            for (Pair<BlockPos, ResourceLocation> entry : packet.entries()) {
                BlockPos pos = entry.getFirst();
                ResourceLocation blockId = entry.getSecond();

                if (!packet.sendBackgroundBlocks() && blockId == null) {
                    continue;
                }

                if (blockId == null && packet.sendBackgroundBlocks()) {
                    blockId = BackgroundPalette.getBackgroundBlock(packet.backgroundColor());
                }

                if (blockId == null) {
                    continue;
                }

                BlockPos targetPos = new BlockPos(pos.getX(), pos.getY(), pos.getZ());

                var blockRef = ForgeRegistries.BLOCKS.getValue(blockId);
                if (blockRef == null) {
                    continue;
                }

                BlockState state = blockRef.defaultBlockState();
                if (level.setBlock(targetPos, state, Block.UPDATE_ALL)) {
                    // ブロック設置成功
                }
            }
        });
    }
}