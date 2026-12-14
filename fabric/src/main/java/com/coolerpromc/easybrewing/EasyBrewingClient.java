package com.coolerpromc.easybrewing;

import com.coolerpromc.easybrewing.block.entity.ItemBrewingStationBE;
import com.coolerpromc.easybrewing.block.entity.renderer.ItemBrewingStationBER;
import com.coolerpromc.easybrewing.block.entity.renderer.state.ItemBrewingStationRenderState;
import com.coolerpromc.easybrewing.network.packet.PotionCountSyncS2CPacket;
import com.coolerpromc.easybrewing.screen.ItemBrewingStationMenu;
import com.coolerpromc.easybrewing.screen.ItemBrewingStationScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Registry;

public class EasyBrewingClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.ScreenConstructor<ItemBrewingStationMenu, ItemBrewingStationScreen> screen = ItemBrewingStationScreen::new;
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, CommonClass.ITEM_BREWING_STATION_MENU.id(), screen);
        BlockEntityRendererProvider<ItemBrewingStationBE, ItemBrewingStationRenderState> renderer = ItemBrewingStationBER::new;
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, CommonClass.ITEM_BREWING_STATION_BE.id(), renderer);
        ClientPlayNetworking.registerGlobalReceiver(PotionCountSyncS2CPacket.TYPE, (packet, context) -> {
            context.client().execute(() -> PotionCountSyncS2CPacket.handleOnClient(packet));
        });
    }
}
