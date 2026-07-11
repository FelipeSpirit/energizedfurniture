package dev.setupteam.energizedfurniture.block;

import org.jetbrains.annotations.Nullable;

import com.mrcrayfish.furniture.refurbished.block.ElectricityGeneratorBlock;
import com.mrcrayfish.furniture.refurbished.block.MetalType;

import dev.setupteam.energizedfurniture.blockentity.EnergyTransformerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class EnergyTransformerBlock extends ElectricityGeneratorBlock {

	public EnergyTransformerBlock(MetalType type, Properties properties) {
		super(type, properties);
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new EnergyTransformerBlockEntity(pos, state);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource source) {
		if (state.getValue(POWERED)) {
			Direction direction = state.getValue(DIRECTION);
			Vec3 vec = new Vec3(5.5, 16.0, 5.5).scale(0.0625);
			vec = vec.yRot(direction.get2DDataValue() * -Mth.HALF_PI - Mth.HALF_PI);
			vec = vec.add(pos.getX(), pos.getY(), pos.getZ()).add(0.5, 0, 0.5);
			level.addParticle(ParticleTypes.SMOKE, vec.x, vec.y, vec.z, 0, 0, 0);
			level.addParticle(ParticleTypes.SMOKE, vec.x, vec.y, vec.z, 0, 0, 0);
		}
	}
}
