package dev.setupteam.energizedfurniture.data.model;

import com.mrcrayfish.furniture.refurbished.data.model.ParentModel;
import com.mrcrayfish.furniture.refurbished.data.model.PreparedVariantBlockState;

import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public class EFPreparedVariantBlockState extends PreparedVariantBlockState {

	public EFPreparedVariantBlockState(Block block) {
		super(block);
	}

	public static class Model extends ParentModel<Model> {
		private VariantProperties.Rotation xRotation = VariantProperties.Rotation.R0;
		private VariantProperties.Rotation yRotation = VariantProperties.Rotation.R0;

		private Model(String name, ResourceLocation model, TextureSlot[] slots) {
			super(name, model, slots);
		}
		
		private Model(String name, ResourceLocation model, ResourceLocation parent ,TextureSlot[] slots) {
			super(name, model, slots);
		}

		@Override
		public Model self() {
			return this;
		}

		public VariantProperties.Rotation getXRotation() {
			return this.xRotation;
		}

		public Model setXRotation(VariantProperties.Rotation rotation) {
			this.xRotation = rotation;
			return this;
		}

		public VariantProperties.Rotation getYRotation() {
			return this.yRotation;
		}

		public Model setYRotation(VariantProperties.Rotation rotation) {
			this.yRotation = rotation;
			return this;
		}

		public static Model create(String name, ResourceLocation model, TextureSlot[] slots) {
			return new Model(name, model, slots);
		}
	}
}
