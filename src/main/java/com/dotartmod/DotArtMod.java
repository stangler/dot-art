package com.dotartmod;

import com.dotartmod.item.DotArtWandItem;
import com.dotartmod.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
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

        // ネットワーク登録イベントを購読
        modEventBus.addListener(this::registerNetwork);

        // プレイヤー ログイン時にワンドを付与（初回ワールド参加でインベントリに入れる）
        // PlayerLoggedInEvent はゲームイベントなので NeoForge.EVENT_BUS に登録する
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);
    }

    private void registerNetwork(final RegisterPayloadHandlersEvent event) {
        ModNetwork.register(event);
    }

    private void onPlayerLoggedIn(final PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        // 既にワンドを所持している場合は付与しない（重複防止）
        if (player.getInventory().contains(new ItemStack(DOT_ART_WAND.get()))) {
            return;
        }

        // インベントリに空きがない場合はドロップさせる
        ItemStack wand = new ItemStack(DOT_ART_WAND.get());
        if (!player.getInventory().add(wand)) {
            player.drop(wand, false);
        }
    }
}