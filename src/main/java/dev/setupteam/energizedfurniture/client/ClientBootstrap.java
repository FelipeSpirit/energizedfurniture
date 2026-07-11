package dev.setupteam.energizedfurniture.client;

import com.mrcrayfish.furniture.refurbished.client.registration.ScreenRegister;

import dev.setupteam.energizedfurniture.client.gui.screen.EnergyTransformerScreen;
import dev.setupteam.energizedfurniture.core.EFMenuTypes;

public class ClientBootstrap {
	public static void registerScreens(ScreenRegister register) {
		register.apply(EFMenuTypes.ENERGY_TRANSFORMER.get(), EnergyTransformerScreen::new);
	}
}
