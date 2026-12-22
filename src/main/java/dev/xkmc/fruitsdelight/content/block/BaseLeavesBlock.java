package dev.xkmc.fruitsdelight.content.block;

import dev.xkmc.fruitsdelight.util.FDConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

public abstract class BaseLeavesBlock extends LeavesBlock {

	public BaseLeavesBlock(Properties props) {
		super(net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer.noAmbientSound(), props);
	}

	protected boolean canPassThrough(@Nullable Entity e) {
		if (e == null) return false;
		if (e instanceof ItemEntity) return true;
		if (e instanceof FallingBlockEntity) return true;
		return false;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (state.getValue(PERSISTENT)) return InteractionResult.PASS;
		return doClick(level, pos, state);
	}

	@Override
	protected void entityInside(BlockState pState, Level pLevel, BlockPos pPos, Entity pEntity, net.minecraft.world.entity.InsideBlockEffectApplier effects, boolean intersects) {
		if (pState.getValue(PERSISTENT)) return;
		doClick(pLevel, pPos, pState);
	}

	protected abstract InteractionResult doClick(Level level, BlockPos pos, BlockState state);

	@Nullable
	protected BlockPos findNextFlowerTarget(Level level, BlockPos pos, Predicate<BlockState> pred) {
		if (FDConfig.flowerDecayChance > level.getRandom().nextDouble())
			return null;
		var builder = WeightedList.<BlockPos>builder();
		for (var e : Direction.values()) {
			var ipos = pos.relative(e);
			var istate = level.getBlockState(ipos);
			if (!istate.is(this)) continue;
			if (!pred.test(istate)) continue;
			builder.add(ipos, istate.getValue(DISTANCE) + 2);
		}
		return builder.build().getRandom(level.getRandom()).orElse(null);
	}

	@Deprecated
	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		if (ctx instanceof EntityCollisionContext ectx && canPassThrough(ectx.getEntity())) {
			return Shapes.empty();
		}
		return super.getCollisionShape(state, level, pos, ctx);
	}



	public abstract BlockState flowerState();

}
