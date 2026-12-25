package dev.xkmc.fruitsdelight.content.cauldrons;

import dev.xkmc.fruitsdelight.init.food.FDCauldrons;
import dev.xkmc.fruitsdelight.init.food.FDFood;
import dev.xkmc.fruitsdelight.init.food.FDJuice;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Công thức vạc (cách nấu số lượng lớn, thay cho nồi nấu):
 * <ol>
 *   <li>Vạc nước đầy + Lát chanh vàng → vạc nước chanh (múc bằng Chai thủy tinh ra Nước chanh, 3 chai).</li>
 *   <li>Vạc nước đầy + Mứt → vạc nước quả (độ đậm 4).</li>
 *   <li>Vạc nước chanh + quả (có lửa bên dưới) → vạc nước quả; thêm quả / mứt cùng loại tới độ đậm 12.</li>
 *   <li>Vạc nước quả đậm 12 + Đường (có lửa) → vạc mứt (3 phần).</li>
 *   <li>Vạc mứt + Chai thủy tinh → một hũ mứt; vạc mứt + Slime (có lửa) → vạc thạch.</li>
 *   <li>Vạc thạch + Bát → một bát thạch.</li>
 * </ol>
 * Quả lớn (mứt tốn 2 quả) thêm 2 độ đậm, quả nhỏ thêm 1.
 */
