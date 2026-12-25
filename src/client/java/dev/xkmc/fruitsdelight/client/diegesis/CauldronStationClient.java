package dev.xkmc.fruitsdelight.client.diegesis;

import com.pockyl.diegesis.api.client.DiegesisClient;
import com.pockyl.diegesis.api.client.NodeView;
import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookPage;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.BookTab;
import com.pockyl.diegesis.api.event.SceneEvent;
import com.pockyl.diegesis.api.scene.Visual;
import com.pockyl.diegesis.api.state.SlotRef;
import dev.xkmc.fruitsdelight.client.CauldronTint;
import dev.xkmc.fruitsdelight.compat.diegesis.CauldronStation;
import dev.xkmc.fruitsdelight.content.cauldrons.CauldronLogic;
import dev.xkmc.fruitsdelight.content.cauldrons.CauldronRecipe;
import dev.xkmc.fruitsdelight.content.cauldrons.FruitCauldronBlock;
import dev.xkmc.fruitsdelight.content.cauldrons.JamCauldronBlock;
import dev.xkmc.fruitsdelight.init.food.FDFood;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Phía máy khách của trạm Vạc: thanh độ đậm trên miệng vạc, quả nổi, đồ bay vào, gợi ý món tiếp theo và sổ công thức. */
public final class CauldronStationClient implements StationBehavior {
	private static final int PIPS = 12;
	private static final int FLOATS = 6;
	private static final int TOSSES = 3;
	private static final int PIP_OFF = 0xFF3A3A40;
	private static final float TOSS_TIME = 0.28F;
	/** Chỗ thìa nghỉ so với giữa vạc, vòng khuấy (điểm ảnh) và độ nghiêng của cán (độ). */
	private static final float SPOON_X = 3.6F;
	private static final float SPOON_Z = 3.0F;
	private static final float STIR_RADIUS = 3.2F;
	private static final float SPOON_LEAN = 16.0F;
	private static final float STIR_LEAN = 9.0F;

	private BlockState shown;
	private boolean shownHeat;
	private int floating;
	private float clock;
	private final float[] tossLeft = new float[TOSSES];
	private int nextToss;
	/** Đang giữ thìa; còn bao lâu thì thìa ngừng (người đứng xem cũng thấy khuấy); số nhịp đã được. */
	private boolean held;
	private int untilSend;
	private float stirLeft;
	private float strength;
	private float angle;
	private int stirs;
	private Item waiting = Items.AIR;
	private int shownStirs;

	private CauldronStationClient(StationView view) {
	}

	public static void init() {
		DiegesisClient.registerBehavior(CauldronStation.TYPE.id(), CauldronStationClient::new);
		DiegesisClient.addBook(CauldronStation.TYPE.id(), view -> new Recipes());
	}

	@Override
	public void onClose(StationView view) {
		this.held = false;
	}

	@Override
	public void onEvent(StationView view, SceneEvent event) {
		if (!(event instanceof SceneEvent.Stroke stroke) || !"spoon".equals(stroke.node())) return;
		if (stroke.phase() == SceneEvent.Stroke.Phase.START) {
			this.held = true;
			this.stir(view);
		} else if (stroke.phase() == SceneEvent.Stroke.Phase.END) {
			this.held = false;
		}
	}

	private void stir(StationView view) {
		this.untilSend = CauldronStation.STIR_TICKS;
		view.sendAction(CauldronStation.ACTION_STIR, new CompoundTag());
	}

	@Override
	public void onSceneReady(StationView view) {
		this.held = false;
		this.shown = null;
		for (int i = 0; i < TOSSES; i++) {
			this.tossLeft[i] = 0;
			view.node("toss_" + i).ifPresent(node -> node.setVisible(false));
		}
		this.refresh(view);
	}

	@Override
	public void tick(StationView view) {
		if (this.held && --this.untilSend <= 0) this.stir(view);
		this.refresh(view);
	}

