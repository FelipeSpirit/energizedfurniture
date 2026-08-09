package dev.setupteam.energizedfurniture.data;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

import javax.annotation.Nullable;

import com.mrcrayfish.furniture.refurbished.data.PlatformTagBuilder;
import com.mrcrayfish.furniture.refurbished.data.tag.TagBuilder;

import dev.setupteam.energizedfurniture.EFConstants;
import dev.setupteam.energizedfurniture.core.EFBlocks;
import dev.setupteam.energizedfurniture.core.EFTags;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class EFItemTagsProvider extends ItemTagsProvider {
	public EFItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
			CompletableFuture<TagLookup<Block>> blockLookup, @Nullable ExistingFileHelper helper) {
		super(output, lookupProvider, blockLookup, EFConstants.MODID, helper);
	}
	
	@Override
    protected void addTags(HolderLookup.Provider provider)
    {
        accept(key -> new PlatformTagBuilder<>(this.tag(key)));
    }

	public static void accept(Function<TagKey<Item>, TagBuilder<Item>> builder) {
		TagBuilder<Item> electronics = builder.apply(EFTags.Items.ELECTRONICS);

		electronics.add(EFBlocks.ENERGY_TRANSFORMER.get().asItem());
	}
}
