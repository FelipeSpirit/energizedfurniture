package dev.setupteam.energizedfurniture.inventory;

import java.awt.Point;

import com.mrcrayfish.furniture.refurbished.blockentity.ElectricityGeneratorBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.IPowerSwitch;
import com.mrcrayfish.furniture.refurbished.inventory.IPowerSwitchMenu;
import com.mrcrayfish.furniture.refurbished.inventory.SimpleContainerMenu;
import com.mrcrayfish.furniture.refurbished.inventory.slot.FuelSlot;

import dev.setupteam.energizedfurniture.blockentity.EnergyTransformerBlockEntity;
import dev.setupteam.energizedfurniture.core.EFMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EnergyTransformerMenu extends SimpleContainerMenu implements IPowerSwitchMenu {
	private final ContainerData data;
	private final Level level;
	
	public final Point fuelPos = new Point(17, 25);
	public final Point statusPos = new Point(75, 29);
	public final Point fePos = new Point(43, 25);

	public EnergyTransformerMenu(int windowId, Inventory playerInventory) {
		this(windowId, playerInventory, new SimpleContainer(1), new SimpleContainerData(9));
	}

	public EnergyTransformerMenu(int windowId, Inventory playerInventory, Container container, ContainerData data) {
		super(EFMenuTypes.ENERGY_TRANSFORMER.get(), windowId, container);
		checkContainerSize(container, 1);
		checkContainerDataCount(data, 9);
		container.startOpen(playerInventory.player);
		this.data = data;
		this.level = playerInventory.player.level();
		this.addSlot(new FuelSlot(container, this.level, 0, fuelPos.x, fuelPos.y + 17));
		this.addPlayerInventorySlots(8, 104, playerInventory);
		this.addDataSlots(data);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		ItemStack stack = ItemStack.EMPTY;
		Slot slot = this.slots.get(slotIndex);
		
		if (slot.hasItem()) {
			ItemStack slotStack = slot.getItem();
			stack = slotStack.copy();
			if (slotIndex < this.container.getContainerSize()) {
				if (!this.moveItemStackTo(slotStack, this.container.getContainerSize(), this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (this.isFuel(slotStack)) {
				if (!this.moveItemStackTo(slotStack, 0, this.container.getContainerSize(), false)) {
					return ItemStack.EMPTY;
				}
			} else if (slotIndex < this.container.getContainerSize() + 27) {
				if (!this.moveItemStackTo(slotStack, this.container.getContainerSize() + 27, this.slots.size(),
						false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(slotStack, this.container.getContainerSize(), this.slots.size() - 9,
					false)) {
				return ItemStack.EMPTY;
			}

			if (slotStack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
		}
		return stack;
	}

	private boolean isFuel(ItemStack stack) {
		return this.level.fuelValues().isFuel(stack);
	}

	public int getEnergy() {
		return this.data.get(ElectricityGeneratorBlockEntity.DATA_ENERGY);
	}

	public int getTotalEnergy() {
		return this.data.get(ElectricityGeneratorBlockEntity.DATA_TOTAL_ENERGY);
	}

	public boolean isEnabled() {
		return this.data.get(ElectricityGeneratorBlockEntity.DATA_ENABLED) != 0;
	}

	public boolean isOverloaded() {
		return this.data.get(ElectricityGeneratorBlockEntity.DATA_OVERLOADED) != 0;
	}

	public boolean isPowered() {
		return this.data.get(ElectricityGeneratorBlockEntity.DATA_POWERED) != 0;
	}

	public int getFE() {
		return this.data.get(EnergyTransformerBlockEntity.DATA_FE);
	}
	
	public int getFECapacity() {
		return this.data.get(EnergyTransformerBlockEntity.DATA_FE_CAPACITY);
	}

	public int getNodeCount() {
		return this.data.get(ElectricityGeneratorBlockEntity.DATA_NODE_COUNT);
	}
	
	public int getEnergyType() {
		return this.data.get(EnergyTransformerBlockEntity.DATA_ENERGY_TYPE);
	}

	@Override
	public void toggle() {
		if (this.container instanceof IPowerSwitch powerSwitch) {
			powerSwitch.togglePower();
		}
	}

	public void setFE(int energy) {
		this.data.set(EnergyTransformerBlockEntity.DATA_FE, energy);
	}
}
