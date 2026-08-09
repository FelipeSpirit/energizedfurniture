package dev.setupteam.energizedfurniture.core;

import dev.setupteam.energizedfurniture.util.Utils;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class EFTags {
	public static class Items {
		public static final TagKey<Item> ELECTRONICS = tag("electronics");
	}

	private static TagKey<Item> tag(String name) {
		return TagKey.create(Registries.ITEM, Utils.id(name));
	}

	public static TagKey<Item> common(String name) {
		return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", name));
	}
}
