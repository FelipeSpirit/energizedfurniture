package dev.setupteam.energizedfurniture.core;

import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.framework.api.registry.RegistryEntry;

import dev.setupteam.energizedfurniture.EFConstants;
import dev.setupteam.energizedfurniture.util.Utils;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

@RegistryContainer
public class EFCreativeTabs {
	public static final RegistryEntry<CreativeModeTab> MAIN = RegistryEntry.creativeModeTab(Utils.id("creative_tab"), builder -> {
        builder.icon(() -> new ItemStack(EFBlocks.ENERGY_TRANSFORMER.get()));
        builder.title(Component.translatable("itemGroup." + EFConstants.MODID).withStyle(ChatFormatting.GOLD));
        builder.displayItems((params, output) -> {
        	output.accept(EFBlocks.ENERGY_TRANSFORMER.get());
        });
    });
}
