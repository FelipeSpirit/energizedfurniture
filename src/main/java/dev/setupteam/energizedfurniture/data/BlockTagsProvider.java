package dev.setupteam.energizedfurniture.data;

import com.mrcrayfish.framework.Registration;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;

import dev.setupteam.energizedfurniture.EFConstants;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.world.level.block.Block;

import java.util.concurrent.CompletableFuture;

public class BlockTagsProvider extends IntrinsicHolderTagsProvider<Block> {
	public BlockTagsProvider(PackOutput output, CompletableFuture<Provider> lookupProvider) {
		super(output, Registries.BLOCK, lookupProvider,
				block -> BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow(), EFConstants.MODID, null);
	}

	@Override
	protected void addTags(HolderLookup.Provider provider) {
		Registration.get(Registries.BLOCK).stream()
				.filter(entry -> entry.getId().getNamespace().equals(EFConstants.MODID)).forEach(entry -> {
					Block block = (Block) entry.get();
					if (block instanceof BlockTagSupplier supplier) {
						supplier.getTags().forEach(key -> this.tag(key).add(block));
					} else {
						throw new IllegalArgumentException(
								"Block doesn't implement BlockTagSupplier: " + entry.getId());
					}
				});
	}
}