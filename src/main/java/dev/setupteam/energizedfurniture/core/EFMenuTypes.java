package dev.setupteam.energizedfurniture.core;

import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.framework.api.registry.RegistryEntry;

import dev.setupteam.energizedfurniture.inventory.EnergyTransformerMenu;
import dev.setupteam.energizedfurniture.util.Utils;

import net.minecraft.world.inventory.MenuType;

@RegistryContainer
public class EFMenuTypes {
	public static final RegistryEntry<MenuType<EnergyTransformerMenu>> ENERGY_TRANSFORMER = RegistryEntry
			.menuType(Utils.id("energy_transformer"), EnergyTransformerMenu::new);
}
