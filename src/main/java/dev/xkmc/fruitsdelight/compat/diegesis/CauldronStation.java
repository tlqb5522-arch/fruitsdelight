package dev.xkmc.fruitsdelight.compat.diegesis;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.state.SlotRef;
import com.pockyl.diegesis.api.state.SlotRules;
import com.pockyl.diegesis.api.state.StationSchema;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import com.pockyl.diegesis.api.station.StationType;
import dev.xkmc.fruitsdelight.content.cauldrons.CauldronLogic;
import dev.xkmc.fruitsdelight.content.cauldrons.CauldronRecipe;
import dev.xkmc.fruitsdelight.content.cauldrons.FDCauldronBlock;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import dev.xkmc.fruitsdelight.init.food.FDCauldrons;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Trạm Vạc kiểu Hands-on Delight, dựng trên Diegesis: camera lại gần, thả đồ vào vạc hoặc chọn món trong sổ cho nguyên liệu
 * tự bay từ túi vào, nhấn món bên cạnh để múc. Chỉ mở với Vạc nước đầy có lửa bên dưới và các vạc của Fruits Delight.
 * Mọi thứ nằm ở trạng thái khối; từng bước nấu vẫn là {@link CauldronLogic}. Chỉ được gọi khi có cài Diegesis.
 */
public final class CauldronStation {
	public static final String IN = "ingredient";
	public static final String SERVING = "serving";
	public static final String ACTION_COOK = "cook";
	public static final String RECIPE = "recipe";
	/** Hiệu ứng một món đồ bay vào vạc. */
	public static final Identifier TOSS = FruitsDelight.loc("cauldron_toss");
	public static final String TOSS_ITEM = "item";
	/** Số tick giữa hai món đồ cho vào liên tiếp. */
	private static final int STEP_TICKS = 4;
	private static final SlotRef IN_SLOT = SlotRef.of(IN);

	public static final StationType TYPE = Diegesis.station(FruitsDelight.loc("cauldron"))
			.blocks(CauldronStation::blocks)
			.when(state -> !state.is(Blocks.WATER_CAULDRON) || state.getValue(LayeredCauldronBlock.LEVEL) == LayeredCauldronBlock.MAX_FILL_LEVEL)
			.openWhen(CauldronStation::opens)
			.schema(StationSchema.builder()
					.slots(IN, 1, SlotRules.DEFAULT.accepts(CauldronLogic::isIngredient))
					.output(SERVING)
					.build())
			.logic(station -> new Logic())
			.build();

	private CauldronStation() {
	}

	private static List<Block> blocks() {
		List<Block> list = new ArrayList<>(FDCauldrons.all());
		list.add(Blocks.WATER_CAULDRON);
		return list;
	}

	public static void init() {
		Diegesis.register(TYPE);
		FDCauldrons.stationOpens = CauldronStation::opens;
	}

	/** Vạc nước của game: chỉ khi có lửa và tay không hoặc cầm đồ nấu, để xô, thuốc, nhuộm... vẫn dùng như thường. */
	private static boolean opens(Player player, BlockPos pos, BlockState state) {
		if (player instanceof FakePlayer || player.isSpectator() || !StationType.OpenCondition.DEFAULT.test(player, pos, state)) return false;
		if (state.getBlock() instanceof FDCauldronBlock) return true;
		return state.is(Blocks.WATER_CAULDRON) && state.getValue(LayeredCauldronBlock.LEVEL) == LayeredCauldronBlock.MAX_FILL_LEVEL
				&& CauldronLogic.heated(player.level(), pos)
				&& (player.getMainHandItem().isEmpty() || CauldronLogic.resolve(state, player.level(), pos, player.getMainHandItem()) != null);
	}

	private static final class Logic implements StationLogic {
		private @Nullable Player cook;
		private @Nullable CauldronRecipe plan;
		private @Nullable BlockState seen;
		private int wait;

		@Override
		public void onOpen(StationContext station, Player player) {
			if (this.cook == null) this.cook = player;
		}

		@Override
		public void onClose(StationContext station, Player player) {
			if (this.cook != player) return;
			this.cook = null;
			this.plan = null;
		}

		@Override
		public boolean mayPlace(StationContext station, Player player, SlotRef slot, ItemStack stack) {
			if (CauldronLogic.resolve(station.blockState(), station.level(), station.pos(), stack) == null) return false;
			this.cook = player;
			return true;
		}

		@Override
		public void updateOutputs(StationContext station) {
			station.state().setOutput(SERVING, CauldronRecipe.serving(station.blockState()));
		}

		@Override
		public void tick(StationContext station) {
			BlockState state = station.blockState();
			if (state != this.seen) {
				this.seen = state;
				this.updateOutputs(station);
			}
			if (--this.wait > 0 || this.cook == null) return;
			ItemStack placed = station.state().getItem(IN_SLOT);
			if (!placed.isEmpty()) {
				this.plan = null; // người chơi tự tay cho đồ vào thì thôi nấu theo sổ
				this.usePlaced(station, state, placed.copy());
			} else if (this.plan != null) {
				this.cookStep(station, state);
			}
		}

