package dev.xkmc.fruitsdelight.init.plants;

import dev.xkmc.fruitsdelight.init.FDReg;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.Locale;

public enum FDMelons implements PlantDataEntry<FDMelons> {
	HAMIMELON(2, 0.3f, true);

	private final Block melon;
	private final StemBlock stem;
	private final AttachedStemBlock attachedStem;
	private final Item slice;
	private final Item seed;
	public final ResourceKey<PlacedFeature> placementKey;

	FDMelons(int food, float sat, boolean fast) {
		String name = name().toLowerCase(Locale.ROOT);
		this.placementKey = ResourceKey.create(Registries.PLACED_FEATURE, FruitsDelight.loc(name));
		var blockKey = FDReg.blockKey(name);
		var stemKey = FDReg.blockKey(name + "_stem");
		var attachKey = FDReg.blockKey("attached_" + name + "_stem");
		var itemKey = FDReg.itemKey(name + "_seeds");
		melon = FDReg.block(name, BlockBehaviour.Properties.ofFullCopy(Blocks.MELON), Block::new);
		FDReg.blockItem(melon);
		stem = FDReg.block(name + "_stem", BlockBehaviour.Properties.ofFullCopy(Blocks.MELON_STEM),
				p -> new StemBlock(blockKey, attachKey, itemKey, BlockTags.SUPPORTS_MELON_STEM, BlockTags.SUPPORTS_MELON_STEM_FRUIT, p));
		attachedStem = FDReg.block("attached_" + name + "_stem", BlockBehaviour.Properties.ofFullCopy(Blocks.ATTACHED_MELON_STEM),
				p -> new AttachedStemBlock(stemKey, blockKey, itemKey, BlockTags.SUPPORTS_MELON_STEM_FRUIT, p));
		slice = FDReg.item(name + "_slice", p -> new Item(p.food(FDTrees.food(food, sat), FDTrees.consumable(fast))));
		seed = FDReg.item(name + "_seeds", p -> new BlockItem(stem, p));
		FDReg.compost(seed, 0.3f);
		FDReg.compost(slice, 0.5f);
		FDReg.compost(melon.asItem(), 0.65f);
	}

	public Block getMelonBlock() {
		return melon;
	}

	public StemBlock getStem() {
		return stem;
	}

	public AttachedStemBlock getAttachedStem() {
		return attachedStem;
	}

	public Item getSlice() {
		return slice;
	}

	public Item getSeed() {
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