	private void refresh(StationView view) {
		BlockState state = view.level().getBlockState(view.pos());
		boolean heat = CauldronLogic.heated(view.level(), view.pos());
		ItemStack placed = view.state().getItem(SlotRef.of(CauldronStation.IN));
		Item now = CauldronLogic.needsStir(placed) ? placed.getItem() : Items.AIR;
		if (now != this.waiting) this.stirs = 0;
		if (state == this.shown && heat == this.shownHeat && now == this.waiting && this.stirs == this.shownStirs) return;
		this.waiting = now;
		this.shownStirs = this.stirs;
		this.shown = state;
		this.shownHeat = heat;

		int lit = 0, color = FruitType.LEMON.color;
		Item floater = Items.AIR;
		this.floating = 0;
		List<ItemStack> ghosts = List.of();
		Component text = Component.translatable("fruitsdelight.cauldron.tip.water");
		if (state.getBlock() instanceof FruitCauldronBlock block) {
			lit = state.getValue(FruitCauldronBlock.LEVEL);
			color = block.type.color;
			floater = block.type.getFruit();
			this.floating = (lit + 1) / 2;
			boolean full = lit == FruitCauldronBlock.MAX;
			ghosts = List.of(new ItemStack(full ? Items.SUGAR : floater));
			text = Component.translatable(full ? "fruitsdelight.cauldron.tip.sugar" : "fruitsdelight.cauldron.tip.fruit",
					state.getBlock().getName(), lit, FruitCauldronBlock.MAX, new ItemStack(floater).getHoverName());
		} else if (state.getBlock() instanceof JamCauldronBlock block) {
			int left = state.getValue(JamCauldronBlock.LEVEL);
			lit = left * 4;
			color = block.type.color;
			if (!block.jello) ghosts = List.of(new ItemStack(Items.SLIME_BALL));
			text = Component.translatable(block.jello ? "fruitsdelight.cauldron.tip.jello" : "fruitsdelight.cauldron.tip.jam", state.getBlock().getName(), left);
		} else if (state.is(Blocks.WATER_CAULDRON)) {
			ghosts = List.of(new ItemStack(FDFood.LEMON_SLICE.item));
		} else if (CauldronRecipe.of(state) != null) {
			int left = state.getValue(JamCauldronBlock.LEVEL);
			lit = left * 4;
			color = CauldronTint.mix(0xFFFFFFFF, FruitType.LEMON.color, 0.75F);
			floater = FDFood.LEMON_SLICE.item;
			this.floating = left;
			if (left == 3) ghosts = fruits();
			text = Component.translatable("fruitsdelight.cauldron.tip.lemonade", state.getBlock().getName(), left);
		}
		if (now != Items.AIR) {
			// Đang chờ khuấy: thanh vạch thành thanh tiến độ màu trắng
			lit = PIPS * Math.min(this.stirs, CauldronStation.STIRS) / CauldronStation.STIRS;
			color = 0xFFFFFFFF;
			text = Component.translatable("fruitsdelight.cauldron.tip.stir", placed.getHoverName());
		}
		if (!heat) text = text.copy().append("\n").append(Component.translatable("fruitsdelight.cauldron.cold"));

		Component tip = text;
		List<ItemStack> next = ghosts;
		view.node("gauge").ifPresent(node -> node.setTooltip(tip));
		view.node("in").ifPresent(node -> node.setGhostItems(next));
		boolean bar = lit > 0 || now != Items.AIR;
		for (int i = 0; i < PIPS; i++) {
			int tint = i < lit ? color : PIP_OFF;
			view.node("pip_" + i).ifPresent(node -> {
				node.setVisible(bar);
				node.setTint(tint);
			});
		}
		Item piece = floater;
		for (int i = 0; i < FLOATS; i++) {
			boolean there = i < this.floating && piece != Items.AIR;
			view.node("float_" + i).ifPresent(node -> {
				if (there) node.setVisual(Visual.ofItem(piece));
				node.setVisible(there);
			});
		}
	}

	private static List<ItemStack> fruits() {
		List<ItemStack> list = new ArrayList<>();
		for (CauldronRecipe recipe : CauldronRecipe.all()) {
			if (recipe.kind() == CauldronRecipe.Kind.JAM) list.add(new ItemStack(recipe.fruit().getFruit()));
		}
		return list;
	}

	@Override
	public void frame(StationView view, float deltaSeconds) {
		float step = Math.min(deltaSeconds, 0.1F);
		this.stirLeft = Math.max(0.0F, this.stirLeft - step);
		boolean stirring = this.held || this.stirLeft > 0.0F;
		this.strength = stirring ? Math.min(1.0F, this.strength + step * 4.0F) : Math.max(0.0F, this.strength - step * 2.5F);
		if (this.strength > 0.0F) this.angle = (this.angle + step * this.strength * 6.5F) % (float) (Math.PI * 2.0);
		else this.angle = 0.0F;
		float power = this.strength;
		float turn = this.angle;
		// Thìa đi vòng tròn quanh vạc, cán luôn ngả ra ngoài; thôi khuấy thì về chỗ nghỉ (bên trái, phía sau)
		view.node("spoon").ifPresent(node -> {
			float x = power * (STIR_RADIUS * (float) Math.cos(turn) - SPOON_X);
			float z = power * (STIR_RADIUS * (float) Math.sin(turn) - SPOON_Z);
			node.moveTo(x, 0.0F, z, 0.0F);
			node.rotateTo(SPOON_LEAN * (1.0F - power) + power * STIR_LEAN * (float) Math.sin(turn), 0.0F,
					-SPOON_LEAN * (1.0F - power) - power * STIR_LEAN * (float) Math.cos(turn), 0.0F);
		});
		// Thứ chờ khuấy và quả nổi trôi theo thìa
		view.node("in").ifPresent(node -> node.moveTo(power * 1.8F * (float) Math.cos(turn - 0.9F), 0.0F, power * 1.8F * (float) Math.sin(turn - 0.9F), 0.0F));
		this.clock += step * (1.0F + 3.0F * power);
		for (int i = 0; i < this.floating && i < FLOATS; i++) {
			float at = this.clock * 1.6F + i * 1.9F;
			view.node("float_" + i).ifPresent(node -> node.moveTo((float) Math.cos(at * 0.4F) * 0.5F, (float) Math.sin(at) * 0.25F, (float) Math.sin(at * 0.4F) * 0.5F, 0.0F));
		}
		for (int i = 0; i < TOSSES; i++) {
			if (this.tossLeft[i] <= 0) continue;
			this.tossLeft[i] -= step;
			if (this.tossLeft[i] <= 0) view.node("toss_" + i).ifPresent(node -> node.setVisible(false));
		}
	}

