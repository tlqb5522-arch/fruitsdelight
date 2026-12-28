package dev.xkmc.fruitsdelight.content.cauldrons;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

/** Máy phân phát bỏ Lát chanh vàng / Mứt vào vạc trước mặt; không hợp thì để hành vi sau trong danh sách nhả ra. */
public final class CauldronDispenseBehavior implements DispenseBehavior {
	public static final MapCodec<CauldronDispenseBehavior> CODEC = MapCodec.unit(new CauldronDispenseBehavior());

	private CauldronDispenseBehavior() {
	}

	@Override
	public DispenseResult execute(BlockSource source, ItemStack stack) {
		BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
		return CauldronLogic.useStack(source.level().getBlockState(pos), source.level(), pos, stack)
				? DispenseResult.success(stack) : DispenseResult.failure();
	}

	@Override
	public MapCodec<CauldronDispenseBehavior> codec() {
		return CODEC;
	}
}
