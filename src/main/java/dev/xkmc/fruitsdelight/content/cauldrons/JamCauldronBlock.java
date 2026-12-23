package dev.xkmc.fruitsdelight.content.cauldrons;

import dev.xkmc.fruitsdelight.init.food.FruitType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Vạc mứt / vạc thạch: còn 1–3 phần. */
public class JamCauldronBlock extends FDCauldronBlock {
	public static final IntegerProperty LEVEL = IntegerProperty.create("level", 1, 3);

	public final FruitType type;
	public final boolean jello;

	public JamCauldronBlock(Properties properties, FruitType type, boolean jello) {
		super(properties);
		this.type = type;
		this.jello = jello;
		registerDefaultState(defaultBlockState().setValue(LEVEL, 3));
	}


	@Override
	public boolean isFull(BlockState state) {
		return state.getValue(LEVEL) == 3;
	}

	@Override
	protected double getContentHeight(BlockState state) {
		return (6.0 + state.getValue(LEVEL) * 3.0) / 16.0;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LEVEL);
	}
}
