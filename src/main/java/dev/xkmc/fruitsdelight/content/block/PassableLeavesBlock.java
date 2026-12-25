package dev.xkmc.fruitsdelight.content.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * Lá cây ăn quả: chỉ mặt quay xuống đất ra hoa, rồi đậu một quả treo ngay bên dưới ({@link HangingFruitBlock}).
 * Trạng thái FRUITS chỉ còn ở thế giới cũ, coi như đang ra hoa. Lá người chơi tự đặt không ra quả.
 */
public class PassableLeavesBlock extends BaseLeavesBlock implements BonemealableBlock {

	public enum State implements StringRepresentable {
		LEAVES, FLOWERS, FRUITS;

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	public static final EnumProperty<State> STATE = EnumProperty.create("type", State.class);

	private final Supplier<Block> hangingFruit;

	public PassableLeavesBlock(Supplier<Block> hangingFruit, Properties props) {
		super(props);
		this.hangingFruit = hangingFruit;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(STATE);
	}

	@Override
	public boolean isRandomlyTicking(BlockState state) {
		return !state.getValue(PERSISTENT);
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (state.getValue(PERSISTENT) || decaying(state)) {
			super.randomTick(state, level, pos, random);
		} else if (random.nextInt(6) == 0) {
			advance(state, level, pos);
		}
	}

	private void advance(BlockState state, ServerLevel level, BlockPos pos) {
		boolean flowering = state.getValue(STATE) != State.LEAVES;
		if (!hasRoomBelow(level, pos)) {
			if (flowering) level.setBlock(pos, state.setValue(STATE, State.LEAVES), 2);
		} else if (!flowering) {
			level.setBlock(pos, state.setValue(STATE, State.FLOWERS), 2);
		} else {
			level.setBlockAndUpdate(pos.below(), hangingFruit.get().defaultBlockState());
			level.setBlock(pos, state.setValue(STATE, State.LEAVES), 2);
		}
	}

	/** Dưới lá là ô trống và bốn ô cạnh ô đó chưa có quả, để quả không mọc san sát. */
	private boolean hasRoomBelow(LevelReader level, BlockPos pos) {
		BlockPos below = pos.below();
		if (!level.getBlockState(below).isAir()) return false;
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (level.getBlockState(below.relative(dir)).is(hangingFruit.get())) return false;
		}
		return true;
	}

	// Lá tự đặt: bột xương chỉ để đổi qua lại giữa lá và lá có hoa (trang trí).
	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return state.getValue(PERSISTENT) || hasRoomBelow(level, pos);
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource r, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	@Override
	public void performBonemeal(ServerLevel level, RandomSource r, BlockPos pos, BlockState state, BonemealSource source) {
		if (state.getValue(PERSISTENT)) {
			level.setBlockAndUpdate(pos, state.setValue(STATE, state.getValue(STATE) == State.LEAVES ? State.FLOWERS : State.LEAVES));
		} else {
			advance(state, level, pos);
		}
	}

}