public final class CauldronLogic {
	public static final TagKey<net.minecraft.world.level.block.Block> HEAT_SOURCES =
			TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("farmersdelight", "heat_sources"));

	/** Kết quả một bước: trạng thái mới của vạc, đồ trả ra (có thể rỗng) và âm thanh. */
	public record Step(BlockState next, ItemStack output, SoundEvent sound) {
	}

	private CauldronLogic() {
	}

	public static boolean heated(Level level, BlockPos pos) {
		return level.getBlockState(pos.below()).is(HEAT_SOURCES);
	}

	private static @Nullable FruitType fruitOf(ItemStack stack) {
		for (FruitType type : FruitType.values()) {
			if (type.getFruit() == Items.AIR && type == FruitType.LEMON && stack.isEmpty()) continue;
			try {
				if (type.getFruitTag().test(stack)) return type;
			} catch (RuntimeException ignored) {
				// quả của mod chưa cài (ví dụ chanh vàng khi thiếu Cultural Delights)
			}
		}
		return null;
	}

	private static @Nullable FruitType jamOf(Item item) {
		for (FruitType type : FruitType.values()) {
			if (type.getJam() == item) return type;
		}
		return null;
	}

	/** Thứ có thể cho vào vạc ở một bước nào đó (chưa xét trạng thái vạc). */
	public static boolean isIngredient(ItemStack stack) {
		Item item = stack.getItem();
		return item == FDFood.LEMON_SLICE.item || item == Items.SUGAR || item == Items.SLIME_BALL || item == Items.GLASS_BOTTLE
				|| item == Items.BOWL || jamOf(item) != null || fruitOf(stack) != null;
	}

	/** Đổi vạc sang trạng thái sau một bước và phát tiếng (đồ trả ra thì người gọi lo). */
	public static void apply(Level level, BlockPos pos, Step step) {
		level.setBlockAndUpdate(pos, step.next());
		level.playSound(null, pos, step.sound(), SoundSource.BLOCKS, 1.0F, 1.0F);
	}

	private static Step add(BlockState next) {
		return new Step(next, ItemStack.EMPTY, SoundEvents.GENERIC_SPLASH);
	}

	private static Step take(BlockState next, Item item) {
		return new Step(next, new ItemStack(item), SoundEvents.BOTTLE_FILL);
	}

	/** Tìm bước nấu cho đồ này với vạc này; null nếu không có. */
	public static @Nullable Step resolve(BlockState state, Level level, BlockPos pos, ItemStack stack) {
		if (stack.isEmpty()) return null;
		Item item = stack.getItem();
		boolean heat = heated(level, pos);
		if (state.is(Blocks.WATER_CAULDRON)) {
			if (state.getValue(LayeredCauldronBlock.LEVEL) != LayeredCauldronBlock.MAX_FILL_LEVEL) return null;
			if (item == FDFood.LEMON_SLICE.item) return add(FDCauldrons.LEMONADE.defaultBlockState());
			FruitType jam = jamOf(item);
			if (jam != null) return add(FDCauldrons.fruit(jam).defaultBlockState().setValue(FruitCauldronBlock.LEVEL, 4));
			return null;
		}
		if (state.getBlock() == FDCauldrons.LEMONADE) {
			int lv = state.getValue(JamCauldronBlock.LEVEL);
			if (item == Items.GLASS_BOTTLE) {
				return take(lv == 1 ? Blocks.CAULDRON.defaultBlockState() : state.setValue(JamCauldronBlock.LEVEL, lv - 1), FDJuice.LEMON_JUICE.item);
			}
			FruitType type = fruitOf(stack);
			if (type == null || !heat || lv != 3) return null;
			return add(FDCauldrons.fruit(type).defaultBlockState().setValue(FruitCauldronBlock.LEVEL, step(type)));
		}
		if (state.getBlock() instanceof FruitCauldronBlock block) {
			int lv = state.getValue(FruitCauldronBlock.LEVEL);
			if (item == Items.SUGAR) {
				return lv == FruitCauldronBlock.MAX && heat ? add(FDCauldrons.jam(block.type).defaultBlockState()) : null;
			}
			if (lv >= FruitCauldronBlock.MAX) return null;
			if (item == block.type.getJam()) {
				return add(state.setValue(FruitCauldronBlock.LEVEL, Math.min(FruitCauldronBlock.MAX, lv + 4)));
			}
			if (heat && fruitOf(stack) == block.type) {
				return add(state.setValue(FruitCauldronBlock.LEVEL, Math.min(FruitCauldronBlock.MAX, lv + step(block.type))));
			}
			return null;
		}
		if (state.getBlock() instanceof JamCauldronBlock block) {
			int lv = state.getValue(JamCauldronBlock.LEVEL);
			BlockState less = lv == 1 ? Blocks.CAULDRON.defaultBlockState() : state.setValue(JamCauldronBlock.LEVEL, lv - 1);
			if (!block.jello) {
				if (item == Items.GLASS_BOTTLE) return take(less, block.type.getJam());
				if (item == Items.SLIME_BALL && heat) {
					return add(FDCauldrons.jello(block.type).defaultBlockState().setValue(JamCauldronBlock.LEVEL, lv));
				}
			} else if (item == Items.BOWL) {
				return take(less, block.type.getJello());
			}
		}
		return null;
	}

	/** Quả này tăng độ đậm mấy nấc. */
	static int step(FruitType type) {
		return Math.max(1, 4 / type.jamCost);
	}

	private static ItemStack remainder(ItemStack stack) {
		ItemStackTemplate tpl = stack.getItem().getCraftingRemainder();
		return tpl == null ? ItemStack.EMPTY : tpl.create();
	}

	/** Bước này phải khuấy mới xong ở trạm Vạc: chanh thành nước chanh, đường thành mứt, bóng nhờn thành thạch. */
	public static boolean needsStir(ItemStack stack) {
		return stack.is(FDFood.LEMON_SLICE.item) || stack.is(Items.SUGAR) || stack.is(Items.SLIME_BALL);
	}

	/** Dùng một cái trong chồng đồ đã thả vào trạm Vạc; luôn trừ một, kể cả ở chế độ sáng tạo, để thả mấy cái thì được bấy nhiêu. */
	public static boolean useFromStation(BlockState state, Level level, BlockPos pos, Player player, ItemStack stack) {
		Step step = resolve(state, level, pos, stack);
		if (step == null) return false;
		ItemStack remain = remainder(stack);
		stack.shrink(1);
		give(level, pos, player, step.output());
		give(level, pos, player, remain);
		apply(level, pos, step);
		return true;
	}

	/** Người chơi cầm đồ bấm vào vạc. null = không phải đồ của vạc (để game xử lý tiếp). */
	public static @Nullable InteractionResult useByPlayer(BlockState state, Level level, BlockPos pos, Player player, ItemStack stack) {
		Step step = resolve(state, level, pos, stack);
		if (step == null) return null;
		if (!level.isClientSide()) {
			ItemStack remain = remainder(stack);
			if (!player.getAbilities().instabuild) stack.shrink(1);
			give(level, pos, player, step.output());
			give(level, pos, player, remain);
			apply(level, pos, step);
		}
		return InteractionResult.SUCCESS;
	}

	/** Đồ được thả / đẩy vào vạc (vật phẩm rơi, máy phân phát). Trả true nếu đã dùng một cái. */
	public static boolean useStack(BlockState state, Level level, BlockPos pos, ItemStack stack) {
		Step step = resolve(state, level, pos, stack);
		if (step == null) return false;
		ItemStack remain = remainder(stack);
		stack.shrink(1);
		if (!step.output().isEmpty()) Block.popResource(level, pos.above(), step.output());
		if (!remain.isEmpty()) Block.popResource(level, pos.above(), remain);
		apply(level, pos, step);
		return true;
	}

	public static void useByItemEntity(BlockState state, Level level, BlockPos pos, ItemEntity entity) {
		ItemStack stack = entity.getItem();
		if (useStack(state, level, pos, stack)) {
			if (stack.isEmpty()) entity.discard();
			else entity.setItem(stack);
		}
	}

	private static void give(Level level, BlockPos pos, Player player, ItemStack stack) {
		if (stack.isEmpty()) return;
		if (!player.getInventory().add(stack)) Block.popResource(level, pos.above(), stack);
	}
}
