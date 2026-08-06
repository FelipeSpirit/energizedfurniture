package dev.setupteam.energizedfurniture.blockentity;

import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.blockentity.ElectricityGeneratorBlockEntity;
import com.mrcrayfish.furniture.refurbished.inventory.BuildableContainerData;
import com.mrcrayfish.furniture.refurbished.platform.Services;

import dev.setupteam.energizedfurniture.core.EFBlockEntities;
import dev.setupteam.energizedfurniture.inventory.EnergyTransformerMenu;
import dev.setupteam.energizedfurniture.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class EnergyTransformerBlockEntity extends ElectricityGeneratorBlockEntity {
	private final SimpleEnergyHandler storage = new SimpleEnergyHandler(1000000, 1000, 1000);
	protected final int consumeRate = 1;
	private int currentEnergyType = 0;

	public static final int DATA_FE = 6;
	public static final int DATA_FE_CAPACITY = 7;
	public static final int DATA_ENERGY_TYPE = 8;
	
	public static final int ENERGY_NONE = 0;
	public static final int ENERGY_FUEL = 1;
	public static final int ENERGY_FE = 2;

	protected final ContainerData data = new BuildableContainerData(builder -> {
		builder.add(DATA_ENERGY, () -> this.energy, _ -> {
		});
		builder.add(DATA_TOTAL_ENERGY, () -> this.totalEnergy, _ -> {
		});
		builder.add(DATA_ENABLED, () -> this.enabled ? 1 : 0, _ -> {
		});
		builder.add(DATA_OVERLOADED, () -> this.overloaded ? 1 : 0, _ -> {
		});
		builder.add(DATA_POWERED, () -> this.isNodePowered() ? 1 : 0, _ -> {
		});
		builder.add(DATA_NODE_COUNT, () -> this.nodeCount, _ -> {
		});
		builder.add(DATA_FE, () -> (int) this.storage.getAmountAsInt(), _ -> {
		});
		builder.add(DATA_FE_CAPACITY, () -> (int) this.storage.getCapacityAsInt(), _ -> {
		});
		builder.add(DATA_ENERGY_TYPE, () -> (int) this.currentEnergyType, _ -> {
		});
	});

	public EnergyTransformerBlockEntity(BlockPos pos, BlockState state) {
		this(EFBlockEntities.ENERGY_TRANSFORMER.get(), pos, state);
	}

	public EnergyTransformerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	
	@Override
    protected Component getDefaultName()
    {
        return Utils.translation("container", "energy_transformer");
    }

	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
		if (!this.enabled) {
			this.searchNodeNetwork(false);
		}

		return new EnergyTransformerMenu(containerId, inventory, this, this.data);
	}

	public SimpleEnergyHandler getStorage() {
		return storage;
	}
	
	public void setStorage(int energy) {
		this.storage.set(energy);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("energy", this.storage.getAmountAsInt());
	}

	@Override
	public void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.storage.set(input.getInt("energy").orElse(0));
	}

	public void addForgeEnergy(int amount) {
		this.storage.set(this.storage.getAmountAsInt() + amount);
		this.setChanged();
	}

	@Override
	public int retrieveEnergy(boolean simulate) {
		
		ItemStack stack = this.getItem(0);
		
		if (!stack.isEmpty()) {
			int energy = Services.PLATFORM.getBurnTime(null, this.level.fuelValues(), stack)
					* Config.SERVER.electricity.fuelToPowerRatio.get();
			if (energy > 0) {
				if (!simulate) {
					ItemStackTemplate remainder = stack.getItem().getCraftingRemainder(null);
					stack.shrink(1);
					
					if (remainder != null) {
						if (stack.isEmpty()) {
							this.setItem(0, remainder.create());
						} else {
							// Fallback and drop the item into the world
							Vec3 pos = this.getBlockPos().getCenter().add(0, 0.5, 0);
							Containers.dropItemStack(this.level, pos.x, pos.y, pos.z, remainder.create());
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
		}else if (this.storage.getAmountAsInt() > 0) {
		    if (!simulate) {
		        try (Transaction t = Transaction.openRoot()) {
		            this.storage.extract(this.consumeRate * this.nodeCount, t);
		            t.commit();
		        }
		    }
		    this.currentEnergyType = ENERGY_FE;
		    return this.consumeRate;
		}
		
		this.currentEnergyType = ENERGY_NONE;
		return 0;
	}
}