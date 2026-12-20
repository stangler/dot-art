package com.dotartmod.item;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class DotArtWandItem extends Item {

    public DotArtWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            openGui();
        }
        return InteractionResult.SUCCESS;
    }

    private void openGui() {
        if (Minecraft.getInstance().gui.screen() instanceof com.dotartmod.client.screen.DotArtScreen) {
            return;
        }

        Minecraft.getInstance().setScreenAndShow(new com.dotartmod.client.screen.DotArtScreen());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.dotartmod.dot_art_wand.1"));
        tooltip.accept(Component.translatable("tooltip.dotartmod.dot_art_wand.2"));
        tooltip.accept(Component.translatable("tooltip.dotartmod.dot_art_wand.3"));
    }
}