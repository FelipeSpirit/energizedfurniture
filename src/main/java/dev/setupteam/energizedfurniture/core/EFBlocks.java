package dev.setupteam.energizedfurniture.core;

import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.framework.api.registry.RegistryEntry;
import com.mrcrayfish.furniture.refurbished.block.MetalType;

import dev.setupteam.energizedfurniture.block.EnergyTransformerBlock;
import dev.setupteam.energizedfurniture.util.Utils;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

@RegistryContainer
public class EFBlocks {
	public static final RegistryEntry<EnergyTransformerBlock> ENERGY_TRANSFORMER = RegistryEntry.blockWithItem(
			Utils.id("energy_transformer"),
			properties -> new EnergyTransformerBlock(MetalType.LIGHT, properties),
			() -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE)
					.instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(5.0F, 6.0F).requiresCorrectToolForDrops()
					.forceSolidOn());
}
