package dev.setupteam.energizedfurniture.energy;

import net.neoforged.neoforge.energy.EnergyStorage;

public class EFEnergyStorage extends EnergyStorage {

	public EFEnergyStorage(int capacity, int maxReceive, int maxExtract) {
		super(capacity, maxReceive, maxExtract);
	}
	
	 public void set(int amount) {
		 this.energy = amount;
    }
	
}
