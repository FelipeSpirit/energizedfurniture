package dev.setupteam.energizedfurniture.client.renderer;

import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.ElectricBlockEntityRenderer;
import dev.setupteam.energizedfurniture.blockentity.EnergyTransformerBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class EnergyTransformerRenderer extends ElectricBlockEntityRenderer<EnergyTransformerBlockEntity> {
    public EnergyTransformerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }
}