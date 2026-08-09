package dev.setupteam.energizedfurniture.data;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import com.mrcrayfish.framework.Registration;

import com.mrcrayfish.furniture.refurbished.data.DropWithName;
import com.mrcrayfish.furniture.refurbished.data.LootBuilder;
import com.mrcrayfish.furniture.refurbished.data.PlatformLootBuilder;

import dev.setupteam.energizedfurniture.EFConstants;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyNameFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public class EFLootTableProvider extends LootTableProvider {
	public EFLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
		super(output, Set.of(), 
				List.of(
						new SubProviderEntry(FurnitureBlock::new, LootContextParamSets.BLOCK)), completableFuture);
	}

	public static class FurnitureBlock extends BlockLootSubProvider {

		protected FurnitureBlock(HolderLookup.Provider provider) {
			super(Collections.emptySet(), FeatureFlags.REGISTRY.allFlags(), provider);
		}

		@Override
		public void generate() {
			accept(new PlatformLootBuilder.Block(this::dropSelf, (block, builder) -> {
				this.add(block, LootTable.lootTable().withPool(this.applyExplosionCondition(block, builder)));
			}));
		}

		public static void accept(LootBuilder.Block builder) {
			Registration.get(Registries.BLOCK).stream()
					.filter(entry -> entry.getId().getNamespace().equals(EFConstants.MODID)).forEach(entry -> {
						Block block = (Block) entry.get();
						System.out.println("Generando loot table para el bloque: " + entry.getId());
						if (block instanceof DropWithName) {
							builder.custom(block, createDropWithName(block));
						} else {
							builder.self(block);
						}
					});
		}

		private static LootPool.Builder createDropWithName(Block block) {
			return LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(LootItem.lootTableItem(block)
					.apply(CopyNameFunction.copyName(CopyNameFunction.NameSource.BLOCK_ENTITY)));
		}

		@Override
		protected Iterable<Block> getKnownBlocks() {
			return Registration.get(Registries.BLOCK).stream()
					.filter(entry -> entry.getId().getNamespace().equals(EFConstants.MODID))
					.map(entry -> (Block) entry.get()).collect(Collectors.toList());
		}
	}
}
