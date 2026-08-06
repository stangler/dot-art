package com.dotartmod.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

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

    @OnlyIn(Dist.CLIENT)
    private void openGui() {
        var mc = net.minecraft.client.Minecraft.getInstance();

        // 既に同じ画面が開いている場合は再生成しない
        if (mc.screen instanceof com.dotartmod.client.screen.DotArtScreen) {
            return;
        }

        mc.setScreen(new com.dotartmod.client.screen.DotArtScreen());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
            TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        tooltipAdder.accept(Component.literal("§a右クリック§r でドットアート画面を開く"));
        tooltipAdder.accept(Component.literal("§7画像を選ぶだけで自動でブロックを設置！"));
        tooltipAdder.accept(Component.literal("§7サバイバルでも使えます"));
    }
}