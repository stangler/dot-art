package com.dotartmod.network;

import com.dotartmod.DotArtMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1.0.0";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DotArtMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;
    private static int nextId() {
        return packetId++;
    }

    public static void register() {
        CHANNEL.registerMessage(
                nextId(),
                PlaceBlocksPacket.class,
                PlaceBlocksPacket::encode,
                PlaceBlocksPacket::decode,
                PlaceBlocksPacket::handle
        );

        CHANNEL.registerMessage(
                nextId(),
                GenerateMapPacket.class,
                GenerateMapPacket::encode,
                GenerateMapPacket::decode,
                GenerateMapPacket::handle
        );
    }

    public static SimpleChannel getChannel() {
        return CHANNEL;
    }
}