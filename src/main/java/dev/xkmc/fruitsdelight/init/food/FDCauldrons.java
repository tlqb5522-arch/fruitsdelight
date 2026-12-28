package dev.xkmc.fruitsdelight.init.food;

import dev.xkmc.fruitsdelight.content.cauldrons.CauldronDispenseBehavior;
import dev.xkmc.fruitsdelight.content.cauldrons.CauldronLogic;
import dev.xkmc.fruitsdelight.content.cauldrons.FDCauldronBlock;
import dev.xkmc.fruitsdelight.content.cauldrons.FruitCauldronBlock;
import dev.xkmc.fruitsdelight.content.cauldrons.JamCauldronBlock;
import dev.xkmc.fruitsdelight.content.cauldrons.LemonadeCauldronBlock;
import dev.xkmc.fruitsdelight.init.FDReg;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Vạc nước chanh / nước quả / mứt / thạch (khối không có vật phẩm riêng, phá ra Vạc). */
public final class FDCauldrons {
	public static LemonadeCauldronBlock LEMONADE;
	private static FruitCauldronBlock[] FRUIT;
	private static JamCauldronBlock[] JAM;
	private static JamCauldronBlock[] JELLO;

	private FDCauldrons() {
	}

	public static FruitCauldronBlock fruit(FruitType type) {
		return FRUIT[type.ordinal()];
	}

	public static JamCauldronBlock jam(FruitType type) {
		return JAM[type.ordinal()];
	}

	public static JamCauldronBlock jello(FruitType type) {
		return JELLO[type.ordinal()];
	}

	/** Mọi vạc của Fruits Delight. */
	public static java.util.List<net.minecraft.world.level.block.Block> all() {
		java.util.List<net.minecraft.world.level.block.Block> list = new java.util.ArrayList<>();
		list.add(LEMONADE);
		list.addAll(java.util.List.of(FRUIT));
		list.addAll(java.util.List.of(JAM));
		list.addAll(java.util.List.of(JELLO));
		return list;
	}

	/** Trạm Vạc (có cài Diegesis) có mở với lần bấm này không; mở thì phần bấm nhanh bên dưới nhường. */
	public interface StationOpens {
		boolean test(net.minecraft.world.entity.player.Player player, BlockPos pos, BlockState state);
	}

	public static StationOpens stationOpens = (player, pos, state) -> false;

	private static BlockBehaviour.Properties props() {
		return BlockBehaviour.Properties.ofFullCopy(Blocks.WATER_CAULDRON);
	}

	/** Vật phẩm chỉ để hiện vạc trong JEI (không đặt được, không có trong tab sáng tạo). */
	public static final java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.item.Item> DISPLAY = new java.util.LinkedHashMap<>();

	public static net.minecraft.world.item.Item display(net.minecraft.world.level.block.Block block) {
		return DISPLAY.get(block);
	}

	private static <T extends net.minecraft.world.level.block.Block> T withDisplay(String name, T block) {
		DISPLAY.put(block, FDReg.item(name, new net.minecraft.world.item.Item.Properties().useBlockDescriptionPrefix().stacksTo(1),
				net.minecraft.world.item.Item::new, false));
		return block;
	}

	/** Vạc nước đầy (của game) để hiện trong JEI. */
	public static net.minecraft.world.item.Item WATER_DISPLAY;

	public static void register() {
		WATER_DISPLAY = FDReg.item("water_cauldron_display", new net.minecraft.world.item.Item.Properties().useBlockDescriptionPrefix().stacksTo(1),
				net.minecraft.world.item.Item::new, false);
		DISPLAY.put(Blocks.WATER_CAULDRON, WATER_DISPLAY);
		LEMONADE = withDisplay("lemonade_cauldron", FDReg.block("lemonade_cauldron", props(), LemonadeCauldronBlock::new));
		int size = FruitType.values().length;
		FRUIT = new FruitCauldronBlock[size];
		JAM = new JamCauldronBlock[size];
		JELLO = new JamCauldronBlock[size];
		for (FruitType type : FruitType.values()) {
			String name = type.name().toLowerCase(Locale.ROOT);
			int i = type.ordinal();
			FRUIT[i] = withDisplay(name + "_cauldron", FDReg.block(name + "_cauldron", props(), p -> new FruitCauldronBlock(p, type)));
			JAM[i] = withDisplay(name + "_jam_cauldron", FDReg.block(name + "_jam_cauldron", props(), p -> new JamCauldronBlock(p, type, false)));
			JELLO[i] = withDisplay(name + "_jello_cauldron", FDReg.block(name + "_jello_cauldron", props(), p -> new JamCauldronBlock(p, type, true)));
		}
	}

	/** Gọi sau khi đã đăng ký vật phẩm: tương tác với Vạc nước của game + máy phân phát. */
	public static void init() {
		// Vạc nước của game: chỉ cần Lát chanh vàng / Mứt bấm vào vạc nước đầy.
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			BlockPos pos = hit.getBlockPos();
			BlockState state = level.getBlockState(pos);
			if (!state.is(Blocks.WATER_CAULDRON) || player.isSpectator() || stationOpens.test(player, pos, state)) return InteractionResult.PASS;
			InteractionResult result = CauldronLogic.useByPlayer(state, level, pos, player, player.getItemInHand(hand));
			return result != null ? result : InteractionResult.PASS;
		});
		// Máy phân phát: danh sách hành vi nằm ở data/fruitsdelight/dispense_behavior/fill_cauldron.json.
		Identifier id = Identifier.fromNamespaceAndPath("fruitsdelight", "fill_cauldron");
		Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, id, CauldronDispenseBehavior.CODEC);
		ResourceKey<List<DispenseBehavior>> key = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, id);
		Set<Item> items = new HashSet<>();
		items.add(FDFood.LEMON_SLICE.item);
		for (FruitType type : FruitType.values()) items.add(type.getJam());
		DefaultItemComponentEvents.MODIFY.register(context -> context.modify(items,
				(builder, lookup, item) -> builder.set(DataComponents.DISPENSE_BEHAVIOR, lookup.getOrThrow(key))));
	}
}
