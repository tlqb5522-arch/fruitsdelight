package dev.xkmc.fruitsdelight.init.food;

import dev.xkmc.fruitsdelight.content.item.FDFoodItem;
import dev.xkmc.fruitsdelight.init.FDReg;
import dev.xkmc.fruitsdelight.init.registrate.FDBlocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import vectorwing.farmersdelight.common.registry.ModEffects;

import java.util.Locale;
import java.util.function.Supplier;

public enum FDFood implements IFDFood {

	BLUEBERRY_CUSTARD(FruitType.BLUEBERRY, FoodType.CREAM),
	BLUEBERRY_MUFFIN(FruitType.BLUEBERRY, FoodType.DESSERT),
	CRANBERRY_MUFFIN(FruitType.CRANBERRY, FoodType.DESSERT),
	FIG_PUDDING_SLICE(FruitType.FIG, FoodType.ROLL),
	HAMIMELON_POPSICLE(FruitType.HAMIMELON, FoodType.STICK),
	KIWI_POPSICLE(FruitType.KIWI, FoodType.STICK),
	HAMIMELON_SHAVED_ICE(FruitType.HAMIMELON, FoodType.JUICE),
	HAWBERRY_ROLL(FruitType.HAWBERRY, FoodType.ROLL, 0),
	HAWBERRY_SHEET(FruitType.HAWBERRY, FoodType.SHEET),
	HAWBERRY_STICK(FruitType.HAWBERRY, FoodType.STICK),
	ORANGE_SLICE(FruitType.ORANGE, FoodType.SLICE),
	LEMON_SLICE(FruitType.LEMON, FoodType.SLICE),
	DURIAN_FLESH(FruitType.DURIAN, FoodType.DURIAN_FLESH),
	BAKED_PEAR(FruitType.PEAR, FoodType.FRUIT),
	BAKED_DURIAN(FruitType.DURIAN, FoodType.FRUIT),
	PINEAPPLE_PIE(FruitType.PINEAPPLE, FoodType.DESSERT),
	DURIAN_PIE(FruitType.DURIAN, FoodType.DESSERT),
	LEMON_TART(FruitType.LEMON, FoodType.DESSERT),
	FIG_TART(FruitType.FIG, FoodType.DESSERT),
	MANGO_MILKSHAKE(FruitType.MANGO, FoodType.JUICE),
	MANGO_SALAD(FruitType.MANGO, FoodType.BOWL, 0),
	DRIED_PERSIMMON(FruitType.PERSIMMON, FoodType.FRUIT),
	PERSIMMON_COOKIE(FruitType.PERSIMMON, FoodType.COOKIE),
	LEMON_COOKIE(FruitType.LEMON, FoodType.COOKIE),
	CRANBERRY_COOKIE(FruitType.CRANBERRY, FoodType.COOKIE),
	BAYBERRY_COOKIE(FruitType.BAYBERRY, FoodType.COOKIE),
	MANGOSTEEN_CAKE(FoodType.PLATE, FruitType.MANGOSTEEN, () -> FDBlocks.MANGOSTEEN_CAKE, new EffectEntry(ModEffects.NOURISHMENT, 1200)),
	PEAR_WITH_ROCK_SUGAR(FruitType.PEAR, FoodType.BOWL, new EffectEntry(ModEffects.NOURISHMENT, 1200)),
	ORANGE_CHICKEN(FruitType.ORANGE, FoodType.MEAL, new EffectEntry(ModEffects.NOURISHMENT, 3600)),
	FIG_CHICKEN_STEW(FruitType.FIG, FoodType.MEAL, new EffectEntry(ModEffects.NOURISHMENT, 3600)),
	ORANGE_MARINATED_PORK(FruitType.ORANGE, FoodType.MEAL, new EffectEntry(ModEffects.NOURISHMENT, 3600)),
	BOWL_OF_PINEAPPLE_FRIED_RICE(FruitType.PINEAPPLE, FoodType.STAPLE, new EffectEntry(ModEffects.NOURISHMENT, 6000)),
	PINEAPPLE_MARINATED_PORK(FruitType.PINEAPPLE, FoodType.MEAL, new EffectEntry(ModEffects.NOURISHMENT, 3600)),
	LYCHEE_CHICKEN(FruitType.LYCHEE, FoodType.MEAL, new EffectEntry(ModEffects.NOURISHMENT, 3600)),
	JAM_BREAD(FruitType.SWEETBERRY, FoodType.SWEET, 1),
	;

	public final FruitType fruit;
	public final FoodType type;
	public final Item item;
	public final EffectEntry[] effs;

	FDFood(int overlay, FruitType fruit, FoodType food, EffectEntry... effs) {
		this.fruit = fruit;
		this.type = food;
		this.effs = effs;
		String name = name().toLowerCase(Locale.ROOT);
		this.item = FDReg.item(name, p -> food.build(p, this));
		if (overlay > 0 && item instanceof FDFoodItem fd)
			FDReg.TAB_EXTRA.add(tab -> fd.fillItemCategory(overlay, tab));
	}

	FDFood(FruitType fruit, FoodType food, EffectEntry... effs) {
		this(0, fruit, food, effs);
	}

	FDFood(FoodType food, FruitType fruit, Supplier<Block> block, EffectEntry... effs) {
		this.fruit = fruit;
		this.type = food;
		this.effs = effs;
		String name = name().toLowerCase(Locale.ROOT);
		this.item = FDReg.item(name, new Item.Properties().useBlockDescriptionPrefix(), p -> food.build(p, this, block.get()), true);
	}

	/** Món phết mứt được: số là số lớp mứt hiện trên hình. */
	FDFood(FruitType fruit, FoodType food, int overlay) {
		this(overlay, fruit, food);
	}

	public static void register() {
	}

	public FDFoodItem get() {
		return (FDFoodItem) item;
	}

	public Item asItem() {
		return item;
	}

	@Override
	public FruitType fruit() {
		return fruit;
	}

	@Override
	public FoodType getType() {
		return type;
	}

	@Override
	public EffectEntry[] getEffects() {
		return effs;
	}

	public Item getFruit() {
		return fruit.getFruit();
	}

}
