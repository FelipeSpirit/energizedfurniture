package dev.setupteam.energizedfurniture.data;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.WoodType;

import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.client.model.generators.VariantBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import com.mrcrayfish.framework.Registration;
import com.mrcrayfish.furniture.refurbished.block.MetalType;
import com.mrcrayfish.furniture.refurbished.data.ExtraModelProvider;
import com.mrcrayfish.furniture.refurbished.data.model.ExtraModel;
import com.mrcrayfish.furniture.refurbished.data.model.PreparedMultiPartBlockState;
import com.mrcrayfish.furniture.refurbished.data.model.PreparedVariantBlockState;

import dev.setupteam.energizedfurniture.EFConstants;
import dev.setupteam.energizedfurniture.block.EnergyTransformerBlock;
import dev.setupteam.energizedfurniture.core.EFBlocks;
import dev.setupteam.energizedfurniture.data.model.ModelTemplate;
import dev.setupteam.energizedfurniture.util.Utils;

/**
 * Author: MrCrayfish
 */
public class EFModelProvider extends BlockStateProvider
{
    public static final ExistingFileHelper.ResourceType TEXTURE = new ExistingFileHelper.ResourceType(PackType.CLIENT_RESOURCES, ".png", "textures");
    public static final ExistingFileHelper.ResourceType MODEL = new ExistingFileHelper.ResourceType(PackType.CLIENT_RESOURCES, ".json", "models");

    private final ExtraModelProvider extraModelProvider;
    private final ExistingFileHelper helper;

    public EFModelProvider(PackOutput output, ExistingFileHelper helper)
    {
        super(output, EFConstants.MODID, helper);
        this.extraModelProvider = new ExtraModelProvider(output, EFConstants.MODID, helper);
        this.helper = helper;
    }

    private void registerExistingResources()
    {
        // Registers existing parent models since they aren't generated
        ModelTemplate.all().forEach(model -> this.helper.trackGenerated(model, MODEL));

        // Registers a default texture for all blocks in the mod
        Registration.get(Registries.BLOCK).stream().filter(entry -> entry.getId().getNamespace().equals(EFConstants.MODID)).forEach(entry -> {
            this.helper.trackGenerated(this.blockTexture((Block) entry.get()), TEXTURE);
        });

        // Registers wood particle textures
        WoodType.values().forEach(type -> {
            this.helper.trackGenerated(Utils.id("block/" + this.sanitizeName(type.name()) + "_particle"), TEXTURE);
        });

        // Registers coloured particle textures
        Arrays.stream(DyeColor.values()).forEach(type -> {
            this.helper.trackGenerated(Utils.id("block/" + this.sanitizeName(type.getName()) + "_particle"), TEXTURE);
        });

        // Registers metal particle textures
        Arrays.stream(MetalType.values()).forEach(type -> {
            this.helper.trackGenerated(Utils.id("block/" + this.sanitizeName(type.getName()) + "_particle"), TEXTURE);
        });
    }

