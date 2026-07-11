package dev.setupteam.energizedfurniture;

import com.mrcrayfish.framework.api.datagen.FrameworkGenerator;
import com.mrcrayfish.framework.api.datagen.FrameworkModelProvider;

import dev.setupteam.energizedfurniture.core.EFBlockEntities;
import dev.setupteam.energizedfurniture.data.BlockStatesGenerator;
import dev.setupteam.energizedfurniture.data.BlockTagsProvider;
import dev.setupteam.energizedfurniture.data.EFLootTableProvider;
import dev.setupteam.energizedfurniture.data.EFRecipeProvider;
import dev.setupteam.energizedfurniture.data.ItemTagsProvider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(EFConstants.MODID)
public class EnergizedFurniture {
	public EnergizedFurniture(IEventBus bus) {
		bus.addListener(this::onGatherData);
        bus.addListener(RegisterCapabilitiesEvent.class, this::registerCapabilities);
	}

	private void onGatherData(GatherDataEvent.Client event) {
		DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        event.createProvider(BlockTagsProvider::new);
		event.createProvider(ItemTagsProvider::new);
		this.addProviderFramework(event, output, BlockStatesGenerator::new);
		event.createProvider(EFLootTableProvider::new);
		event.createProvider(EFRecipeProvider.Runner::new);
	}

	@SafeVarargs
	private void addProviderFramework(GatherDataEvent.Client event, PackOutput output, FrameworkGenerator.Factory<? extends FrameworkGenerator> ... generators) {
		event.addProvider(new FrameworkModelProvider(output, generators));
	}

	@SubscribeEvent
	public void onServerStarting(ServerStartingEvent event) {
		EFConstants.LOGGER.info("HELLO from server starting");
	}
	
	public void registerCapabilities(RegisterCapabilitiesEvent event) {
	    event.registerBlockEntity(Capabilities.Energy.BLOCK, 
	        EFBlockEntities.ENERGY_TRANSFORMER.get(), 
	        (be, _) -> be.getStorage());
	}
}
