package dev.xkmc.fruitsdelight.content.block;

import dev.xkmc.fruitsdelight.init.food.IFruitType;
import net.minecraft.world.level.block.HoneyBlock;

/**
 * Khối mứt: dính và trượt như khối mật ong. Vanilla 26.x chỉ coi khối mật/slime là dính
 * với pít-tông, nên phần "dính với thạch cùng loại" của bản gốc chưa có (đợt sau, mixin PistonStructureResolver).
 */
public class JamBlock extends HoneyBlock {

	public final IFruitType fruit;

	public JamBlock(Properties properties, IFruitType fruit) {
		super(properties);
		this.fruit = fruit;
	}

}
