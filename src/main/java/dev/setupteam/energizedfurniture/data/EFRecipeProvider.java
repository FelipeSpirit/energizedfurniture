package dev.setupteam.energizedfurniture.data;

import java.util.concurrent.CompletableFuture;

import com.mrcrayfish.furniture.refurbished.core.ModBlocks;

import dev.setupteam.energizedfurniture.core.EFBlocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public class EFRecipeProvider extends RecipeProvider {
	private final HolderLookup.RegistryLookup<Item> items;

	protected EFRecipeProvider(Provider registries, RecipeOutput output) {
		super(registries, output);
		this.items = registries.lookupOrThrow(Registries.ITEM);
	}

	@Override
	protected void buildRecipes() {
		Ingredient generatorIngredient = Ingredient.of(
	            ModBlocks.ELECTRICITY_GENERATOR_LIGHT.get().asItem(),
	            ModBlocks.ELECTRICITY_GENERATOR_DARK.get().asItem()
	    );
		
		ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, EFBlocks.ENERGY_TRANSFORMER.get())
			.pattern("CAC")
            .pattern("RRR")
            .pattern("RGR")
            .define('C', Items.COPPER_BLOCK)
	        .define('A', Items.GOLD_INGOT)
            .define('R', Items.REDSTONE)
			.define('G', generatorIngredient)
			.unlockedBy("has_redstone", this.has(Items.REDSTONE))
			.unlockedBy("has_electricity_generator", this.has(generatorIngredient.getValues().get(0).value()))
			.save(this.output
					//, Utils.id("energy_transformer_from_generator").getPath()
					);
		
		/*ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, EFBlocks.ENERGY_TRANSFORMER.get())
	        .pattern("CAC")
	        .pattern("IRI")
	        .pattern("IFI")
	        .define('C', Items.COPPER_BLOCK)
	        .define('A', Items.GOLD_INGOT)
	        .define('I', Items.IRON_INGOT)
	        .define('R', Items.REDSTONE_BLOCK)
	        .define('F', Items.BLAST_FURNACE)
	        .unlockedBy("has_iron_block", this.has(Items.IRON_BLOCK))
	        .unlockedBy("has_redstone", this.has(Items.REDSTONE))
	        .save(this.output, Utils.id("energy_transformer_from_furnace").getPath());*/
		
		/*ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.ELECTRICITY_GENERATOR_LIGHT.get())
	        .pattern("CAC")
            .pattern("RBR")
            .pattern("RUR")
	        .define('I', Items.IRON_INGOT)
	        .define('R', Items.REDSTONE_BLOCK)
	        .unlockedBy("has_iron_ingot", this.has(Items.IRON_INGOT))
	        .unlockedBy("has_redstone", this.has(Items.REDSTONE))
	        .save(this.output);*/
	}
	
	public static final class Runner extends RecipeProvider.Runner
    {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> completableFuture)
        {
            super(output, completableFuture);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput output)
        {
            return new EFRecipeProvider(provider, output);
        }

        @Override
        public String getName()
        {
            return "Energized Furniture Recipes";
        }
    }
}
