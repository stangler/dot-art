package com.dotartmod.util;

import net.minecraft.resources.Identifier;
import java.util.HashMap;
import java.util.Map;

public class BlockPalette {
    public static final Map<Integer, Identifier> BLOCK_COLORS = new HashMap<>();

    static {
        // Wool
        BLOCK_COLORS.put(0xFFFFFFFF, Identifier.fromNamespaceAndPath("minecraft", "white_wool"));
        BLOCK_COLORS.put(0xFFD97B33, Identifier.fromNamespaceAndPath("minecraft", "orange_wool"));
        BLOCK_COLORS.put(0xFFB350BC, Identifier.fromNamespaceAndPath("minecraft", "magenta_wool"));
        BLOCK_COLORS.put(0xFF6689D3, Identifier.fromNamespaceAndPath("minecraft", "light_blue_wool"));
        BLOCK_COLORS.put(0xFFE6E644, Identifier.fromNamespaceAndPath("minecraft", "yellow_wool"));
        BLOCK_COLORS.put(0xFF7FCC19, Identifier.fromNamespaceAndPath("minecraft", "lime_wool"));
        BLOCK_COLORS.put(0xFFF27FA5, Identifier.fromNamespaceAndPath("minecraft", "pink_wool"));
        BLOCK_COLORS.put(0xFF4C4C4C, Identifier.fromNamespaceAndPath("minecraft", "gray_wool"));
        BLOCK_COLORS.put(0xFF999999, Identifier.fromNamespaceAndPath("minecraft", "light_gray_wool"));
        BLOCK_COLORS.put(0xFF4C7F99, Identifier.fromNamespaceAndPath("minecraft", "cyan_wool"));
        BLOCK_COLORS.put(0xFF7F3FB2, Identifier.fromNamespaceAndPath("minecraft", "purple_wool"));
        BLOCK_COLORS.put(0xFF334CB2, Identifier.fromNamespaceAndPath("minecraft", "blue_wool"));
        BLOCK_COLORS.put(0xFF664C33, Identifier.fromNamespaceAndPath("minecraft", "brown_wool"));
        BLOCK_COLORS.put(0xFF667F33, Identifier.fromNamespaceAndPath("minecraft", "green_wool"));
        BLOCK_COLORS.put(0xFF993333, Identifier.fromNamespaceAndPath("minecraft", "red_wool"));
        BLOCK_COLORS.put(0xFF191919, Identifier.fromNamespaceAndPath("minecraft", "black_wool"));

        // Concrete
        BLOCK_COLORS.put(0xFFCFD5D6, Identifier.fromNamespaceAndPath("minecraft", "white_concrete"));
        BLOCK_COLORS.put(0xFFE06101, Identifier.fromNamespaceAndPath("minecraft", "orange_concrete"));
        BLOCK_COLORS.put(0xFFA9309F, Identifier.fromNamespaceAndPath("minecraft", "magenta_concrete"));
        BLOCK_COLORS.put(0xFF2489C7, Identifier.fromNamespaceAndPath("minecraft", "light_blue_concrete"));
        BLOCK_COLORS.put(0xFFF1AF15, Identifier.fromNamespaceAndPath("minecraft", "yellow_concrete"));
        BLOCK_COLORS.put(0xFF5EA818, Identifier.fromNamespaceAndPath("minecraft", "lime_concrete"));
        BLOCK_COLORS.put(0xFFD5658E, Identifier.fromNamespaceAndPath("minecraft", "pink_concrete"));
        BLOCK_COLORS.put(0xFF373A3E, Identifier.fromNamespaceAndPath("minecraft", "gray_concrete"));
        BLOCK_COLORS.put(0xFF7D7D73, Identifier.fromNamespaceAndPath("minecraft", "light_gray_concrete"));
        BLOCK_COLORS.put(0xFF157788, Identifier.fromNamespaceAndPath("minecraft", "cyan_concrete"));
        BLOCK_COLORS.put(0xFF641F9C, Identifier.fromNamespaceAndPath("minecraft", "purple_concrete"));
        BLOCK_COLORS.put(0xFF2D2F8F, Identifier.fromNamespaceAndPath("minecraft", "blue_concrete"));
        BLOCK_COLORS.put(0xFF603B1F, Identifier.fromNamespaceAndPath("minecraft", "brown_concrete"));
        BLOCK_COLORS.put(0xFF495B24, Identifier.fromNamespaceAndPath("minecraft", "green_concrete"));
        BLOCK_COLORS.put(0xFF8E2121, Identifier.fromNamespaceAndPath("minecraft", "red_concrete"));
        BLOCK_COLORS.put(0xFF080A0F, Identifier.fromNamespaceAndPath("minecraft", "black_concrete"));
    }

    public static Identifier getNearestBlock(int color) {
        Identifier nearest = null;
        double minDistance = Double.MAX_VALUE;
        for (Map.Entry<Integer, Identifier> entry : BLOCK_COLORS.entrySet()) {
            double dist = getColorDistance(color, entry.getKey());
            if (dist < minDistance) {
                minDistance = dist;
                nearest = entry.getValue();
            }
        }
        return nearest;
    }

    public static int getNearestColor(int color) {
        int nearestColor = 0xFFFFFFFF;
        double minDistance = Double.MAX_VALUE;
        for (int paletteColor : BLOCK_COLORS.keySet()) {
            double dist = getColorDistance(color, paletteColor);
            if (dist < minDistance) {
                minDistance = dist;
                nearestColor = paletteColor;
            }
        }
        return 0xFF000000 | (nearestColor & 0x00FFFFFF);
    }

    private static double getColorDistance(int c1, int c2) {
        int r1 = (c1 >> 16) & 0xFF;
        int g1 = (c1 >> 8) & 0xFF;
        int b1 = c1 & 0xFF;
        int r2 = (c2 >> 16) & 0xFF;
        int g2 = (c2 >> 8) & 0xFF;
        int b2 = c2 & 0xFF;
        return Math.sqrt(Math.pow(r1 - r2, 2) + Math.pow(g1 - g2, 2) + Math.pow(b1 - b2, 2));
    }
}