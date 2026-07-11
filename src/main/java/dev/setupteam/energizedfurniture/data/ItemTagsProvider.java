package dev.setupteam.energizedfurniture.data;

import java.util.concurrent.CompletableFuture;

import dev.setupteam.energizedfurniture.core.EFBlocks;
import dev.setupteam.energizedfurniture.core.EFTags;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.VanillaItemTagsProvider;

public class ItemTagsProvider extends VanillaItemTagsProvider {

	public ItemTagsProvider(PackOutput output, CompletableFuture<Provider> lookupProvider) {
		super(output, lookupProvider);
	}
	
	@Override
	protected void addTags(Provider registries) {
		this.tag(EFTags.Items.ELECTRONICS).add(EFBlocks.ENERGY_TRANSFORMER.get().asItem());
	}
	
	
}
