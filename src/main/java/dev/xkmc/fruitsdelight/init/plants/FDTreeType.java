package dev.xkmc.fruitsdelight.init.plants;

import dev.xkmc.fruitsdelight.content.block.BaseLeavesBlock;
import dev.xkmc.fruitsdelight.content.block.DurianLeavesBlock;
import dev.xkmc.fruitsdelight.content.block.PassableLeavesBlock;
import dev.xkmc.fruitsdelight.content.block.PeachLeavesBlock;
import dev.xkmc.fruitsdelight.init.FDReg;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

/** Kiểu tán cây; cấu hình sinh cây nằm trong data/fruitsdelight/worldgen/feature/tree. */
public enum FDTreeType {
	NORMAL(PassableLeavesBlock::new),
	TALL(PassableLeavesBlock::new),
	FANCY(PassableLeavesBlock::new),
	PEACH(PeachLeavesBlock::new),
	DURIAN(DurianLeavesBlock::new),
	;

	private final Function<BlockBehaviour.Properties, BaseLeavesBlock> block;

	FDTreeType(Function<BlockBehaviour.Properties, BaseLeavesBlock> block) {
		this.block = block;
	}

	public BaseLeavesBlock buildLeave(String name) {
		var leaves = FDReg.block(name + "_leaves", BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES), block);
		FDReg.blockItem(leaves);
		return leaves;
	}

}
