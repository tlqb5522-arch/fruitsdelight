package dev.xkmc.fruitsdelight.content.cauldrons;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Vạc nước chanh: còn 1–3 phần, múc bằng Chai thủy tinh ra Nước chanh; đầy thì mới nấu quả được. */
public class LemonadeCauldronBlock extends FDCauldronBlock {

	public LemonadeCauldronBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(JamCauldronBlock.LEVEL, 3));
	}

	@Override
	public boolean isFull(BlockState state) {
		return state.getValue(JamCauldronBlock.LEVEL) == 3;
	}

	@Override
	protected double getContentHeight(BlockState state) {
		return (6.0 + state.getValue(JamCauldronBlock.LEVEL) * 3.0) / 16.0;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(JamCauldronBlock.LEVEL);
	}
}
