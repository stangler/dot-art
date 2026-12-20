package com.dotartmod.client.screen;

import com.dotartmod.network.GenerateMapPacket;
import com.dotartmod.network.ModNetwork;
import com.dotartmod.network.PlaceBlocksPacket;
import com.dotartmod.util.BlockPalette;
import com.dotartmod.util.DitheringEngine;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.registries.ForgeRegistries;

import javax.imageio.ImageIO;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DotArtScreen extends Screen {
    private EditBox pathEdit;
    private AbstractSliderButton sizeSlider;
    private int artSize = 32;
    private ResourceLocation[][] blockGrid;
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
                artSize = Mth.clamp((int) (this.value * (MAX_SIZE - MIN_SIZE) + MIN_SIZE), MIN_SIZE, MAX_SIZE);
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
                .bounds(this.width / 2 - 100, 130, 100, 20)
                .build();
        this.addRenderableWidget(modeToggleButton);

        this.backgroundToggleButton = Button.builder(
                Component.translatable("gui.dotartmod.background", Component.translatable(useBackgroundColor ? "gui.dotartmod.on" : "gui.dotartmod.off")),
                btn -> {
                    useBackgroundColor = !useBackgroundColor;
                    btn.setMessage(Component.translatable("gui.dotartmod.background", Component.translatable(useBackgroundColor ? "gui.dotartmod.on" : "gui.dotartmod.off")));
                })
                .bounds(this.width / 2 + 5, 130, 95, 20)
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
                .bounds(this.width / 2 - 100, 155, 200, 20)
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

        AffineTransform at = AffineTransform.getScaleInstance((double) gridW / w, (double) gridH / h);
        AffineTransformOp op = new AffineTransformOp(at, new java.awt.RenderingHints(
                java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC));
        BufferedImage scaled = op.filter(this.sourceImage, new BufferedImage(gridW, gridH, BufferedImage.TYPE_INT_ARGB));

        DitheringEngine.applyFloydSteinberg(scaled);

        this.blockGrid = new ResourceLocation[gridH][gridW];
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

        List<Pair<BlockPos, ResourceLocation>> allBlocks = new ArrayList<>();
        BlockPos playerPos = this.minecraft.player.blockPosition();
        BlockPos startPos = playerPos.relative(this.minecraft.player.getDirection(), 5);

        for (int y = 0; y < gridH; y++) {
            for (int x = 0; x < gridW; x++) {
                BlockPos pos;

                if (placementMode == PlacementMode.WALL) {
                    int yOffset = gridH - 1 - y;
                    pos = new BlockPos(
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
                List<Pair<BlockPos, ResourceLocation>> subList = new ArrayList<>(
                        allBlocks.subList(i, end));

                if (this.minecraft.getConnection() != null) {
                    ModNetwork.getChannel().sendToServer(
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
            ResourceLocation bgBlock = BlockPalette.getNearestBlock(backgroundColor);
            if (bgBlock != null) {
                bgColorByte = getMapColorFromBlock(bgBlock);
                System.out.println("[DotArt] Background block: " + bgBlock + " -> mapColor: " + bgColorByte);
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
                    ResourceLocation blockId = blockGrid[gy][gx];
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
            ModNetwork.getChannel().sendToServer(new GenerateMapPacket(colors));
        }

        this.onClose();
    }

    private byte getMapColorFromBlock(ResourceLocation blockId) {
        var block = ForgeRegistries.BLOCKS.getValue(blockId);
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
    public void renderBackground(GuiGraphics guiGraphics) {
        guiGraphics.fill(0, 0, this.width, this.height, 0xC0101018);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);

        if (colorPreview != null) {
            int startY = 160;
            int previewScale = Math.max(1, Math.min((this.width - 20) / gridW, (this.height - startY - 30) / gridH));
            int startX = this.width / 2 - gridW * previewScale / 2;

            for (int y = 0; y < gridH; y++) {
                for (int x = 0; x < gridW; x++) {
                    if (useBackgroundColor) {
                        guiGraphics.fill(
                                startX + x * previewScale, startY + y * previewScale,
                                startX + (x + 1) * previewScale, startY + (y + 1) * previewScale,
                                backgroundColor);
                    }
                    if (colorPreview[y][x] != 0) {
                        guiGraphics.fill(
                                startX + x * previewScale, startY + y * previewScale,
                                startX + (x + 1) * previewScale, startY + (y + 1) * previewScale,
                                colorPreview[y][x]);
                    }
                }
            }

            guiGraphics.drawCenteredString(this.font, Component.translatable("gui.dotartmod.previewing"), this.width / 2, startY + gridH * previewScale + 5, 0x00FF00);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}