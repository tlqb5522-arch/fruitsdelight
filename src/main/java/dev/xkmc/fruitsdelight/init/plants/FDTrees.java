package dev.xkmc.fruitsdelight.init.plants;

import dev.xkmc.fruitsdelight.content.block.BaseLeavesBlock;
import dev.xkmc.fruitsdelight.content.block.HangingFruitBlock;
import dev.xkmc.fruitsdelight.init.FDReg;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.material.PushReaction;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Supplier;

public enum FDTrees implements FruitPlant<FDTrees> {
	PEAR(() -> Blocks.BIRCH_LOG, FDTreeType.TALL, 1, 2, true, 3, 0.3f, false),
	HAWBERRY(() -> Blocks.SPRUCE_LOG, FDTreeType.TALL, 2, 3, true, 2, 0.3f, true),
	LYCHEE(() -> Blocks.JUNGLE_LOG, FDTreeType.TALL, 2, 3, false, 2, 0.3f, true),
	PERSIMMON(() -> Blocks.SPRUCE_LOG, FDTreeType.FANCY, 1, 2, true, 3, 0.3f, false),
	PEACH(() -> Blocks.JUNGLE_LOG, FDTreeType.PEACH, 1, 2, true, 3, 0.3f, false),
	ORANGE(() -> Blocks.OAK_LOG, FDTreeType.NORMAL, 1, 2, true, 3, 0.3f, false),
	APPLE(() -> Blocks.OAK_LOG, FDTreeType.NORMAL, 1, 2, true, str -> () -> Items.APPLE),
	MANGOSTEEN(() -> Blocks.OAK_LOG, FDTreeType.FANCY, 1, 2, true, 3, 0.3f, false),
	BAYBERRY(() -> Blocks.SPRUCE_LOG, FDTreeType.TALL, 2, 3, true, 2, 0.3f, true),
	KIWI(() -> Blocks.JUNGLE_LOG, FDTreeType.NORMAL, 1, 2, true, 3, 0.3f, true),
	FIG(() -> Blocks.OAK_LOG, FDTreeType.NORMAL, 1, 2, true, 3, 0.3f, false),
	;

	private final BaseLeavesBlock leaves;
	private final Block hangingFruit;
	private final @Nullable Item green;
	private final SaplingBlock sapling;
	private final Supplier<Item> fruit;
	public final ResourceKey<Feature> configKey;
	public final ResourceKey<PlacedFeature> placementKey;
	public final Supplier<Block> log;
	public boolean genTree = false;

	FDTrees(Supplier<Block> log, FDTreeType height, int minFruit, int maxFruit, boolean edibleGreen, Function<String, Supplier<Item>> items) {
		String name = name().toLowerCase(Locale.ROOT);
		this.log = log;
		this.configKey = ResourceKey.create(Registries.FEATURE, FruitsDelight.loc("tree/" + name + "_tree"));
		this.placementKey = ResourceKey.create(Registries.PLACED_FEATURE, FruitsDelight.loc("tree/" + name + "_tree"));
		fruit = items.apply(name);
		leaves = height.buildLeave(name, this::getHangingFruit);
		green = edibleGreen ? FDReg.item("green_" + name, p -> new Item(p.food(food(2, 0.2f)).component(DataComponents.LORE,
				new ItemLore(List.of(Component.translatable("tooltip.fruitsdelight.green_fruit").withStyle(s -> s.withItalic(false).withColor(ChatFormatting.GRAY))))))) : null;
		hangingFruit = FDReg.block("hanging_" + name, BlockBehaviour.Properties.of().strength(0.2f).sound(net.minecraft.world.level.block.SoundType.SWEET_BERRY_BUSH)
				.noCollision().noOcclusion().randomTicks().pushReaction(PushReaction.POPPED),
				p -> new HangingFruitBlock(this::getFruit, green == null ? null : () -> green, minFruit, maxFruit, p));
		if (green != null) FDReg.compost(green, 0.65f);
		sapling = FDReg.block(name + "_sapling", BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING),
				p -> new SaplingBlock(new TreeGrower(FruitsDelight.MODID + "_" + name,
						WeightedList.of(configKey), WeightedList.of(), WeightedList.of(), configKey), p));
		FDReg.blockItem(sapling);
		FDReg.block("potted_" + name + "_sapling", BlockBehaviour.Properties.of().instabreak().noOcclusion()
				.pushReaction(PushReaction.POPPED), p -> new FlowerPotBlock(sapling, p));
		FDReg.compost(getFruit(), 0.65f);
		FDReg.compost(leaves.asItem(), 0.3f);
		FDReg.compost(sapling.asItem(), 0.3f);
	}

	FDTrees(Supplier<Block> log, FDTreeType height, int minFruit, int maxFruit, boolean edibleGreen, int food, float sat, boolean fast) {
		this(log, height, minFruit, maxFruit, edibleGreen, name -> {
			var item = FDReg.item(name, p -> new Item(p.food(food(food, sat), consumable(fast))));
			return () -> item;
		});
		genTree = true;
	}

	public BaseLeavesBlock getLeaves() {
		return leaves;
	}

	public Block getHangingFruit() {
		return hangingFruit;
	}

	/** Quả hái lúc còn xanh; vải xanh không ăn được nên không có. */
	public @Nullable Item getGreenFruit() {
		return green;
	}

	public Item getFruit() {
		return fruit.get();
	}

	public SaplingBlock getSapling() {
		return sapling;
	}

	@Override
	public String getName() {
		return name().toLowerCase(Locale.ROOT);
	}

	@Override
	public ResourceKey<PlacedFeature> getPlacementKey() {
		return placementKey;
	}

	static FoodProperties food(int food, float sat) {
		return new FoodProperties.Builder().nutrition(food).saturationModifier(sat).build();
	}

	static Consumable consumable(boolean fast) {
		var b = Consumables.defaultFood();
		if (fast) b.consumeSeconds(0.8f);
		return b.build();
	}

	public static void register() {
	}

}