    private String sanitizeName(String name)
    {
        return name.replaceAll("[^a-z]", "_");
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    protected void registerStatesAndModels()
    {
        this.registerExistingResources();
        new BlockModelProvider(builder -> {
            // Variant block states
            Block block = builder.getBlock();
            VariantBlockStateBuilder blockStateBuilder = this.getVariantBuilder(block);
            builder.getVariants().forEach(entry -> {
                VariantBlockStateBuilder.PartialBlockstate state = blockStateBuilder.partialState();
                for(Map.Entry<Property, Comparable> property : entry.getValueMap().entrySet()) {
                    state = state.with(property.getKey(), property.getValue());
                }
                ConfiguredModel.Builder<?> configuredBuilder = ConfiguredModel.builder();
                PreparedVariantBlockState.Model[] models = entry.getModels();
                for(int i = 0; i < models.length; i++) {
                    PreparedVariantBlockState.Model model = models[i];
                    configuredBuilder
                            .modelFile(this.createModelFileFromVariant(model))
                            .rotationX(model.getXRotation().ordinal() * 90)
                            .rotationY(model.getYRotation().ordinal() * 90);
                    if(i < models.length - 1) {
                        configuredBuilder = configuredBuilder.nextModel();
                    }
                }
                state.setModels(configuredBuilder.build());
            });

            // Generates an item model if the block has an item and the state builder marked a variant for the item model
            Optional.ofNullable(Item.BY_BLOCK.get(block)).ifPresent(item -> {
                Optional.ofNullable(builder.getVariantForItem()).map(PreparedVariantBlockState.Entry::getModels).ifPresent(models -> {
                    if(models.length > 0) {
                        PreparedVariantBlockState.Model model = models[0];
                        ResourceLocation itemName = BuiltInRegistries.ITEM.getKey(item);
                        ResourceLocation modelLocation = Utils.id("block/" + model.getName());
                        this.itemModels().getBuilder(itemName.toString()).parent(new ModelFile.UncheckedModelFile(modelLocation));
                    }
                });
            });
        }, builder -> {
            // Multipart block states
            Block block = builder.getBlock();
            MultiPartBlockStateBuilder blockStateBuilder = this.getMultipartBuilder(block);
            builder.getParts().forEach(entry -> {
                ConfiguredModel.Builder<MultiPartBlockStateBuilder.PartBuilder> configuredBuilder = blockStateBuilder.part();

                // Define the model(s) for the part
                PreparedVariantBlockState.Model[] models = entry.getModels();
                for(int i = 0; i < models.length; i++) {
                    PreparedVariantBlockState.Model model = models[i];
                    configuredBuilder.modelFile(this.createModelFileFromVariant(model))
                            .rotationX(model.getXRotation().ordinal() * 90)
                            .rotationY(model.getYRotation().ordinal() * 90);
                    if(i < models.length - 1) {
                        configuredBuilder = configuredBuilder.nextModel();
                    }
                }

                // Create the condition when to apply the part.
                MultiPartBlockStateBuilder.PartBuilder partBuilder = configuredBuilder.addModel();
                partBuilder.useOr = entry.isOrMode();
                entry.getValueMap().forEach((property, comparable) -> {
                    partBuilder.condition(property, comparable);
                });
            });

            // Generates an item model if the block has an item
            Optional.ofNullable(Item.BY_BLOCK.get(block)).ifPresent(item -> {
                Optional.ofNullable(builder.getModelForItem()).ifPresent(model -> {
                    ResourceLocation itemName = BuiltInRegistries.ITEM.getKey(item);
                    ItemModelBuilder modelBuilder = this.itemModels().getBuilder(itemName.toString()).parent(new ModelFile.UncheckedModelFile(model.getModel()));
                    TextureMapping textures = model.getTextures();
                    Arrays.stream(model.getSlots()).forEach(slot -> modelBuilder.texture(slot.getId(), textures.get(slot)));
                });
            });

        }, model -> {
            // Extra models
            BlockModelBuilder modelBuilder = this.extraModelProvider.withExistingParent(model.getName(), model.getModel());
            Arrays.stream(model.getSlots()).forEach(slot -> modelBuilder.texture(slot.getId(), model.getTextures().get(slot)));
        }).run();
    }

    private ModelFile createModelFileFromVariant(PreparedVariantBlockState.Model model)
    {
        if(model.isChild())
        {
            BlockModelBuilder modelBuilder = this.models().withExistingParent(model.getName(), model.getModel());
            TextureMapping textures = model.getTextures();
            Arrays.stream(model.getSlots()).forEach(slot -> modelBuilder.texture(slot.getId(), textures.get(slot)));
            return modelBuilder;
        }
        return this.models().getExistingFile(model.getModel());
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache)
    {
        this.extraModelProvider.clear();
        return CompletableFuture.allOf(super.run(cache), this.extraModelProvider.generateAll(cache));
    }
}

class BlockModelProvider {
	private final Consumer<PreparedVariantBlockState> variantStateConsumer;

