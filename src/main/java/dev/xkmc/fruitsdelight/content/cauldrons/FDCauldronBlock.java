package dev.xkmc.fruitsdelight.content.cauldrons;

import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Vạc của Fruits Delight (nước chanh, nước quả, mứt, thạch). Mọi tương tác đi qua {@link CauldronLogic}:
 * cầm đồ bấm vào vạc, thả đồ vào vạc, hoặc máy phân phát đẩy vào.
 */
public class FDCauldronBlock extends AbstractCauldronBlock {

	public FDCauldronBlock(Properties properties) {
		super(properties, new CauldronInteraction.Dispatcher());
	}


	@Override
	protected double getContentHeight(BlockState state) {
		return 0.9375D;
	}

	@Override
	public boolean isFull(BlockState state) {
		return true;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
										  InteractionHand hand, BlockHitResult hit) {
		InteractionResult result = CauldronLogic.useByPlayer(state, level, pos, player, stack);
		return result != null ? result : InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return new ItemStack(Items.CAULDRON);
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean intersects) {
		if (!level.isClientSide() && entity instanceof ItemEntity item && item.getY() < pos.getY() + getContentHeight(state)) {
			CauldronLogic.useByItemEntity(state, level, pos, item);
		}
		Boil.scald(level, pos, entity, getContentHeight(state));
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (CauldronLogic.heated(level, pos)) {
			Boil.animate(level, pos, random, getContentHeight(state), this instanceof JamCauldronBlock);
		}
	}
}