	@Override
	public void onEffect(StationView view, Identifier effect, String node, CompoundTag data) {
		if (effect.equals(CauldronStation.STIR)) {
			this.stirs = data.getIntOr(CauldronStation.STIR_DONE, 0);
			this.stirLeft = (CauldronStation.STIR_TICKS + 3) / 20.0F;
			return;
		}
		if (!effect.equals(CauldronStation.TOSS)) return;
		Identifier id = Identifier.tryParse(data.getStringOr(CauldronStation.TOSS_ITEM, ""));
		Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.getValue(id);
		if (item == Items.AIR) return;
		int i = this.nextToss;
		this.nextToss = (i + 1) % TOSSES;
		this.tossLeft[i] = TOSS_TIME;
		view.node("toss_" + i).ifPresent(toss -> this.toss(toss, item));
	}

	/** Bay từ phía người nấu vào miệng vạc. */
	private void toss(NodeView node, Item item) {
		node.setVisual(Visual.ofItem(item));
		node.moveTo(0.0F, 6.0F, -16.0F, 0.0F);
		node.setVisible(true);
		node.hopTo(0.0F, 0.0F, 0.0F, 6.0F, TOSS_TIME);
	}

	/** Sổ công thức: chọn món thì máy chủ lấy nguyên liệu trong túi cho vào vạc theo đúng thứ tự. */
	private static final class Recipes implements BookSource {
		private List<BookPage> pages;

		@Override
		public List<BookPage> pages(StationView view) {
			if (this.pages == null) this.pages = CauldronRecipe.all().stream().map(Recipes::page).toList();
			return this.pages;
		}

		private static BookPage page(CauldronRecipe recipe) {
			List<Ingredient> in = new ArrayList<>();
			List<ItemStack> foot = new ArrayList<>(List.of(new ItemStack(recipe.container())));
			Component note = Component.literal("×3");
			for (CauldronRecipe.Need need : recipe.needs(Blocks.WATER_CAULDRON.defaultBlockState()
					.setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, 3))) {
				in.add(need.what());
				if (need.count() > 1) {
					foot.add(new ItemStack(recipe.fruit().getFruit()));
					note = Component.literal("×" + need.count());
				}
			}
			return new BookPage(recipe.key(), new ItemStack(recipe.result()), in, foot, note, recipe.kind().name().toLowerCase(Locale.ROOT), null);
		}

		/** Những gì đã nằm trong vạc thì tính như đã có. */
		@Override
		public List<ItemStack> inStation(StationView view) {
			BlockState state = view.level().getBlockState(view.pos());
			CauldronRecipe now = CauldronRecipe.of(state);
			List<ItemStack> list = new ArrayList<>();
			if (now == null) return list;
			list.add(new ItemStack(FDFood.LEMON_SLICE.item));
			if (now.fruit() == null) return list;
			list.add(new ItemStack(now.fruit().getFruit()));
			if (state.getBlock() instanceof JamCauldronBlock block) {
				list.add(new ItemStack(Items.SUGAR));
				if (block.jello) list.add(new ItemStack(Items.SLIME_BALL));
			}
			return list;
		}

		@Override
		public void picked(StationView view, BookPage page, boolean shift) {
			CompoundTag data = new CompoundTag();
			data.putString(CauldronStation.RECIPE, page.key().toString());
			view.sendAction(CauldronStation.ACTION_COOK, data);
		}

		@Override
		public Object current(StationView view) {
			CauldronRecipe now = CauldronRecipe.of(view.level().getBlockState(view.pos()));
			return now == null ? null : now.key();
		}

		@Override
		public List<BookTab> tabs(StationView view) {
			return List.of(BookTab.all(new ItemStack(Items.CAULDRON), Component.translatable("fruitsdelight.cauldron.book.all")),
					new BookTab("jam", new ItemStack(FruitType.APPLE.getJam()), Component.translatable("fruitsdelight.cauldron.book.jam")),
					new BookTab("jello", new ItemStack(FruitType.APPLE.getJello()), Component.translatable("fruitsdelight.cauldron.book.jello")),
					BookTab.recent(new ItemStack(Items.CLOCK), Component.translatable("fruitsdelight.cauldron.book.recent")));
		}

		@Override
		public String memory() {
			return "fruitsdelight:cauldron";
		}

		@Override
		public boolean hasFilter() {
			return true;
		}

		@Override
		public ItemStack filterIcon() {
			return new ItemStack(Items.CAULDRON);
		}

		@Override
		public boolean openByDefault() {
			return true;
		}
	}
}
