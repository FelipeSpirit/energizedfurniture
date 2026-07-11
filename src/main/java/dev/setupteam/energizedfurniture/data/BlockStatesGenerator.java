package dev.setupteam.energizedfurniture.data;

import java.util.Map;

import com.mrcrayfish.framework.api.datagen.FrameworkGenerator;
import com.mrcrayfish.furniture.refurbished.block.MetalType;

import dev.setupteam.energizedfurniture.block.EnergyTransformerBlock;
import dev.setupteam.energizedfurniture.core.EFBlocks;
import dev.setupteam.energizedfurniture.data.model.ModelDefinitions;
import dev.setupteam.energizedfurniture.util.Utils;

import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import static net.minecraft.client.data.models.BlockModelGenerators.*;

public class BlockStatesGenerator extends FrameworkGenerator {
	public BlockStatesGenerator(Map<Block, BlockModelDefinitionGenerator> generators, Map<Item, ClientItem> items,
			Map<Identifier, ModelInstance> models) {
		super(generators, items, models);
	}

	private void energyTransformer(EnergyTransformerBlock block) {
		TextureMapping textures = new TextureMapping()
				.put(TextureSlot.PARTICLE, this.particle())
				.put(TextureSlot.TEXTURE, this.blockTexture(block));
		
		MultiVariant energyTransformerOffVariant = this
				.plainVariant(ModelDefinitions.ENERGY_TRANSFORMER_OFF.create(block, textures, this.models::put));
		
		MultiVariant energyTransformerOnVariant = this
				.plainVariant(ModelDefinitions.ENERGY_TRANSFORMER_ON.create(block, textures, this.models::put));
		
		this.registerItemWithModelFromMultiVariant(block, energyTransformerOffVariant);
		
		this.generators.put(block,
				MultiVariantGenerator.dispatch(block)
						.with(PropertyDispatch.initial(EnergyTransformerBlock.DIRECTION, EnergyTransformerBlock.POWERED)
								.select(Direction.NORTH, false, energyTransformerOffVariant)
								.select(Direction.EAST, false, energyTransformerOffVariant.with(Y_ROT_90))
								.select(Direction.SOUTH, false, energyTransformerOffVariant.with(Y_ROT_180))
								.select(Direction.WEST, false, energyTransformerOffVariant.with(Y_ROT_270))
								.select(Direction.NORTH, true, energyTransformerOnVariant)
								.select(Direction.EAST, true, energyTransformerOnVariant.with(Y_ROT_90))
								.select(Direction.SOUTH, true, energyTransformerOnVariant.with(Y_ROT_180))
								.select(Direction.WEST, true, energyTransformerOnVariant.with(Y_ROT_270))));
	}

	private void registerItemWithModelFromMultiVariant(Block block, MultiVariant variant) {
		Identifier location = variant.variants().unwrap().getFirst().value().modelLocation();
		this.items.put(block.asItem(), this.createClientItem(ItemModelUtils.plainModel(location)));
	}

	private MultiVariant plainVariant(Identifier location) {
		return this.variant(this.plainModel(location));
	}

	private Variant plainModel(Identifier location) {
		return new Variant(location);
	}

	private MultiVariant variant(Variant variant) {
		return new MultiVariant(WeightedList.of(variant));
	}

	public Material metalParticle(MetalType type) {
		return new Material(Utils.id("block/" + type.getName() + "_particle"));
	}
	
	private Material particle() {
		return new Material(Utils.id("block/particle"));
	}

	private Material blockTexture(Block block) {
		Identifier name = BuiltInRegistries.BLOCK.getKey(block);
		return new Material(Identifier.fromNamespaceAndPath(name.getNamespace(), "block/" + name.getPath()));
	}

	@Override
	public void generate() {
		this.energyTransformer(EFBlocks.ENERGY_TRANSFORMER.get());
	}
}
