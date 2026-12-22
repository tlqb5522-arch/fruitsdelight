package dev.xkmc.fruitsdelight.init.food;

import dev.xkmc.fruitsdelight.content.item.DurianFleshItem;
import dev.xkmc.fruitsdelight.content.item.FDBlockItem;
import dev.xkmc.fruitsdelight.content.item.FDFoodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

public enum FoodClass {
	NONE(false, (b, p, e) -> new FDFoodItem(p, e), null),
	STICK(false, (b, p, e) -> new FDFoodItem(p, e), () -> Items.STICK),
	GLASS(true, (b, p, e) -> new FDFoodItem(p.stacksTo(16), e), () -> Items.GLASS_BOTTLE),
	JAM(true, (b, p, e) -> new FDBlockItem(b, p.stacksTo(16), e), () -> Items.GLASS_BOTTLE),
	BOWL(false, (b, p, e) -> new FDFoodItem(p.stacksTo(16), e), () -> Items.BOWL),
	DURIAN_FLESH(false, (b, p, e) -> new DurianFleshItem(p, e), null),
	PLATE(false, (b, p, e) -> new FDBlockItem(b, p.stacksTo(16), e), () -> Items.BOWL),
	;

	public final boolean drink;
	public final IFoodFactory factory;
	private final @Nullable Supplier<Item> container;

	FoodClass(boolean drink, IFoodFactory factory, @Nullable Supplier<Item> container) {
		this.drink = drink;
		this.factory = factory;
		this.container = container;
	}

	public @Nullable Item container() {
		return container == null ? null : container.get();
	}

	public Item build(@Nullable Block block, Item.Properties props, IFDFood type) {
		var item = container();
		if (item != null) {
			props.usingConvertsTo(item);
			props.craftRemainder(item);
		}
		return factory.build(block, props, type);
	}

}
