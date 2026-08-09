package dev.setupteam.energizedfurniture.data.model;

import java.util.HashSet;
import java.util.Set;

import com.mrcrayfish.furniture.refurbished.data.model.PreparedVariantBlockState;

import dev.setupteam.energizedfurniture.util.Utils;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;

public class ModelTemplate {
	private static final Set<ResourceLocation> MODELS = new HashSet<>();
	private final ResourceLocation location;
	private final String path;
	private final TextureSlot[] textures;

	public static final ModelTemplate ENERGY_TRANSFORMER_OFF = block("energy_transformer_off",
			"base_energy_transformer_off", TextureSlot.PARTICLE, TextureSlot.TEXTURE);
	public static final ModelTemplate ENERGY_TRANSFORMER_ON = block("energy_transformer_on",
			"base_energy_transformer_on", TextureSlot.PARTICLE, TextureSlot.TEXTURE);

	public ModelTemplate(String folder, String path, TextureSlot... textures) {
		this.location = Utils.id(folder + "/" + path);
		this.path = path;
		this.textures = textures;
	}
	
	public ModelTemplate(String path, ResourceLocation modelLocation, TextureSlot... textures) {
        this.path = path;
        this.location = modelLocation;
        this.textures = textures;
    }

	private static ModelTemplate block(String name, String parentModelPath, TextureSlot... textures) {
        ResourceLocation parentLocation = Utils.id(parentModelPath);
        ModelTemplate model = new ModelTemplate(name, parentLocation, textures);
        MODELS.add(model.location);
        return model;
    }

	public PreparedVariantBlockState.Model stateModel() {
		return PreparedVariantBlockState.Model.create(this.path, this.location, this.textures);
	}

	public static Set<ResourceLocation> all() {
		return Set.copyOf(MODELS);
	}
}