	public BlockModelProvider(Consumer<PreparedVariantBlockState> variantStateConsumer,
			Consumer<PreparedMultiPartBlockState> multiPartStateConsumer, Consumer<ExtraModel> extraModelConsumer) {
		this.variantStateConsumer = variantStateConsumer;
	}
	
	public BlockModelProvider(Consumer<PreparedVariantBlockState> variantStateConsumer) {
		this.variantStateConsumer = variantStateConsumer;
	}
	
	public void run() {
		this.energyTransformer(EFBlocks.ENERGY_TRANSFORMER.get());
	}

	private void energyTransformer(EnergyTransformerBlock block) {
		TextureMapping textures = new TextureMapping();
		textures.put(TextureSlot.PARTICLE, this.particle());
		textures.put(TextureSlot.TEXTURE, this.blockTexture(block));
		
		PreparedVariantBlockState state = new PreparedVariantBlockState(block);
		state.createVariant().prop(EnergyTransformerBlock.DIRECTION, Direction.NORTH)
				.prop(EnergyTransformerBlock.POWERED, false).addTexturedModel(ModelTemplate.ENERGY_TRANSFORMER_OFF
						.stateModel().setTextures(textures).setYRotation(VariantProperties.Rotation.R0))
				.markAsItem();
		state.createVariant().prop(EnergyTransformerBlock.DIRECTION, Direction.EAST)
				.prop(EnergyTransformerBlock.POWERED, false).addTexturedModel(ModelTemplate.ENERGY_TRANSFORMER_OFF
						.stateModel().setTextures(textures).setYRotation(VariantProperties.Rotation.R90));
		state.createVariant().prop(EnergyTransformerBlock.DIRECTION, Direction.SOUTH)
				.prop(EnergyTransformerBlock.POWERED, false).addTexturedModel(ModelTemplate.ENERGY_TRANSFORMER_OFF
						.stateModel().setTextures(textures).setYRotation(VariantProperties.Rotation.R180));
		state.createVariant().prop(EnergyTransformerBlock.DIRECTION, Direction.WEST)
				.prop(EnergyTransformerBlock.POWERED, false).addTexturedModel(ModelTemplate.ENERGY_TRANSFORMER_OFF
						.stateModel().setTextures(textures).setYRotation(VariantProperties.Rotation.R270));
		state.createVariant().prop(EnergyTransformerBlock.DIRECTION, Direction.NORTH)
				.prop(EnergyTransformerBlock.POWERED, true).addTexturedModel(ModelTemplate.ENERGY_TRANSFORMER_ON
						.stateModel().setTextures(textures).setYRotation(VariantProperties.Rotation.R0));
		state.createVariant().prop(EnergyTransformerBlock.DIRECTION, Direction.EAST)
				.prop(EnergyTransformerBlock.POWERED, true).addTexturedModel(ModelTemplate.ENERGY_TRANSFORMER_ON
						.stateModel().setTextures(textures).setYRotation(VariantProperties.Rotation.R90));
		state.createVariant().prop(EnergyTransformerBlock.DIRECTION, Direction.SOUTH)
				.prop(EnergyTransformerBlock.POWERED, true).addTexturedModel(ModelTemplate.ENERGY_TRANSFORMER_ON
						.stateModel().setTextures(textures).setYRotation(VariantProperties.Rotation.R180));
		state.createVariant().prop(EnergyTransformerBlock.DIRECTION, Direction.WEST)
				.prop(EnergyTransformerBlock.POWERED, true).addTexturedModel(ModelTemplate.ENERGY_TRANSFORMER_ON
						.stateModel().setTextures(textures).setYRotation(VariantProperties.Rotation.R270));
		this.variantStateConsumer.accept(state);
	}
	
	public ResourceLocation metalParticle(MetalType type) {
		return Utils.id("block/" + type.getName() + "_particle");
	}
	
	private ResourceLocation particle() {
		return Utils.id("block/particle");
	}

	private ResourceLocation blockTexture(Block block) {
		ResourceLocation name = BuiltInRegistries.BLOCK.getKey(block);
		return ResourceLocation.fromNamespaceAndPath(name.getNamespace(), "block/" + name.getPath());
	}
}