package dev.setupteam.energizedfurniture.data;

import java.util.concurrent.CompletableFuture;

import com.mrcrayfish.furniture.refurbished.core.ModBlocks;

import dev.setupteam.energizedfurniture.core.EFBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public class EFRecipeProvider extends RecipeProvider {
	
    public EFRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider)
    {
        super(output, lookupProvider);
    }

    @Override
    protected void buildRecipes(RecipeOutput output)
    {
        Ingredient generatorIngredient = Ingredient.of(
	            ModBlocks.ELECTRICITY_GENERATOR_LIGHT.get().asItem(),
	            ModBlocks.ELECTRICITY_GENERATOR_DARK.get().asItem()
	    );
        
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, EFBlocks.ENERGY_TRANSFORMER.get())
        .pattern("CAC")
        .pattern("RRR")
        .pattern("RGR")
        .define('C', Items.COPPER_BLOCK)
        .define('A', Items.GOLD_INGOT)
        .define('R', Items.REDSTONE)
		.define('G', generatorIngredient)
		.unlockedBy("has_redstone", has(Items.REDSTONE))
        .save(output);
    }
}