		private void usePlaced(StationContext station, BlockState state, ItemStack stack) {
			Item item = stack.getItem();
			if (CauldronLogic.useByPlayer(state, station.level(), station.pos(), this.cook, stack) != null) {
				this.toss(station, item);
				station.state().setItem(IN_SLOT, stack);
				return;
			}
			// Vạc không nhận thêm: trả phần còn lại
			station.state().setItem(IN_SLOT, ItemStack.EMPTY);
			if (!this.cook.getInventory().add(stack)) Block.popResource(station.level(), station.pos().above(), stack);
		}

		private void toss(StationContext station, Item item) {
			this.wait = STEP_TICKS;
			CompoundTag data = new CompoundTag();
			data.putString(TOSS_ITEM, BuiltInRegistries.ITEM.getKey(item).toString());
			station.effect(TOSS, null, data);
		}

		private void cookStep(StationContext station, BlockState state) {
			List<CauldronRecipe.Need> needs = this.plan.needs(state);
			if (needs == null || needs.isEmpty()) {
				this.plan = null;
				return;
			}
			ItemStack stack = find(this.cook, needs.getFirst());
			if (stack.isEmpty()) {
				this.plan = null;
				return;
			}
			Item item = stack.getItem();
			if (CauldronLogic.useByPlayer(state, station.level(), station.pos(), this.cook, stack) != null) {
				this.cook.getInventory().setChanged();
				this.toss(station, item);
			} else {
				this.plan = null;
			}
		}

		private static ItemStack find(Player player, CauldronRecipe.Need need) {
			for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
				ItemStack stack = player.getInventory().getItem(i);
				if (need.what().test(stack)) return stack;
			}
			if (!player.getAbilities().instabuild) return ItemStack.EMPTY;
			return need.what().items().findFirst().map(holder -> new ItemStack(holder)).orElse(ItemStack.EMPTY);
		}

		private static int count(Player player, CauldronRecipe.Need need) {
			int count = 0;
			for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
				ItemStack stack = player.getInventory().getItem(i);
				if (need.what().test(stack)) count += stack.getCount();
			}
			return count;
		}

		/** Chọn một món trong sổ: đủ nguyên liệu và có lửa thì nấu tới cùng, không thì báo còn thiếu gì. */
		@Override
		public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
			if (!ACTION_COOK.equals(action)) return;
			CauldronRecipe recipe = CauldronRecipe.byKey(data.getStringOr(RECIPE, ""));
			if (recipe == null) return;
			List<CauldronRecipe.Need> needs = recipe.needs(station.blockState());
			if (needs == null) {
				player.sendOverlayMessage(Component.translatable("fruitsdelight.cauldron.other"));
				return;
			}
			if (needs.isEmpty()) {
				player.sendOverlayMessage(Component.translatable("fruitsdelight.cauldron.ready", new ItemStack(recipe.container()).getHoverName()));
				return;
			}
			if (!CauldronLogic.heated(station.level(), station.pos())) {
				player.sendOverlayMessage(Component.translatable("fruitsdelight.cauldron.cold"));
				return;
			}
			if (!player.getAbilities().instabuild) {
				for (CauldronRecipe.Need need : needs) {
					int missing = need.count() - count(player, need);
					if (missing > 0) {
						Component name = need.what().items().findFirst().map(holder -> new ItemStack(holder).getHoverName()).orElse(Component.empty());
						player.sendOverlayMessage(Component.translatable("fruitsdelight.cauldron.missing", missing, name));
						return;
					}
				}
			}
			this.cook = player;
			this.plan = recipe;
			this.wait = 0;
		}

		@Override
		public ItemStack takeOutput(StationContext station, Player player, String output) {
			BlockState state = station.blockState();
			CauldronRecipe recipe = CauldronRecipe.of(state);
			if (recipe == null || CauldronRecipe.serving(state).isEmpty()) return ItemStack.EMPTY;
			CauldronLogic.Step step = CauldronLogic.resolve(state, station.level(), station.pos(), new ItemStack(recipe.container()));
			if (step == null) return ItemStack.EMPTY;
			if (!player.getAbilities().instabuild && !takeOne(player, recipe.container())) {
				player.sendOverlayMessage(Component.translatable("fruitsdelight.cauldron.container", new ItemStack(recipe.container()).getHoverName()));
				return ItemStack.EMPTY;
			}
			CauldronLogic.apply(station.level(), station.pos(), step);
			return step.output();
		}

		private static boolean takeOne(Player player, Item item) {
			for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
				if (player.getInventory().getItem(i).is(item)) {
					player.getInventory().removeItem(i, 1);
					return true;
				}
			}
			return false;
		}
	}
}
