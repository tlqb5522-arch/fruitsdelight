package dev.xkmc.fruitsdelight.content.block;

import dev.xkmc.fruitsdelight.util.FDConfig;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Quả treo dưới tán lá như chồi cây đước. age: 0 quả non, 1 quả xanh, 2 chín.
 * Quả chín: nhấn chuột phải để hái. Quả xanh: cầm dao nhấn vào (hoặc phá khối).
 * Quả chín để lâu thì tự rụng, mỗi quả rụng có 30% thành Quả hỏng của Garden Delight (không cài thì rụng bình thường).
 */
public class HangingFruitBlock extends Block implements BonemealableBlock {
	public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 2);
	private static final TagKey<Item> KNIVES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/knife"));
	private final Supplier<ItemLike> fruit;
	private final @Nullable Supplier<ItemLike> greenFruit;
	private static final Identifier ROTTEN_FRUIT = Identifier.fromNamespaceAndPath("gardendelight", "rotten_fruit");
	private static final VoxelShape[] SHAPES = {Block.box(6, 10, 6, 10, 16, 10), Block.box(5, 8, 5, 11, 16, 11), Block.box(4, 5, 4, 12, 16, 12)};
	private static final float ROT_CHANCE = 0.3F;
	private final int minCount;
	private final int maxCount;

	public HangingFruitBlock(Supplier<ItemLike> fruit, @Nullable Supplier<ItemLike> greenFruit, int minCount, int maxCount, Properties properties) {
		super(properties);
		this.fruit = fruit;
		this.greenFruit = greenFruit;
		this.minCount = minCount;
		this.maxCount = maxCount;
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(AGE)];
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.above()).is(BlockTags.LEAVES);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
									 BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (state.getValue(AGE) < 2) {
			if (random.nextInt(5) == 0) level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), 2);
		} else if (random.nextDouble() < FDConfig.fruitsDropChance) {
			this.fall(level, pos, random);
		}
	}

	private void fall(ServerLevel level, BlockPos pos, RandomSource random) {
		level.destroyBlock(pos, false);
		Item rotten = BuiltInRegistries.ITEM.getOptional(ROTTEN_FRUIT).orElse(null);
		for (int i = this.count(random); i > 0; i--) {
			ItemStack drop = new ItemStack(this.fruit.get());
			if (rotten != null && random.nextFloat() < ROT_CHANCE) {
				// Tên kèm loại quả ("Đào hỏng"); khóa dịch nằm trong Garden Delight.
				Component name = Component.translatable("item.gardendelight.rotten_fruit.of", drop.getItemName());
				drop = new ItemStack(rotten);
				drop.set(DataComponents.ITEM_NAME, name);
			}
			Block.popResource(level, pos, drop);
		}
	}

	private int count(RandomSource random) {
		return this.minCount + random.nextInt(this.maxCount - this.minCount + 1);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (this.greenFruit == null || state.getValue(AGE) != 1 || !stack.is(KNIVES)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
		if (level instanceof ServerLevel serverLevel) {
			Block.popResource(serverLevel, pos, new ItemStack(this.greenFruit.get(), this.count(serverLevel.getRandom())));
			serverLevel.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 1.1F);
			serverLevel.removeBlock(pos, false);
			stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (state.getValue(AGE) < 2) return InteractionResult.PASS;
		if (level instanceof ServerLevel serverLevel) {
			Block.popResource(serverLevel, pos, new ItemStack(this.fruit.get(), this.count(serverLevel.getRandom())));
			serverLevel.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.7F);
			serverLevel.removeBlock(pos, false);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return state.getValue(AGE) < 2;
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	@Override
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), 2);
	}
}
