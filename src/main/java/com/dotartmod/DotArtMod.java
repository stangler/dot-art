package com.dotartmod;

import com.dotartmod.item.DotArtWandItem;
import com.dotartmod.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod("dotartmod")
public class DotArtMod {

    public static final String MODID = "dotartmod";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredItem<Item> DOT_ART_WAND = ITEMS.registerItem("dot_art_wand",
            props -> new DotArtWandItem(props.stacksTo(1)));

    public DotArtMod(IEventBus modEventBus) {
        ITEMS.register(modEventBus);

        modEventBus.addListener(this::registerNetwork);

        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);
    }

    private void registerNetwork(final RegisterPayloadHandlersEvent event) {
        ModNetwork.register(event);
    }

    private void onPlayerLoggedIn(final PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (player.getInventory().contains(new ItemStack(DOT_ART_WAND.get()))) {
            return;
        }

        ItemStack wand = new ItemStack(DOT_ART_WAND.get());
        if (!player.getInventory().add(wand)) {
            ItemEntity itemEntity = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), wand);
            itemEntity.setPickUpDelay(0);
            player.level().addFreshEntity(itemEntity);
        }
    }
}