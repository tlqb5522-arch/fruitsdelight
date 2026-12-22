package dev.xkmc.fruitsdelight.init.food;

import dev.xkmc.fruitsdelight.content.item.FDFoodItem;
import dev.xkmc.fruitsdelight.init.FDReg;
import dev.xkmc.fruitsdelight.init.registrate.FDEffects;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;

import java.util.Locale;

public enum FDJuice implements IFDFood {

	HAMIMELON_JUICE(FruitType.HAMIMELON, Type.JUICE),
	HAWBERRY_TEA(FruitType.HAWBERRY, Type.TEA),
	ORANGE_JUICE(FruitType.ORANGE, Type.SWEETENED),
	LEMON_JUICE(FruitType.LEMON, Type.SWEETENED),
	PEAR_JUICE(FruitType.PEAR, Type.SWEETENED),
	MANGO_TEA(FruitType.MANGO, Type.TEA),
	PEACH_TEA(FruitType.PEACH, Type.TEA),
	LYCHEE_CHERRY_TEA(FruitType.LYCHEE, Type.CHERRY),
	MANGOSTEEN_TEA(FruitType.MANGOSTEEN, Type.TEA),
	BAYBERRY_SOUP(FruitType.BAYBERRY, Type.SOUP),
	KIWI_JUICE(FruitType.KIWI, Type.JUICE),
	BELLINI_COCKTAIL(FruitType.PEACH, Type.ICED,
			new EffectEntry(FDEffects.HEAL_AURA, 200),
			new EffectEntry(MobEffects.NAUSEA, 100)),

	;

	public final FruitType fruit;
	public final Type type;
	public final Item item;
	public final EffectEntry[] effs;

	FDJuice(FruitType fruit, Type type, EffectEntry... effs) {
		this.fruit = fruit;
		this.type = type;
		this.effs = effs;
		this.item = FDReg.item(name().toLowerCase(Locale.ROOT), p -> FoodType.JUICE.build(p, this));
	}

	public static void register() {
	}

	public FDFoodItem get() {
		return (FDFoodItem) item;
	}

	@Override
	public FruitType fruit() {
		return fruit;
	}

	@Override
	public FoodType getType() {
		return FoodType.JUICE;
	}

	@Override
	public EffectEntry[] getEffects() {
		return effs;
	}

	/** Chỉ còn để phân loại (công thức đã sinh sẵn). */
	public enum Type {
		JUICE, SWEETENED, BOILED, SOUP, TEA, ICED, CHERRY
	}

}
