package dev.xkmc.fruitsdelight.init.registrate;

import dev.xkmc.fruitsdelight.content.block.*;
import dev.xkmc.fruitsdelight.init.FDReg;
import dev.xkmc.fruitsdelight.init.food.FDCrates;
import dev.xkmc.fruitsdelight.init.food.FDFood;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Locale;

public class FDBlocks {

	public static final PineappleRiceBlock PINEAPPLE_RICE;
	public static final MangosteenCakeBlock MANGOSTEEN_CAKE;
	public static final FigPuddingBlock FIG_PUDDING;
	public static final JamBlock[] JAM;
	public static final JelloBlock[] JELLO;

	static {
		PINEAPPLE_RICE = FDReg.block("pineapple_fried_rice", BlockBehaviour.Properties.ofFullCopy(Blocks.WOOL.pick(net.minecraft.world.item.DyeColor.YELLOW)),
				p -> new PineappleRiceBlock(p, () -> FDFood.BOWL_OF_PINEAPPLE_FRIED_RICE.item, true));
		FDReg.blockItem(PINEAPPLE_RICE);
		MANGOSTEEN_CAKE = FDReg.block("mangosteen_cake", BlockBehaviour.Properties.ofFullCopy(Blocks.WOOL.pick(net.minecraft.world.item.DyeColor.WHITE)),
				MangosteenCakeBlock::new);
		FIG_PUDDING = FDReg.block("fig_pudding", BlockBehaviour.Properties.ofFullCopy(Blocks.WOOL.pick(net.minecraft.world.item.DyeColor.BROWN)),
				FigPuddingBlock::new);
		FDReg.blockItem(FIG_PUDDING);
		FDCrates.register();
		int size = FruitType.values().length;
		JAM = new JamBlock[size];
		for (int i = 0; i < size; i++) {
			FruitType type = FruitType.values()[i];
			String name = type.name().toLowerCase(Locale.ROOT);
			JAM[i] = FDReg.block(name + "_jam_block", BlockBehaviour.Properties.ofFullCopy(Blocks.HONEY_BLOCK),
					p -> new JamBlock(p, type));
			FDReg.blockItem(JAM[i]);
		}
		JELLO = new JelloBlock[size];
		for (int i = 0; i < size; i++) {
			FruitType type = FruitType.values()[i];
			String name = type.name().toLowerCase(Locale.ROOT);
			JELLO[i] = FDReg.block(name + "_jello_block", BlockBehaviour.Properties.ofFullCopy(Blocks.SLIME_BLOCK),
					p -> new JelloBlock(p, type));
			FDReg.blockItem(JELLO[i]);
		}
	}

	public static void register() {
	}

}
