package dev.setupteam.energizedfurniture.blockentity;

import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.blockentity.ElectricityGeneratorBlockEntity;
import com.mrcrayfish.furniture.refurbished.inventory.BuildableContainerData;
import com.mrcrayfish.furniture.refurbished.platform.Services;

import dev.setupteam.energizedfurniture.core.EFBlockEntities;
import dev.setupteam.energizedfurniture.energy.EFEnergyStorage;
import dev.setupteam.energizedfurniture.inventory.EnergyTransformerMenu;
import dev.setupteam.energizedfurniture.util.Utils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class EnergyTransformerBlockEntity extends ElectricityGeneratorBlockEntity {
	private final EFEnergyStorage storage = new EFEnergyStorage(1000000, 1000, 1000);
	protected final int consumeRate = 1;
	private int currentEnergyType = 0;

	public static final int DATA_FE = 6;
	public static final int DATA_FE_CAPACITY = 7;
	public static final int DATA_ENERGY_TYPE = 8;

	public static final int ENERGY_NONE = 0;
	public static final int ENERGY_FUEL = 1;
	public static final int ENERGY_FE = 2;

	protected final ContainerData data = new BuildableContainerData(builder -> {
		builder.add(DATA_ENERGY, () -> this.energy, o -> {
		});
		builder.add(DATA_TOTAL_ENERGY, () -> this.totalEnergy, o -> {
		});
		builder.add(DATA_ENABLED, () -> this.enabled ? 1 : 0, o -> {
		});
		builder.add(DATA_OVERLOADED, () -> this.overloaded ? 1 : 0, o -> {
		});
		builder.add(DATA_POWERED, () -> this.isNodePowered() ? 1 : 0, o -> {
		});
		builder.add(DATA_NODE_COUNT, () -> this.nodeCount, o -> {
		});
		builder.add(DATA_FE, () -> (int) this.storage.getEnergyStored(), o -> {
		});
		builder.add(DATA_FE_CAPACITY, () -> (int) this.storage.getMaxEnergyStored(), o -> {
		});
		builder.add(DATA_ENERGY_TYPE, () -> (int) this.currentEnergyType, o -> {
		});
	});

	public EnergyTransformerBlockEntity(BlockPos pos, BlockState state) {
		this(EFBlockEntities.ENERGY_TRANSFORMER.get(), pos, state);
	}

	public EnergyTransformerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	protected Component getDefaultName() {
		return Utils.translation("container", "energy_transformer");
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
		if (!this.enabled) {
			this.searchNodeNetwork(false);
		}
		
		return new EnergyTransformerMenu(containerId, inventory, this, this.data);
	}

	public EFEnergyStorage getStorage() {
		return storage;
	}

	public void setStorage(int energy) {
		this.storage.receiveEnergy(energy, false);
		this.storage.set(energy);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
		super.saveAdditional(tag, provider);
		tag.putInt("energy", this.storage.getEnergyStored());
	}

	@Override
	public void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
		super.loadAdditional(tag, provider);
		this.storage.receiveEnergy(tag.getInt("energy"), false);
	}

	public void addForgeEnergy(int amount) {
		this.storage.receiveEnergy(this.storage.getEnergyStored() + amount, false);
		this.setChanged();
	}

	@Override
	public int retrieveEnergy(boolean simulate) {
		ItemStack stack = this.getItem(0);

		if (!stack.isEmpty()) {
			int energy = Services.ITEM.getBurnTime(stack, null) * Config.SERVER.electricity.fuelToPowerRatio.get();
			if (energy > 0) {
				if (!simulate) {
					@SuppressWarnings("deprecation")
					Item remainder = stack.getItem().getCraftingRemainingItem();
					stack.shrink(1);

					if (remainder != null) {
						if (stack.isEmpty()) {
							this.setItem(0, new ItemStack(remainder));
						} else {
							// Fallback and drop the item into the world
							Vec3 pos = this.getBlockPos().getCenter().add(0, 0.5, 0);
							Containers.dropItemStack(this.level, pos.x, pos.y, pos.z, new ItemStack(remainder));
						}
					}

					if (this.totalEnergy != energy) {
						this.totalEnergy = energy;
						this.setChanged();
					}
				}
				this.currentEnergyType = ENERGY_FUEL;
				return energy;
			}
		} else if (this.storage.getEnergyStored() > 0) {
			if (!simulate) {
				this.storage.extractEnergy(this.consumeRate * this.nodeCount, false);
			}

			this.currentEnergyType = ENERGY_FE;
			return this.consumeRate;
		}

		this.currentEnergyType = ENERGY_NONE;
		return 0;
	}
}