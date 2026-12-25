package dev.xkmc.fruitsdelight.init.food;

import dev.xkmc.fruitsdelight.init.FDReg;
import dev.xkmc.fruitsdelight.init.plants.FDBushes;
import dev.xkmc.fruitsdelight.init.plants.FDPineapple;
import dev.xkmc.fruitsdelight.init.plants.FDTrees;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Thùng quả (công thức 9 quả ↔ 1 thùng đã có trong data). */
public class FDCrates {

	public static final List<Block> CRATES = new ArrayList<>();

	public static void register() {
		for (var e : FDTrees.values()) {
			if (e.genTree) add(e.name());
		}
		for (var e : FDBushes.values()) add(e.name());
		for (var e : FDPineapple.values()) add(e.name());
		for (var e : dev.xkmc.fruitsdelight.init.plants.FDFruits.values()) add(e.name());
		add("apple");
		// Crate Delight đã có Thùng táo: ẩn thùng của mình khỏi tab Sáng tạo (công thức đóng thùng cũng tắt, xem
		// recipe/apple_crate.json). Khối vẫn giữ để thùng đã có trong thế giới không mất, vẫn tháo ra 9 táo được.
		if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("cratedelight")) {
			FDReg.TAB.remove(CRATES.getLast().asItem());
		}
	}

	private static void add(String str) {
		var block = FDReg.block(str.toLowerCase(Locale.ROOT) + "_crate", BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
				.strength(2.0F, 3.0F).sound(SoundType.WOOD), Block::new);
		FDReg.blockItem(block);
		CRATES.add(block);
	}

}
