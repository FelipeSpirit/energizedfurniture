package dev.setupteam.energizedfurniture.client;

import org.apache.commons.lang3.function.TriFunction;

import com.mrcrayfish.furniture.refurbished.client.registration.ScreenRegister;

import dev.setupteam.energizedfurniture.EFConstants;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = EFConstants.MODID, value = Dist.CLIENT)
public class ClientEnergizedFurniture {
	@SubscribeEvent
	private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
		ClientBootstrap.registerScreens(new ScreenRegister() {
			@Override
			public <T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>> void apply(MenuType<T> type,
					TriFunction<T, Inventory, Component, U> factory) {
				event.register(type, factory::apply);
			}
		});
	}
}
