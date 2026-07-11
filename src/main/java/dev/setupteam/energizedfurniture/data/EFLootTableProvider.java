package dev.setupteam.energizedfurniture.data;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import com.mrcrayfish.framework.Registration;
import com.mrcrayfish.furniture.refurbished.data.DropWithName;
import com.mrcrayfish.furniture.refurbished.util.reflection.ReflectedField;

import dev.setupteam.energizedfurniture.EFConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyNameFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public class EFLootTableProvider extends LootTableProvider {
	public EFLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
		super(output, Set.of(),
				List.of(new LootTableProvider.SubProviderEntry(FurnitureBlock::new, LootContextParamSets.BLOCK)),
				completableFuture);
	}

	public static class FurnitureBlock extends BlockLootSubProvider {
		private static final ReflectedField<BlockLootSubProvider, Map<ResourceKey<LootTable>, LootTable.Builder>> MAP_FIELD = new ReflectedField<>(
				BlockLootSubProvider.class, "map");

		protected FurnitureBlock(HolderLookup.Provider provider) {
			super(Collections.emptySet(), FeatureFlagSet.of(), provider);
		}

		@Override
		public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> consumer) {
			this.generate();
			MAP_FIELD.get(this).forEach(consumer);
		}

		@Override
		public void generate() {
			Registration.get(Registries.BLOCK).stream()
					.filter(entry -> entry.getId().getNamespace().equals(EFConstants.MODID)).forEach(entry -> {
						Block block = (Block) entry.get();
						
						if (block instanceof DropWithName) {
							this.add(block, this::createDropWithName);
						} else {
							this.dropSelf(block);
						}
					});
		}
		
		private LootTable.Builder createDropWithName(Block block) {
			return LootTable.lootTable()
					.withPool(this.applyExplosionCondition(block,
							LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(LootItem.lootTableItem(block)
									.apply(CopyNameFunction.copyName(LootContext.BlockEntityTarget.BLOCK_ENTITY)))));
		}
	}
}
