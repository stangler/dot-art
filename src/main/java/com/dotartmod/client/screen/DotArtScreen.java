package com.dotartmod.client.screen;

import com.dotartmod.network.GenerateMapPacket;
import com.dotartmod.network.PlaceBlocksPacket;
import com.dotartmod.util.BlockPalette;
import com.dotartmod.util.DitheringEngine;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import com.mojang.datafixers.util.Pair;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DotArtScreen extends Screen {
    private EditBox pathEdit;
    private AbstractSliderButton sizeSlider;
    private int artSize = 32;
    private Identifier[][] blockGrid;
    private int[][] colorPreview;
    private BufferedImage sourceImage;
    private int gridW;
    private int gridH;

    private static final int MIN_SIZE = 16;
    private static final int MAX_SIZE = 128;

    private enum PlacementMode {
        WALL, FLOOR, MAP
    }

    private static PlacementMode placementMode = PlacementMode.WALL;

    private Button modeToggleButton;

    private boolean useBackgroundColor = true;
    private Button backgroundToggleButton;

    private int backgroundColor = 0xFF808080;
    private Button backgroundColorButton;

    public DotArtScreen() {
        super(Component.translatable("gui.dotartmod.title"));
    }

    @Override
    protected void init() {
        this.pathEdit = new EditBox(this.font, this.width / 2 - 100, 30, 200, 20, Component.translatable("gui.dotartmod.image_path"));
        this.pathEdit.setMaxLength(512);
        this.addRenderableWidget(this.pathEdit);

        this.sizeSlider = new AbstractSliderButton(this.width / 2 - 100, 55, 200, 20,
                Component.translatable("gui.dotartmod.size", artSize), (double) (artSize - MIN_SIZE) / (MAX_SIZE - MIN_SIZE)) {
            @Override
            protected void updateMessage() {
                this.setMessage(Component.translatable("gui.dotartmod.size", artSize));
            }

            @Override
            protected void applyValue() {
                artSize = Math.clamp((int) (this.value * (MAX_SIZE - MIN_SIZE) + MIN_SIZE), MIN_SIZE, MAX_SIZE);
                if (sourceImage != null) {
                    processSourceImage();
                }
            }
        };
        this.addRenderableWidget(this.sizeSlider);

        this.addRenderableWidget(Button.builder(Component.translatable("gui.dotartmod.load_preview"), button -> {
            System.out.println("[DotArt] Load button clicked");
            loadAndProcess(pathEdit.getValue());
        }).bounds(this.width / 2 - 100, 80, 200, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.dotartmod.place"), button -> {
            System.out.println("[DotArt] Start placement clicked");
            System.out.println("[DotArt] blockGrid = " + (blockGrid != null));
            sendPlacementPackets();
        }).bounds(this.width / 2 - 100, 105, 200, 20).build());

        this.modeToggleButton = Button.builder(
                Component.translatable("gui.dotartmod.mode", placementMode.name()),
                btn -> {
                    placementMode = switch (placementMode) {
                        case WALL -> PlacementMode.FLOOR;
                        case FLOOR -> PlacementMode.MAP;
                        case MAP -> PlacementMode.WALL;
                    };
                    btn.setMessage(Component.translatable("gui.dotartmod.mode", placementMode.name()));
                })
                .pos(this.width / 2 - 100, 130)
                .size(100, 20)
                .build();
        this.addRenderableWidget(modeToggleButton);

        this.backgroundToggleButton = Button.builder(
                Component.translatable("gui.dotartmod.background", Component.translatable(useBackgroundColor ? "gui.dotartmod.on" : "gui.dotartmod.off")),
                btn -> {
                    useBackgroundColor = !useBackgroundColor;
                    btn.setMessage(Component.translatable("gui.dotartmod.background", Component.translatable(useBackgroundColor ? "gui.dotartmod.on" : "gui.dotartmod.off")));
                })
                .pos(this.width / 2 + 5, 130)
                .size(95, 20)
                .build();
        this.addRenderableWidget(backgroundToggleButton);

        this.backgroundColorButton = Button.builder(
                Component.translatable("gui.dotartmod.background_color"),
                btn -> {
                    if (backgroundColor == 0xFF808080) {
                        backgroundColor = 0xFF000000;
                    } else if (backgroundColor == 0xFF000000) {
                        backgroundColor = 0xFFFFFFFF;
                    } else {
                        backgroundColor = 0xFF808080;
                    }
                })
                .pos(this.width / 2 - 100, 155)
                .size(200, 20)
                .build();
        this.addRenderableWidget(backgroundColorButton);
    }

    private void loadAndProcess(String path) {
        try {
            File file = new File(path);
            if (!file.exists()) {
                System.out.println("[DotArt] File not found");
                return;
            }

            BufferedImage original = ImageIO.read(file);
            if (original == null) {
                System.out.println("[DotArt] Image load failed");
                return;
            }

            this.sourceImage = original;
            processSourceImage();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private BufferedImage scaleProgressive(BufferedImage src, int tw, int th) {
        int w = src.getWidth();
        int h = src.getHeight();

        if (w <= tw || h <= th) {
            BufferedImage scaled = new BufferedImage(tw, th, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = scaled.createGraphics();
            g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(src, 0, 0, tw, th, null);
            g.dispose();
            return scaled;
        }

        BufferedImage current = src;
        if (current.getType() != BufferedImage.TYPE_INT_ARGB) {
            BufferedImage tmp = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = tmp.createGraphics();
            g.drawImage(current, 0, 0, null);
            g.dispose();
            current = tmp;
        }

        while (w > tw * 2 && h > th * 2) {
            w = Math.max(tw, w / 2);
            h = Math.max(th, h / 2);
            BufferedImage tmp = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = tmp.createGraphics();
            g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(current, 0, 0, w, h, null);
            g.dispose();
            current = tmp;
        }

        BufferedImage scaled = new BufferedImage(tw, th, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = scaled.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(current, 0, 0, tw, th, null);
        g.dispose();
        return scaled;
    }

    private void processSourceImage() {
        if (this.sourceImage == null) {
            return;
        }

        int w = this.sourceImage.getWidth();
        int h = this.sourceImage.getHeight();

        if (w >= h) {
            this.gridW = artSize;
            this.gridH = Math.max(1, (int) Math.round(artSize * (double) h / w));
        } else {
            this.gridH = artSize;
            this.gridW = Math.max(1, (int) Math.round(artSize * (double) w / h));
        }

        BufferedImage scaled = scaleProgressive(this.sourceImage, gridW, gridH);

        DitheringEngine.applyFloydSteinberg(scaled);

        this.blockGrid = new Identifier[gridH][gridW];
        this.colorPreview = new int[gridH][gridW];

        for (int y = 0; y < gridH; y++) {
            for (int x = 0; x < gridW; x++) {
                int rgb = scaled.getRGB(x, y);
                if (((rgb >> 24) & 0xFF) >= 128) {
                    this.blockGrid[y][x] = BlockPalette.getNearestBlock(rgb);
                    this.colorPreview[y][x] = rgb;
                } else {
                    this.blockGrid[y][x] = null;
                    this.colorPreview[y][x] = 0;
                }
            }
        }

        System.out.println("[DotArt] Image processed successfully");
    }

    private void sendPlacementPackets() {
        System.out.println("[DotArt] sendPlacementPackets called");
        System.out.println("[DotArt] placementMode = " + placementMode);

        if (placementMode == PlacementMode.MAP) {
            System.out.println("[DotArt] MAP mode branch entered");
            generateMapArt();
            return;
        }

        if (blockGrid == null) {
            System.out.println("[DotArt] blockGrid is null, abort");
            return;
        }

        List<Pair<net.minecraft.core.BlockPos, Identifier>> allBlocks = new ArrayList<>();
        net.minecraft.core.BlockPos playerPos = this.minecraft.player.blockPosition();
        net.minecraft.core.BlockPos startPos = playerPos.relative(this.minecraft.player.getDirection(), 5);

        for (int y = 0; y < gridH; y++) {
            for (int x = 0; x < gridW; x++) {
                net.minecraft.core.BlockPos pos;

                if (placementMode == PlacementMode.WALL) {
                    int yOffset = gridH - 1 - y;
                    pos = new net.minecraft.core.BlockPos(
                            startPos.getX()
                                    + this.minecraft.player.getDirection().getClockWise().getStepX() * (x - gridW / 2),
                            playerPos.getY() + yOffset,
                            startPos.getZ()
                                    + this.minecraft.player.getDirection().getClockWise().getStepZ() * (x - gridW / 2));
                } else {
                    pos = startPos.offset(x, 0, 0).relative(this.minecraft.player.getDirection(), y);
                }

                if (useBackgroundColor) {
                    allBlocks.add(Pair.of(pos, null));
                }

                if (blockGrid[y][x] != null) {
                    allBlocks.add(Pair.of(pos, blockGrid[y][x]));
                }
            }
        }

        if (!allBlocks.isEmpty()) {
            int batchSize = 200;
            for (int i = 0; i < allBlocks.size(); i += batchSize) {
                int end = Math.min(i + batchSize, allBlocks.size());
                List<Pair<net.minecraft.core.BlockPos, Identifier>> subList = new ArrayList<>(
                        allBlocks.subList(i, end));

                if (this.minecraft.getConnection() != null) {
                    ClientPacketDistributor.sendToServer(
                            new PlaceBlocksPacket(subList, useBackgroundColor, backgroundColor));
                }
            }
            this.onClose();
        }
    }

    private void generateMapArt() {
        System.out.println("[DotArt] generateMapArt called");

        if (blockGrid == null) {
            System.out.println("[DotArt] generateMapArt aborted: blockGrid is null");
            return;
        }

        byte bgColorByte = 0;
        if (useBackgroundColor) {
            Identifier bgBlock = BlockPalette.getNearestBlock(backgroundColor);
            if (bgBlock != null) {
                bgColorByte = getMapColorFromBlock(bgBlock);
                System.out.println("[DotArt] Background block: " + bgBlock + " → mapColor: " + bgColorByte);
            }
        }

        byte[] colors = new byte[128 * 128];
        int ox = (128 - gridW) / 2;
        int oy = (128 - gridH) / 2;

        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                int gx = x - ox;
                int gy = y - oy;
                byte color;
                if (gx >= 0 && gx < gridW && gy >= 0 && gy < gridH) {
                    Identifier blockId = blockGrid[gy][gx];
                    if (blockId != null) {
                        color = getMapColorFromBlock(blockId);
                    } else if (useBackgroundColor) {
                        color = bgColorByte;
                    } else {
                        color = 0;
                    }
                } else {
                    color = useBackgroundColor ? bgColorByte : 0;
                }
                colors[x + y * 128] = color;
            }
        }

        System.out.println("[DotArt] Sending GenerateMapPacket to server");

        if (this.minecraft.getConnection() != null) {
            ClientPacketDistributor.sendToServer(new GenerateMapPacket(colors));
        }

        this.onClose();
    }

    private byte getMapColorFromBlock(Identifier blockId) {
        var block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(blockId);
        if (block == null)
            return 0;
        try {
            int colorId = block.defaultMapColor().id;
            if (colorId == 0)
                return 0;
            return (byte) (colorId * 4 + 2);
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx) {
        gfx.fill(0, 0, this.width, this.height, 0xC0101018);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx) {
        this.extractBackground(gfx);

        super.extractRenderState(gfx);

        if (colorPreview != null) {
            int startY = 160;
            int previewScale = Math.max(1, Math.min((this.width - 20) / gridW, (this.height - startY - 30) / gridH));
            int startX = this.width / 2 - gridW * previewScale / 2;

            for (int y = 0; y < gridH; y++) {
                for (int x = 0; x < gridW; x++) {
                    if (useBackgroundColor) {
                        gfx.fill(
                                startX + x * previewScale, startY + y * previewScale,
                                startX + (x + 1) * previewScale, startY + (y + 1) * previewScale,
                                backgroundColor);
                    }
                    if (colorPreview[y][x] != 0) {
                        gfx.fill(
                                startX + x * previewScale, startY + y * previewScale,
                                startX + (x + 1) * previewScale, startY + (y + 1) * previewScale,
                                colorPreview[y][x]);
                    }
                }
            }

            gfx.centeredText(this.font, Component.translatable("gui.dotartmod.previewing").getString(), this.width / 2, startY + gridH * previewScale + 5, 0x00FF00);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}