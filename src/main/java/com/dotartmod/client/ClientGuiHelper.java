package com.dotartmod.client;

import com.dotartmod.client.screen.DotArtScreen;
import net.minecraft.client.Minecraft;

public class ClientGuiHelper {
    public static void openDotArtScreen() {
        if (Minecraft.getInstance().screen instanceof DotArtScreen) {
            return;
        }
        Minecraft.getInstance().setScreen(new DotArtScreen());
    }
}