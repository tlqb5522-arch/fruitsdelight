package dev.xkmc.fruitsdelight.init.plants;

import dev.xkmc.fruitsdelight.content.block.BaseBushBlock;
import dev.xkmc.fruitsdelight.content.block.PineappleBlock;
import dev.xkmc.fruitsdelight.content.block.WildPineappleBlock;
import dev.xkmc.fruitsdelight.init.FDReg;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.Locale;

public enum FDPineapple implements FruitPlant<FDPineapple> {
	PINEAPPLE(2, 0.3f, true);

	private final PineappleBlock plant;
	private final WildPineappleBlock wild;
	private final Item fruit, slice, seed;
	public final ResourceKey<PlacedFeature> placementKey;

	FDPineapple(int food, float sat, boolean fast) {
		String name = name().toLowerCase(Locale.ROOT);
		this.placementKey = ResourceKey.create(Registries.PLACED_FEATURE, FruitsDelight.loc(name));
		plant = FDReg.block(name, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak()
				.sound(net.minecraft.world.level.block.sounds.BlockSoundSets.CROP).pushReaction(PushReaction.POPPED), PineappleBlock::new);
		wild = FDReg.block("wild_" + name, BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS), WildPineappleBlock::new);
		FDReg.blockItem(wild);
		fruit = FDReg.item(name, Item::new);
		slice = FDReg.item(name + "_slice", p -> new Item(p.food(FDTrees.food(food, sat), FDTrees.consumable(fast))));
		seed = FDReg.item(name + "_sapling", p -> new BlockItem(plant, p));
		FDReg.compost(seed, 0.3f);
		FDReg.compost(slice, 0.5f);
		FDReg.compost(fruit, 0.65f);
		FDReg.compost(wild.asItem(), 0.65f);
	}

	public BaseBushBlock getPlant() {
		return plant;
	}

	public Block getWildPlant() {
		return wild;
	}

	public Item getWholeFruit() {
		return fruit;
	}

	@Override
	public Item getFruit() {
		return fruit;
	}

	public Item getSlice() {
		return slice;
	}

	public Item getSapling() {
		return seed;
	}

	@Override
	public String getName() {
		return name().toLowerCase(Locale.ROOT);
	}

	@Override
	public ResourceKey<PlacedFeature> getPlacementKey() {
		return placementKey;
	}

	public static void register() {
	}

}
