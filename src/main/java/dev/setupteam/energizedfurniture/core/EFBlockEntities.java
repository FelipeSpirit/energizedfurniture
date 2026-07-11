package dev.setupteam.energizedfurniture.core;

import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.framework.api.registry.RegistryEntry;

import dev.setupteam.energizedfurniture.blockentity.EnergyTransformerBlockEntity;
import dev.setupteam.energizedfurniture.util.Utils;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

@RegistryContainer
public class EFBlockEntities {
	public static final RegistryEntry<BlockEntityType<EnergyTransformerBlockEntity>> ENERGY_TRANSFORMER = RegistryEntry
			.blockEntity(
					Utils.id("energy_transformer"), 
					EnergyTransformerBlockEntity::new,
					() -> new Block[] { EFBlocks.ENERGY_TRANSFORMER.get() });
}
