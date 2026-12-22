package dev.xkmc.fruitsdelight.init.plants;

import dev.xkmc.fruitsdelight.init.FDReg;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

/**
 * Quả không có cây trong mod này: cây do mod khác trong bộ mod giữ (một phiên bản duy nhất).
 * Xoài: cây và bộ gỗ xoài thuộc Thai's Delight, lá xoài Thai's rơi quả này.
 */
public enum FDFruits implements FruitPlant<FDFruits> {
	MANGO(3, 0.3f, false);

	private final Item fruit;

	FDFruits(int food, float sat, boolean fast) {
		String name = name().toLowerCase(Locale.ROOT);
		fruit = FDReg.item(name, p -> new Item(p.food(FDTrees.food(food, sat), FDTrees.consumable(fast))));
		FDReg.compost(fruit, 0.65f);
	}

	@Override
	public Item getFruit() {
		return fruit;
	}

	@Override
	public String getName() {
		return name().toLowerCase(Locale.ROOT);
	}

	@Override
	public @Nullable ResourceKey<PlacedFeature> getPlacementKey() {
		return null;
	}

	/** Sầu riêng thuộc Thai's Delight: múi sầu riêng của Thai's (thiếu mod thì trả về không khí). */
	public static Item durianPulp() {
		return BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("muffins_thaidelight", "durian_pulp"))
				.orElse(Items.AIR);
	}

	/** Chanh vàng thuộc Cultural Delights: cây chanh và quả chanh của Cultural (thiếu mod thì trả về không khí). */
	public static Item lemon() {
		return BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("culturaldelights", "lemon"))
				.orElse(Items.AIR);
	}

	public static void register() {
	}

}
