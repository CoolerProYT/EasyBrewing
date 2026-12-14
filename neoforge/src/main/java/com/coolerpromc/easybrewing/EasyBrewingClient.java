package com.coolerpromc.easybrewing;

import com.coolerpromc.easybrewing.block.entity.ItemBrewingStationBE;
import com.coolerpromc.easybrewing.block.entity.renderer.ItemBrewingStationBER;
import com.coolerpromc.easybrewing.block.entity.renderer.state.ItemBrewingStationRenderState;
import com.coolerpromc.easybrewing.screen.ItemBrewingStationMenu;
import com.coolerpromc.easybrewing.screen.ItemBrewingStationScreen;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(value = Constants.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Constants.MODID, value = Dist.CLIENT)
public class EasyBrewingClient {
    public EasyBrewingClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(ClientRegistries.MENU_SCREEN, helper -> {
            MenuScreens.ScreenConstructor<ItemBrewingStationMenu, ItemBrewingStationScreen> screen = ItemBrewingStationScreen::new;
            helper.register(Constants.id("item_brewing_station_menu"), screen);
        });
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> {
            BlockEntityRendererProvider<ItemBrewingStationBE, ItemBrewingStationRenderState> renderer = ItemBrewingStationBER::new;
            helper.register(Constants.id("item_brewing_station_be"), renderer);
        });
    }
}
