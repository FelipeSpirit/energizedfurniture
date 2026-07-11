package dev.setupteam.energizedfurniture.data.model;

import java.util.Optional;

import dev.setupteam.energizedfurniture.util.Utils;

import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureSlot;

public class ModelDefinitions {
	public static final ModelTemplate ENERGY_TRANSFORMER_OFF = block("base_energy_transformer_off", "_off",
			TextureSlot.PARTICLE, TextureSlot.TEXTURE);
	public static final ModelTemplate ENERGY_TRANSFORMER_ON = block("base_energy_transformer_on", "_on",
			TextureSlot.PARTICLE, TextureSlot.TEXTURE);
	

	private static ModelTemplate block(String name, String suffix, TextureSlot... textures) {
		return new ModelTemplate(Optional.of(Utils.id("block/" + name)), Optional.of(suffix), textures);
	}
}
