package dev.xkmc.fruitsdelight.init.plants;

import dev.xkmc.fruitsdelight.content.block.BushFruitItem;
import dev.xkmc.fruitsdelight.init.FDReg;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.Locale;

public enum FDBushes implements FruitPlant<FDBushes> {
	BLUEBERRY(2, 0.3f, true, FDBushType.BLOCK),
	LEMON(4, 0.3f, false, FDBushType.TALL),
	CRANBERRY(2, 0.3f, true, FDBushType.CROSS);

	private final Block bush;
	private final Item seedItem;
	private final Item mid;
	private final FDBushType type;
	public final ResourceKey<PlacedFeature> placementKey;

	FDBushes(int food, float sat, boolean fast, FDBushType type) {
		String name = name().toLowerCase(Locale.ROOT);
		String suffix = type == FDBushType.TALL ? "tree" : "bush";
		this.placementKey = ResourceKey.create(Registries.PLACED_FEATURE, FruitsDelight.loc(name + "_" + suffix));
		this.type = type;
		bush = type.build(name + "_" + suffix, this);
		if (type == FDBushType.TALL) {
			mid = FDReg.item(name, p -> new Item(p.food(FDTrees.food(food, sat), FDTrees.consumable(fast))));
			seedItem = FDReg.item(name + "_seeds", p -> new BushFruitItem(bush, p));
			FDReg.compost(mid, 0.35f);
		} else {
			mid = null;
			seedItem = FDReg.item(name, p -> new BushFruitItem(bush, p.food(FDTrees.food(food, sat), FDTrees.consumable(fast))));
		}
		FDReg.compost(seedItem, 0.15f);
		if (type != FDBushType.CROSS) FDReg.compost(bush.asItem(), 0.65f);
	}

	@Override
	public String getName() {
		return name().toLowerCase(Locale.ROOT);
	}

	@Override
	public ResourceKey<PlacedFeature> getPlacementKey() {
		return placementKey;
	}

	public Block getBush() {
		return bush;
	}

	public Item getFruit() {
		return type == FDBushType.TALL ? mid : seedItem;
	}

	public Item getSeed() {
		return seedItem;
	}

	public static void register() {
	}

}
