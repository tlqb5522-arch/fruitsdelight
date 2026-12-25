package dev.xkmc.fruitsdelight.init.plants;

import dev.xkmc.fruitsdelight.content.block.BaseLeavesBlock;
import dev.xkmc.fruitsdelight.content.block.PassableLeavesBlock;
import dev.xkmc.fruitsdelight.init.FDReg;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;

/** Kiểu tán cây; cấu hình sinh cây nằm trong data/fruitsdelight/worldgen/feature/tree. */
public enum FDTreeType {
	NORMAL, TALL, FANCY, PEACH;

	public BaseLeavesBlock buildLeave(String name, Supplier<Block> hangingFruit) {
		var leaves = FDReg.block(name + "_leaves", BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES),
				p -> new PassableLeavesBlock(hangingFruit, p));
		FDReg.blockItem(leaves);
		return leaves;
	}

}
