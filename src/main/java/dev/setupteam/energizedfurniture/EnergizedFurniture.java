package dev.setupteam.energizedfurniture;

import java.util.concurrent.CompletableFuture;

import dev.setupteam.energizedfurniture.client.renderer.EnergyTransformerRenderer;
import dev.setupteam.energizedfurniture.core.EFBlockEntities;
import dev.setupteam.energizedfurniture.data.BlockTagsProvider;
import dev.setupteam.energizedfurniture.data.EFItemTagsProvider;
import dev.setupteam.energizedfurniture.data.EFLootTableProvider;
import dev.setupteam.energizedfurniture.data.EFModelProvider;
import dev.setupteam.energizedfurniture.data.EFRecipeProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@Mod(EFConstants.MODID)
public class EnergizedFurniture {
	public EnergizedFurniture(IEventBus bus) {
		bus.addListener(this::onGatherData);
		bus.addListener(RegisterCapabilitiesEvent.class, this::registerCapabilities);
		bus.addListener(this::onClientSetup);
	}

	private void onGatherData(GatherDataEvent event) {
		DataGenerator generator = event.getGenerator();
		PackOutput output = generator.getPackOutput();
		ExistingFileHelper helper = event.getExistingFileHelper();
		CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
		BlockTagsProvider blockTagsProvider = generator.addProvider(event.includeServer(),
				new BlockTagsProvider(output, lookupProvider));
		generator.addProvider(event.includeServer(),
				new EFItemTagsProvider(output, lookupProvider, blockTagsProvider.contentsGetter(), helper));
		generator.addProvider(event.includeServer(), new EFLootTableProvider(output, lookupProvider));
		generator.addProvider(event.includeServer(), new EFRecipeProvider(output, lookupProvider));

		generator.addProvider(event.includeClient(), new EFModelProvider(output, helper));

	}

	private void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> BlockEntityRenderers.register(EFBlockEntities.ENERGY_TRANSFORMER.get(),
				EnergyTransformerRenderer::new));
	}

	public void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, EFBlockEntities.ENERGY_TRANSFORMER.get(),
				(be, o) -> be.getStorage());
	}
}
