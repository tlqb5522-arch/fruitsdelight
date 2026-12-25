package dev.xkmc.fruitsdelight.content.cauldrons;

import dev.xkmc.fruitsdelight.init.food.FDCauldrons;
import dev.xkmc.fruitsdelight.init.food.FDFood;
import dev.xkmc.fruitsdelight.init.food.FDJuice;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Một món nấu trong vạc, nhìn từ đầu tới cuối (cho sổ công thức của trạm Vạc): cần thêm gì để từ trạng thái hiện tại
 * của vạc tới món đó. Từng bước vẫn do {@link CauldronLogic} thực hiện.
 */
public record CauldronRecipe(Kind kind, @Nullable FruitType fruit) {

	public enum Kind {JUICE, JAM, JELLO}

	/** Một nguyên liệu còn phải cho vào và số lượng. */
	public record Need(Ingredient what, int count) {
	}

	private static final CauldronRecipe LEMONADE = new CauldronRecipe(Kind.JUICE, null);

	/** Mọi món nấu được với các mod đang cài (quả của mod chưa cài thì bỏ). */
	public static List<CauldronRecipe> all() {
		List<CauldronRecipe> list = new ArrayList<>();
		list.add(LEMONADE);
		for (Kind kind : List.of(Kind.JAM, Kind.JELLO)) {
			for (FruitType type : FruitType.values()) {
				if (fruitOf(type) != null) list.add(new CauldronRecipe(kind, type));
			}
		}
		return list;
	}

	private static @Nullable Ingredient fruitOf(FruitType type) {
		try {
			if (type.getFruit() == Items.AIR) return null;
			Ingredient fruit = type.getFruitTag();
			return fruit.isEmpty() ? null : fruit;
		} catch (RuntimeException e) {
			return null; // quả của mod chưa cài
		}
	}

	public String key() {
		String name = kind.name().toLowerCase(Locale.ROOT);
		return fruit == null ? name : name + "/" + fruit.name().toLowerCase(Locale.ROOT);
	}

	public static @Nullable CauldronRecipe byKey(String key) {
		for (CauldronRecipe recipe : all()) {
			if (recipe.key().equals(key)) return recipe;
		}
		return null;
	}

	/** Món có sẵn trong vạc hoặc đang nấu dở (nước quả tính là đang nấu mứt); null nếu là vạc nước. */
	public static @Nullable CauldronRecipe of(BlockState state) {
		if (state.getBlock() == FDCauldrons.LEMONADE) return LEMONADE;
		if (state.getBlock() instanceof FruitCauldronBlock block) return new CauldronRecipe(Kind.JAM, block.type);
		if (state.getBlock() instanceof JamCauldronBlock block) return new CauldronRecipe(block.jello ? Kind.JELLO : Kind.JAM, block.type);
		return null;
	}

	public Item result() {
		return switch (kind) {
			case JUICE -> FDJuice.LEMON_JUICE.item;
			case JAM -> fruit.getJam();
			case JELLO -> fruit.getJello();
		};
	}

	/** Đồ đựng để múc. */
	public Item container() {
		return kind == Kind.JELLO ? Items.BOWL : Items.GLASS_BOTTLE;
	}

	/** Số quả để nước quả đậm hết mức. */
	public int fruits() {
		return fruit == null ? 0 : (FruitCauldronBlock.MAX + CauldronLogic.step(fruit) - 1) / CauldronLogic.step(fruit);
	}

	/** Còn phải cho gì vào vạc này; rỗng là đã xong, null là vạc đang chứa thứ không nấu thành món này được. */
	public @Nullable List<Need> needs(BlockState state) {
		List<Need> list = new ArrayList<>();
		int fruitLevel = 0;
		boolean jam = false;
		if (state.is(Blocks.WATER_CAULDRON)) {
			if (state.getValue(LayeredCauldronBlock.LEVEL) != LayeredCauldronBlock.MAX_FILL_LEVEL) return null;
			list.add(new Need(Ingredient.of(FDFood.LEMON_SLICE.item), 1));
		} else if (state.getBlock() == FDCauldrons.LEMONADE) {
			if (kind != Kind.JUICE && state.getValue(JamCauldronBlock.LEVEL) != 3) return null;
		} else if (state.getBlock() instanceof FruitCauldronBlock block) {
			if (block.type != fruit) return null;
			fruitLevel = state.getValue(FruitCauldronBlock.LEVEL);
		} else if (state.getBlock() instanceof JamCauldronBlock block) {
			if (block.type != fruit || block.jello && kind != Kind.JELLO) return null;
			if (block.jello) return list;
			jam = true;
		} else {
			return null;
		}
		if (kind == Kind.JUICE) return list;
		if (!jam) {
			Ingredient what = fruitOf(fruit);
			if (what == null) return null;
			int step = CauldronLogic.step(fruit);
			int count = (FruitCauldronBlock.MAX - fruitLevel + step - 1) / step;
			if (count > 0) list.add(new Need(what, count));
			list.add(new Need(Ingredient.of(Items.SUGAR), 1));
		}
		if (kind == Kind.JELLO) list.add(new Need(Ingredient.of(Items.SLIME_BALL), 1));
		return list;
	}

	/** Món múc ra được ngay lúc này (một phần), rỗng nếu chưa có gì để múc. */
	public static ItemStack serving(BlockState state) {
		if (state.getBlock() instanceof FruitCauldronBlock) return ItemStack.EMPTY;
		CauldronRecipe recipe = of(state);
		return recipe == null ? ItemStack.EMPTY : new ItemStack(recipe.result());
	}
}
