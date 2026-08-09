package dev.setupteam.energizedfurniture.util;

import dev.setupteam.energizedfurniture.EFConstants;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;


public class Utils {
	public static ResourceLocation id(String name) {
		return ResourceLocation.fromNamespaceAndPath(EFConstants.MODID, name);
	}
	
	public static MutableComponent translation(String category, String path, Object... params) {
		return Component.translatable(String.format("%s.%s.%s", category, EFConstants.MODID, path), params);
	}

	public static String translationKey(String category, String path) {
		return String.format("%s.%s.%s", category, EFConstants.MODID, path);
	}
}
